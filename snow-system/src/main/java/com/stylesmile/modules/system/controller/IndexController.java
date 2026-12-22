package com.stylesmile.modules.system.controller;

import com.stylesmile.aop.log.LogLogin;
import com.stylesmile.common.util.Result;
import com.stylesmile.modules.system.entity.SysUser;
import com.stylesmile.modules.system.service.SysMenuService;
import com.stylesmile.modules.system.service.SysUserService;
import com.stylesmile.modules.system.vo.LoginVo;
import com.stylesmile.modules.system.vo.tree.MenuTree;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * 首页
 *
 * @author chenye
 * @date 2018/11/18
 */
@Slf4j
@Controller
public class IndexController {

    @Resource
    SysUserService sysUserService;
    @Resource
    SysMenuService sysMenuService;


    /**
     * 登陆页面
     */
    @GetMapping(value = {"/", "/login.html"})
    public String login() {
        return "/login";
    }

    /**
     * 登陆方法
     *
     * @param username 登陆用户名称
     * @param password 密码
     * @return Result
     * <p>
     * LogLoginAnnotation 为登陆日志aop
     */
    @LogLogin("登陆日志")
    @PostMapping("/login.json")
    @ResponseBody
    public Result<String> login(LoginVo loginVo, HttpSession session) {
        return sysUserService.getSysUserByNameAndPassword(loginVo, session);
    }

    /**
     * 退出登陆
     * 注销session，并跳转登陆页面
     *
     * @param httpSession session
     */
    @GetMapping("/logOut.do")
    public ModelAndView logOut(HttpSession httpSession) {
        //注销session
        httpSession.invalidate();
        //跳转登陆页面
        return new ModelAndView("redirect:/login.html");
    }

    /**
     * 后台管理系统首页
     */
    @GetMapping("/index.html")
    public ModelAndView index(HttpServletRequest httpServletRequest) {
        SysUser user = sysUserService.getSessionUser(httpServletRequest);
        if (user == null) {
            return new ModelAndView("redirect:/login.html");
        }
        ModelAndView view = new ModelAndView("/index");
        //通过用户id获取当前用户的菜单
        MenuTree menuTree = sysMenuService.getMenuListByUserId(httpServletRequest);
        view.addObject("menuList", menuTree == null ? null : menuTree.getChildren());
        view.addObject("user", user);
        return view;
    }

}
