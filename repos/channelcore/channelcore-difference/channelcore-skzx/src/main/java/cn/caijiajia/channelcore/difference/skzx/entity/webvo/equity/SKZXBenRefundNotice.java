package cn.caijiajia.channelcore.difference.skzx.entity.webvo.equity;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import java.util.List;

/**
 * 权益退费通知
 *
 * @author liuchenglong
 * @date 2025-07-29 15:00
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SKZXBenRefundNotice extends RestFulRequestBody {
    private static final long serialVersionUID = 1198711954267170870L;

    /**
     * 退款流水号	必填	唯一退款流水号
     */
    private String partnerRefundNo;

    /**
     * 退款时间	必填	yyyyMMddHHmmss
     */
    private String refundTime;

    /**
     * 退费方式	必填	1指定期数退费；3 按金额退款
     */
    private String refundType;

    /**
     * 退费期数	可选	refundType=1时必填,多期数时通过,隔开，如2,3,4
     */
    private String refundTerms;

    /**
     * 借据单号	必填	智信引擎借款申请单号
     */
    private String loanApplyNo;

    /**
     * 用户id	必填
     */
    private String userId;

    /**
     * 退款金额	必填
     */
    private String refundAmt;

    /**
     * 备注	可选
     */
    private String summary;

    /**
     * 权益还款计划	必填	列表中为复杂对象serviceFeePlanInfo
     */
    private List<ServiceFeePlanInfo> serviceFeePlanInfoList;
}
