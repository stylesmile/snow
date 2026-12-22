package com.stylesmile.config;

import com.stylesmile.common.constant.SessionConstant;
import com.stylesmile.common.constant.UserConstant;
import com.stylesmile.modules.system.entity.SysUser;
import com.stylesmile.modules.system.service.SysUserService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 拦截器
 *
 * @author chenye
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Resource
    SysUserService sysUserService;

    /**
     * 注册拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //addPathPattern后跟拦截地址，excludePathPatterns后跟排除拦截地址
        registry.addInterceptor(new MyInterceptor()).addPathPatterns("/**")
                //登录页面
                .excludePathPatterns("/").excludePathPatterns("/login.html").excludePathPatterns("/login.json")
                //注册页面
                .excludePathPatterns("/register.html")
                //注册方法
                .excludePathPatterns("/register.json")
                //静态资源
                .excludePathPatterns("/common/**").excludePathPatterns("/js/**").excludePathPatterns("/css/**")
                .excludePathPatterns("/plugins/**").excludePathPatterns("/favicon.ico").excludePathPatterns("/webjars/**");
    }

    class MyInterceptor implements HandlerInterceptor {
        /**
         * 在请求处理之前进行调用（Controller方法调用之前
         */
        @Override
        public boolean preHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o) throws Exception {
            HttpSession session = httpServletRequest.getSession(false);
            //获取登录的session信息
            Object user = session == null ? null : session.getAttribute(SessionConstant.LOGIN_USER);
            if (null == user) {
                // 未登录：接口请求返回 401，页面请求跳转登录页
                if (httpServletRequest.getServletPath().endsWith(".json")) {
                    httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "未登录");
                } else {
                    httpServletResponse.sendRedirect(httpServletRequest.getContextPath() + "/login.html");
                }
                return false;
            }

            if (!(user instanceof SysUser sysUser)) {
                httpServletResponse.sendError(HttpServletResponse.SC_UNAUTHORIZED, "登录信息无效");
                return false;
            }

            // 超级管理员拥有全部权限
            if (UserConstant.SUPPER_ADMIN.equals(sysUser.getUsername())) {
                return true;
            }

            // 当前请求的url
            String url = httpServletRequest.getServletPath();
            // 用户是否有权限 count>0为有权限
            Integer count = sysUserService.queryPermission(url, sysUser.getId());
            if (count != null && count > 0) {
                return true;
            }
            // 未在 sys_menu 中登记权限的 URL（如 ajax 接口）只校验登录状态
            Integer menuCount = sysUserService.existsMenuUrl(url);
            if (menuCount != null && menuCount > 0) {
                httpServletResponse.sendError(HttpServletResponse.SC_FORBIDDEN, "无访问权限");
                return false;
            }
            return true;
        }

        /**
         * 请求处理之后进行调用，但是在视图被渲染之前（Controller方法调用之后）
         */
        @Override
        public void postHandle(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, ModelAndView modelAndView) {

            System.out.println("postHandle被调用\n");
        }

        /**
         * 在整个请求结束之后被调用，也就是在DispatcherServlet 渲染了对应的视图之后执行（主要是用于进行资源清理工作）
         */
        @Override
        public void afterCompletion(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, Object o, Exception e) {
            System.out.println("afterCompletion被调用\n");
        }
    }
}
