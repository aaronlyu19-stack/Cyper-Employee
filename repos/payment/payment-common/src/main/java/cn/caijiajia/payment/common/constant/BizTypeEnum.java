package cn.caijiajia.payment.common.constant;

/**
 * @author LiLinZhi
 * @date 2018-04-12 下午4:13
 */
public enum BizTypeEnum {
    /**
     * bizTypeEnum
     */
    USER_PAY("代扣"),
    WITHHOLD("代扣"),
    MERCH_PAY("代付"),
    WITHDRAW("提现"),
    CERTIFICATION("普通验卡"),
    CERTIFICATIONCREDIT("信用卡验卡"),
    CONTRACT_WITHHOLD("协议支付"),
    CONTRACT_CERTIFICATION("协议储蓄卡验卡"),
    CORPORATE_MERCH_PAY("对公打款"),
    NONFULLPAYOUT_WITHHOLD("非足额代扣"),
    NONFULLPAYOUT_CONTRACT_WITHHOLD("非足额协议支付"),
    QUERY_CARD_BIN("卡bin查询"),
    ;
    private String message;

    BizTypeEnum(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
