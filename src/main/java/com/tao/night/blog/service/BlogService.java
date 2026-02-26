package com.tao.night.blog.service;

import com.tao.night.blog.config.RedisHelper;
import com.tao.night.blog.dao.impl.BlogAdapter;
import com.tao.night.blog.dao.model.BlogDO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;

/**
 * Created by Taohaowei on 2017/7/26.
 */
@Service("blogService")
public class BlogService {

    private final Logger logger = LoggerFactory.getLogger("blog");

    @Autowired
    private BlogAdapter blogAdapter;

    @Autowired
    private RedisHelper redisHelper;

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Long insert(BlogDO blogDO, String contextFilePath) {
        //从blog.html中获取博客内容
        String context = fileToString(contextFilePath);
        //设置博客内容属性
        blogDO.setContext(context);
        logger.debug("insert()方法：blogDO = {}", blogDO);
        Long blogId = redisHelper.blogId(1);
        logger.debug("insert()：blogId = {}", blogId);
        blogDO.setId(blogId);
        //设置博客其他属性
        blogDO.setCreateTime(new Date());
        blogDO.setSummaryImg(redisHelper.summaryImg());
        int result = blogAdapter.insertBlog(blogDO);
        if (result > 0) {
            return blogId;
        } else {
            return 0L;
        }
    }

    public BlogDO findBlogById(Long id) {
        //查询这个的时候增加点击数
        blogAdapter.viewBlog(id);
        return blogAdapter.findBlogById(id);
    }

    public BlogDO findNextBlogById(Long id) {
        return blogAdapter.findBlogById(id);
    }


    public int update(BlogDO blogDO) {
        return blogAdapter.updateBlog(blogDO);
    }

    public int delete(BlogDO blogDO) {
        return blogAdapter.deleteBlog(blogDO);
    }

    public List<BlogDO> findAllBlog(int begin, int rows) {
        return blogAdapter.findAllBlog(begin, rows);
    }

    public Long countListSize() {
        return blogAdapter.countListSize();
    }

    private String fileToString(String filePath) {
        StringBuilder sb = new StringBuilder();

        File file = new File(filePath);
        if (!file.exists()) {
            logger.error("fileToString()方法：内容文件不存在");
            return "";
        }

        LocalDateTime fileModifiedTime = Instant.ofEpochMilli(file.lastModified())
                .atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime yesterday = LocalDateTime.now().minus(1, ChronoUnit.DAYS);

        logger.debug("fileToString()方法：filePath = {}", filePath);
        logger.debug("fileToString()方法：fileModifiedTime = {}", DATE_TIME_FORMATTER.format(fileModifiedTime));
        logger.debug("fileToString()方法：yesterday = {}", DATE_TIME_FORMATTER.format(yesterday));

        if (yesterday.isAfter(fileModifiedTime)) {
            logger.error("fileToString()方法：内容文件过旧");
            return "";
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String src;
            while ((src = br.readLine()) != null) {
                sb.append(src);
            }
        } catch (FileNotFoundException e) {
            logger.error("fileToString()方法：内容文件不存在", e);
            return "";
        } catch (IOException e) {
            logger.error("fileToString()方法：读取过程出错", e);
            return "";
        }

        int bodyStart = sb.indexOf("<body>");
        int bodyEnd = sb.indexOf("</body>");
        if (bodyStart == -1 || bodyEnd == -1) {
            logger.error("fileToString()方法：内容文件格式错误，缺少 <body> 标签");
            return "";
        }

        return sb.substring(bodyStart, bodyEnd);
    }
}
