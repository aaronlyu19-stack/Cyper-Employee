package cn.caijiajia.customercenter.migration.enums;

/**
 * 执行状态枚举
 *
 * @author 付晓飞
 * @date 2024/6/24 4:57 下午
 */
public enum ExecuteStatusEnum {

    // 执行状态
    PROCESSING("处理中"),
    INIT("初始化"),
    SUCCESS("成功"),
    FAILED("失败"),
    SKIP("跳过执行"),
    ;

    private String desc;

    ExecuteStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
