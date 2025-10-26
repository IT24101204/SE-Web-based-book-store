package org.example.bookretail.strategy;
import java.util.List;
import org.example.bookretail.model.Book;


public class TitleSortStrategy implements SortStrategy {
    @Override
    public void sort(List<Book> books) {
        int n = books.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                String titleA = books.get(j).getTitle() != null ? books.get(j).getTitle() : "";
                String titleB = books.get(j + 1).getTitle() != null ? books.get(j + 1).getTitle() : "";
                if (titleA.compareToIgnoreCase(titleB) > 0) {
                    // Swap elements
                    Book temp = books.get(j);
                    books.set(j, books.get(j + 1));
                    books.set(j + 1, temp);
                }
            }

        }
    }
}
