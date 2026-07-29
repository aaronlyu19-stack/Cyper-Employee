package cn.caijiajia.lendengine.lendapply.service.predicate.impl;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.CommonLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.input.LendAmountByProductPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.AbstractSimpleOutputLendApplyDefenderForLendCommitService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForPass;

/**
 * 基于产品工厂借款金额校验
 * 适用流程：闪付、电商
 * 不适用流程：轻资产、重资产、资产输入
 *
 * @author liMingLiang
 */
@Slf4j
@Service
public class LendAmountByProductDefender extends AbstractSimpleOutputLendApplyDefenderForLendCommitService<LendAmountByProductPredicateInput> {

    @Autowired
    protected LendengineFunctions functions;


    @Override
    public LendAmountByProductPredicateInput assemblePredicateInput(LendApplyCommitContext context) {
        LendApplyCommitInput lendApplyCommitInput = context.getInput();
        LendAmountByProductPredicateInput input = new LendAmountByProductPredicateInput();
        assembleCommonForInput(context, input);
        input.setProductCd(lendApplyCommitInput.getProductCd());
        input.setCycleInterval(lendApplyCommitInput.getCycleInterval());
        input.setCycleType(lendApplyCommitInput.getCycleType());
        return input;
    }

    @Override
    public SimpleLendApplyPredicateOutput verify(LendAmountByProductPredicateInput input) {
        CommonLendApplyPredicateInput commonInput = input.getCommonInput();
        ProductSubCdInfo productSubCdInfo = lendBizCacheProxyService.safetyProductSubCdInfo(commonInput.getBizSerial(), input.getProductCd(), commonInput.getStage(), null, input.getCycleInterval(), input.getCycleType());
        if (commonInput.getLendAmount() < productSubCdInfo.getMinAmt()) {
            LELog.warn(log, null, () -> LogPayLoadInvoke.of(ErrorRspCode.LEND_AMOUNT_NOT_MATCH_STAGE_LIMIT.getMsg(), productSubCdInfo.getMinAmt(), commonInput.getLendAmount()));
            MonitorV2ExceptionUtils.throwException(ErrorRspCode.LEND_AMOUNT_NOT_MATCH_STAGE_LIMIT);
        }
        return buildPredicateOutputForPass();
    }
}
