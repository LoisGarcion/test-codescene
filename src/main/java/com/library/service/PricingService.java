package com.library.service;

import com.library.model.Book;

/**
 * Calcule les tarifs, durées et rayons selon le type de livre.
 *
 * CODE SMELL: SWITCH x4 + SHOTGUN SURGERY
 * Ajouter un nouveau type (ex: AUDIOBOOK) = modifier les 4 méthodes.
 */
public class PricingService {

    /** Switch #1 — remises */
    public double getDiscountRate(Book book) {
        switch (book.getType()) {
            case "NOVEL":     return 0.10;
            case "TEXTBOOK":  return 0.05;
            case "COMIC":     return 0.20;
            case "MAGAZINE":  return 0.30;
            case "REFERENCE": return 0.0;
            default:          return 0.10;
        }
    }

    /** Switch #2 — durée de prêt en jours */
    public int getLoanDuration(Book book) {
        switch (book.getType()) {
            case "NOVEL":     return 21;
            case "TEXTBOOK":  return 30;
            case "COMIC":     return 7;
            case "MAGAZINE":  return 7;
            case "REFERENCE": return 3;
            default:          return 14;
        }
    }

    /** Switch #3 — rayon en bibliothèque */
    public String getShelfSection(Book book) {
        switch (book.getType()) {
            case "NOVEL":     return "Section A — Romans";
            case "TEXTBOOK":  return "Section B — Manuels";
            case "COMIC":     return "Section C — BD & Manga";
            case "MAGAZINE":  return "Section D — Périodiques";
            case "REFERENCE": return "Section E — Références";
            default:          return "Section Z — Divers";
        }
    }

    /** Switch #4 — pénalité par jour de retard */
    public double getLateFinePerDay(Book book) {
        switch (book.getType()) {
            case "NOVEL":     return 0.25;
            case "TEXTBOOK":  return 0.50;
            case "COMIC":     return 0.10;
            case "MAGAZINE":  return 0.05;
            case "REFERENCE": return 1.00;
            default:          return 0.25;
        }
    }

    public double getDiscountedPrice(Book book) {
        return book.getPrice() * (1.0 - getDiscountRate(book));
    }
}