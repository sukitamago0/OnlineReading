package com.example.poject_a.service;

import com.example.poject_a.dao.BookChapterRepo;
import com.example.poject_a.entity.BookChapter;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class BookNPLService {

    @Autowired
    private BookChapterRepo chapterRepository;

    private static final OkHttpClient HTTP_CLIENT = new OkHttpClient();

    /**
     * 实时生成第一章摘要，使用百度NLP
     * @param bookId 书籍ID
     * @return 摘要文本（或错误信息）
     */
    public String generateSummary(Long bookId) {
        if (bookId == null || bookId <= 0) {
            return "Invalid book ID";
        }

        BookChapter firstChapter = chapterRepository.findByBookIdAndChapterNumber(bookId, 1);
        if (firstChapter == null) {
            return "No first chapter available";
        }

        String chapterContent = firstChapter.getContent();
        if (chapterContent == null || chapterContent.trim().isEmpty()) {
            return "First chapter has no content";
        }

        // 调用百度NLP API
        return callBaiduNlp(chapterContent);
    }

    private String callBaiduNlp(String content) {
        // 硬编码URL和token
        String url = "https://aip.baidubce.com/rpc/2.0/nlp/v1/news_summary?charset=UTF-8&access_token=24.2f500db7fc822e619504529d4143de08.2592000.1747224523.282335-117987132";

        // 构造请求体
        String payload = "{\"content\":\"" + content + "\",\"max_summary_len\":200}";
        RequestBody body = RequestBody.create(payload, MediaType.parse("application/json"));
        Request request = new Request.Builder()
                .url(url)
                .method("POST", body)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .build();

        try (Response response = HTTP_CLIENT.newCall(request).execute()) {
            if (response.isSuccessful() && response.body() != null) {
                return response.body().string(); // 直接返回原始JSON
            } else {
                return "Failed to call Baidu API: " + (response.body() != null ? response.body().string() : "No response");
            }
        } catch (IOException e) {
            return "Failed to call Baidu API: " + e.getMessage();
        }
    }
}