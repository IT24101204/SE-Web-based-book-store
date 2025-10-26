package org.example.bookretail.strategy;
import  java.util.List;
import org.example.bookretail.model.Book;

public interface SortStrategy {
    void sort(List<Book> books);
}
