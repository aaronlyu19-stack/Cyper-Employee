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
 * @description: 银行卡绑定申请参数
 * @author: wuqingwu
 * @create: 2021/11/22 18:59
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryBindCardReq {

    @ApiModelProperty("签约申请流水号,全局唯一")
    @NotBlank(message = "签约申请流水号不能为空")
    private String bizSerial;

    @ApiModelProperty("uid")
    @NotBlank(message = "uid不能为空")
    private String uid;

    @ApiModelProperty("银行卡ID,cardId/cardNo必传一个")
    private String cardId;

    @ApiModelProperty("银行卡号,cardId/cardNo必传一个")
    private String cardNo;

    @ApiModelProperty("证件类型")
    @NotNull(message = "证件类型不能为空")
    private CertificateType certificateType;

    @ApiModelProperty("证件编号")
    @NotBlank(message = "证件编号不能为空")
    private String certificateNo;

    @ApiModelProperty("用户姓名,必传")
    private String userName;

    @ApiModelProperty("银行预留手机号码")
    @NotBlank(message = "手机号不能为空")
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

    @ApiModelProperty("验证方式")
    @NotNull(message = "验证方式不能为空")
    private VerifyTypeEnum verifyType;

    @ApiModelProperty("资金方")
    private BankEnum assetBank;

    @ApiModelProperty("资金包")
    private String assetId;

    @ApiModelProperty("所属渠道")
    @NotNull(message = "所属渠道不能为空")
    private Function cardChannel;

    @ApiModelProperty("业务类型")
    @NotNull(message = "业务类型不能为空")
    private BusinessTypeEnum busiType;

    @ApiModelProperty("请求来源")
    @NotBlank(message = "请求来源不能为空")
    private String requestSource;

    @ApiModelProperty("扩展域,不可随意传值,需下游确认")
    private Map<String,Object> reqExtInfo;

    @ApiModelProperty("借款生命周期,埋点使用")
    private String loanLifeToken;
}
