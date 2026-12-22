package com.stylesmile.common.service;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.stylesmile.common.constant.SessionConstant;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 公共service
 *
 * @author StyleSmile
 * @date 2019/1/8 /21:18
 */
public class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements BaseService<T> {

    /**
     * get session中的用户
     *
     * @return Object
     */
    @Override
    public Object getCurrentUser() {
        HttpServletRequest request = this.getRequest();
        return request == null ? null : request.getSession(false) == null
                ? null : request.getSession(false).getAttribute(SessionConstant.LOGIN_USER);
    }

    /**
     * 获取 HttpRequest
     * 中的
     *
     * @return HttpRequest
     */
    @Override
    public HttpServletRequest getRequest() {
        Object attributes = RequestContextHolder.getRequestAttributes();
        return attributes instanceof ServletRequestAttributes sra ? sra.getRequest() : null;
    }

    /**
     * 获取 HttpServletResponse
     *
     * @return HttpServletResponse
     */
    @Override
    public HttpServletResponse getResponse() {
        Object attributes = RequestContextHolder.getRequestAttributes();
        return attributes instanceof ServletRequestAttributes sra ? sra.getResponse() : null;
    }
}
