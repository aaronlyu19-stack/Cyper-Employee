package cn.caijiajia.hbloandeal.common.resp;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @author shehong
 * @date 2019/7/27
 */
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(description = "微信还款结果")
public class WeChatPayResultResp {

    @ApiModelProperty("状态")
    private String status;
}
