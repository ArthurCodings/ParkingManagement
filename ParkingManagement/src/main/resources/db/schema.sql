-- ========================================
-- 停车场管理系统数据库设计
-- ========================================

-- 删除已存在的表（按依赖关系倒序删除）
DROP TABLE IF EXISTS `announcement`;
DROP TABLE IF EXISTS `recharge_record`;
DROP TABLE IF EXISTS `consumption_record`;
DROP TABLE IF EXISTS `parking_record`;
DROP TABLE IF EXISTS `recharge_card`;
DROP TABLE IF EXISTS `parking_space`;
DROP TABLE IF EXISTS `user`;

-- ========================================
-- 1. 用户表 (user)
-- ========================================
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` VARCHAR(20) NOT NULL COMMENT '用户ID（9位数字）',
    `phone` VARCHAR(11) NOT NULL COMMENT '手机号',
    `password` VARCHAR(100) NOT NULL COMMENT '密码（明文存储）',
    `real_name` VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `id_card` VARCHAR(18) NOT NULL COMMENT '身份证号',
    `gender` VARCHAR(10) NOT NULL COMMENT '性别：男、女',
    `age` INT NOT NULL COMMENT '年龄（根据身份证号计算）',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱（可选）',
    `license_plate` VARCHAR(20) NOT NULL COMMENT '车牌号',
    `balance` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '账户余额',
    `role` VARCHAR(20) DEFAULT 'user' COMMENT '角色：admin-管理员、user-普通用户',
    `status` VARCHAR(20) DEFAULT 'normal' COMMENT '账户状态：normal-正常、frozen-冻结',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_id` (`user_id`),
    UNIQUE KEY `uk_phone` (`phone`),
    KEY `idx_license_plate` (`license_plate`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ========================================
-- 2. 车位表 (parking_space)
-- ========================================
CREATE TABLE `parking_space` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `space_no` VARCHAR(20) NOT NULL COMMENT '车位编号',
    `space_name` VARCHAR(50) NOT NULL COMMENT '车位名称',
    `space_type` VARCHAR(20) NOT NULL COMMENT '车位类型：standard-标准车位、large-大型车位、disabled-残疾人车位、vip-VIP车位',
    `area` VARCHAR(20) NOT NULL COMMENT '所属区域：A区、B区、地下车库、VIP区',
    `price_per_hour` DECIMAL(10, 2) NOT NULL COMMENT '每小时价格（元）',
    `status` VARCHAR(20) DEFAULT 'available' COMMENT '车位状态：available-空闲、occupied-占用、fault-故障、maintenance-维护中',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '车位描述',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_space_no` (`space_no`),
    KEY `idx_area` (`area`),
    KEY `idx_status` (`status`),
    KEY `idx_space_type` (`space_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

-- ========================================
-- 3. 停车记录表 (parking_record)
-- ========================================
CREATE TABLE `parking_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `record_no` VARCHAR(30) NOT NULL COMMENT '停车记录编号',
    `user_id` VARCHAR(20) NOT NULL COMMENT '用户ID',
    `space_no` VARCHAR(20) NOT NULL COMMENT '车位编号',
    `license_plate` VARCHAR(20) NOT NULL COMMENT '车牌号',
    `start_time` DATETIME NOT NULL COMMENT '开始停车时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束停车时间',
    `planned_hours` INT NOT NULL COMMENT '计划停车时长（小时）',
    `actual_hours` INT DEFAULT NULL COMMENT '实际停车时长（小时）',
    `planned_fee` DECIMAL(10, 2) NOT NULL COMMENT '计划费用（元）',
    `actual_fee` DECIMAL(10, 2) DEFAULT NULL COMMENT '实际费用（元）',
    `overtime_fee` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '超时费用（元）',
    `status` VARCHAR(20) DEFAULT 'parking' COMMENT '停车状态：parking-停车中、completed-已完成、overtime-超时、forced_leave-强制离场',
    `remark` VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_record_no` (`record_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_space_no` (`space_no`),
    KEY `idx_status` (`status`),
    KEY `idx_start_time` (`start_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车记录表';

-- ========================================
-- 4. 充值卡表 (recharge_card)
-- ========================================
CREATE TABLE `recharge_card` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `card_no` VARCHAR(30) NOT NULL COMMENT '充值卡卡号',
    `amount` DECIMAL(10, 2) NOT NULL COMMENT '充值金额（元）',
    `status` VARCHAR(20) DEFAULT 'unused' COMMENT '卡片状态：unused-未使用、used-已使用、expired-已过期',
    `used_by_user_id` VARCHAR(20) DEFAULT NULL COMMENT '使用者用户ID',
    `used_time` DATETIME DEFAULT NULL COMMENT '使用时间',
    `created_by` VARCHAR(20) NOT NULL COMMENT '创建者（管理员用户ID）',
    `expire_time` DATETIME DEFAULT NULL COMMENT '过期时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_card_no` (`card_no`),
    KEY `idx_status` (`status`),
    KEY `idx_used_by_user_id` (`used_by_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值卡表';

-- ========================================
-- 5. 充值记录表 (recharge_record)
-- ========================================
CREATE TABLE `recharge_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `record_no` VARCHAR(30) NOT NULL COMMENT '充值记录编号',
    `user_id` VARCHAR(20) NOT NULL COMMENT '用户ID',
    `card_no` VARCHAR(30) NOT NULL COMMENT '充值卡卡号',
    `amount` DECIMAL(10, 2) NOT NULL COMMENT '充值金额（元）',
    `balance_before` DECIMAL(10, 2) NOT NULL COMMENT '充值前余额（元）',
    `balance_after` DECIMAL(10, 2) NOT NULL COMMENT '充值后余额（元）',
    `recharge_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '充值时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_record_no` (`record_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_recharge_time` (`recharge_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='充值记录表';

-- ========================================
-- 6. 消费记录表 (consumption_record)
-- ========================================
CREATE TABLE `consumption_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `record_no` VARCHAR(30) NOT NULL COMMENT '消费记录编号',
    `user_id` VARCHAR(20) NOT NULL COMMENT '用户ID',
    `consumption_type` VARCHAR(20) NOT NULL COMMENT '消费类型：parking-停车、renew-续费、overtime-超时',
    `amount` DECIMAL(10, 2) NOT NULL COMMENT '消费金额（元）',
    `balance_before` DECIMAL(10, 2) NOT NULL COMMENT '消费前余额（元）',
    `balance_after` DECIMAL(10, 2) NOT NULL COMMENT '消费后余额（元）',
    `parking_record_no` VARCHAR(30) DEFAULT NULL COMMENT '关联的停车记录编号',
    `description` VARCHAR(200) DEFAULT NULL COMMENT '消费描述',
    `consumption_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '消费时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_record_no` (`record_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_consumption_type` (`consumption_type`),
    KEY `idx_consumption_time` (`consumption_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消费记录表';

-- ========================================
-- 7. 系统公告表 (announcement)
-- ========================================
CREATE TABLE `announcement` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(100) NOT NULL COMMENT '公告标题',
    `content` TEXT NOT NULL COMMENT '公告内容',
    `type` VARCHAR(20) NOT NULL COMMENT '公告类型：notice-通知、maintenance-维护、rule_change-规则变更',
    `status` VARCHAR(20) DEFAULT 'published' COMMENT '公告状态：published-已发布、draft-草稿、archived-已归档',
    `publish_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    `created_by` VARCHAR(20) NOT NULL COMMENT '创建者（管理员用户ID）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_type` (`type`),
    KEY `idx_status` (`status`),
    KEY `idx_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统公告表';

-- ========================================
-- 测试数据插入
-- ========================================

-- 1. 插入管理员账户
INSERT INTO `user` (`user_id`, `phone`, `password`, `real_name`, `id_card`, `gender`, `age`, `email`, `license_plate`, `balance`, `role`, `status`) VALUES
('100000001', '13800138000', 'admin123', '系统管理员', '110101199001011234', '男', 34, 'admin@parking.com', '京A88888', 10000.00, 'admin', 'normal');

-- 2. 插入普通用户
INSERT INTO `user` (`user_id`, `phone`, `password`, `real_name`, `id_card`, `gender`, `age`, `email`, `license_plate`, `balance`, `role`, `status`) VALUES
('200000001', '13912345678', '123456', '张三', '110101199501011234', '男', 29, 'zhangsan@email.com', '京A12345', 500.00, 'user', 'normal'),
('200000002', '13923456789', '123456', '李四', '110101199202021234', '女', 32, 'lisi@email.com', '京B23456', 300.00, 'user', 'normal'),
('200000003', '13934567890', '123456', '王五', '110101199803031234', '男', 26, 'wangwu@email.com', '京C34567', 200.00, 'user', 'normal'),
('200000004', '13945678901', '123456', '赵六', '110101199604041234', '女', 28, 'zhaoliu@email.com', '京D45678', 150.00, 'user', 'normal'),
('200000005', '13956789012', '123456', '刘七', '110101200005051234', '男', 24, 'liuqi@email.com', '京E56789', 100.00, 'user', 'normal'),
('200000006', '13967890123', '123456', '陈八', '110101199906061234', '女', 25, NULL, '京F67890', 50.00, 'user', 'normal'),
('200000007', '13978901234', '123456', '杨九', '110101199707071234', '男', 27, 'yangjiu@email.com', '京G78901', 0.00, 'user', 'frozen');

-- 3. 插入车位信息
-- A区标准车位
INSERT INTO `parking_space` (`space_no`, `space_name`, `space_type`, `area`, `price_per_hour`, `status`, `description`) VALUES
('A-001', 'A区1号车位', 'standard', 'A区', 5.00, 'available', '地面停车位，靠近出口'),
('A-002', 'A区2号车位', 'standard', 'A区', 5.00, 'available', '地面停车位'),
('A-003', 'A区3号车位', 'standard', 'A区', 5.00, 'occupied', '地面停车位'),
('A-004', 'A区4号车位', 'standard', 'A区', 5.00, 'available', '地面停车位'),
('A-005', 'A区5号车位', 'standard', 'A区', 5.00, 'available', '地面停车位'),
('A-006', 'A区6号车位', 'large', 'A区', 8.00, 'available', '大型车位，适合SUV'),
('A-007', 'A区7号车位', 'large', 'A区', 8.00, 'available', '大型车位，适合SUV'),
('A-008', 'A区8号车位', 'disabled', 'A区', 3.00, 'available', '残疾人专用车位');

-- B区标准车位
INSERT INTO `parking_space` (`space_no`, `space_name`, `space_type`, `area`, `price_per_hour`, `status`, `description`) VALUES
('B-001', 'B区1号车位', 'standard', 'B区', 5.00, 'available', '地面停车位'),
('B-002', 'B区2号车位', 'standard', 'B区', 5.00, 'occupied', '地面停车位'),
('B-003', 'B区3号车位', 'standard', 'B区', 5.00, 'available', '地面停车位'),
('B-004', 'B区4号车位', 'standard', 'B区', 5.00, 'available', '地面停车位'),
('B-005', 'B区5号车位', 'large', 'B区', 8.00, 'available', '大型车位'),
('B-006', 'B区6号车位', 'disabled', 'B区', 3.00, 'available', '残疾人专用车位');

-- 地下车库
INSERT INTO `parking_space` (`space_no`, `space_name`, `space_type`, `area`, `price_per_hour`, `status`, `description`) VALUES
('U-001', '地下车库1号车位', 'standard', '地下车库', 6.00, 'available', '地下停车位，环境好'),
('U-002', '地下车库2号车位', 'standard', '地下车库', 6.00, 'available', '地下停车位'),
('U-003', '地下车库3号车位', 'standard', '地下车库', 6.00, 'occupied', '地下停车位'),
('U-004', '地下车库4号车位', 'large', '地下车库', 10.00, 'available', '地下大型车位'),
('U-005', '地下车库5号车位', 'large', '地下车库', 10.00, 'available', '地下大型车位');

-- VIP区
INSERT INTO `parking_space` (`space_no`, `space_name`, `space_type`, `area`, `price_per_hour`, `status`, `description`) VALUES
('V-001', 'VIP区1号车位', 'vip', 'VIP区', 15.00, 'available', 'VIP专属车位，位置优越'),
('V-002', 'VIP区2号车位', 'vip', 'VIP区', 15.00, 'available', 'VIP专属车位，位置优越'),
('V-003', 'VIP区3号车位', 'vip', 'VIP区', 15.00, 'occupied', 'VIP专属车位，位置优越'),
('V-004', 'VIP区4号车位', 'vip', 'VIP区', 15.00, 'maintenance', 'VIP专属车位，维护中');

-- 故障车位
INSERT INTO `parking_space` (`space_no`, `space_name`, `space_type`, `area`, `price_per_hour`, `status`, `description`) VALUES
('A-009', 'A区9号车位', 'standard', 'A区', 5.00, 'fault', '车位设施故障，暂停使用');

-- 4. 插入停车记录
INSERT INTO `parking_record` (`record_no`, `user_id`, `space_no`, `license_plate`, `start_time`, `end_time`, `planned_hours`, `actual_hours`, `planned_fee`, `actual_fee`, `overtime_fee`, `status`, `remark`) VALUES
-- 进行中的停车记录
('PR20251017001', '200000001', 'A-003', '京A12345', '2025-10-17 08:00:00', NULL, 8, NULL, 40.00, NULL, 0.00, 'parking', '正常停车'),
('PR20251017002', '200000002', 'B-002', '京B23456', '2025-10-17 09:30:00', NULL, 6, NULL, 30.00, NULL, 0.00, 'parking', '正常停车'),
('PR20251017003', '200000001', 'U-003', '京A12345', '2025-10-17 10:00:00', NULL, 4, NULL, 24.00, NULL, 0.00, 'parking', '正常停车'),
('PR20251017004', '200000005', 'V-003', '京E56789', '2025-10-17 07:00:00', NULL, 10, NULL, 150.00, NULL, 0.00, 'parking', 'VIP停车'),
-- 已完成的停车记录
('PR20251016001', '200000001', 'A-001', '京A12345', '2025-10-16 08:00:00', '2025-10-16 12:00:00', 4, 4, 20.00, 20.00, 0.00, 'completed', '正常完成'),
('PR20251016002', '200000002', 'B-001', '京B23456', '2025-10-16 09:00:00', '2025-10-16 17:00:00', 8, 8, 40.00, 40.00, 0.00, 'completed', '正常完成'),
('PR20251016003', '200000003', 'U-001', '京C34567', '2025-10-16 10:00:00', '2025-10-16 15:00:00', 5, 5, 30.00, 30.00, 0.00, 'completed', '正常完成'),
('PR20251015001', '200000001', 'V-001', '京A12345', '2025-10-15 08:00:00', '2025-10-15 18:00:00', 10, 10, 150.00, 150.00, 0.00, 'completed', 'VIP停车'),
('PR20251015002', '200000004', 'A-002', '京D45678', '2025-10-15 14:00:00', '2025-10-15 20:30:00', 6, 7, 30.00, 35.00, 5.00, 'overtime', '超时1小时'),
('PR20251014001', '200000003', 'B-003', '京C34567', '2025-10-14 09:00:00', '2025-10-14 18:00:00', 9, 9, 45.00, 45.00, 0.00, 'completed', '正常完成');

-- 5. 插入充值卡
INSERT INTO `recharge_card` (`card_no`, `amount`, `status`, `used_by_user_id`, `used_time`, `created_by`, `expire_time`) VALUES
-- 已使用的充值卡
('RC20251001001', 100.00, 'used', '200000001', '2025-10-01 10:00:00', '100000001', '2025-12-31 23:59:59'),
('RC20251001002', 200.00, 'used', '200000002', '2025-10-01 11:00:00', '100000001', '2025-12-31 23:59:59'),
('RC20251001003', 100.00, 'used', '200000003', '2025-10-02 09:00:00', '100000001', '2025-12-31 23:59:59'),
('RC20251001004', 50.00, 'used', '200000004', '2025-10-03 10:00:00', '100000001', '2025-12-31 23:59:59'),
('RC20251001005', 100.00, 'used', '200000005', '2025-10-04 14:00:00', '100000001', '2025-12-31 23:59:59'),
('RC20251001006', 50.00, 'used', '200000006', '2025-10-05 15:00:00', '100000001', '2025-12-31 23:59:59'),
('RC20251010001', 500.00, 'used', '200000001', '2025-10-10 10:00:00', '100000001', '2025-12-31 23:59:59'),
-- 未使用的充值卡
('RC20251015001', 50.00, 'unused', NULL, NULL, '100000001', '2025-12-31 23:59:59'),
('RC20251015002', 100.00, 'unused', NULL, NULL, '100000001', '2025-12-31 23:59:59'),
('RC20251015003', 200.00, 'unused', NULL, NULL, '100000001', '2025-12-31 23:59:59'),
('RC20251015004', 500.00, 'unused', NULL, NULL, '100000001', '2025-12-31 23:59:59'),
('RC20251015005', 100.00, 'unused', NULL, NULL, '100000001', '2025-12-31 23:59:59'),
('RC20251015006', 50.00, 'unused', NULL, NULL, '100000001', '2025-12-31 23:59:59'),
('RC20251015007', 100.00, 'unused', NULL, NULL, '100000001', '2025-12-31 23:59:59'),
-- 已过期的充值卡
('RC20240101001', 100.00, 'expired', NULL, NULL, '100000001', '2024-12-31 23:59:59');

-- 6. 插入充值记录
INSERT INTO `recharge_record` (`record_no`, `user_id`, `card_no`, `amount`, `balance_before`, `balance_after`, `recharge_time`) VALUES
('RR20251001001', '200000001', 'RC20251001001', 100.00, 0.00, 100.00, '2025-10-01 10:00:00'),
('RR20251001002', '200000002', 'RC20251001002', 200.00, 0.00, 200.00, '2025-10-01 11:00:00'),
('RR20251002001', '200000003', 'RC20251001003', 100.00, 0.00, 100.00, '2025-10-02 09:00:00'),
('RR20251003001', '200000004', 'RC20251001004', 50.00, 0.00, 50.00, '2025-10-03 10:00:00'),
('RR20251004001', '200000005', 'RC20251001005', 100.00, 0.00, 100.00, '2025-10-04 14:00:00'),
('RR20251005001', '200000006', 'RC20251001006', 50.00, 0.00, 50.00, '2025-10-05 15:00:00'),
('RR20251010001', '200000001', 'RC20251010001', 500.00, 260.00, 760.00, '2025-10-10 10:00:00');

-- 7. 插入消费记录
INSERT INTO `consumption_record` (`record_no`, `user_id`, `consumption_type`, `amount`, `balance_before`, `balance_after`, `parking_record_no`, `description`, `consumption_time`) VALUES
-- 张三的消费记录
('CR20251016001', '200000001', 'parking', 20.00, 760.00, 740.00, 'PR20251016001', 'A区停车4小时', '2025-10-16 08:00:00'),
('CR20251015001', '200000001', 'parking', 150.00, 110.00, 260.00, 'PR20251015001', 'VIP区停车10小时', '2025-10-15 08:00:00'),
('CR20251017001', '200000001', 'parking', 40.00, 740.00, 700.00, 'PR20251017001', 'A区停车8小时', '2025-10-17 08:00:00'),
('CR20251017002', '200000001', 'parking', 24.00, 700.00, 676.00, 'PR20251017003', '地下车库停车4小时', '2025-10-17 10:00:00'),
-- 李四的消费记录
('CR20251016002', '200000002', 'parking', 40.00, 200.00, 160.00, 'PR20251016002', 'B区停车8小时', '2025-10-16 09:00:00'),
('CR20251017003', '200000002', 'parking', 30.00, 160.00, 130.00, 'PR20251017002', 'B区停车6小时', '2025-10-17 09:30:00'),
-- 王五的消费记录
('CR20251016003', '200000003', 'parking', 30.00, 100.00, 70.00, 'PR20251016003', '地下车库停车5小时', '2025-10-16 10:00:00'),
('CR20251014001', '200000003', 'parking', 45.00, 145.00, 100.00, 'PR20251014001', 'B区停车9小时', '2025-10-14 09:00:00'),
-- 赵六的消费记录
('CR20251015002', '200000004', 'parking', 30.00, 50.00, 20.00, 'PR20251015002', 'A区停车6小时', '2025-10-15 14:00:00'),
('CR20251015003', '200000004', 'overtime', 5.00, 20.00, 15.00, 'PR20251015002', '超时费用1小时', '2025-10-15 20:30:00'),
-- 刘七的消费记录
('CR20251017004', '200000005', 'parking', 150.00, 100.00, 50.00, 'PR20251017004', 'VIP区停车10小时', '2025-10-17 07:00:00');

-- 8. 插入系统公告
INSERT INTO `announcement` (`title`, `content`, `type`, `status`, `publish_time`, `created_by`) VALUES
('停车场系统上线公告', '尊敬的用户：\n\n我们的停车场管理系统已正式上线！您可以通过本系统实现在线选择车位、停车缴费、账户充值等功能。\n\n系统特色：\n1. 实时查看车位状态\n2. 在线选择和预订车位\n3. 便捷的充值卡充值方式\n4. 完善的停车记录查询\n\n感谢您的使用！', 'notice', 'published', '2025-10-01 08:00:00', '100000001'),

('停车收费标准说明', '停车场收费标准如下：\n\n【标准车位】\nA区/B区：5元/小时\n地下车库：6元/小时\n\n【大型车位】\nA区/B区：8元/小时\n地下车库：10元/小时\n\n【残疾人车位】\nA区/B区：3元/小时（需出示残疾证）\n\n【VIP车位】\nVIP区：15元/小时\n\n注意：不足1小时按1小时计费\n超时将按标准价格继续计费', 'notice', 'published', '2025-10-01 09:00:00', '100000001'),

('系统维护通知', '尊敬的用户：\n\n为了给您提供更好的服务，系统将于2025年10月20日凌晨2:00-4:00进行系统维护升级。\n\n维护期间系统将暂停服务，请您提前做好安排。维护完成后系统将自动恢复。\n\n给您带来不便，敬请谅解！', 'maintenance', 'published', '2025-10-15 10:00:00', '100000001'),

('新增VIP区车位公告', '尊敬的用户：\n\n为满足高端用户需求，停车场新增VIP区域，提供优质车位服务。\n\nVIP区特点：\n- 位置优越，靠近出入口\n- 车位宽敞，停车便利\n- 环境优美，安全可靠\n- 价格：15元/小时\n\n欢迎体验！', 'notice', 'published', '2025-10-10 14:00:00', '100000001'),

('停车规则变更通知', '尊敬的用户：\n\n为规范停车场管理，自2025年10月15日起，停车规则调整如下：\n\n1. 超时停车将按标准价格继续计费\n2. 余额不足导致欠费的，系统将冻结账户\n3. 恶意占用车位超过24小时的，将强制清场\n4. 残疾人车位需出示相关证件方可使用\n\n请各位用户遵守停车规则，共同维护良好的停车环境！', 'rule_change', 'published', '2025-10-14 16:00:00', '100000001'),

('充值优惠活动', '尊敬的用户：\n\n停车场充值优惠活动开始啦！\n\n活动时间：2025年10月18日-10月31日\n活动内容：\n- 单笔充值满100元送10元\n- 单笔充值满200元送30元\n- 单笔充值满500元送100元\n\n请联系管理员购买充值卡！', 'notice', 'published', '2025-10-17 09:00:00', '100000001');

-- ========================================
-- 数据统计查询（供参考）
-- ========================================

-- 查询用户总数
-- SELECT COUNT(*) AS total_users FROM user WHERE role = 'user';

-- 查询车位总数和各状态数量
-- SELECT status, COUNT(*) AS count FROM parking_space GROUP BY status;

-- 查询今日停车收入
-- SELECT SUM(amount) AS today_income FROM consumption_record 
-- WHERE DATE(consumption_time) = CURDATE();

-- 查询用户余额排行
-- SELECT user_id, real_name, balance FROM user 
-- WHERE role = 'user' ORDER BY balance DESC LIMIT 10;

-- 查询最活跃用户（按停车次数）
-- SELECT user_id, COUNT(*) AS parking_count FROM parking_record 
-- GROUP BY user_id ORDER BY parking_count DESC LIMIT 10;

-- 查询车位使用率
-- SELECT area, 
--        COUNT(*) AS total,
--        SUM(CASE WHEN status = 'occupied' THEN 1 ELSE 0 END) AS occupied,
--        ROUND(SUM(CASE WHEN status = 'occupied' THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS usage_rate
-- FROM parking_space GROUP BY area;

