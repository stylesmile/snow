package com.stylesmile.modules.system.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stylesmile.common.constant.CacheConstant;
import com.stylesmile.common.constant.SessionConstant;
import com.stylesmile.common.service.BaseServiceImpl;
import com.stylesmile.common.util.Result;
import com.stylesmile.common.util.PasswordUtil;
import com.stylesmile.modules.system.entity.SysUser;
import com.stylesmile.modules.system.mapper.SysUserMapper;
import com.stylesmile.modules.system.service.SysUserService;
import com.stylesmile.modules.system.vo.LoginVo;
import com.stylesmile.modules.system.vo.query.SysUserQuery;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * 用户管理
 *
 * @author chenye
 * @date 2019/1/8
 */
@Service("sysUserService")
public class SysUserServiceImpl extends BaseServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Override
    @CacheEvict(value = {CacheConstant.userCache.USER_LIST_CACHE, CacheConstant.userCache.USER_CACHE}, allEntries = true)
    public boolean save(SysUser entity) {
        return super.save(entity);
    }

    /**
     * 获取session中的用户
     *
     * @param httpServletRequest request
     * @return SysUser
     */
    @Override
    public SysUser getSessionUser(HttpServletRequest httpServletRequest) {
        HttpSession session = httpServletRequest.getSession(false);
        if (session == null) {
            return null;
        }
        //获取登录的session信息
        Object user = session.getAttribute(SessionConstant.LOGIN_USER);
        return user instanceof SysUser sysUser ? sysUser : null;
    }

    /**
     * 通过用户名密码查询用户
     *
     * @param loginVo 用户名 密码
     * @return Result
     */
    @Override
    public Result<String> getSysUserByNameAndPassword(LoginVo loginVo, HttpSession session) {
        if (loginVo == null || loginVo.getUsername() == null) {
            return Result.failMessage("用户名或者密码错误");
        }
        SysUser user = baseMapper.getSysUserByName(loginVo.getUsername());
        if (null == user) {
            return Result.failMessage("用户不存在");
        }
        if (PasswordUtil.matches(loginVo.getPassword(), user.getPassword())) {
            if (!PasswordUtil.isHashed(user.getPassword())) {
                // 历史明文密码登录成功后自动升级为 BCrypt 哈希
                user.setPassword(PasswordUtil.encode(loginVo.getPassword()));
                baseMapper.updateById(user);
            }
            SysUser sessionUser = new SysUser();
            org.springframework.beans.BeanUtils.copyProperties(user, sessionUser);
            sessionUser.setPassword(null);
            session.setAttribute(SessionConstant.LOGIN_USER, sessionUser);
            return Result.successMessage("登陆成功");
        }
        //数据库查不到超级管理员 用户，超级管理员用户就读取系统中写死的用户名，密码
//        if (null == user && UserConstant.SUPPER_ADMIN.equals(loginVo.getUsername())
//                && UserConstant.SUPPER_ADMIN_PASSWORD.equals(loginVo.getUsername())) {
//            session.setAttribute(SessionConstant.LOGIN_USER, new SysUser(loginVo.getUsername()));
//            return Result.successMessage("登陆成功");
//        }
        return Result.failMessage("用户名或者密码错误");

    }

    /**
     * 查询用户
     *
     * @param sysUserQuery 条件
     * @return Page
     */
    @Cacheable(value = CacheConstant.userCache.USER_LIST_CACHE,
            key = "#sysUserQuery.current + ':' + #sysUserQuery.size + ':' + #sysUserQuery.username + ':' "
                    + "+ #sysUserQuery.nickname + ':' + #sysUserQuery.phone + ':' + #sysUserQuery.email + ':' + #sysUserQuery.departId")
    @Override
    public Page<SysUser> getUserList(SysUserQuery sysUserQuery) {
        return baseMapper.getUserList(sysUserQuery);
    }

    /**
     * 修改用户
     *
     * @param user 用户
     * @return Boolean
     */
    @Override
    @CacheEvict(value = {CacheConstant.userCache.USER_LIST_CACHE, CacheConstant.userCache.USER_CACHE}, allEntries = true)
    public Boolean updateUser(SysUser user) {
        Boolean bool = baseMapper.updateUser(user);
        return bool;
    }

    /**
     * 删除用户
     *
     * @param id 主键
     * @return Boolean
     */
    @Override
    @CacheEvict(value = {CacheConstant.userCache.USER_LIST_CACHE, CacheConstant.userCache.USER_CACHE}, allEntries = true)
    public Boolean deleteUser(Integer id) {
        Boolean bool = baseMapper.deleteUser(id);
        return bool;
    }

    /**
     * 通过用户id ,请求路径判断是否有该路径的权限
     *
     * @param url    请求路径
     * @param userId 用户id
     * @return Integer
     */
    @Override
    public Integer queryPermission(String url, Integer userId) {
        return baseMapper.queryPermission(url, userId);
    }

    @Override
    public Integer existsMenuUrl(String url) {
        return baseMapper.existsMenuUrl(url);
    }

    @Override
    public SysUser getSysUserByName(String username) {
        return baseMapper.getSysUserByName(username);
    }

    @CacheEvict(value = CacheConstant.userCache.USER_LIST_CACHE, allEntries = true)
    @Override
    public void clearUserListCache() {
    }

    @Cacheable(value = CacheConstant.userCache.USER_CACHE, key = "#id")
    @Override
    public SysUser getUserByIdCache(Integer id) {
        return baseMapper.selectById(id);
    }

    @CacheEvict(value = CacheConstant.userCache.USER_CACHE, key = "#id")
    @Override
    public void clearUserCache(Integer id) {
    }

}
