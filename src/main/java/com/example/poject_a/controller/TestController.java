package com.example.poject_a.controller;

import com.example.poject_a.entity.BookDoc;
import com.example.poject_a.service.impl.BookDocService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private BookDocService bookDocService;

    @GetMapping("/search")
    public List<BookDoc> searchBooks(@RequestParam String query) {
        return bookDocService.searchBooks(query);
    }

    @PostMapping("/add")
    public ResponseEntity<String> addBookToElasticsearch(@RequestBody BookDoc bookDoc) {
        bookDocService.addBookToElasticsearch(bookDoc); // 调用服务层方法插入数据
        return ResponseEntity.ok("Book added to Elasticsearch successfully.");
    }


//    @GetMapping("/hello")
//    public String test(){
//        System.out.println("TestController:@/hello");
//        return "hello_world";
//    }
//
//    @PostMapping("/set")
//    public void set(@RequestBody RedisTest redisTest){
//        redisTemplate.opsForValue().set("redisTest",redisTest);
//    }
//
//    @GetMapping("/get/{key}")
//    public RedisTest get(@PathVariable("key") String key){
//        return (RedisTest) redisTemplate.opsForValue().get(key);
//    }
//
//    @GetMapping("/test/{key}")
//    public void test(@PathVariable("key") String key){
//        System.out.println(key);
//    }
}
