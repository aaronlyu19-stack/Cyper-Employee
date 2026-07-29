package cn.caijiajia.customercenter.migration.enums;

/**
 * 数据比对状态枚举
 *
 * @author 付晓飞
 * @date 2024/8/17 上午11:28
 */
public enum CompareStatusEnum {

    // 比对结果
    TO_COMPARE("待比对", 0),
    COMPARED("比对完成", 1),
    COMPARING("比对中", 2),
    COMPARE_FAILED("比对失败", -1),
    ;

    /**
     * 描述
     */
    private final String desc;

    /**
     * 编码
     */
    private final int code;

    CompareStatusEnum(String desc, int code) {
        this.desc = desc;
        this.code = code;
    }

    public String getDesc() {
        return desc;
    }

    public byte getCode() {
        return (byte) code;
    }
}
