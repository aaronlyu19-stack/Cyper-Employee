package cn.caijiajia.payment.common.req;

import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.Map;

/**
 * @version 1.0.0
 * @date 2021/11/2
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "获取绑卡申请参数请求")
public class BindCardParamsReq {
    @ApiModelProperty(value = "绑卡类型", example = "DEBIT_ONE_CLICK")
    private SignCardTypeEnum bindType;

    @ApiModelProperty(value = "绑卡渠道", example = "BAIDUFULLCARDPAY")
    private PayChannelEnum payChannel;

    @ApiModelProperty(value = "业务流水号")
    @NotBlank(message = "bizSerial不可为空")
    private String bizSerial;

    @ApiModelProperty(value = "用户UID")
    @NotBlank(message = "uid")
    private String uid;

    @ApiModelProperty(value = "用户真实姓名")
    @NotBlank(message = "userName不可为空")
    private String userName;

    @ApiModelProperty(value = "证件类型", example = "ID_CARD")
    @NotNull(message = "certificateType不可为空")
    private CertificateType certificateType;

    @ApiModelProperty(value = "身份证号")
    @NotBlank(message = "certificateNo不可为空")
    private String certificateNo;

    @ApiModelProperty(value = "银行预留手机号")
    private String bankMobile;

    @ApiModelProperty(value = "发卡行code", example = "4002")
    @NotBlank(message = "bankCode不可为空")
    private String bankCode;

    @ApiModelProperty(value = "卡类型", example = "DEBIT", allowableValues = "CREDIT,DEBIT")
    @NotNull(message = "cardType不可为空")
    private CardTypeEnum cardType;

    @ApiModelProperty(value = "前台返回地址")
    @NotBlank(message = "pageUrl不可为空")
    private String pageUrl;

    @ApiModelProperty(value = "扩展域")
    private Map<String, Object> reqExtInfo;
}
