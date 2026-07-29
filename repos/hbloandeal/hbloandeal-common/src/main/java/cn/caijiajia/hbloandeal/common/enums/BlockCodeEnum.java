package cn.caijiajia.hbloandeal.common.enums;

/**
 * @author shehong
 * @date 2019/9/18
 */
public enum BlockCodeEnum {
    P(10, "M1"),
    C(20, "M2"),
    B(50, "M3"),
    Q(60, "M4,M5,M6"),
    A(70, "M7"),
    T(29, "催收临时"),
    R(30, "其他原因"),
    E(80, "伪冒且M0"),
    K(90, "伪冒且已逾期"),
    F(15, "更换手机号"),
    G(14, "更换设备"),
    M(25, "多头"),
    D(75, "大龄用户"),
    H(5, "地推推广"),
    Age01(01, "新加管制码"),
    Age02(02, "新加管制码"),
    STU01(11, "新加管制码"),
    STU02(12, "新加管制码"),
    STU03(13, "新加管制码");

    private Integer priority;
    private String description;

    BlockCodeEnum(Integer priority, String description) {
        this.priority = priority;
        this.description = description;
    }

    public Integer getPriority() {
        return this.priority;
    }

    public String getDescription() {
        return this.description;
    }
    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public void setDescription(String description) {
        this.description = description;
    }


}
