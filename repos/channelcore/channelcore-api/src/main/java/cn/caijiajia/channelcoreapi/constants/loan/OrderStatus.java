package cn.caijiajia.channelcoreapi.constants.loan;

import lombok.Getter;

/**
 * 订单状态
 *
 * @author wuqingwu
 * @create 2025/02/27 19:32
 */
@Getter
public enum OrderStatus {

    /**
     * 订单状态
     */
    CREATED("放款中", false),
    INVESTED("放款中", false),
    THIRD_PAYING("放款中", false),
    LENDING("还款中", false),
    LEND_FAIL("放款失败", false),
    PAY_OFF("已还清", true),
    EXCEED("逾期%d天", false),
    LOAN_DENIED("借款失败", true),
    CANCELLED("借款取消", true),
    WRITING_OFF("核销处理中", false),
    WRITE_OFF("核销", false),
    SOLD("出让", true);

    private String describe;
    private boolean finished;

    OrderStatus(String describe, boolean finished) {
        this.describe = describe;
        this.finished = finished;
    }

    /**
     * 是否为在贷
     *
     * @param orderStatus 订单状态
     * @return boolean
     */
    public static boolean isLending(OrderStatus orderStatus) {
        return LENDING.equals(orderStatus) || EXCEED.equals(orderStatus);
    }
}
