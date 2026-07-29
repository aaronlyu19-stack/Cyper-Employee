package cn.caijiajia.paymentengine.common.response;

import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/11/16 14:33
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmNoCodeBindCardResp extends BaseResp{

    @ApiModelProperty("卡id")
    private String cardId;
}
