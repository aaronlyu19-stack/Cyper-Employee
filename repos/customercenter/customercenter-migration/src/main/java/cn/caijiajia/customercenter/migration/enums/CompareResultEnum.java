package cn.caijiajia.customercenter.migration.enums;

/**
 * 数据比对结果枚举
 *
 * @author 付晓飞
 * @date 2024/8/17 上午11:28
 */
public enum CompareResultEnum {

    // 比对结果
    REPAIRING("修复中"),
    COMPARING("比对中"),
    PASS("通过"),
    REJECTED("不通过"),
    SKIP("跳过比对"),
    ;

    private final String desc;

    CompareResultEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
