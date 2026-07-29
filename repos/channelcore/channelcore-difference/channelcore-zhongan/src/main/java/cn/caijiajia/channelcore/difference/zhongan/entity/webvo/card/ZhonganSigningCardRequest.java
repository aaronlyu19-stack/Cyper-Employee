package cn.caijiajia.channelcore.difference.zhongan.entity.webvo.card;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganRequestBody;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganSigningCardRequest extends ZhonganRequestBody {
    private static final long serialVersionUID = 1121212333430000L;

    @NotBlank(message = "外部申请号不能为空")
    private String outerApplyNo;

    @NotBlank(message = "外部OTP申请号不能为空")
    private String otpApplyNo;

    @NotBlank(message = "申请时间不能为空")
    private String applyTime;

    @NotNull(message = "类型不能为空")
    private Integer type;

    @NotBlank(message = "申请人名称不能为空")
    private String name;

    @NotBlank(message = "证件类型不能为空")
    private String certiType;

    @NotBlank(message = "证件号码不能为空")
    private String certiNo;

    @NotBlank(message = "银行卡号不能为空")
    private String cardNo;

    @NotBlank(message = "银行预留手机号不能为空")
    private String mobile;

    @NotBlank(message = "卡用途不能为空")
    private String cardUse;

    @NotBlank(message = "卡类型不能为空")
    private String cardType;

    //验证码
    private String verifyCode;

    //发卡行
    private String bankName;

    //发卡行银行码
    private String bankCode;

    //授信申请号
    private String outerCreditApplyNo;

}
