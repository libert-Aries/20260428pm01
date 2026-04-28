package com.example.bookcategory.service;

import com.example.bookcategory.entity.Book;
import java.util.List;
import java.util.Optional;

public interface BookService {
    List<Book> getAllBooks();
    
    List<Book> getBooksByCategoryId(Long categoryId);
    
    Optional<Book> getBookById(Long id);
    
    Book createBook(Book book);
    
    Book updateBook(Long id, Book book);
    
    void deleteBook(Long id);
}