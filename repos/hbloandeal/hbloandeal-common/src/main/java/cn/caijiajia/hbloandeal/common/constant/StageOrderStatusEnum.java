package cn.caijiajia.hbloandeal.common.constant;

/**
 * @author wangtingting
 * 订单状态，与核心一直
 * */
public enum StageOrderStatusEnum {

    //第一,二个状态是等待投资人网站投钱的中间状态
    CREATED("放款中", 0, "EE9D47", "2"), INVESTED("放款中", 1, "EE9D47", "2"), THIRD_PAYING("放款中", 2, "EE9D47", "2"), LENDING("还款中", 3, "46A1CF", "1"), LEND_FAIL("放款失败", 4, "EE5947", "2"), PAY_OFF("已还清", 5, "BBC0CA", "2"),
    EXCEED("逾期%d天", 7, "EE5947", "2"), LOAN_DENIED("借款失败", 8, "DF3A21", "0"), CANCELLED("借款取消", 9, "DF3A21", "2"),WRITING_OFF("核销处理中", 10, "",""), WRITE_OFF("核销", 11, "",""), SOLD("出让", 12, "","");

    private String describe;

    private Integer code;

    private String color;

    private String payResult;

    public String getDescribe() {
        return describe;
    }

    public void setDescribe(String describe) {
        this.describe = describe;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getPayResult() {
        return payResult;
    }

    public void setPayResult(String payResult) {
        this.payResult = payResult;
    }

    StageOrderStatusEnum(String describe, Integer code, String color, String payResult) {
        this.describe = describe;
        this.code = code;
        this.color = color;
        this.payResult = payResult;
    }
}
