package com.stylesmile.modules.system.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stylesmile.common.service.BaseServiceImpl;
import com.stylesmile.modules.system.entity.SysRole;
import com.stylesmile.modules.system.entity.SysUserRole;
import com.stylesmile.modules.system.mapper.SysUserRoleMapper;
import com.stylesmile.modules.system.vo.query.SysRoleQuery;
import com.stylesmile.modules.system.service.SysUserRoleService;
import com.stylesmile.common.util.ConvertUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户管理
 *
 * @author chenye
 * @date 2019/1/8
 */
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
@Service("sysUserRoleService")
public class SysUserRoleServiceImpl extends BaseServiceImpl<SysUserRoleMapper, SysUserRole> implements SysUserRoleService {
    @Autowired
    SysUserRoleMapper sysUserRoleMapper;

    /**
     * 用户添加角色
     *
     * @param userId  用户id
     * @param roleIds 以逗号分隔的角色id字符串
     * @param session session
     * @return Boolean
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean addRole(Integer userId, String roleIds, HttpSession session) {
        List<Integer> roleIdss = ConvertUtil.strToLongList(roleIds);
        List<Integer> existing = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>()
                        .eq(SysUserRole::getUserId, userId))
                .stream().map(SysUserRole::getRoleId).toList();
        List<SysUserRole> sysUserRoleList = new ArrayList<>();
        for (Integer roleId : roleIdss) {
            if (!existing.contains(roleId)) {
                sysUserRoleList.add(new SysUserRole(userId, roleId));
                existing.add(roleId);
            }
        }
        if (sysUserRoleList.size() == 0) {
            return false;
        }
        this.saveBatch(sysUserRoleList);
        return true;
    }

    @Override
    public Boolean deleteRole(String id, Integer userId) {
        if (userId != null) {
            // 页面传入的是 role_id（可逗号分隔批量），按 (user_id, role_id) 删除关联记录
            List<Integer> roleIds = ConvertUtil.strToLongList(id);
            if (roleIds.isEmpty()) {
                return false;
            }
            return sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, userId)
                    .in(SysUserRole::getRoleId, roleIds)) > 0;
        }
        return sysUserRoleMapper.deleteById(Integer.valueOf(id)) > 0;
    }

    /**
     * 通过用户id 查询 该用户拥有的角色
     *
     * @param sysRoleQuery 用户id
     * @return Page<SysRole>
     */
    @Override
    public Page<SysRole> getUserRoleList(SysRoleQuery sysRoleQuery) {
        return baseMapper.getUserRoleList(sysRoleQuery);
    }
}
