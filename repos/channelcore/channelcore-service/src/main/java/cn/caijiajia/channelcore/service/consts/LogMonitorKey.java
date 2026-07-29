package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 日志监控枚举
 *
 * @author wangtaotao
 */
@Getter
@AllArgsConstructor
public enum LogMonitorKey {

    /**
     * 调用sparkling策略日志监控
     */
    FETCH_ACCESS_STRATEGY_ERROR("fetch_access_strategy_error", "获取撞库策略异常"),
    FETCH_CREDIT_STRATEGY_ERROR("fetch_credit_strategy_error", "获取进件策略异常"),
    SOLD_PAY_OFF_NOTIFY_ERROR("sold_pay_off_notify_error", "订单出让结清通知异常"),
    
    /**
     * 撞库记录实时推送事件异常
     */
    ACCESS_RECORD_SEND_EVENT_ERROR("access_record_send_event_error", "撞库记录实时推送事件异常"),
    ;

    /**
     * 日志监控bizKey
     */
    private final String key;
    /**
     * 日志监控desc
     */
    private final String desc;
}
