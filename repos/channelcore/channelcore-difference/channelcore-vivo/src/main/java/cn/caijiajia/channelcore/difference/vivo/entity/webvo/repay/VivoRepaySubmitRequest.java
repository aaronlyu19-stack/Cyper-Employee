package cn.caijiajia.channelcore.difference.vivo.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class VivoRepaySubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 3652526589886356L;

    @NotBlank(message = "vivo用户id不能为空")
    private String openId;

    @NotBlank(message = "用户授信申请案件编号不能为空")
    private String creditRefNo;

    @NotBlank(message = "还款流水号不能为空")
    private String repayRefNo;

    @NotBlank(message = "还款时间不能为空")
    private String businessTime;

    @NotBlank(message = "还款场景不能为空")
    private String transCode;

    @NotBlank(message = "还款总金额不能为空")
    private String repayTotalAmt;

    @NotBlank(message = "银行卡id不能为空")
    private String bankCardId;

    @NotBlank(message = "是否设置为默认银行卡不能为空")
    private String ifSetDefaultBankCard;

    @NotNull(message = "借据号不能为空")
    private List<RepaymentDetail > repaymentDetailList;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepaymentDetail{
        @NotBlank(message = "vivo借据流水号不能为空")
        private String transRefNo;

        @NotBlank(message = "还款金额不能为空")
        private String debtRepaymentAmt;

        //提前还款手续费
        private String creditRefNo;

        //期数
        private Integer installCnt;
    }

}
