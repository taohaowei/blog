package com.tao.night.blog.interceptor;

import com.tao.night.blog.dao.impl.ViewLogAdapter;
import com.tao.night.blog.dao.model.ViewLogDO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Date;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

/**
 * 拦截器：记录访问日志
 */
@Component
public class LoadInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger("access");
    private static final String ATTR_BEGIN_TIME = "interceptor_beginTime";
    private static final String ATTR_VIEW_LOG = "interceptor_viewLog";

    @Autowired
    private ViewLogAdapter viewLogAdapter;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        request.setAttribute("visiter", 0);

        ViewLogDO existingLog = viewLogAdapter.findViewLogByIp(request.getRemoteAddr());
        if (existingLog != null) {
            request.setAttribute("visiter", 1);
        } else {
            existingLog = new ViewLogDO();
        }

        ViewLogDO viewLogDO = new ViewLogDO(
                request.getRemoteAddr(),
                request.getRequestURI(),
                getUrlParams(request.getParameterMap()),
                request.getRequestedSessionId(),
                new Date(),
                Optional.ofNullable(existingLog.getVisitor()).orElse(0) + 1
        );

        request.setAttribute(ATTR_BEGIN_TIME, System.currentTimeMillis());
        request.setAttribute(ATTR_VIEW_LOG, viewLogDO);

        if (logger.isDebugEnabled()) {
            logger.debug("Request URI: {} Params: {}", request.getRequestURI(), getUrlParams(request.getParameterMap()));
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        Long beginTime = (Long) request.getAttribute(ATTR_BEGIN_TIME);
        ViewLogDO viewLogDO = (ViewLogDO) request.getAttribute(ATTR_VIEW_LOG);
        if (beginTime == null || viewLogDO == null) {
            return;
        }

        long spendTime = System.currentTimeMillis() - beginTime;
        viewLogDO.setSpendTime(spendTime);
        viewLogAdapter.insertViewLog(viewLogDO);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
    }

    private String getUrlParams(Map<String, String[]> parameterMap) {
        StringJoiner params = new StringJoiner(",", "{", "}");
        parameterMap.forEach((key, values) -> {
            StringJoiner valueJoiner = new StringJoiner(",", "[", "]");
            for (String value : values) {
                valueJoiner.add(value);
            }
            params.add("(" + key + " : " + valueJoiner + ")");
        });
        return params.toString();
    }
}
