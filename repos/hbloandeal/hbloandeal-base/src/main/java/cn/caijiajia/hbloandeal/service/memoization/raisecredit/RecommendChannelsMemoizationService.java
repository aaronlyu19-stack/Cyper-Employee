package cn.caijiajia.hbloandeal.service.memoization.raisecredit;

import cn.caijiajia.hbloandeal.delegator.RaisecreditFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.raisecredit.common.constant.ApplyTypeEnum;
import cn.caijiajia.raisecredit.common.resp.RecommendChannelResp;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by Terry on 2019/4/16.
 */
@Service
public class RecommendChannelsMemoizationService extends AbstractMemoizationService<RecommendChannelsMemoizationService.GetRecommendChannelsReq, RecommendChannelResp> {

    @Autowired
    private RaisecreditFeignClient raisecreditFeignClient;

    @Override
    protected RecommendChannelResp calculation(GetRecommendChannelsReq req) {
        return raisecreditFeignClient.getRecommendChannels(req.getUid(), req.getSessionId(), req.getApplyType());
    }

    @Setter
    @Getter
    @Builder
    @EqualsAndHashCode
    public static class GetRecommendChannelsReq {
        private String uid;
        private String sessionId;
        private ApplyTypeEnum applyType;
    }
}
