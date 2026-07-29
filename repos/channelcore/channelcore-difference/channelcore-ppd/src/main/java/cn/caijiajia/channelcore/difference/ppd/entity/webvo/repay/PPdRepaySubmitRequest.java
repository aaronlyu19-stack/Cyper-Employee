package cn.caijiajia.channelcore.difference.ppd.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PPdRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 221212123212121211L;
    @JSONField(name = "order_no")
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @JSONField(name = "loan_no")
    @NotBlank(message = "借据号不能为空")
    private String loanNo;

    @JSONField(name = "credit_type")
    @NotBlank(message = "借款授信类型不能为空")
    private String creditType;

    @JSONField(name = "period_nos")
    @NotBlank(message = "还款期数不能为空")
    private String periodNos;

    @JSONField(name = "bank_card")
    @NotBlank(message = "还款卡号不能为空")
    private String bankCard;

    @JSONField(name = "repay_return_url")
    private String repayReturnUrl;

}
