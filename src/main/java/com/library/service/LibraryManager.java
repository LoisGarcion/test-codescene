package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Loan;

import java.util.*;

/**
 * Gère les opérations de la bibliothèque.
 * Dégradation: processLoan() est devenu une Long Method —
 * elle gère maintenant la validation, les pénalités, les notifications et le logging.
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
    private Map<String, Double> loanFines = new HashMap<>();

    public void addBook(Book book) { books.add(book); }
    public void addMember(Member member) { members.add(member); }

    /**
     * LONG METHOD — fait tout en une seule méthode:
     * validation, vérification des pénalités, création du prêt,
     * mise à jour du stock, email inline, et logging.
     */
    public String processLoan(String memberId, String bookId,
                              String memberName, String memberEmail,
                              String bookTitle, String bookAuthor,
                              int loanDurationDays) {

        // Bloc 1 : Validation du membre
        if (memberId == null || memberId.trim().isEmpty()) {
            return "ERROR: memberId invalide";
        }
        Member member = members.stream()
                .filter(m -> m.getId().equals(memberId))
                .findFirst().orElse(null);
        if (member == null) return "ERROR: membre introuvable";
        if (memberBlacklist.getOrDefault(memberId, false)) {
            return "ERROR: membre blacklisté";
        }

        // Bloc 2 : Validation du livre
        if (bookId == null || bookId.trim().isEmpty()) {
            return "ERROR: bookId invalide";
        }
        Book book = books.stream()
                .filter(b -> b.getId().equals(bookId))
                .findFirst().orElse(null);
        if (book == null) return "ERROR: livre introuvable";
        if (book.getStock() <= 0) return "ERROR: livre indisponible";

        // Bloc 3 : Vérification des limites d'emprunt
        int currentLoans = memberLoanCount.getOrDefault(memberId, 0);
        if (currentLoans >= MAX_LOANS_PER_MEMBER) {
            return "ERROR: limite d'emprunts atteinte (" + MAX_LOANS_PER_MEMBER + ")";
        }

        // Bloc 4 : Vérification des pénalités impayées
        double totalFines = 0.0;
        for (Map.Entry<String, Double> entry : loanFines.entrySet()) {
            if (entry.getKey().startsWith(memberId + "_")) {
                totalFines += entry.getValue();
            }
        }
        if (totalFines > 10.0) {
            return "ERROR: pénalités impayées (" + totalFines + "$), veuillez régler avant d'emprunter";
        }

        // Bloc 5 : Création du prêt
        String loanId = memberId + "_" + bookId + "_" + System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, loanDurationDays > 0 ? loanDurationDays : LOAN_DURATION_DAYS);
        Date dueDate = cal.getTime();

        Loan loan = new Loan(loanId, memberId, bookId, new Date(), dueDate);
        loans.add(loan);

        // Bloc 6 : Mise à jour du stock
        book.setStock(book.getStock() - 1);
        memberLoanCount.put(memberId, currentLoans + 1);

        // Bloc 7 : Notification email inline (logique métier mélangée!)
        System.out.println("EMAIL TO: " + memberEmail);
        System.out.println("Bonjour " + memberName + ",");
        System.out.println("Votre emprunt du livre '" + bookTitle + "' de " + bookAuthor);
        System.out.println("est confirmé jusqu'au " + dueDate);
        System.out.println("Cordialement, La Bibliothèque");

        // Bloc 8 : Logging manuel
        System.out.println("[LOG] " + new Date() + " - LOAN CREATED: " + loanId
                + " | member=" + memberId + " | book=" + bookId);

        return "SUCCESS: prêt créé avec ID=" + loanId;
    }

    public String processReturn(String memberId, String bookId, String loanId) {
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
            loanFines.put(loanId, fine);
        }

        loan.setReturned(true);
        book.setStock(book.getStock() + 1);
        memberLoanCount.put(memberId, Math.max(0, memberLoanCount.getOrDefault(memberId, 1) - 1));

        System.out.println("[LOG] " + new Date() + " - RETURN: " + loanId + " | fine=" + fine);
        return fine > 0
                ? "SUCCESS: retour enregistré, pénalité=" + fine + "$"
                : "SUCCESS: retour enregistré";
    }

    public String renewLoan(String memberId, String bookId, String loanId) {
        if (memberId == null || memberId.trim().isEmpty()) {
            return "ERROR: memberId invalide";
        }
        Member member = members.stream()
                .filter(m -> m.getId().equals(memberId))
                .findFirst().orElse(null);
        if (member == null) return "ERROR: membre introuvable";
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

    public List<Book> getBooks() { return books; }
    public List<Member> getMembers() { return members; }
    public List<Loan> getLoans() { return loans; }
}