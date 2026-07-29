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
public enum SceneEnum {

    /**
     * 交易类型开户
     */
    FLASH_PAY("闪付二类户", SceneType.TRADE_TYPE),
    VIP_CUSTOMER("VIP交易开户", SceneType.TRADE_TYPE),
    POINT_CUSTOMER("积分交易开户", SceneType.TRADE_TYPE),

    /**
     * 申请
     */
    APPLY("申请", SceneType.APPLY_TYPE),
    REAPPLY("重申", SceneType.APPLY_TYPE),
    CHANNEL_APPLY("渠道进件", SceneType.APPLY_TYPE),
    /**
     * 补件
     */
    COMMON_SUPPLEMENT("通用补件", SceneType.SUPPLEMENT_TYPE),
    SILENCE_LEND_SUPPLEMENT("静默贷中补件", SceneType.SUPPLEMENT_TYPE),
    LEND_SUPPLEMENT("贷中补件", SceneType.SUPPLEMENT_TYPE),
    CHANNEL_SUPPLEMENT("渠道补件", SceneType.SUPPLEMENT_TYPE),
    LEND_RETRIEVE_SUPPLEMENT("贷中捞回补件", SceneType.SUPPLEMENT_TYPE),
    AUTO_AGREEMENT_EMAIL("协议自动对账补邮箱", SceneType.SUPPLEMENT_TYPE),
    SETTLE_CERTIFICATE_EMAIL("结清证明补邮箱", SceneType.SUPPLEMENT_TYPE),
    CUSTOMER_FIX("客服修改资料", SceneType.SUPPLEMENT_TYPE),
    ASSET_SUPPLEMENT("资产补件", SceneType.SUPPLEMENT_TYPE),
    /**
     * 提额
     */
    RAISE_LIMIT_SUPPLEMENT_H("重资产提额", SceneType.LIMIT_SUPPLEMENT_TYPE),
    RAISE_LIMIT_SUPPLEMENT_L("轻资产提额", SceneType.LIMIT_SUPPLEMENT_TYPE),
    /**
     * 绑卡
     */
    APPLY_BIND_CARD("申请流程绑卡", SceneType.BIND_CARD_TYPE),
    DCP_OPEN_BIND_CARD("DCP开户流程绑卡", SceneType.BIND_CARD_TYPE),
    MY_PAGE_BIND_CARD("个人中心/我的银行页绑卡", SceneType.BIND_CARD_TYPE),
    LEND_BIND_CARD("贷中/借款绑卡", SceneType.BIND_CARD_TYPE),
    REPAY_BIND_CARD("还款绑卡", SceneType.BIND_CARD_TYPE),
    REPAY_POST_BIND_CARD("还款后置绑卡", SceneType.BIND_CARD_TYPE),
    VIP_BIND_CARD("会员绑卡", SceneType.BIND_CARD_TYPE),

    /**
     * 解绑卡
     */
    UNBIND_CARD("解绑卡", SceneType.BIND_CARD_TYPE),
    UPDATE_CARD("修改卡信息", SceneType.BIND_CARD_TYPE),
    /**
     * 客服
     */
    CUSTOMER_OPERATE("客服操作修改资料", SceneType.CUSTOMER_OPERATE_TYPE),
    CUSTOMER_CLOSE_USER("客服注销用户", SceneType.CUSTOMER_OPERATE_TYPE),
    /**
     * 风险
     */
    MANNUAL_UPGRADE("人审完善资料", SceneType.RISK_TYPE),
    /**
     * 贷后
     */
    LOAN_POST_UPGRADE("贷后完善资料", SceneType.LOAN_POST_TYPE),
    /**
     * 用户操作
     */
    REGISTER("注册登录", SceneType.CUSTOMER_TYPE),
    SETTING_PAGE_MODIFY("用户设置页面修改资料", SceneType.CUSTOMER_TYPE),
    MY_PAGE_MODIFY("个人中心修改资料", SceneType.CUSTOMER_TYPE),
    CHANGE_MOBILE_CLOSE("修改手机号原号码注销", SceneType.CUSTOMER_TYPE),
    /**
     * 数据迁移（内部使用）
     */
    DATA_MIGRATION("历史数据迁移", SceneType.OTHER_TYPE),
    /**
     * 其他
     */
    OTHER("其他未知场景", SceneType.OTHER_TYPE),
    TEST_BEACON_DELETE("验证账号数据删除", SceneType.OTHER_TYPE),
    SYSTEM_DATA_FIX("系统内部数据修复", SceneType.OTHER_TYPE),
    ;

    /**
     * 描述
     */
    private final String desc;

    /**
     * 场景类型
     */
    private final SceneType sceneType;

    /**
     * 根据code获取描述
     *
     * @param code 场景编码
     * @return 场景描述
     */
    public static String getDesc(String code) {
        for (SceneEnum sceneEnum : SceneEnum.values()) {
            if (sceneEnum.name().equals(code)) {
                return sceneEnum.getDesc();
            }
        }
        return code;
    }
}
