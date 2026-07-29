package cn.caijiajia.channelcore.entity.webvo.defaults.coupon;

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
public class QueryCouponRequest extends RestFulRequestBody {

    private static final long serialVersionUID = -4684137436972343183L;
    /**
     * 用户id
     */
    @NotBlank(message = "用户id不能为空")
    private String userId;
}
