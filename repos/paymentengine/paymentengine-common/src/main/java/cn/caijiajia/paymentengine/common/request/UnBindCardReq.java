package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.card.common.constant.Function;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import cn.caijiajia.paymentengine.common.enums.TransTypeEnum;
import cn.caijiajia.paymentengine.common.enums.VerifyTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 解绑卡请求对象
 *
 * @author: wuqingwu
 * @create: 2024/12/12 14:30
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnBindCardReq {

    @ApiModelProperty("申请流水号,全局唯一")
    @NotBlank(message = "申请流水号不能为空")
    private String bizSerial;

    @ApiModelProperty("用户标识")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("银行卡ID")
    @NotBlank(message = "卡Id不能为空")
    private String cardId;

    @ApiModelProperty("交易类型")
    @NotNull(message = "交易类型不能为空")
    private TransTypeEnum transType;

    @ApiModelProperty("所属渠道")
    @NotNull(message = "所属渠道不能为空")
    private Function cardChannel;

    @ApiModelProperty("请求来源")
    @NotBlank(message = "请求来源不能为空")
    private String requestSource;

    @ApiModelProperty("是否校验默认卡,默认TRUE")
    private Boolean checkDefaultCard = Boolean.TRUE;

    @ApiModelProperty("扩展域,不可随意传值,需下游确认")
    private Map<String,Object> reqExtInfo;

}
