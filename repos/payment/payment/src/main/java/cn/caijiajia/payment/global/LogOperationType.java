package cn.caijiajia.payment.global;

/**
 * Created by LiLinZhi
 * Date: 17/9/22
 * Time: 上午1:11
 * Version: 1.0
 */
public enum LogOperationType {
    ADD("新增"),
    UPDATE("维护");

    private String name;

    LogOperationType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
