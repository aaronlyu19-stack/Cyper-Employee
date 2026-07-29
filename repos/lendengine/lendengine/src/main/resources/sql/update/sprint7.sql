-- 借款订单保存优惠券信息
ALTER TABLE `t_lend_apply`
    add coupon_id varchar(64) DEFAULT NULL COMMENT '优惠券Id';
ALTER TABLE `t_lend_apply`
    add coupon_type varchar(64) DEFAULT NULL COMMENT '优惠券类型';
