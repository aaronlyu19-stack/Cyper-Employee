package cn.caijiajia.channelcore.difference.vivo.entity.mqdto;

import cn.caijiajia.channelcore.difference.vivo.entity.mqdto.bo.*;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * <pre>
 * 优惠券发券信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoCouponNotify extends RestFulRequestBody {
	private static final long serialVersionUID = -4285323392787666977L;
	/**
     * vivo用户ID
     **/
    private String openId;
    /**
     * 优惠券券码
     **/
    private String couponNo;
    /**
     * 发券时间
     **/
    private String grantTime;
    /**
     * 优惠券生效时间
     **/
    private String startTime;
    /**
     * 优惠券失效时间
     **/
    private String endTime;
    /**
     * 借据详细信息
     **/
    private VivoCouponTemplate couponTemplate;

}
