package cn.caijiajia.channelcore.difference.didi.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "还款ID不能为空")
    private String repayOrderId;

    @NotBlank(message = "贷款ID不能为空")
    private String loanOrderId;

    private String discountOrderId;

//    @NotNull(message = "还款支付方式不能为空")
    private Integer payType;//1 用户主动还款 2 合作方发起代扣还款；3 滴滴发起代扣还款；

    @NotNull(message = "还款类型不能为空")
    private Integer repayType;//1-当期还款 2-提前结清

    private String loanNumbers;

    private String name;

    private String idNo;

    private String mobile;

    private String bankCardNo;

    private AmountInfo repayAmountInfo;

    private Integer discountAmount;

    private String notifyUrl;

    private Integer prepayFee;

}
