package cn.caijiajia.channelcore.constants.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Classname public enum RepayTypeEnum {
 * @Description 还款方式
 */
@Getter
@AllArgsConstructor
public enum RepayTypeEnum {
    PLAN_REPAY("分期还款"),
    ANY_REPAY("随借随还"),


   AUTO_DEDUCT("系统自动批扣"),
   MANUAL_REPAY("用户主动还款"),
   MANUAL_PARTIAL_DEDUCT("人工部分代扣"),
   MANUAL_DEDUCT_ALL("人工全部代扣"),
   OFFLINE_REPAY("线下还款");

    private String describe;
}