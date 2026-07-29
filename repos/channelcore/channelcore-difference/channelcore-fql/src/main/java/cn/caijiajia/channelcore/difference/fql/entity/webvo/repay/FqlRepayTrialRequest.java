package cn.caijiajia.channelcore.difference.fql.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.constraints.NotBlank;

/**
 * @author wuxiaoxing
 * @date 2023/3/29 18:01
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FqlRepayTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -461119249113456655L;
    /**
     * 用户ID
     * 作为用户唯一标识；
     * 长度限制为40个字符；
     */
    @NotBlank(message = "用户ID必填")
    private String openId;

    /**
     * 合作方交易订单号
     */
    @NotBlank(message = "合作方交易订单号必填")
    private String partnerOrderId;

    /**
     * 优惠券id
     */
    private String discountId;
}
