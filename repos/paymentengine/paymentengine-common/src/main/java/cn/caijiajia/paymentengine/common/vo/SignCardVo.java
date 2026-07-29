package cn.caijiajia.paymentengine.common.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * 签约卡信息
 *
 * @author: wuqingwu
 * @create: 2025/04/10 18:01
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SignCardVo {
    @ApiModelProperty("签约受理流水号")
    private String bizSerial;
    @ApiModelProperty("签约卡号")
    private String cardNo;
    @ApiModelProperty("签约卡ID")
    private String cardId;
}
