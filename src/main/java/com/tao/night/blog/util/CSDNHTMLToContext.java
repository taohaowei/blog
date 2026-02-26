package com.tao.night.blog.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * CSDN 博客 HTML 内容清洗工具
 * 用于移除 CSDN 页面中的代码工具栏和跟踪广告元素
 */
public class CSDNHTMLToContext {

    private static final Logger logger = LoggerFactory.getLogger(CSDNHTMLToContext.class);
    private static final String DEFAULT_FILE_PATH = "/tmp/csdnContext.html";
    private static final String CODE_BAR_HEAD = "<div class=\"bar\" style=\"padding-left:45px\"><div class=\"to";
    private static final String CODE_BAR_FOOT = "代码片\" style=\"border:none; position:relative; top:2px; left:2px\"></a></span></div></div>";
    private static final String TRACKING_AD_PATTERN = "<div class=\"save_code tracking-ad\" data-mod=\"popu_249\"><a href=\"javascript:;\" target=\"_blank\"><img src=\"http://static.blog.csdn.net/images/save_snippets.png\"></a></div>";

    public static void delCodeBarAndFoot(String filePath) throws IOException {
        Path path = Path.of(filePath);
        StringBuilder sb = new StringBuilder();

        try (BufferedReader br = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }

        while (sb.indexOf(CODE_BAR_HEAD) != -1) {
            int footEnd = sb.indexOf(CODE_BAR_FOOT);
            if (footEnd == -1) {
                break;
            }
            sb.replace(sb.indexOf(CODE_BAR_HEAD), footEnd + CODE_BAR_FOOT.length(), "");
        }

        String context = sb.toString().replace(TRACKING_AD_PATTERN, "");

        try (BufferedWriter bw = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            bw.write(context);
        }

        logger.info("CSDN HTML 清洗完成: {}", filePath);
    }

    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : DEFAULT_FILE_PATH;
        try {
            delCodeBarAndFoot(filePath);
        } catch (IOException e) {
            logger.error("处理文件失败: {}", filePath, e);
        }
    }
}
