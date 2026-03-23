package com.library.service;

import com.library.model.Book;
import com.library.model.Member;
import com.library.model.Loan;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Gère les opérations de base de la bibliothèque.
 * Version initiale — propre et simple.
 */
public class LibraryManager {

    private static final int LOAN_DURATION_DAYS = 14;
    private static final int MAX_LOANS_PER_MEMBER = 5;

    private List<Book> books = new ArrayList<>();
    private List<Member> members = new ArrayList<>();
    private List<Loan> loans = new ArrayList<>();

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

        String loanId = memberId + "_" + bookId + "_" + System.currentTimeMillis();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, LOAN_DURATION_DAYS);

        Loan loan = new Loan(loanId, memberId, bookId, new Date(), cal.getTime());
        loans.add(loan);
        book.setStock(book.getStock() - 1);

        return "SUCCESS: prêt créé avec ID=" + loanId;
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
