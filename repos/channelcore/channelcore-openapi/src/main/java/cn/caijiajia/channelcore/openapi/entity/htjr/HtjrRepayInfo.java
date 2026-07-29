package cn.caijiajia.channelcore.openapi.entity.htjr;

import lombok.*;

import java.io.Serializable;
import java.util.List;

/**
 * 还款请求明细
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HtjrRepayInfo implements Serializable {

    private static final long serialVersionUID = -3289596288107172074L;
    /**
     * 借款外部订单号	合作方的借款订单号
     */
    private String outOrderNo;
    /**
     * 借款单号	OPPO侧借款单号
     */
    private String loanNo;
    /**
     * 还款金额		优惠后的金额
     */
    private Integer payAmount;
    /**
     * 券码ID
     */
    private String couponNo;
    /**
     * 优惠券减免金额
     */
    private Integer reductionAmount;
    /**
     * 还款期次列表【主动还款必传】，提前还款无需传
     */
    private List<HtjrRepayTerm> repayTerms;
   

}
