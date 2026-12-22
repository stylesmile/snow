-- 将历史明文种子密码升级为 BCrypt 哈希（123456 的 BCrypt 值）
UPDATE `sys_user`
SET `password` = '$2a$10$XfrWE8tl5jlBSM3B.ieFq.zG9nt6jpD9MIxk8MAIPfv4/CsluOpqq'
WHERE `password` = '123456';
