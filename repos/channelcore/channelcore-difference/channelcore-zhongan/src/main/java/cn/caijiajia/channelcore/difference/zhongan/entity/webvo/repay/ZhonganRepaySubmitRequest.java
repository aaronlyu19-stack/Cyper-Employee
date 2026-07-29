package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.repay;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganRepaySubmitRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 1253948126009563628L;

    @NotBlank(message = "外部借款订单编号不能为空")
    private String loanOuterNo;

    @NotBlank(message = "外部还款流水号不能为空")
    private String outerRepayNo;

    @NotBlank(message = "还款时间不能为空")
    private String repayTime;

    @NotNull(message = "还款期数不能为空")
    private List<Integer> installmentNos;

    @NotBlank(message = "还款金额不能为空")
    private String repayAmount;

    @NotBlank(message = "还款类型不能为空")
    private String repayType;

    private String repayCardNo;

    private RepayBankInfo repayBankInfo;

    private String repayMode;

    private String verifyCode;



    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayBankInfo {
        /**
         * 银行编码
         **/
        @NotBlank(message = "‘银行编码’必填")
        private String bankCode;
        /**
         * 银行户名
         **/
        @NotBlank(message = "‘银行户名’必填")
        private String bankName;
        /**
         * 银行卡号
         **/
        @NotBlank(message = "‘银行卡号’必填")
        private String cardNo;
        @NotBlank(message = "‘银行户名’必填")
        private String cardName;
        /**
         * 银行预留手机号
         **/
        @NotBlank(message = "‘银行预留手机号’必填")
        private String phoneNo;
    }


}
