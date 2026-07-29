package cn.caijiajia.accountingoperation.constant;

import java.util.Arrays;
import java.util.List;

/**
 * Date:2019/1/10
 * Time:下午5:52
 *
 * @author:lilongsheng
 */
public enum StageOrderStatusEnum {
    // 从loan复制
    // 第一,二个状态是等待投资人网站投钱的中间状态
    CREATED("放款中", 0, "EE9D47"),
    INVESTED("放款中", 1, "EE9D47"),
    THIRD_PAYING("放款中", 2, "EE9D47"),
    LENDING("还款中", 3, "46A1CF"),
    LEND_FAIL("放款失败", 4, "EE5947"),
    PAY_OFF("已还清", 5, "BBC0CA"),
    EXCEED("逾期%d天", 7, "EE5947"),
    LOAN_DENIED("借款失败", 8, "DF3A21"),
    CANCELLED("借款取消", 9, "DF3A21"),
    WRITING_OFF("核销处理中", 10, ""),
    WRITE_OFF("核销", 11, ""),
    SOLD("出让", 12, "");

    private String describe;

    private Integer code;

    private String color;

    StageOrderStatusEnum(String describe, Integer code, String color) {
        this.describe = describe;
        this.code = code;
        this.color = color;
    }

    public String getDescribe() {
        return describe;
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

    /**
     * 待处理
     * @return
     */
    public static List<String> getPending(){
        return Arrays.asList(LENDING.name(), EXCEED.name(),THIRD_PAYING.name());
    }
}
