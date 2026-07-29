package cn.caijiajia.channelcoreapi.service.riskbizcore;

import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.riskbizcore.IRiskDelegator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 风险平台相关接口
 *
 * @author liuchenglong
 * @date 2025-02-18 15:27
 */
@Service("apiRiskBizCoreService")
public class RiskBizCoreService {

    @Autowired
    private DelegatorFactory delegatorFactory;

    /**
     * API风险期数
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return API风险期数集合
     */
    public List<Integer> riskAvailablePeriod(String uid, String channel) {
        final IRiskDelegator riskDelegator = delegatorFactory.getDelegator(IRiskDelegator.class);
        return riskDelegator.riskAvailablePeriod(uid, channel);
    }
}
