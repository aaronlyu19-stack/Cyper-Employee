use
lendengine;

ALTER TABLE `t_lend_apply`
    add lend_fee_rate DECIMAL(10) DEFAULT NULL COMMENT '真实借款利率';

ALTER TABLE `t_lend_apply`
    add customer_irr DECIMAL(10) DEFAULT NULL COMMENT '客户年化利率';

