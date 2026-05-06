package com.example.poject_a.dao;

import com.example.poject_a.entity.BookDoc;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import java.util.List;

public interface BookElasticsearchRepo extends ElasticsearchRepository<BookDoc, Long> {

    List<BookDoc> findByTitleContaining(String title);

}
