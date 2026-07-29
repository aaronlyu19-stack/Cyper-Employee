package cn.caijiajia.channelcore.components.domain.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * 还款订单
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RepayOrderInfoBo {

    /**
     * 小贷订单号
     */
    private String orderNo;

    /**
     * 提交分期
     */
    private List<RepayStagePlanInfoBo> repayStagePlanInfoBoList;

}
