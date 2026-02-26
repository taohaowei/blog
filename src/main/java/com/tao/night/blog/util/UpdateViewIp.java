package com.tao.night.blog.util;

import com.alibaba.fastjson.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Created by 14978 on 2017/9/5.
 */
public class UpdateViewIp {

    private static final Logger logger = LoggerFactory.getLogger(UpdateViewIp.class);
    private static final String API_KEY = System.getProperty("juhe.api.key", "e7caf7e63c9af0196b10de9344cbcebe");
    private static final String API_URL_TEMPLATE = "http://apis.juhe.cn/ip/ip2addr?ip=%s&dtype=&key=%s";

    public static String getJsonByIp(String ip) {
        String apiUrl = String.format(API_URL_TEMPLATE, ip, API_KEY);
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                logger.debug("IP 查询响应: {}", sb);
                JSONObject result = JSONObject.parseObject(sb.toString());
                return result.getString("result");
            } finally {
                conn.disconnect();
            }
        } catch (IOException e) {
            logger.error("IP 地理位置查询失败, ip={}", ip, e);
            return "";
        }
    }
}
