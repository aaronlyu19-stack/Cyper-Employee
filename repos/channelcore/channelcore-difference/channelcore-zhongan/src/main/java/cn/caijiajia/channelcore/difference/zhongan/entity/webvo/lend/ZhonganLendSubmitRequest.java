package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import cn.caijiajia.channelcore.utils.MoneyParser;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganLendSubmitRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = -1398512710327988033L;
    @NotBlank(message = "‘借款订单编号’必填")
    private String loanOuterNo;
    /**
     * 手机号
     **/
    @NotBlank(message = "‘手机号’必填")
    private String mobile;
    /**
     * 分期期数
     **/
    @NotNull(message = "‘分期期数’必填")
    private Integer totalInstallmentNo;

    /**
     * 借款金额
     **/
    @NotNull(message = "‘借款金额’必填")
    @JSONField( deserializeUsing = MoneyParser.class)
    private Integer loanAmount;
    @NotBlank(message = "‘借款订单名称’必填")
    private String loanName;
    /**
     * 借款时间
     **/
    @NotBlank(message = "‘借款时间’必填")
    private String loanDate;
    /**
     * 还款方式
     **/
    @NotBlank(message = "‘还款方式’必填")
    private String repayWay;
    @NotBlank(message = "‘订单类型’必填")
    private String loanType;
    /**
     * 资金方编码
     **/
    private String fundCode;

    /**
     * 借款用途
     **/
    @NotBlank(message = "‘借款用途’必填")
    private String loanPurpose;

    private String certFrontImageId;
    private String certBackImageId;
    private String faceReconImageId;
    /**
     * 放款银行卡信息
     **/
    @NotNull(message = "‘放款银行卡信息’必填")
    private DebitCardInfo debitCardInfo;
    /**
     * 风控信息
     **/
    private JSONObject otherCreditInfo;

    /**
     * 短信验证码
     **/
    private String verifyCode;
    /**
     * 验证标志
     **/
    private Integer verifyFlag;
    /**
     * 授信申请号
     **/
    @NotBlank(message = "‘授信申请号’必填")
    private String outerCreditApplyNo;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DebitCardInfo {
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
