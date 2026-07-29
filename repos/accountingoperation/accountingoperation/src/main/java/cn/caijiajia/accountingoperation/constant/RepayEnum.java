package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2020/1/17
 * time 下午8:13
 *
 * @author lilongsheng
 */
@Getter
@AllArgsConstructor
public enum RepayEnum {
    OFFLINE_REPAY("001", "INIT", "退汇初始化"),
    MANUAL_DEDUCT("002", "EXCEPTION", "退汇失效");
    private String code;
    private String bizName;
    private String desc;
}
