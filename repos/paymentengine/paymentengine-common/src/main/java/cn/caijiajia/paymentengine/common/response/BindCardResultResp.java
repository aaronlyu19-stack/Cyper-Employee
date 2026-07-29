package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/05/20 13:55
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BindCardResultResp extends BaseResp{

    @ApiModelProperty("绑卡处理流水号")
    private String transSerial;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.TransStatus}
     */
    @ApiModelProperty("状态 参考 TransStatus")
    private String transStatus;

    @ApiModelProperty("卡id")
    private String cardId;
}
