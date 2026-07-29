package cn.caijiajia.channelcore.difference.ppd.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import com.alibaba.fastjson.annotation.JSONField;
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
public class PPdLendSubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 1111113212222311L;

    @JSONField(name = "order_no")
    @NotBlank(message = "订单编号不能为空")
    private String orderNo;

    @JSONField(name = "loan_no")
    @NotBlank(message = "借据号不能为空")
    private String loanNo;

    @JSONField(name = "loan_amount")
    @NotNull(message = "审批金额不能为空")
    private String loanAmount;

    @JSONField(name = "loan_term")
    @NotNull(message = "用户借款期限不能为空")
    private Integer loanTerm;

    @JSONField(name = "term_unit")
    @NotNull(message = "期限单位不能为空")
    private Integer termUnit;

    @JSONField(name = "bank_card")
    @NotBlank(message = "要款卡号不能为空")
    private String bankCard;

    @JSONField(name = "bank_mobile")
    private String bankMobile;

    @JSONField(name = "loan_purpose")
    @NotBlank(message = "借款用途不能为空")
    private String loanPurpose;

    @JSONField(name = "operation_type")
    private Integer operationType;

    @JSONField(name = "verify_code")
    private String verifyCode;

}
