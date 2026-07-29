package cn.caijiajia.payment.domain.bo.common;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 渠道筛选结果
 *
 * 非 FullParam 结尾字段为上游系统传入原始信息
 * FullParam 结尾字段为 payment 填充参数
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class PayRouterResultBo {

    /**
     * 决策结果
     */
    private String decisionResult;

    /**
     * 相应code
     */
    private String decisionCode;

    /**
     * 可用渠道
     */
    private List<ThirdPartyChannel> availableChannelList = Lists.newArrayList();

    /**
     * 描述信息
     */
    private String decisionMessage;

    /**
     * map，费率
     * key=value,key1=value1,key2=value2
     */
    private Map<String, BigDecimal> channelCostInfoMap;

    private LinkedHashMap<String, BigDecimal> channelCostInfoLinkedMap;

    /**
     * 费率
     */
    private BigDecimal channelCost;

    /**
     * 审批流 key
     */
    private String approvalProcessKey;

    /**
     * 默认发起人 uid
     */
    private String approvalProcessStartUid;

    /**
     * 审批流标题
     */
    private String approvalProcessTitle;

    /**
     * 审批流程任务描述
     */
    private String approvalProcessDescription;

    /**
     * 任务简要说明（用于移动端显示）
     */
    private String approvalProcessSummary;

    /**
     * 支付方式
     */
    private String merchPayWay;

    /**
     * 通知方式
     */
    private String notifyWay;

    /**
     * 代付方式为拦截时被拦截交易处理为哪种终态,成功：SUCCESS, 失败：FAILED
     */
    private String interceptResultStatus;

    /**
     * 阈值
     */
    private String thresholdValue;

    /**
     * 业务模式
     */
    private String busMod;

    /**
     * 工单审批原因
     */
    private String approvalProcessReason;

    /**
     * 付款方来源（bizCode = 【异名结算】时，此值可能为 UPSTREAM_DEF 标识上游定义）
     */
    private String paySource;

}
