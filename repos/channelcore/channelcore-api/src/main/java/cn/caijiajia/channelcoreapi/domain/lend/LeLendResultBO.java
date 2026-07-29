package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * lendengine 借款结果返回对象
 *
 * @author liuchenglong
 * @date 2025-02-25 20:16
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LeLendResultBO {

    /**
     * 响应码
     */
    private int respCode;
    /**
     * 响应描述
     */
    private String respMsg;

    /**
     * 借款状态
     */
    private String lendStatus;
    
    /**
     * 贷中风险审核状态
     */
    private String auditStatus;
    /**
     * 资金方code
     */
    private String assetBank;
    /**
     * 资金包code
     */
    private String assetProductId;
    /**
     * 借款状态描述
     */
    private String statusDesc;
    /**
     * 订单号,可能与提交时返回的不同
     */
    private String orderNo;
    /**
     * 优惠券ID
     */
    private String couponId;
    /**
     * 提交流水号
     */
    private String submitBizSerial;
    /**
     * 实际放款流水号
     */
    private String realBizSerial;

    /**
     * 真实放款状态，特别说明:payoff会返回lent如果有特殊需求，请咨询lendengine开发，
     * init("初始"),
     * confirmed("已确认"),
     * canceled("已取消"),
     * audited("审核通过"),
     * rejected("审核拒绝"),
     * signing("签约中"),
     * auditing("审核中"),
     * lent("已放款"),
     * lending("放款中"),
     * lendFailed("放款失败"),
     * pushHold("推单hold帐"),
     * lendHold("借款hold帐"),
     * payoff("结清"),
     */
    private String realLendStatus;

    /**
     * 是否引导用户再次借款
     */
    private Boolean riskGuideLoanFlag;
    /**
     * 申请借款金额 借款使用交易满减券时，该字段必有值
     */
    private Integer applyLendAmount;
    /**
     * 真实借款金额 借款使用交易满减券时，该字段必有值
     */
    private Integer realLendAmount;

    public boolean isSuccess() {
        return 200 == this.respCode;
    }
}
