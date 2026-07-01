package com.utsavpath.controller;

import com.utsavpath.entity.Quote;
import com.utsavpath.repository.QuoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quotes")
@CrossOrigin(origins = "*") // Allow frontend to fetch quotes
public class QuoteController {

    @Autowired
    private QuoteRepository quoteRepository;

    // Get all quotes
    @GetMapping
    public List<Quote> getAllQuotes() {
        return quoteRepository.findAll();
    }

    // Add a new quote
    @PostMapping
    public Quote addQuote(@RequestBody Quote quote) {
        return quoteRepository.save(quote);
    }

    // Delete a quote
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteQuote(@PathVariable Long id) {
        return quoteRepository.findById(id).map(q -> {
            quoteRepository.delete(q);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
