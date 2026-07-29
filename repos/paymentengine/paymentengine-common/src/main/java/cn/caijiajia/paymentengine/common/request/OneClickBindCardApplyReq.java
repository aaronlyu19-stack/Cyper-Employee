package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * @description: 一键绑卡请求
 * @author: wuqingwu
 * @create: 2021/11/02 11:37
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "一键绑卡申请")
public class OneClickBindCardApplyReq {

    @ApiModelProperty("签约申请流水号,全局唯一")
    @NotBlank(message = "签约申请流水号不能为空")
    private String bizSerial;

    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("签约银行标志")
//    @NotBlank(message = "签约银行标志不能为空")
    private String bankCode;

    @ApiModelProperty("银行卡类型")
    @NotNull(message = "银行卡类型不能为空")
    private CardTypeEnum cardType;

    @ApiModelProperty("用户姓名")
    @NotBlank(message = "用户姓名不能为空")
    private String userName;

    @ApiModelProperty("证件类型")
    @NotNull(message = "证件类型不能为空")
    private CertificateType certificateType;

    @ApiModelProperty("证件编号")
    @NotBlank(message = "证件编号不能为空")
    private String certificateNo;

    @ApiModelProperty("银行预留手机号码")
    private String bankMobile;

    @ApiModelProperty("交易类型")
    @NotNull(message = "交易类型不能为空")
    private TransTypeEnum transType;

    @ApiModelProperty("子交易类型")
    @NotNull(message = "子交易类型不能为空")
    private SignCardTypeEnum subTransType;

    @ApiModelProperty("场景码")
    @NotNull(message = "场景码不能为空")
    private SceneCodeEnum sceneCode;

    @ApiModelProperty("子场景类型 默认为DEFAULT")
    private String subSceneCode;

    @ApiModelProperty("绑卡渠道")
//    @NotNull(message = "绑卡渠道不能为空")
    private PayChannelEnum payChannel;

    @ApiModelProperty("前台返回地址")
    private String pageUrl;

    @ApiModelProperty("请求来源")
    @NotBlank(message = "请求来源不能为空")
    private String requestSource;

    @ApiModelProperty("资金方")
    private BankEnum assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("扩展域,不可随意传值,需下游确认")
    private Map<String,Object> reqExtInfo;

}
