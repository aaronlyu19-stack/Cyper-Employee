package cn.caijiajia.customercenter.base.req.card;

import cn.caijiajia.customercenter.base.req.BaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 卡-变更手机号请求
 *
 * @author 黄昊
 * @date 2024/5/1 11:20 AM
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardMobileUpdateReq extends BaseReq {

    @ApiModelProperty("卡ID")
    @NotBlank(message = "卡id不能为空")
    private String cardId;

    @ApiModelProperty("变更后手机号")
    @NotBlank(message = "变更后的手机号不能为空")
    private String mobile;

}
