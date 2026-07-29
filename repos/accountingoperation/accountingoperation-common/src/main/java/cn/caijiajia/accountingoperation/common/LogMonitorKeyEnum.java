package cn.caijiajia.accountingoperation.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/19 10:10
 */

@AllArgsConstructor
@Getter
public enum LogMonitorKeyEnum {
   ARES_MANUAL_DEDUCT_SUBMIT_TIME_CONSUME("ares_manual_deduct_submit_time_consume","一键扣款提交节点耗时监控"),
    CALL_STRATEGY_TIME_CONSUME("call_strategy_time_consume", "策略调用时间");



    // key必须【小写】
    private String key;

    private String desc;
}
