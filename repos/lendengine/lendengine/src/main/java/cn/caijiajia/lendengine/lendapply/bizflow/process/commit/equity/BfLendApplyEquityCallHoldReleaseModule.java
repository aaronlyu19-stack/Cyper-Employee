package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.constant.LeEventSdkEnum;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.process.base.BfLendApplyLendHoldReleaseCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.lendengine.common.util.DateUtil.PATTERN_ALL;
import static cn.caijiajia.lendengine.constant.LeEventSdkEnum.EQUITY_HOLD_END;
import static cn.caijiajia.lendengine.constant.LeEventSdkEnum.VIPSHIP_HOLD_END;

/**
 * 权益召回hold释放节点
 *
 * @author 付晓飞
 * @date 2025/7/17 19:10
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_EQUITY_HOLD_RELEASE)
public class BfLendApplyEquityCallHoldReleaseModule extends BfLendApplyLendHoldReleaseCommonModule {

    @Autowired
    private EquityService equityService;

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private EventProducer eventProducer;

    @Override
    protected OrderHoldTypeEnum orderHoldType() {
        return OrderHoldTypeEnum.EQUITY_HOLD;
    }

    // 30分钟毫秒数
    final long thirtyMinMillis = 30 * 60 * 1000L;

    /**
     * 是否可以释放
     *  判断逻辑为 是否有使用权益
     *
     * @param processContext    bizflow上下文
     * @return  true - 可以释放hold; false - 不可以释放hold
     */
    @Override
    protected boolean canRelease(ProcessContext<LendApplyCommitContext> processContext) {
        // 如果已经使用了权益，则不能释放（策略异常），抛出异常，修改当前hold状态为非hold状态
        LendApplyCommitContext context = processContext.getRequestParam();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        if (lendApplyBo.fetchEquityInfo().isHasUsedEquity() && lendApplyBo.fetchOrderHoldInfo().isHeld()) {
            lendApplyBo.fetchOrderHoldInfo().setHeld(false);
            LELog.warn(log, null, () -> LogPayLoad.of("权益hold策略结果异常，使用权益但返回hold", processContext.getBizSerial()));
            lendengineProducer.sendBizFlowDelayPullMsg(processContext.getBizSerial(), processContext.getBizKey(), thirtyMinMillis);
            throw ExceptionUtils.newClientException(ErrorRspCode.EQUITY_HOLD_DECISION_RESULT_ERROR);
        }
        Optional<LendApplyBo.EquityInfo> equityNotice = BizFlowContextUtils.getFactObj(processContext, BizFlowFactEnum.EQUITY_NOTICE_RESULT, LendApplyBo.EquityInfo.class);
        LendApplyBo.EquityInfo equityInfo = equityService.getEquityNotice(processContext.getRequestParam().getInput().getBizSerial());
        // 判断是否使用权益
        if (equityNotice.isEmpty() && equityInfo == null) {
            return false;
        }
        equityInfo = equityNotice.orElse(equityInfo);
        // 权益使用处理
        equityService.equityNoticeProcess(equityInfo, lendApplyBo, context.getInput());
        return lendApplyBo.fetchEquityInfo().isHasUsedEquity();
    }

    @Override
    protected boolean releaseProcess(ProcessContext<LendApplyCommitContext> processContext, boolean timeout) {
        LendApplyCommitContext context = processContext.getRequestParam();
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 1. 记录 hold 扩展信息
        LendApplyBo.OrderHoldInfo orderHoldInfo = lendApplyBo.fetchOrderHoldInfo();
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        if (timeout || orderHoldInfo.isHoldReleased()) {
            Map<String, Object> extFieldMap = lendApplyBo.getExtField();
            // 设置权益hold时间段
            equityInfo.setEquityHoldStartTime(orderHoldInfo.getHoldStartTime());
            equityInfo.setEquityHoldEndTime(new Date());
            extFieldMap.put(LendExtFieldEnum.EQUITY_HOLD_END_CALL.getKey(), DateUtil.convert2Str(equityInfo.getEquityHoldEndTime(), PATTERN_ALL));
            facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(lendApplyBo.getParentBizSerial(), extFieldMap);
            // 2. 记录当前订单状态
            orderHoldInfo.setCurrentApplyStatus(LendApplyStatus.lending);
            // 3. 发送权益hold结束消息
            LeEventSdkEnum eventEnum;
            if (EquitySystemRpcService.isFeePackageProduct(equityInfo.getExposeEquityProductClass())) {
                eventEnum = EQUITY_HOLD_END;
            } else {
                eventEnum = VIPSHIP_HOLD_END;
            }
            eventProducer.send(eventEnum.getCode(), equityInfo.getEquityHoldEndTime().getTime(), context.getInput().getUid(), buildHoldEndMsg(context));
            return true;
        }
        if (equityInfo.isHasUsedEquity()) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.HAS_USED_EQUITY_RELEASE, Boolean.TRUE);
        }
        return false;
    }

}
