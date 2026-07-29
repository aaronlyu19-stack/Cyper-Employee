package cn.caijiajia.channelcore.difference.aqy.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AqyRepaySubmitRequest extends RestFulRequestBody {

    private static final long serialVersionUID = 2765932944373419478L;
    @NotBlank(message="第三方用户id不能为空")
    private String userId;

    @NotBlank(message="第三方订单号不能为空")
    private String thirdOrderNo;

    @NotBlank(message="还款id不能为空")
    private String repaymentId;

    @NotBlank(message="还款期数不能为空")
    private String periodNos;

    /**
     * 卡号
     */
    @NotBlank(message = "还款卡号必填")
    private String cardNo;

    /**
     * 银行预留手机号
     */
    @NotBlank(message = "手机号码必填")
    private String userMobile;

    /**
     * 验证码
     */
    private String verifyCode;

    private String repayFrom;

    private String authCode;

    private String deductSeqNo;

    @NotBlank(message = "姓名必填")
    private String userName;

    @NotBlank(message = "身份证号必填")
    private String idNumber;

}
