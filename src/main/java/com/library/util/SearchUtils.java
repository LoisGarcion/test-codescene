package com.library.util;

import com.library.model.Book;
import java.util.ArrayList;
import java.util.List;

/**
 * CODE SMELLS:
 * - Data Clump : street/city/postalCode/country voyagent toujours ensemble
 * - Speculative Generality : AbstractSearchStrategy, SearchFilter jamais utilisés
 */
public class SearchUtils {

    // ===== DATA CLUMP =====
    // Ces 4 paramètres devraient être un objet Address

    public static String formatAddress(String street, String city,
                                       String postalCode, String country) {
        return street + ", " + city + " " + postalCode + ", " + country;
    }

    public static boolean isValidAddress(String street, String city,
                                         String postalCode, String country) {
        return street != null && !street.isEmpty()
                && city != null && !city.isEmpty()
                && postalCode != null && postalCode.matches("\\d{5}")
                && country != null && !country.isEmpty();
    }

    public static String getAddressRegion(String street, String city,
                                          String postalCode, String country) {
        if ("CA".equals(country)) {
            return "Canada - " + (postalCode.startsWith("H") ? "Québec" : "Autre");
        }
        return country + " - " + city;
    }

    public static double calculateDeliveryFee(String street, String city,
                                              String postalCode, String country) {
        if ("CA".equals(country)) return 5.99;
        if ("US".equals(country)) return 12.99;
        return 25.99;
    }


    // ===== SPECULATIVE GENERALITY =====
    // Abstractions créées "pour le futur" — jamais utilisées

    /** Jamais instancié. Créé pour "le système de plugins futur". */
    public abstract static class AbstractSearchStrategy<T> {
        public abstract List<T> search(List<T> items, String query);
        public abstract List<T> searchWithFilters(List<T> items, String query,
                                                  SearchFilter<T> filter);
        public abstract void doPerformSearch(List<T> context);
    }

    /** Jamais utilisé. Interface trop générique. */
    public interface SearchFilter<T> {
        boolean matches(T item);
        SearchFilter<T> and(SearchFilter<T> other);
        SearchFilter<T> or(SearchFilter<T> other);
        SearchFilter<T> negate();
    }

    /** Classe abstraite ne faisant presque rien. */
    public abstract static class BaseBookSearchStrategy
            extends AbstractSearchStrategy<Book> {

        @Override
        public List<Book> searchWithFilters(List<Book> items, String query,
                                            SearchFilter<Book> filter) {
            List<Book> results = search(items, query);
            List<Book> filtered = new ArrayList<>();
            for (Book b : results) {
                if (filter.matches(b)) filtered.add(b);
            }
            return filtered;
        }

        @Override
        public void doPerformSearch(List<Book> context) {
            // Délégation inutile
        }
    }

    /**
     * Paramètres inutilement génériques — advancedMode, sortField, maxResults
     * jamais utilisés différemment en pratique.
     */
    public static List<Book> simpleSearch(List<Book> books, String query,
                                          boolean advancedMode, int maxResults,
                                          String sortField, boolean caseSensitive) {
        List<Book> result = new ArrayList<>();
        String q = caseSensitive ? query : query.toLowerCase();
        for (Book b : books) {
            String title = caseSensitive ? b.getTitle() : b.getTitle().toLowerCase();
            if (title.contains(q)) result.add(b);
        }
        return result;
    }
}