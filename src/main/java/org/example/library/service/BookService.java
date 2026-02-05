package org.example.library.service;

import lombok.RequiredArgsConstructor;
import org.example.library.dto.BookDto;
import org.example.library.entity.Author;
import org.example.library.entity.Book;
import org.example.library.exception.ResourceNotFoundException;
import org.example.library.repository.AuthorRepository;
import org.example.library.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {
    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    public Page<BookDto> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable)
                .map(this::convertToDto);
    }

    public BookDto getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return convertToDto(book);
    }

    public Page<BookDto> searchBooksByTitle(String title, Pageable pageable) {
        return bookRepository.findByTitleContainingIgnoreCase(title, pageable)
                .map(this::convertToDto);
    }

    public Page<BookDto> getBooksByAuthor(Long authorId, Pageable pageable) {
        if (!authorRepository.existsById(authorId)) {
            throw new ResourceNotFoundException("Author not found with id: " + authorId);
        }
        return bookRepository.findByAuthorId(authorId, pageable)
                .map(this::convertToDto);
    }

    public BookDto createBook(BookDto bookDto) {
        Author author = authorRepository.findById(bookDto.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + bookDto.getAuthorId()));

        Book book = Book.builder()
                .title(bookDto.getTitle())
                .publicationYear(bookDto.getPublicationYear())
                .availableCopies(bookDto.getAvailableCopies() != null ? bookDto.getAvailableCopies() : 1)
                .author(author)
                .build();

        Book savedBook = bookRepository.save(book);
        return convertToDto(savedBook);
    }

    public BookDto updateBook(Long id, BookDto bookDto) {
        Book existingBook = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));

        if (!existingBook.getAuthor().getId().equals(bookDto.getAuthorId())) {
            Author newAuthor = authorRepository.findById(bookDto.getAuthorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Author not found with id: " + bookDto.getAuthorId()));
            existingBook.setAuthor(newAuthor);
        }

        existingBook.setTitle(bookDto.getTitle());
        existingBook.setPublicationYear(bookDto.getPublicationYear());

        if (bookDto.getAvailableCopies() != null) {
            existingBook.setAvailableCopies(bookDto.getAvailableCopies());
        }

        Book updatedBook = bookRepository.save(existingBook);
        return convertToDto(updatedBook);
    }

    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    private BookDto convertToDto(Book book) {
        return BookDto.builder()
                .id(book.getId())
                .title(book.getTitle())
                .authorId(book.getAuthor().getId())
                .authorName(book.getAuthor().getName())
                .publicationYear(book.getPublicationYear())
                .availableCopies(book.getAvailableCopies())
                .build();
    }
}
