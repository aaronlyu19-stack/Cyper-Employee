package cn.caijiajia.channelcore.difference.aqy.entity.webvo.loan;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Setter
@Getter
@NoArgsConstructor
public class AqyLoanQueryResponse extends DefaultResponseBody {

    private static final long serialVersionUID = 8227281560303836780L;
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
     * AUDITED：审核通过
     * REJECTED：审批不通过
     * CREATED：放款处理中
     * LOAN_FAILED：放款失败
     * LOAN_SUCCESS：放款成功
     * EXCEED：逾期
     * LENDING：还款中
     * PAY_OFF：贷款结清
     * CLOSE：订单关闭
     */
    private String orderStatus;

    @Builder(builderMethodName = "aqyLoanQueryResponseBuilder")
    public AqyLoanQueryResponse(String result, String reasonCode, String reasonMsg, String userId, String thirdOrderNo, String orderStatus) {
        super(result, reasonCode, reasonMsg);
        this.userId = userId;
        this.thirdOrderNo = thirdOrderNo;
        this.orderStatus = orderStatus;
    }
}
