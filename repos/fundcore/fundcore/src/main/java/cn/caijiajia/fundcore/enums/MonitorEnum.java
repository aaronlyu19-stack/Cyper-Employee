package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 业务监控枚举
 * Created by huangshimin on 2019-12-20.
 */
@Getter
@AllArgsConstructor
public enum MonitorEnum {

    CONTRACTMONITOR("协议监控"),
    LEND24HOURMONITOR("放款24小时监控"),
    LEND1HOURMONITOR("放款1小时监控"),
    REPAY24HOURMONITOR("还款24小时监控"),
    ;

    private String desc;

    public static MonitorEnum getEnum(String value) {
        for (MonitorEnum curEnum : MonitorEnum.values()) {
            if (curEnum.toString().equals(value)) {
                return curEnum;
            }
        }
        return null;
    }

}
