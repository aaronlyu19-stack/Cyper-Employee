package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 开关
 * @author: xiajiyun
 * @createDate: 2023-03-08 12:56 下午
 */
@Getter
@AllArgsConstructor
public enum SwitchEnum {

    /**
     * 场景
     */
    ORDER_SOLD_SWITCH("订单出让话术"),
    /**
     * 切换资产车间
     */
    CHANNEL_CONFIG_GRAY("切换资产车间"),
    /**
     * 支持重复进件by重资产额度过期
     */
    SUPPORT_CREDIT_APPLY_BY_ASSET_ACCOUNT_EXPIRED("支持重复进件by重资产额度过期"),
    /**
     * 支持重复进件by授信拒绝
     */
    SUPPORT_CREDIT_APPLY_BY_DENIED("支持重复进件by授信拒绝"),
    /**
     * vivo授信homeAddress校验
     */
    VIVO_CREDIT_APPLY_HOME_ADDRESS_CHECK("vivo授信homeAddress校验"),

    /**
     * 立即绑卡保存卡号
     */
    IMMEDIATELY_BIND_CARD_SAVE_CARD_NO("立即绑卡保存卡号"),
    /**
     * 切换资产车间日志
     */
    CHANNEL_CONFIG_GRAY_LOG("切换资产车间日志"),

    /**
     * 绑定卡使用最新流水号
     */
    BIND_CARD_USE_LATEST_SERIAL("绑定卡使用最新流水号"),

    /**
     * 签章协议查询切换到api
     */
    SIGNED_CONTRACT_SWITCH_TO_API("签章协议查询切换到api"),

    /**
     * 渠道归属资方查询灰度开关
     */
    CHANNEL_BELONG_TO_BANK_QUERY("渠道归属资方查询"),

    /**
     * 渠道撞库查询adb指标开关
     */
    CHANNEL_ACCESS_QUERY_FUSE_ADB("渠道撞库查询adb指标开关"),

    /**
     * 渠道AMC返回固定利率灰度开关
     * 开启后AMC订单将返回固定利率,关闭则返回实际利率
     */
    CHANNEL_AMC_RETURN_FIXED_INTEREST_RATE("渠道AMC返回固定利率灰度开关"),
    ;


    private final String desc;

}
