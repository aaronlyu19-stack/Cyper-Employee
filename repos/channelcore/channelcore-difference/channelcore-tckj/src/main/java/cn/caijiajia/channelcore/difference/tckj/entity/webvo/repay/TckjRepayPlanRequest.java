package cn.caijiajia.channelcore.difference.tckj.entity.webvo.repay;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/11/4 16:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjRepayPlanRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 6396272935444859917L;

    private String openId;
    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    @NotNull(message = "‘订单编号’必填")
    private Long orderId;
}
