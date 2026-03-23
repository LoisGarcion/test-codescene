package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Loan;

import java.util.*;

/**
 * Gère les opérations de la bibliothèque.
 * Ajout: renewLoan() — la validation est maintenant dupliquée 3 fois.
 * Ajout: blacklist des membres.
 */
public class LibraryManager {

    private static final int LOAN_DURATION_DAYS = 14;
    private static final int MAX_LOANS_PER_MEMBER = 5;
    private static final double FINE_PER_DAY = 0.25;

    private List<Book> books = new ArrayList<>();
    private List<Member> members = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();
    private Map<String, Boolean> memberBlacklist = new HashMap<>();
    private Map<String, Integer> memberLoanCount = new HashMap<>();

    public void addBook(Book book) {
        books.add(book);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public String processLoan(String memberId, String bookId) {
        Member member = findMember(memberId);
        if (member == null) return "ERROR: membre introuvable";

        Book book = findBook(bookId);
        if (book == null) return "ERROR: livre introuvable";

        if (book.getStock() <= 0) return "ERROR: livre indisponible";

        int currentLoans = memberLoanCount.getOrDefault(memberId, 0);
        if (currentLoans >= MAX_LOANS_PER_MEMBER) return "ERROR: limite atteinte";

        String loanId = memberId + "_" + bookId + "_" + System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, LOAN_DURATION_DAYS);

        Loan loan = new Loan(loanId, memberId, bookId, new Date(), cal.getTime());
        loans.add(loan);
        book.setStock(book.getStock() - 1);
        memberLoanCount.put(memberId, currentLoans + 1);

        return "SUCCESS: prêt créé avec ID=" + loanId;
    }

    public String processReturn(String memberId, String bookId, String loanId) {
        // Validation DUPLIQUÉE (2ème fois)
        if (memberId == null || memberId.trim().isEmpty()) {
            return "ERROR: memberId invalide";
        }
        Member member = members.stream()
                .filter(m -> m.getId().equals(memberId))
                .findFirst().orElse(null);
        if (member == null) return "ERROR: membre introuvable";

        if (bookId == null || bookId.trim().isEmpty()) {
            return "ERROR: bookId invalide";
        }
        Book book = books.stream()
                .filter(b -> b.getId().equals(bookId))
                .findFirst().orElse(null);
        if (book == null) return "ERROR: livre introuvable";

        Loan loan = loans.stream()
                .filter(l -> l.getId().equals(loanId))
                .findFirst().orElse(null);
        if (loan == null) return "ERROR: prêt introuvable";

        Date dueDate = loan.getDueDate();
        Date returnDate = new Date();
        double fine = 0.0;
        if (returnDate.after(dueDate)) {
            long diffMs = returnDate.getTime() - dueDate.getTime();
            long diffDays = diffMs / (1000 * 60 * 60 * 24);
            fine = diffDays * FINE_PER_DAY;
        }

        loan.setReturned(true);
        book.setStock(book.getStock() + 1);
        memberLoanCount.put(memberId, Math.max(0, memberLoanCount.getOrDefault(memberId, 1) - 1));

        return fine > 0
                ? "SUCCESS: retour enregistré, pénalité=" + fine + "$"
                : "SUCCESS: retour enregistré";
    }

    /**
     * DUPLICATE CODE (3ème fois) — même bloc de validation membre + blacklist.
     */
    public String renewLoan(String memberId, String bookId, String loanId) {
        // Validation DUPLIQUÉE (3ème fois)
        if (memberId == null || memberId.trim().isEmpty()) {
            return "ERROR: memberId invalide";
        }
        Member member = members.stream()
                .filter(m -> m.getId().equals(memberId))
                .findFirst().orElse(null);
        if (member == null) return "ERROR: membre introuvable";

        // Blacklist ajoutée ici mais pas dans processReturn → incohérence!
        if (memberBlacklist.getOrDefault(memberId, false)) {
            return "ERROR: membre blacklisté";
        }

        Loan loan = loans.stream()
                .filter(l -> l.getId().equals(loanId))
                .findFirst().orElse(null);
        if (loan == null) return "ERROR: prêt introuvable";

        Calendar cal = Calendar.getInstance();
        cal.setTime(loan.getDueDate());
        cal.add(Calendar.DAY_OF_MONTH, LOAN_DURATION_DAYS);

        return "SUCCESS: renouvellement jusqu'au " + cal.getTime();
    }

    public void blacklistMember(String memberId) {
        memberBlacklist.put(memberId, true);
    }

    private Member findMember(String memberId) {
        return members.stream()
                .filter(m -> m.getId().equals(memberId))
                .findFirst().orElse(null);
    }

    private Book findBook(String bookId) {
        return books.stream()
                .filter(b -> b.getId().equals(bookId))
                .findFirst().orElse(null);
    }

    public List<Book> getBooks() { return books; }
    public List<Member> getMembers() { return members; }
    public List<Loan> getLoans() { return loans; }
}