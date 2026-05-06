package com.example.poject_a.config;

import org.apache.http.ssl.SSLContextBuilder;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.elasticsearch.client.ClientConfiguration;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchConfiguration;

import javax.net.ssl.SSLContext;

@Configuration
public class ElasticsearchConfig extends ElasticsearchConfiguration {

    @Override
    public ClientConfiguration clientConfiguration() {
        try {
            // 不检查门卡，直接信任
            SSLContext sslContext = SSLContextBuilder.create()
                    .loadTrustMaterial(null, (chain, authType) -> true)
                    .build();

            return ClientConfiguration.builder()
                    .connectedTo("localhost:9200") // 只写主机和端口
                    .usingSsl(sslContext) // 告诉它用 HTTPS
                    .withBasicAuth("elastic", "xMtplvEe4uKV6iMDezYk")
                    .withConnectTimeout(10000) // 等 10 秒连接
                    .withSocketTimeout(30000) // 等 30 秒回应
                    .build();
        } catch (Exception e) {
            throw new RuntimeException("连接 Elasticsearch 出错", e);
        }
    }
}