package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider;

import cn.caijiajia.lendengine.bo.TnqBillInfo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.TnqBillGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * @author limingliang
 */
@Service
public class StageOrderStatusReselectBankDecider extends AbstractSimpleLendApplyReselectBankDecider {

    @Autowired
    protected BlockCodeFeignClient blockCodeRpc;

    @Override
    public SimpleLendApplyPredicateOutput verify(SimpleLendApplyReselectBankDecideInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        TnqBillInfo tnqBillInfo = lendBizCacheProxyService.safetyTnqBillInfo(commonInput.getBizSerial(), TnqBillGatherReq.builder()
                .uid(commonInput.getUid())
                .stageOrderNo(commonInput.getStageOrderNo())
                .build(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE);
        if (StringUtils.equals(StageOrderStatus.THIRD_PAYING.toString(), tnqBillInfo.getLendStatus()) ||
                StringUtils.equals(StageOrderStatus.CREATED.toString(), tnqBillInfo.getLendStatus())) {
            return buildPredicateOutputForPass();
        }

        return LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked(
                MonitorAdaptorUtils.createBlockScenePayloadWithSeqNo(ErrorRspCode.STAGE_ORDER_STATUS_ERROR, tnqBillInfo.getLendStatus()));
    }
}
