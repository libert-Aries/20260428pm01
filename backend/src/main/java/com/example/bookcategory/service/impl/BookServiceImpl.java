package com.example.bookcategory.service.impl;

import com.example.bookcategory.entity.Book;
import com.example.bookcategory.entity.Category;
import com.example.bookcategory.repository.BookRepository;
import com.example.bookcategory.repository.CategoryRepository;
import com.example.bookcategory.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookServiceImpl implements BookService {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> getBooksByCategoryId(Long categoryId) {
        return bookRepository.findByCategoryIdOrderByIdAsc(categoryId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    @Override
    public Book createBook(Book book) {
        if (book.getCategory() == null || book.getCategory().getId() == null) {
            throw new RuntimeException("图书必须属于一个分类");
        }
        
        Optional<Category> categoryOpt = categoryRepository.findById(book.getCategory().getId());
        if (categoryOpt.isEmpty()) {
            throw new RuntimeException("分类不存在，ID: " + book.getCategory().getId());
        }
        
        if (bookRepository.existsByTitleAndCategoryId(book.getTitle(), book.getCategory().getId())) {
            throw new RuntimeException("该分类下已存在同名图书: " + book.getTitle());
        }
        
        book.setCategory(categoryOpt.get());
        return bookRepository.save(book);
    }

    @Override
    public Book updateBook(Long id, Book book) {
        Optional<Book> existingOpt = bookRepository.findById(id);
        if (existingOpt.isEmpty()) {
            throw new RuntimeException("图书不存在，ID: " + id);
        }
        
        Book existing = existingOpt.get();
        
        if (book.getCategory() != null && book.getCategory().getId() != null) {
            Optional<Category> categoryOpt = categoryRepository.findById(book.getCategory().getId());
            if (categoryOpt.isEmpty()) {
                throw new RuntimeException("分类不存在，ID: " + book.getCategory().getId());
            }
            
            if (!existing.getTitle().equals(book.getTitle()) 
                    && !existing.getCategory().getId().equals(book.getCategory().getId())
                    && bookRepository.existsByTitleAndCategoryId(book.getTitle(), book.getCategory().getId())) {
                throw new RuntimeException("该分类下已存在同名图书: " + book.getTitle());
            }
            
            existing.setCategory(categoryOpt.get());
        }
        
        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setIsbn(book.getIsbn());
        existing.setPrice(book.getPrice());
        existing.setDescription(book.getDescription());
        
        return bookRepository.save(existing);
    }

    @Override
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("图书不存在，ID: " + id);
        }
        bookRepository.deleteById(id);
    }
}