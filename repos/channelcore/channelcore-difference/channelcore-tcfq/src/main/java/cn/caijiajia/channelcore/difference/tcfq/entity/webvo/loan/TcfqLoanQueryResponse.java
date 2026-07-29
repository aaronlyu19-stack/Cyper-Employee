package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.*;


@Setter
@Getter
@NoArgsConstructor
public class TcfqLoanQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = -5526559448786432075L;

    /**
     * 合作方用户ID
     */
    private String userId;

    /**
     * 合作方订单号
     */
    private String thirdOrderNo;

    /**
     * AUDITING：审批中
     * AUDIT_PASS：审批通过
     * AUDIT_REJECT：审批不通过
     * CREATED：放款处理中
     * LOAN_FAILED：放款失败
     * LOAN_SUCCESS：放款成功
     * REPAYING：还款中
     * OVERDUE：逾期
     * CLOSED：贷款结清
     */
    private String orderStatus;

    @Builder(builderMethodName = "tcfqLoanQueryResponseBuilder")
    public TcfqLoanQueryResponse(String result, String reasonCode, String reasonMsg, String userId, String thirdOrderNo, String orderStatus) {
        super(result, reasonCode, reasonMsg);
        this.userId = userId;
        this.thirdOrderNo = thirdOrderNo;
        this.orderStatus = orderStatus;
    }
}
