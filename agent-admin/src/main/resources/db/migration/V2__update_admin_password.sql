-- 更新 admin 用户密码为 Admin@123（BCrypt cost=10）
UPDATE sys_user
SET password_hash = '$2b$10$7AmXXnMTd2OPonETP1MX3unXP1pZHOVntQlLCCTvccQ471S.AxavC',
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'admin';
