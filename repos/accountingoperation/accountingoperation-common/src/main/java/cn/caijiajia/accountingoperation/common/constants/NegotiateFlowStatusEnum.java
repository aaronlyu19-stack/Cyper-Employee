package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.EnumUtils;

import java.util.Arrays;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/27 11:52
 */
@AllArgsConstructor
@Getter
public enum NegotiateFlowStatusEnum {
    APPLIED("002", "提交成功", "APPLIED"),// 此时已经上锁try
    CANCEL("003", "取消", "CANCEL"), // loancore取消try锁
    CONFIRMED("004", "loancore确认成功", "CONFIRMED"), // loancore确认成功
    SUCCESS("005", "协商还款成功", "SUCCESS"), // 协商还款成功
    FAIL("006", "协商还款申请失败", "FAIL"), // 协商还款申请失败
    ;
    private String code;
    private String name;
    private String bizName;

    public static NegotiateFlowStatusEnum getEnumByBizName(String bizName) {
        return Arrays.stream(NegotiateFlowStatusEnum.values())
                .filter(statusEnum -> statusEnum.getBizName().equals(bizName))
                .findFirst().orElse(null);
    }

}
