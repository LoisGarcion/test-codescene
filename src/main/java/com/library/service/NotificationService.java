package com.library.service;

import com.library.model.Loan;
import com.library.model.Member;

/**
 * CODE SMELL: DIVERGENT CHANGE
 * Cette classe devrait changer si:
 *  → on change de provider email
 *  → on change le format des messages
 *  → on change la politique de notification
 *  → on ajoute un canal (SMS, Push)
 * Trop de raisons de changer → Extract Class par responsabilité.
 */
public class NotificationService {

    public void sendLoanConfirmation(Loan loan) {
        String subject = "Confirmation de votre emprunt #" + loan.getId();
        String body = "Bonjour " + loan.getMember().getName() + ",\n\n"
                + "Votre emprunt est confirmé.\n"
                + "Livre: " + loan.getBook().getTitle() + "\n"
                + "Date de retour: " + loan.getDueDate() + "\n\n"
                + "Cordialement,\nLa Bibliothèque";
        sendEmail(loan.getMember().getEmail(), subject, body);
    }

    public void sendOverdueNotice(Loan loan, int daysLate, double fine) {
        String subject = "RAPPEL: Retour en retard — " + loan.getBook().getTitle();
        String body = "Bonjour " + loan.getMember().getName() + ",\n\n"
                + "Votre livre '" + loan.getBook().getTitle() + "' est en retard de "
                + daysLate + " jour(s).\nPénalité: " + fine + "$\n\n"
                + "Cordialement,\nLa Bibliothèque";
        sendEmail(loan.getMember().getEmail(), subject, body);
    }

    public void sendWelcomeEmail(Member member) {
        String subject = "Bienvenue à la Bibliothèque!";
        String body = "Bonjour " + member.getName() + ",\n\n"
                + "Votre compte membre a été créé.\n"
                + "Numéro: " + member.getId() + "\n\n"
                + "Bonne lecture!\nLa Bibliothèque";
        sendEmail(member.getEmail(), subject, body);
    }

    public void sendFineNotice(Member member, double totalFines) {
        String subject = "Pénalités en attente — " + totalFines + "$";
        String body = "Bonjour " + member.getName() + ",\n\n"
                + "Pénalités impayées: " + totalFines + "$\n\n"
                + "Cordialement,\nLa Bibliothèque";
        sendEmail(member.getEmail(), subject, body);
    }

    private void sendEmail(String to, String subject, String body) {
        System.out.println("--- EMAIL ---");
        System.out.println("To: " + to);
        System.out.println("Subject: " + subject);
        System.out.println(body);
        System.out.println("-------------");
    }

    public void sendSmsReminder(Member member, String message) {
        System.out.println("SMS to " + member.getPhone() + ": " + message);
    }

    public void sendPushNotification(String memberId, String title, String message) {
        System.out.println("PUSH [" + memberId + "]: " + title + " — " + message);
    }
}