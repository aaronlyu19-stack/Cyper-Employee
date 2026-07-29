package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 确认协议签约响应
 *
 * @author: wuqingwu
 * @create: 2025/04/10 14:14
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComfirmSignContractResp extends BaseResp {

    @ApiModelProperty("签约申请流水号")
    private String bizSerial;

    /**
     * {@link cn.caijiajia.paymentengine.common.enums.VerifyStatusEnum}
     */
    @ApiModelProperty("状态 参考 VerifyStatusEnum")
    private String verifyStatus;
}
