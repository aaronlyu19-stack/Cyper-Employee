package cn.caijiajia.hbloandeal.bo.card;

import lombok.*;

/**
 * Created by chencheng on 2018/3/19.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardMsgConfig {

    /**
     * 设置卡消息
     */
    private String setCardMsg;

    /**
     * 绑卡不支持话术
     */
    private String bindCardNoSupport;

    /**
     * 轻资产机构设置默认卡失败
     */
    private String assetLiteSetDefaultCardFail;

    /**
     * 二次绑卡资方不支持换绑卡话术
     */
    private String doubleBindCardNoSupportChange;

    /**
     * CardOperateType =ADD 添加收款储蓄卡提示配置
     */
    private String addOperationDebitCardTips = "请设置还款储蓄卡";

    /**
     * CardOperateType =ADD 添加收款信用卡提示配置
     */
    private String addOperationCreditCardTips = "请添加收款信用卡";

    /**
     * CardOperateType =SET 添加收款储蓄卡提示配置
     */
    private String operationSetDebitCardTips = "请设置还款储蓄卡";

    /**
     * CardOperateType =SET 添加收款信用卡提示配置
     */
    private String operationSetCreditCardTips = "请添加收款信用卡";

    /**
     * 当showRetryAuthCard=true时，展示在收款卡栏位卡不可用原因，固定的
     */
    private String retryAuthCardShowMsg = "当前机构需要重新绑定";

    /**
     * 无卡时-添加卡
     */
    private String noCardAddCardMsg = "请添加卡";

    /**
     * 有卡时-添加卡
     */
    private String haveCardAddCardMsg = "请添加卡";
}
