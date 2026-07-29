package cn.caijiajia.lendengine.common.constant;

import lombok.Getter;

/**
 * dp标签特征维度: 用户: UID, 设备: DEV_ID, 账户: ACT_NO, 订单: STG_ORD_NO, 分期计划: STG_PLN_NO, 案件: LAW_ID
 *
 * @author 付晓飞
 * @date 2023/3/7 3:53 下午
 */
@Getter
public enum FeatureHubIdTypeEnum {

    UID("用户", "uid"),
    DEV_ID("设备", "deviceId"),
    ACT_NO("账户", "accountNo"),
    STG_ORD_NO("订单", "stgOrdNo"),
    STG_PLN_NO("分期计划", "stgPlnNo"),
    LAW_ID("案件", "lawId"),
    AST_ID("资金计划", "assetProductId"),
    IP("ip", "ip"),
    ;

    FeatureHubIdTypeEnum(String desc, String paramKey) {
        this.desc = desc;
        this.paramKey = paramKey;
    }

    /**
     * 描述
     */
    private final String desc;

    /**
     * 特征参数key
     */
    private final String paramKey;

}
