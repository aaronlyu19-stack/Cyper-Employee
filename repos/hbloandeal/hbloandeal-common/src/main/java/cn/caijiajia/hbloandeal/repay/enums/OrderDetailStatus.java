package cn.caijiajia.hbloandeal.repay.enums;

/**
 * 借还详情每期次状态
 * PAID 已还
 * PAYING 处理中
 * EXCEED 逾期
 * TODAY今日待还
 * PENDING待还（今天之后还款）
 */
public enum OrderDetailStatus {

    PAID("已还"),
    PAYING("处理中"),
    SOLD("已核销"),
    EXCEED("逾期"),
    TODAY("今日待还"),
    PENDING("待还");

    private String desc;

    OrderDetailStatus(String desc) {
        this.desc = desc;
    }
}
