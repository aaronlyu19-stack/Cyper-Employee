package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * ESign字段来源
 *
 * @Author wangjingyuan
 * @Date 2019-09-25 15:30
 * @Version 1.0
 **/
@Getter
@AllArgsConstructor
public enum ESignSourceEnum {
    // 订单
    STAGE,
    // 用户申请信息
    USER_APPLY,
    // 保费
    WARRANTY,
    // 还款卡
    REPAY_CARD,
    // 放款卡
    LEND_CARD,
    // 还款计划
    STAGE_PLAN,
    // CUSTOM
    CUSTOM,
    // 授信
    CREDIT
}
