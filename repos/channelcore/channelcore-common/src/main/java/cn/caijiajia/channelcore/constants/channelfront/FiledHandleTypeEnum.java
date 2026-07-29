package cn.caijiajia.channelcore.constants.channelfront;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/9 16:36
 */
@Getter
@AllArgsConstructor
public enum FiledHandleTypeEnum {
    /**
     * 业务字段
     */
    ACCESS("撞库"),
    CREDIT_APPLY("授信申请"),
    QUERY_CREDIT("授信审核查询"),
    CREDIT_LIMIT("额度查询"),
    SCENE_AGREE("合同列表查询"),
    QUERY_CARD("银行卡列表查询"),
    SIGNING_CARD("银行卡签约"),
    LEND_CHECK("交易鉴权"),
    REPAY_PLAN("还款计划"),
    LEND_PLAN("借款计划"),

    /**
     * 通用字段
     */
    AMOUNT("金额"),
    BANK("银行卡"),
    CONTRACT("协议"),
    CREDIT("授信"),
    DATE("日期"),
    LEND("借款"),
    REPAY("还款"),
    NUMBER("数字"),
    COLLECTION("集合"),
    STRING("字符串"),
    LIST("集合"),
    FILE("文件"),

    XYKD_LEND("小赢借款字段处理"),
    DXM_LEND("度小满借款字段处理"),
    XYKD_REPAY("小赢还款字段处理"),

    CODE_MAP("枚举映射"),
    KSQB_FILE("快手钱包文件处理"),
    KSQB_REPAY("快手钱包还款处理"),



    ;
    private final String desc;
}
