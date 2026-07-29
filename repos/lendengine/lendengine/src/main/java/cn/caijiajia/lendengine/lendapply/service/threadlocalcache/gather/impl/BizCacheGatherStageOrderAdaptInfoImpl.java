package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.StageOrderInfoAdaptService;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderBfAdaptInfo;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.StageOrderAdaptInfoGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFieldAdapter;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl.util.LoanCoreAdapterBuilder;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.config.LoanProxyConf;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.stream.Collectors;

/**
 * 老核心借款订单相关信息适配服务
 *
 * @author liMingLiang
 */
@Service
public class BizCacheGatherStageOrderAdaptInfoImpl implements IBizCacheService<StageOrderAdaptInfoGatherReq, StageOrderBfAdaptInfo> {

    @Autowired
    private StageOrderInfoAdaptService stageOrderInfoAdaptService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private LoanProxyConf loanProxyConf;

    @Autowired
    private LendPropertyValidator validator;

    @Autowired
    private BizFieldAdapter bizFieldAdapter;

    @Override
    public StageOrderBfAdaptInfo fetch(StageOrderAdaptInfoGatherReq req) {
        bizFieldAdapter.fixField(req);
        validator.validate(req);
        if (req.getUserAccType() == UserAccTypeCode.LIGHT_ASSET) {
            return fetchLightAssetStageOrderInfo(req);
        }
        return stageOrderInfoAdaptService.queryStageOrderInfos(req.getUid(), req.getStageOrderNo());
    }

    private StageOrderBfAdaptInfo fetchLightAssetStageOrderInfo(StageOrderAdaptInfoGatherReq req) {
        StageOrderInfo stageOrderInfo = new StageOrderInfo();
        stageOrderInfo.setFeeRate(BigDecimal.ZERO);
        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .bank(req.getBank())
                .orderNo(req.getStageOrderNo())
                .uid(req.getUid())
                .queryBank(loanProxyConf.getLoanCoreDockingQueryBanks().contains(req.getBank()))
                .build();
        BankStageOrderBo bankStageOrderBo = bankGatewayProxyService.getStageOrder(getStageOrderReq);
        stageOrderInfo.setPlanInfoList(bankStageOrderBo.getStagePlans().stream()
                .map(LoanCoreAdapterBuilder::convertStagePlan)
                .collect(Collectors.toList()));

        return StageOrderInfoAdaptService.buildStageOrderBfAdaptInfo(stageOrderInfo);
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.LOAN_STAGE_ORDER_ADAPT_INFO;
    }
}
