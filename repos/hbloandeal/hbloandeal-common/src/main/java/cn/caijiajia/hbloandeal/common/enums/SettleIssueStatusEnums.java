package cn.caijiajia.hbloandeal.common.enums;

public enum SettleIssueStatusEnums {
    SUCCESS("发送成功"), FAILED("发送失败"), PROCESSING("处理中"), INIT("初始化");

    private String desc;

    SettleIssueStatusEnums(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}
