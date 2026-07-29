package cn.caijiajia.repayengine.service.constants;

/**
 * 溢缴款扣款返回状态
 */
public enum OverPayResultStatus {
    INIT("初始"),
    PROCESSING("处理中"),
    SUCCESS("成功"),
    PART_SUCCESS("部分成功"),
    FAILURE("失败"),
    INIT_ABORT("已作废");

    private String desc;

    private OverPayResultStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return this.desc;
    }
}
