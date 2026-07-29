package cn.caijiajia.channelcore.difference.fql.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FqlRepayQueryResponse extends RestFulResponseBody {
    private static final long serialVersionUID = -7934377769377911427L;
    /**
     * 合作方还款单号
     */
    private String partnerTransId;

    /**
     * 还款单支付状态
     * 1-支付中
     * 2-支付成功
     * 3-支付失败
     */
    private Integer payState;

    /**
     * 还款结果说明
     */
    private String payStateDesc;

    /**
     * 还款类型
     * 1-主动还款
     * 2-被动代扣
     * 3-线下还款
     */
    private Integer payType;

    /**
     * 还款金额
     */
    private Double amount;

    /**
     * 还款时间
     * 格式：yyyy-mm-dd hh:mm:ss
     */
    private String repayDate;


}
