package com.example.poject_a.controller;

import com.example.poject_a.service.DataSyncService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/sync")
public class SyncController {

    @Autowired
    private DataSyncService syncService;

    @GetMapping("/all")
    public String syncAll() {
        syncService.syncAllBooksToElasticsearch();
        return "Full sync completed";
    }
}