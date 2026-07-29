package cn.caijiajia.channelcore.difference.vivo.entity.webvo.coupon;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * 查询用户优惠券请求
 *
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoCouponQueryRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -6428874112567361645L;
    /**
     * vivo用户ID
     **/
    @NotBlank(message = "‘vivo用户ID不能为空")
    private String openId;
}
