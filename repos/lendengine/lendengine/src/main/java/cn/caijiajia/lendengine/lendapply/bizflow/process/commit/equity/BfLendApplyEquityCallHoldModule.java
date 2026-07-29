package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;

import cn.caijiajia.bizevent.service.EventProducer;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.constant.LeEventSdkEnum;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.process.base.BfLendApplyLendHoldCommonModule;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.dolend.constants.BizDecisionDoLendElementEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.Map;

import static cn.caijiajia.lendengine.common.util.DateUtil.PATTERN_ALL;
import static cn.caijiajia.lendengine.constant.LeEventSdkEnum.*;


/**
 * 权益hold
 *
 * @author 付晓飞
 * @date 2025/7/17 15:16
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_EQUITY_CALL_HOLD)
public class BfLendApplyEquityCallHoldModule extends BfLendApplyLendHoldCommonModule {

    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;

    @Autowired
    private EventProducer eventProducer;

    @Override
    protected OrderHoldTypeEnum orderHoldType() {
        return OrderHoldTypeEnum.EQUITY_HOLD;
    }

    @Override
    protected Pair<Boolean, Long> getNeedHoldAndHoldEndTime(ProcessContext<LendApplyCommitContext> processContext) {
        String holdend = null;
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.HAS_USED_EQUITY_RELEASE);
        try {
            // 解析策略结果，处理返回
            boolean hold = BizFlowContextUtils.getFactBoolean(processContext, BizDecisionDoLendElementEnum.DECISION_RESULT_EQUITY_HOLD).orElse(Boolean.FALSE);
            holdend = BizFlowContextUtils.getFactString(processContext, BizDecisionDoLendElementEnum.DECISION_RESULT_HOLD_END_TIME).orElse(null);
            log.info("权益hold策略结果：{} - {}，流水号：{}", hold, holdend, processContext.getBizSerial());
            if (hold && StringUtils.isNotBlank(holdend)) {
                return Pair.of(true, DateUtil.convert2Date(holdend, DateUtil.PATTERN_ALL).getTime());
            }
            return Pair.of(false, null);
        } catch (Exception e) {
            String finalHoldEnd = holdend;
            LELog.warn(log, e, () -> LogPayLoad.of("获取权益hold结果异常", processContext.getBizSerial(), finalHoldEnd));
            return Pair.of(false, null);
        }
    }

    @Override
    protected void orderHoldProcess(LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.OrderHoldInfo orderHoldInfo = lendApplyBo.fetchOrderHoldInfo();
        // 1. 修改订单状态，执行 hold，
        facadeLendApplySpecialRepository.saveEquityCallHold(context.getInput());
        orderHoldInfo.setCurrentApplyStatus(LendApplyStatus.equityHold);
        // 2. 记录 hold 扩展信息
        Map<String, Object> extFieldMap = lendApplyBo.getExtField();
        extFieldMap.put(LendExtFieldEnum.EQUITY_HOLD_START_CALL.getKey(), DateUtil.convert2Str(orderHoldInfo.getHoldStartTime(), PATTERN_ALL));
        extFieldMap.put(LendExtFieldEnum.EQUITY_HOLD_END_CALL.getKey(), DateUtil.convert2Str(orderHoldInfo.getHoldEndTime(), PATTERN_ALL));
        String holdType = (String) extFieldMap.get(LendExtFieldEnum.HOLD_TYPE.getKey());
        String equityHoldCallCode = OrderHoldTypeEnum.EQUITY_HOLD.getCode();
        if (StringUtils.isBlank(holdType)) {
            holdType = equityHoldCallCode;
        } else if (!StringUtils.contains(holdType, equityHoldCallCode)) {
            holdType = holdType + "," + equityHoldCallCode;
        }
        extFieldMap.put(LendExtFieldEnum.HOLD_TYPE.getKey(), holdType);
        facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(lendApplyBo.fetchLendRecordDataBo().getBizSerial(), extFieldMap);
        // 3. 记录当前订单状态
        orderHoldInfo.setCurrentApplyStatus(LendApplyStatus.equityHold);
        // 4. 发送权益hold开始消息
        LeEventSdkEnum eventEnum;
        if (EquitySystemRpcService.isFeePackageProduct(lendApplyBo.fetchEquityInfo().getExposeEquityProductClass())) {
            eventEnum = EQUITY_HOLD_START;
        } else {
            eventEnum = VIPSHIP_HOLD_START;
        }
        eventProducer.send(eventEnum.getCode(), (new Date()).getTime(), context.getInput().getUid(), buildHoldStartMsg(context));
    }

}
