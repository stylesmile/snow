package com.stylesmile.aop.log;


import com.stylesmile.modules.log.service.LogLoginService;
import com.stylesmile.modules.system.entity.SysUser;
import com.stylesmile.common.util.Result;
import com.stylesmile.common.util.ReturnCode;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.Method;
import java.util.Enumeration;
import java.util.Locale;

/**
 * 登陆日志AOP
 *
 * @author chenye
 * @date 2019/2/26
 */
@Component
//将一个类定义为一个切面类
@Aspect
//标记切面类的处理优先级,i值越小,优先级别越高.PS:可以注解类,也能注解到方法上
//@Order(10)
public class LogLoginAop {

    private static final Logger log = LoggerFactory.getLogger(LogLoginAop.class);

    @Autowired(required = false)
    private LogLoginService logLoginService;

    /**
     * 切入点描述 这个是controller包的切入点
     */
    @Pointcut("execution(public * com.stylesmile.modules.system.controller..*.*(..))")
    public void controllerLog() {
        //签名，可以理解成这个切入点的一个名称
    }

    /**
     * 登录方法返回后记录登录日志，避免把登录前的请求当成已登录，也不输出密码等敏感参数。
     */
    @AfterReturning(pointcut = "controllerLog() && @annotation(LogLogin)", returning = "result")
    public void doAfterAdvice(JoinPoint joinPoint, Object result) {
        Object attributes = RequestContextHolder.getRequestAttributes();
        if (!(attributes instanceof ServletRequestAttributes sra)) {
            return;
        }
        HttpServletRequest request = sra.getRequest();
        String ip = request.getRemoteAddr();
        log.info("URL : {}, HTTP_METHOD : {}, IP : {}", request.getRequestURL(), request.getMethod(), ip);
        Enumeration<String> enu = request.getParameterNames();
        while (enu.hasMoreElements()) {
            String name = enu.nextElement();
            log.info("name:{},value:{}", name, isSensitive(name) ? "******" : request.getParameter(name));
        }
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            LogLogin myLog = method.getAnnotation(LogLogin.class);
            if (myLog != null) {
                boolean success = result instanceof Result<?> r && ReturnCode.SUCCESS.getCode().equals(r.getCode());
                addSystemLog(myLog.value(), ip, success, request.getParameter("username"));
            }
        } catch (Exception e) {
            log.warn("记录登录日志失败", e);
        }
    }

    private static boolean isSensitive(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.contains("password") || lower.contains("passwd") || lower.contains("token");
    }

    /**
     * 保存操作日志
     *
     * @param operationContent 操作内容
     */
    public void addSystemLog(String operationContent, String ip, boolean success, String username) {
        if (logLoginService == null) {
            return;
        }
        // 获取当前登录人的信息（登录成功时 session 中已有用户）
        Object current = logLoginService.getCurrentUser();
        SysUser sysUser = current instanceof SysUser user ? user : null;
        Integer userId = sysUser != null ? sysUser.getId() : 0;
        String loginName = sysUser != null ? sysUser.getUsername() : (username == null ? "" : username);
        //status: 0 失败 1 成功
        com.stylesmile.modules.log.entity.LogLogin logLogin = new com.stylesmile.modules.log.entity.LogLogin(
                operationContent, userId, loginName, ip == null ? "" : ip, success ? 1 : 0);
        logLoginService.save(logLogin);
    }

}
