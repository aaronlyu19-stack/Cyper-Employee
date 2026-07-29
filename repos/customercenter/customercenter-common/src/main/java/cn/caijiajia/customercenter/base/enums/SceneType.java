package cn.caijiajia.customercenter.base.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客户数据变更的业务场景
 *
 * @author 林选伟
 * @date 2024/5/6 14:16
 */
@AllArgsConstructor
@Getter
public enum SceneType {

    /**
     * 交易开户
     */
    TRADE_TYPE("交易开户类型"),
    /**
     * 申请
     */
    APPLY_TYPE("申请类型"),
    /**
     * 补件
     */
    SUPPLEMENT_TYPE("补件类型"),
    /**
     * 提额
     */
    LIMIT_SUPPLEMENT_TYPE("提额类型"),
    /**
     * 绑卡
     */
    BIND_CARD_TYPE("绑卡类型"),
    /**
     * 客服
     */
    CUSTOMER_OPERATE_TYPE("客服操作类型"),
    /**
     * 风险
     */
    RISK_TYPE("风控类型"),
    /**
     * 贷后
     */
    LOAN_POST_TYPE("贷后类型"),
    /**
     * 用户操作
     */
    CUSTOMER_TYPE("客户类型"),
    /**
     * 其他
     */
    OTHER_TYPE("其他类型");


//    REGISTER("注册登录"),
//    APPLY("申请"),
//    REAPPLY("重申"),
//    CHANNEL_APPLY("渠道进件"),
//    FLASH_PAY("闪付二类户"),
//    LEND_SUPPLEMENT("贷中补件"),
//    SILENCE_LEND_SUPPLEMENT("静默贷中补件"),
//    COMMON_SUPPLEMENT("通用补件"),
//    H5_LINK_SUPPLEMENT("促动链接补件"),
//    RAISE_LIMIT_SUPPLEMENT_H("重资产提额补件"),
//    RAISE_LIMIT_SUPPLEMENT_L("轻资产提额补件"),
//    CUSTOMER_FIX("客服修改资料"),
//    MANNUAL_FIX("人审修改资料"),
//    SETTING_PAGE_FIX("设置页面修改资料"),
//    MY_FIX("个人中心修改资料"),
//    LOAN_POST_FIX("贷后修改资料"),
//    VIP_BIND_CARD("会员绑卡"),
//    MY_BIND_CARD("个人中心绑卡"),
//    LEND_BIND_CARD("贷中绑卡"),
//    REPAY_BIND_CARD("还款绑卡"),
//    REPAY_POST_BIND_CARD("还款后置绑卡"),
//    OTHER("其他未知场景");

    /**
     * 描述
     */
    private final String desc;
}
