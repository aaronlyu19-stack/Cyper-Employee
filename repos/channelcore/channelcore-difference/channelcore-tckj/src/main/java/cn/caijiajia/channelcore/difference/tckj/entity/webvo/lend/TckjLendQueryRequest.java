package cn.caijiajia.channelcore.difference.tckj.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/10/28 10:31
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TckjLendQueryRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 5096656153844925689L;

    private String openId;

    /**
     * 订单编号
     * 与机构交互唯一订单号
     */
    @NotNull(message = "‘订单编号’必填")
    private Long orderId;
}
