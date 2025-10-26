package org.example.bookretail.strategy;
import java.util.List;
import org.example.bookretail.model.Book;

public class SortContext {
    private SortStrategy strategy;

    public SortContext(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(SortStrategy strategy) {
        this.strategy = strategy;
    }

    public void executeSort(List<Book> books) {
        strategy.sort(books);
    }
}
