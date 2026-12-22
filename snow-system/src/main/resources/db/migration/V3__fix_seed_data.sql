-- 修正 V1 种子数据的自增起始值、角色编号拼写与已删除角色关联
ALTER TABLE `log_login` AUTO_INCREMENT = 4;

UPDATE `sys_role`
SET `code` = 'superAdmin'
WHERE `id` = 1 AND `code` = 'supperAdmin';

DELETE FROM `sys_user_role`
WHERE `user_id` = 1 AND `role_id` = 10;
