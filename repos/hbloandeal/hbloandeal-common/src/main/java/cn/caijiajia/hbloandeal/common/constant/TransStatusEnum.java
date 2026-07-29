package cn.caijiajia.hbloandeal.common.constant;

/**
 * @author shehong
 * @date 2019/7/27
 */
public enum TransStatusEnum {
    PAY_SUCCESS("还款成功"),
    PAY_FAILED("还款失败"),
    PAY_PART_SUCCESS("部分还款成功"),
    REPAYMENT_UNKNOWN("还款状态未知"),
    LEND_SUCCESS("借款成功"),
    LEND_UNKNOWN("借款处理中"),
    LEND_FAILED("借款失败"),
    INSURE_PAY_SUCCESS("支付成功"),
    LEND_PART_SUCCESS("部分借款成功");

    private String title;

    TransStatusEnum(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public static TransStatusEnum fromName(String name) {
        for (TransStatusEnum transStatusEnum : TransStatusEnum.values()) {
            if (transStatusEnum.toString().equals(name)) {
                return transStatusEnum;
            }
        }
        return null;
    }
}
