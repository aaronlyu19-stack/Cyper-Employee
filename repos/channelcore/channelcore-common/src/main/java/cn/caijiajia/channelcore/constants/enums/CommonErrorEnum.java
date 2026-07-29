package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname CommonErrorEnum
 * @Description 通用CjjClientException code和message
 * @Date 2020/7/13 10:35
 * @Created by LZB
 */
@Getter
@AllArgsConstructor
public enum CommonErrorEnum {
    USER_INFO_NOT_EXIST(7435, "用户信息不存在"),
    LEND_SOURCE_NOT_EXIST(7436, "借款渠道不存在"),
    LEND_TRIAL_ERROR(7403,"获取试算结果失败"),
    USER_LEND_DATA_ERROR(7501,"获取用户借款相关信息失败"),
    LEND_SUBMIT_ERROR(7502,"提交借款失败"),
    LEND_CONFIRM_ERROR(7503,"确认借款失败"),
    DUPLICATED_ORDER_EXT_ERROR(8901,"重复的交易流水号"),
    EXCEED_ORDERS_EXIST(8907, "存在逾期订单"),
    CHANNEL_NOT_ALLOWED(8902, "未被允许的借款渠道"),
    LESS_LIMIT_ERROR(8429, "额度不足，借款失败"),
    REPAY_CARD_ERROR(8903,"没有绑定还款卡"),
    LEND_CARD_ERROR(8904,"没有绑定借款卡"),
    PERIOD_NOT_SUPPORT(8801, "不支持的借款期数"),
    CARD_NOT_EXIST(7401,"该卡不存在！"),
    ORDER_EXT_NOT_EXIST(8905,"不存在借款扩展信息"),
    ORDER_INFO_ERROR(8906,"获取详细信息异常"),
    REPAY_TYPE_NOT_SUPPORT(9001, "不支持的还款方式"),
    ORDER_REPAY_ONLY_ONE(9002, "按顺序还款只支持1期"),
    REPAY_SUBMIT_ERROR(9003,"提交还款失败"),
    OVER_DUE_CANNOT_PAYOFF(9004, "有逾期不可提前结清"),
    REPAY_STAGES_EMPTY(9005, "还款计划为空"),
    SINGLE_REPAY_ORDER_ERROR(9006, "按顺序还款不可跨期"),
    REPAY_LIST_ERROR(9007, "还款计划列表不正确"),;

    private int code;
    private String describe;
}