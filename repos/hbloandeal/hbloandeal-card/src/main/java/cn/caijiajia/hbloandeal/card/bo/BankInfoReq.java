package cn.caijiajia.hbloandeal.card.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 根据卡号获取银行卡信息
 *
 * @author sjh
 * @date 2021/11/18 3:20 PM
 */
@Data
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BankInfoReq {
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
