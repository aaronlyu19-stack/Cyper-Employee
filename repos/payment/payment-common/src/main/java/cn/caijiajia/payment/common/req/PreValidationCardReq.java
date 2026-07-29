package cn.caijiajia.payment.common.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * @author LiLinZhi
 * @date 2017-11-22 下午7:53
 */
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class PreValidationCardReq {

    private String uid;

    @NotBlank(message = "bizCode 不能为空")
    private String bizCode;

    @NotBlank(message = "cardNo 不能为空")
    private String cardNo;

    @NotBlank(message = "cardType 不能为空")
    private String cardType;

    @NotBlank(message = "certificateNo 不能为空")
    private String certificateNo;

    private String certificateType;

    @NotBlank(message = "name 不能为空")
    private String name;

    @NotBlank(message = "mobile 不能为空")
    private String mobile;

    /**
     * 指定验卡渠道
     * <p>
     * BAOFOOCONTRACTPAY,
     * ALLINCONTRACTPAY,
     * LIANLIANPAYCONTRACTPAY
     * CPCNCONTRACTPAY
     * <p>
     * cn.caijiajia.payment.global.ValidationChannel
     */
    private String validationChannel;

    /**
     * 协议签约场景
     */
    private String signContractScene;

    /**
     * 外部指定优先使用的签约渠道
     */
    private List<String> prioritySignChannelList;

    /**
     * 借款生命周期,埋点使用,业务场景：神灯借款环节动态流程视图
     */
    private String loanLifeToken;

    /**
     * 金额，单位：分，使用场景：还款金额（会使用在协议签约策略中）
     */
    private long amount;

    /**
     * 交易来源渠道（app/api（vivo、duxiaoman 等））
     */
    @ApiModelProperty(value = "交易来源渠道")
    private String channel;

}
