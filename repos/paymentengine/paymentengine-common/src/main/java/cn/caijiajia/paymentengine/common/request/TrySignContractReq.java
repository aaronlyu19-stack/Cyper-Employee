package cn.caijiajia.paymentengine.common.request;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 发起协议签约请求
 *
 * @author: wuqingwu
 * @create: 2025/04/10 13:56
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TrySignContractReq {

    /**
     * 签约申请流水号,全局唯一
     *
     */
    @NotBlank(message = "签约申请流水号不能为空")
    @ApiModelProperty("签约申请流水号,全局唯一")
    private String bizSerial;
//    /**
//     * uid
//     *
//     */
//    @ApiModelProperty("")
//    private String uid;
    /**
     * 银行卡号
     *
     */
    @NotBlank(message = "银行卡号不能为空")
    @ApiModelProperty("银行卡号")
    private String cardNo;
    /**
     * 证件类型，CertificateType.ID_CARD
     *
     */
    @NotNull(message = "证件类型不能为空")
    @ApiModelProperty("证件类型")
    private CertificateType certificateType;
    /**
     * 证件编号
     *
     */
    @NotBlank(message = "证件编号不能为空")
    @ApiModelProperty("证件编号")
    private String certificateNo;
    /**
     * 用户姓名
     *
     */
    @NotBlank(message = "用户姓名不能为空")
    @ApiModelProperty("用户姓名")
    private String userName;
    /**
     * 银行预留手机号码
     *
     */
    @NotBlank(message = "手机号不能为空")
    @ApiModelProperty("银行预留手机号码")
    private String bankMobile;
    /**
     * 场景码，SceneCodeEnum
     *
     */
    @NotNull(message = "场景码不能为空")
    @ApiModelProperty("场景码")
    private SceneCodeEnum sceneCode;
    /**
     * 所属渠道
     *
     */
    @NotBlank(message = "所属渠道不能为空")
    @ApiModelProperty("所属渠道")
    private String cardChannel;
    /**
     * 业务类型
     *
     */
    @NotNull(message = "业务类型不能为空")
    @ApiModelProperty("业务类型")
    private BusinessTypeEnum busiType;
    /**
     * 请求来源
     *
     */
    @NotBlank(message = "请求来源不能为空")
    @ApiModelProperty("请求来源")
    private String requestSource;
    /**
     * 扩展域
     *
     */
    @ApiModelProperty("扩展域")
    private Map<String,Object> reqExtInfo;
}
