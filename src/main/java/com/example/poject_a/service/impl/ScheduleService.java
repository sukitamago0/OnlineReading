package com.example.poject_a.service.impl;

import com.example.poject_a.dao.BookRepo;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private static final Logger logger = LoggerFactory.getLogger(Scheduled.class);

    @Autowired
    private BookRepo bookRepository;

    @Scheduled(cron = "${heat.rank.update-cron}")
    @Transactional
    public void updateBookAuthors() {
        try {
            int updatedRows = bookRepository.updateAuthorFromUser();
            logger.info("Updated {} rows books' author fields at {}", updatedRows, java.time.LocalDateTime.now());
        } catch (Exception e) {
            logger.error("Failed to update book authors: {}", e.getMessage(), e);
        }
    }
}
