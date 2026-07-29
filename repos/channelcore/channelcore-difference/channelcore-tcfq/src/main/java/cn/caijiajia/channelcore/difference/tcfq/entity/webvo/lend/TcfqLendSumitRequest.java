package cn.caijiajia.channelcore.difference.tcfq.entity.webvo.lend;

import cn.caijiajia.channelcore.difference.tcfq.entity.webvo.*;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Getter
@Setter
@NoArgsConstructor
public class TcfqLendSumitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -2940736947176254062L;
    /**
     * 合作方用户ID
     **/
    @NotBlank(message = "合作方用户ID必填")
    private String userId;
    /**
     * 第三方订单号
     **/
    @NotBlank(message = "第三方订单号必填")
    private String thirdOrderNo;
    /**
     * 产品ID
     **/
    private String productId;
    /**
     * 借款金额（分）
     **/
    @Min(value = 50000, message = "借款金额必填≥五百元")
    private Integer amount;
    /**
     * 借款期数
     **/
    @Min(value = 0, message = "借款期数必填")
    private Integer stage;
    /**
     * 期数单位（1：天，2：月）
     **/
    private Integer termUnit;
    /**
     * 贷款用途
     **/
    @NotBlank(message = "贷款用途必填")
    private String loanPurpose;
    /**
     * 借款卡号
     **/
    @NotBlank(message = "借款卡号必填")
    private String bankCard;
    /**
     * 身份证号
     **/
    @NotBlank(message = "身份证号必填")
    private String idNumber;
    /**
     * 姓名
     **/
    @NotBlank(message = "姓名必填")
    private String userName;
    /**
     * 银行预留手机号
     **/
    private String userMobile;
    /**
     * 验证码
     **/
    private String verifyCode;
    /**
     * 用户所选资金区域地
     **/
    private String bankArea;

    /**
     * 定位信息
     */
    private TcfqLocationInfo locationInfo;

    /**
     * 设备信息
     */
    @Valid
    private TcfqDeviceInfo deviceInfo;

    /**
     * 商户信息
     */
    private TcfqMerchantInfo merchantInfo;

    /**
     * 埋点信息
     */
    @Valid
    private TcfqTrackingInfo trackingInfo;

    /**
     * 交互信息
     */
    @Valid
    private TcfqMutualInfo mutualInfo;

    /**
     * 其他扩展信息
     */
    private TcfqExtendInfo extendInfo;

}
