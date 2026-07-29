package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 出让订单还款配置 BO
 * confplus key: hbloandeal_sold_order_repay_config
 *
 * @author hh~~
 * @date 2026-03-20
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SoldOrderRepayConfBo {

    /**
     * 出让订单线上还款全局开关
     */
    private Boolean enabled = true;

    /**
     * 详情页-跑马灯文案
     */
    private String marqueeText = "通过合作机构还款产生的还款记录及金额变动，原平台借款详情页将不再同步";

    /**
     * 详情页-机构提示
     */
    private String institutionTip = "本页还款记录只包含通过APP及小程序还款至合作机构的记录，不包含线下还款。如有疑问，请与合作机构沟通核对。";

    /**
     * 最低还款金额(分)
     */
    private Integer minRepayAmount = 100;

    /**
     * 最低还款提示
     */
    private String minRepayAmountTip = "最低还款金额为1元";

    /**
     * 支付页-还款提示模板 (%s=机构名)
     */
    private String repayAmountTipTemplate = "您将直接还款至%s，请仔细核对还款金额";

    /**
     * 提交后-处理中描述
     */
    private String repayProcessingDesc = "银行处理可能存在延时，请您耐心等待";

    /**
     * 支付页-银行卡限额说明详情模板 (%s=限额金额)
     */
    private String limitDescTemplate = "该银行单笔限额%s元，如需还款更大金额请更换银行卡";

    /**
     * 机构名缺失时的fallback
     */
    private String defaultSoldToName = "合作机构";

    /**
     * 借款详情页-出让描述模板 (%s=机构名, %s=时间)
     */
    private String soldDescTemplate = "订单已出让至%s，剩余总待还截止%s不再更新";

    /**
     * 借款详情页-顶部提示标题
     */
    private String topTipsTitle = "该笔借款已被出让，订单信息冻结不再更新，如需还款请联系合作机构";

    /**
     * 借款详情页-顶部提示按钮
     */
    private String topTipsButtonText = "前往处理";

    /**
     * 底部按钮-还款
     */
    private String soldRepayButtonName = "前往合作机构处理";

    /**
     * 底部按钮-查询
     */
    private String soldQueryButtonName = "前往合作机构查询";

    /**
     * 详情页-底部按钮文案
     */
    private String detailRepayButtonText = "发起还款";

    // ==================== 借款详情页-还款提醒配置 ====================

    /**
     * 逾期+已出让 还款提醒模板 (%d=逾期天数, %s=机构名, %s=机构名)
     * 联系电话部分在代码中根据是否有值动态追加
     */
    private String exceedSoldRepayRemindTemplate = "您的订单逾期%d天，已出让至%s，平台展示还款计划及待还金额将不再更新，实际状态及待还金额以%s与您沟通为准";

    /**
     * 未逾期+已出让 还款提醒模板 (%s=机构名, %s=机构名)
     * 联系电话部分在代码中根据是否有值动态追加
     */
    private String notExceedSoldRepayRemindTemplate = "您的订单已出让至%s，平台展示还款计划及待还金额将不再更新，实际状态及待还金额以%s与您沟通为准";

    // ==================== 结果页配置 ====================

    /**
     * 结果页-返回首页按钮文案
     */
    private String resultHomeButtonText = "返回首页";

    /**
     * 结果页-返回首页按钮跳转URL
     */
    private String resultHomeButtonUrl = "huanbei://main";

    /**
     * 结果页-查看详情按钮文案
     */
    private String resultDetailButtonText = "查看详情";

    /**
     * 结果页-查看详情按钮跳转URL模板 (%s=stageOrderNo)
     */
    private String resultDetailButtonUrlTemplate = "huanbei://soldOrderDetail?stageOrderNo=%s";
}
