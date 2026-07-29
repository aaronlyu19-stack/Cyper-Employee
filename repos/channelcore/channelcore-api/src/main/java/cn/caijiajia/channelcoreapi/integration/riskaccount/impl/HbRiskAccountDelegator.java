package cn.caijiajia.channelcoreapi.integration.riskaccount.impl;

import cn.caijiajia.channelcoreapi.constants.CallError;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.LimitRecoverBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.integration.BaseHbDelegator;
import cn.caijiajia.channelcoreapi.integration.riskaccount.IRiskAccountDelegator;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还呗调用信贷账户应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@Component
public class HbRiskAccountDelegator extends BaseHbDelegator implements IRiskAccountDelegator {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;

    @Override
    protected String callError() {
        return CallError.CALL_RISK_ACCOUNT_ERROR.getMsg();
    }

    @Override
    public List<RiskAccountLimitBO> listLimitsV1(String uid, String channel) {
        return super.apply(() -> {
            GetLimitReq getLimitReq = new GetLimitReq();
            getLimitReq.setUid(uid);
            List<GetLimitResp> getLimitRespList = creditAccountFeignClient.listLimitsV1(getLimitReq);
            return getLimitRespList.stream().map(RiskAccountMapping.INSTANCE::convertAccountLimitBO).collect(Collectors.toList());
        });
    }

    @Override
    public List<RiskAccountBlockCodeBO> queryBlockCodes(String uid) {
        return super.apply(() -> {
            List<BlockCodeQueryResp> blockCodeQueryRespList = blockCodeFeignClient.listBlockCodes(uid, null, null);
            return blockCodeQueryRespList.stream().map(RiskAccountMapping.INSTANCE::convertBlockCodeBO).collect(Collectors.toList());
        });
    }

    @Override
    public void limitRecover(LimitRecoverBO limitRecoverBO) {
        // TODO: 2025/10/1 暂无业务场景,空实现
    }
}
