package cn.caijiajia.payment.bo;

import cn.caijiajia.decisionflow.common.resp.DecisionRouteResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by qmac on 18/1/18.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChannelSupportBo {

    private boolean support;

    private DecisionRouteResp decisionRouteResp;

}
