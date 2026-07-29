package cn.caijiajia.hbloandeal.bo.vcode;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author liMingLiang
 * @date 2018/11/9
 * @description 协议支付动码验证请求
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VCodeVerifyInput {
    /**
     * 动码 token
     */
    private String seqNo;

    /**
     * 动码
     */
    private String vcode;

    @ApiModelProperty("资方")
    private String banks;

    @ApiModelProperty("生命周期")
    private String loanLifeToken;

    @ApiModelProperty("卡埋点场景码")
    private String cardPointScene;

    @ApiModelProperty("卡埋点场景")
    private String cardPointProcess;

    @ApiModelProperty("卡埋点具体节点步骤")
    private String cardPointStep;

    @ApiModelProperty("卡埋点供应商")
    private String cardPointSupplier;

    @ApiModelProperty("卡埋点步骤详情")
    private String cardPointStepDetail;
}
