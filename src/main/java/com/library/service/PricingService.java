package com.library.service;

import com.library.model.Book;

/**
 * Calcule les tarifs selon le type de livre.
 * Version initiale — un seul switch pour les remises.
 */
public class PricingService {

    public double getDiscountRate(Book book) {
        switch (book.getType()) {
            case "NOVEL":    return 0.10;
            case "TEXTBOOK": return 0.05;
            case "COMIC":    return 0.20;
            case "MAGAZINE": return 0.30;
            case "REFERENCE": return 0.0;
            default:         return 0.10;
        }
    }

    public double getDiscountedPrice(Book book) {
        return book.getPrice() * (1.0 - getDiscountRate(book));
    }
}