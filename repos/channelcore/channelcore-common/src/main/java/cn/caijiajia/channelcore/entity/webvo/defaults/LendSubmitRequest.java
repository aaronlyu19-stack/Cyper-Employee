package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ContactInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.IdentificationInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.LBSInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.UserBaseInfoReq;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendInfoReq;
import cn.caijiajia.channelcore.enums.Indicator;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LendSubmitRequest  extends RestFulRequestBody {
    private static final long serialVersionUID = 556167380123549086L;
    @NotBlank
    private String userId;
    @NotBlank
    private String thirdOrderNo;

    private String productId;
    @NotNull
    @Min(value = 50000 , message = "最小借款金额500元")
    private Integer amount;
    @NotNull
    private Integer stage;

    private Integer termUnit;
    @NotBlank
    private String loanPurpose;

    private String bankCard;

    private String bankCode;

    private String bankName;

    private String verifyCode;

    private String extInfo;

    private String originRequest;

    private Map<String,Object> extendInfo;
    /** 用户选择资金区域 **/
    private String bankArea;
    //渠道是否强弹借款短信
    private boolean needVcode;
    private String name;
    private String mobile;
    private String certificateNo;
    /** 账户交易类型  **/
    private String businessType;
    /**
     * 渠道扩展参数
     */
    @ApiModelProperty("渠道扩展参数")
    private ExtendInfoReq extendInfoReq;
    /**
     * 优惠券ID
     */
    private String couponId;

    /**
     * 授信流水号
     */
    private String applyNo;

    @ApiModelProperty("用户基本信息")
    private UserBaseInfoReq userBaseInfoBO;

    @ApiModelProperty("通话记录信息")
    private ContactInfoReq contactInfoBO;

    @ApiModelProperty("定位信息")
    private LBSInfoReq lbsInfoBO;

    @ApiModelProperty("身份证信息")
    private IdentificationInfoReq identificationInfoBO;

    private String loanLifeToken;

    /**
     * 试算流水号
     */
    private String lendToken;

    /**
     * 渠道权益订单号
     */
    private String channelEquityOrderNo;

    /**
     * 是否可以走权益
     */
    private Indicator chooseEquityLend;

}
