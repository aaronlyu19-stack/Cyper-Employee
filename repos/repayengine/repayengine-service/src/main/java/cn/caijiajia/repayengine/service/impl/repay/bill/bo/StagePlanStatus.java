/**
 *
 */
package cn.caijiajia.repayengine.service.impl.repay.bill.bo;

/**
 * @author roderickwang
 */
public enum StagePlanStatus {
    //创建，借款成功未还清，第三方支付代扣中，还清,失败（也要记）
    CREATED(0, "EE9D47"), LENDING(1, "46A1CF"), THIRD_PAYING(2, "46A1CF"), PAY_OFF(3, "BBC0CA"), FAILED(4, "EE5947"), WRITING_OFF(5, ""), WRITE_OFF(6, ""), SOLD(7, "");

    private String color;
    private Integer code;

    StagePlanStatus(Integer code, String color) {
        this.color = color;
        this.code = code;
    }
}
