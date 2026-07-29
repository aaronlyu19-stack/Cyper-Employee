package cn.caijiajia.accountingoperation.constant;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Date:2019/1/11
 * Time:下午8:05
 *
 * @author:lilongsheng
 */
public enum StagePlanStatusEnum {
    //创建，借款成功未还清，第三方支付代扣中，还清,失败（也要记）
    CREATED(0, "EE9D47"),
    LENDING(1, "46A1CF"),
    THIRD_PAYING(2, "46A1CF"),
    PAY_OFF(3, "BBC0CA"),
    FAILED(4, "EE5947"),
    WRITING_OFF(5, ""),
    WRITE_OFF(6, ""),
    SOLD(7, "");

    private String color;
    private Integer code;

    StagePlanStatusEnum(Integer code, String color) {
        this.color = color;
        this.code = code;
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

    public static List<String> getUnderLendingStatus() {
        List<String> underLendingStatus = new ArrayList<>();

        underLendingStatus.add(LENDING.toString());
        underLendingStatus.add(THIRD_PAYING.toString());

        return underLendingStatus;
    }
}
