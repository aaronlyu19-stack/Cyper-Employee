package cn.caijiajia.repayfront.common.constant;

/**
 * Created by zengxiaojie on 2019/07/03.
 */
public enum StagePlanStatusEnum {
    CREATED("放款中"),

    INVESTED("放款中"),

    THIRD_PAYING("放款中"),

    LENDING("还款中"),

    LEND_FAIL("放款失败"),

    PAY_OFF("已还清"),

    EXCEED("逾期%d天"),

    LOAN_DENIED("借款失败"),

    CANCELLED("借款取消"),

    WRITING_OFF("核销处理中"),

    WRITE_OFF("核销"),

    SOLD("出让");


    private String describe;

    StagePlanStatusEnum(String describe) {
        this.describe = describe;
    }

}
