package cn.caijiajia.channelcoreapi.api.handler.bean.lend.channel.trip;

import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendTrialResp;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 携程借款试算响应参数
 *
 */
@Getter
@Setter
@Builder
@Accessors(chain = true)
public class TripLendTrialResp extends BaseResp {

    private static final long serialVersionUID = 7112788650903367992L;

    /**
     * by分期的分期计划
     */
    private List<LendTrialResp> lendTrialRespList;


}
