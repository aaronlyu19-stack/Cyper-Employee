package cn.caijiajia.fundcore.enums.clearing;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @desc ：还款计划修复场景
 * @auth ：majc
 * @date ：2023/4/17
 **/

@Getter
@AllArgsConstructor
public enum FixRepayPlanScene {

    /**
     * 修复 应还 和 实结不一致
     */
    FIX_DUE_EQ_ACTUAL,
    /**
     * 恢复还款计划
     */
    FIX_RESTORE_PLAN,
    /**
     * 修复还款计划渠道的场景
     */
    REPAY_CHANNEL_REPAY,

    /**
     * 还款时间填充
     */
    FIX_REPAY_TIME,

    /**
     * 修复还款计划 依赖资方还款计划查询接口
     */
    FIX_PLAN_2_QUERY_ASSET,

    /**
     * 修复 线上事件转换为线下事件
     */
    FIX_ONLINE_2_OFFLINE,

    /**
     * 修复 协议重推
     */
    FIX_CONTRACT_RE_UPLOAD,

    /**
     * 修复 入账缺失
     */
    FIX_INCOME,

    /**
     * 修复 库存结清证明，调用资方接口开具
     */
    FIX_STOCK_PROOF,

    /**
     * 修复 应结成分
     */
    FIX_REPAID_AMOUNT_ITEM,

    /**
     * 修复百信
     */
    FIX_DCP_REPAY_PLAN,

    /**
     * 修复 分期计划 根据分期快照
     */
    FIX_PLAN_2_SNAPSHOT,

    /**
     * 修复 实收成分
     */
    FIX_ACTUAL_AMOUNT_ITEM,
    ;
}
