package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 发起协议签约响应
 *
 * @author: wuqingwu
 * @create: 2025/04/10 14:07
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrySignContractResp extends BaseResp {

    @ApiModelProperty("签约申请流水号")
    private String bizSerial;

    @ApiModelProperty("签约受理流水号")
    private String transSerial;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.TransStatus}
     */
    @ApiModelProperty("状态 参考 TransStatus")
    private String transStatus;
}
