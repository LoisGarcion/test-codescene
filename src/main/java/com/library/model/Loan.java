package com.library.model;

import java.util.Date;

public class Loan {
    private String id;
    private String memberId;
    private String bookId;
    private Member member;
    private Book book;
    private Date loanDate;
    private Date dueDate;
    private boolean returned;

    public Loan(String id, String memberId, String bookId, Date loanDate, Date dueDate) {
        this.id = id;
        this.memberId = memberId;
        this.bookId = bookId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.returned = false;
    }

    public String getId() { return id; }
    public String getMemberId() { return memberId; }
    public String getBookId() { return bookId; }
    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }
    public Book getBook() { return book; }
    public void setBook(Book book) { this.book = book; }
    public Date getLoanDate() { return loanDate; }
    public Date getDueDate() { return dueDate; }
    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }
}
