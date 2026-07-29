package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.equity;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.common.util.DateUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.EquityConf;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.repository.FacadeLendApplySpecialRepository;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendenginelog.LendEngineLogSupport;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizActionEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.lendengine.common.util.DateUtil.PATTERN_ALL;

/**
 * 权益 hold 订单执行节点
 * 1. 接收和处理权益通知结果
 * 2. 判断是否需要 hold
 * 3. 如果需要 hold，进行相关的数据操作：修改订单状态 init(权益hold账)，执行 hold，记录 hold 日志 和 订单扩展信息
 *
 * @author 付晓飞
 * @date 2025/6/6 15:10
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_EQUITY_HOLD)
public class BfLendApplyLendEquityHoldModule extends AbstractLendApplyCommitBizFlowService {

    /**
     * hold 状态描述
     */
    private final String holdStatusDesc = "权益hold账";
    @Autowired
    private Configs configs;
    @Autowired
    private FacadeLendApplySpecialRepository facadeLendApplySpecialRepository;
    @Autowired
    private LendEngineLogSupport lendEngineLogSupport;
    @Autowired
    private BfLendApplyLendEquityHoldModule proxy;

    @Autowired
    private EquityService equityService;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        // 1. 获取通知结果并处理
        Optional<LendApplyBo.EquityInfo> equityNotice = BizFlowContextUtils.getFactObj(processContext, BizFlowFactEnum.EQUITY_NOTICE_RESULT, LendApplyBo.EquityInfo.class);
        LendApplyBo.EquityInfo equityInfo = equityNotice.orElse(equityService.getEquityNotice(processContext.getRequestParam().getInput().getBizSerial()));
        equityService.equityNoticeProcess(equityInfo, lendApplyBo, context.getInput());
        // 2. 判断是否需要 hold
        boolean needHold = isNeedHold(lendApplyBo, context.getInput().getUid());
        if (!needHold) {
            // hold 结束处理，记录 hold 结束日志
            proxy.equityHoldEndProcess(lendApplyBo);
            return createSuccessProcessResult();
        }
        // 3. 当前状态为hold，不需要处理，继续暂停
        if (lendApplyBo.fetchEquityInfo().isEquityHolding()) {
            return createPausedProcessResult(holdStatusDesc);
        }
        // 4. 如果需要 hold，修改订单状态，执行 hold，记录 hold 日志 和 订单扩展信息
        proxy.equityHoldProcess(lendApplyBo);
        return createPausedProcessResult(holdStatusDesc);
    }

    /**
     * 判断是否需要 hold
     * hold  条件：
     * 1. 未勾选权益，且可以使用权益
     * 2. 当前时间 - 订单生成时间 < (hold时间+延时时间)
     * 3. 开启 权益 hold 开关
     * 4. 已经进行了权益通知
     *
     * @param lendApplyBo 借款信息
     * @param uid       用户uid
     * @return true 需要hold，false 不需要hold
     */
    private boolean isNeedHold(LendApplyBo lendApplyBo, String uid) {
        //api场景不需要hold单
        if(LendSourceService.isApi(lendApplyBo.getLendSource())){
            return false;
        }
        // 1. 获取当前订单权益属性
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        // 已经进行了权益通知，不需要 hold
        if (equityInfo.isEquityNotice()) {
            return false;
        }
        // 2. 判断条件 （未勾选权益，且可以使用权益）
        boolean holdFlag = !equityInfo.isHasUsedEquity() && equityInfo.isCanUseEquity();
        if (!holdFlag) {
            return false;
        }
        // 3. 判断条件 （开启hold开关）
        EquityConf equityHoldConf = equityService.getEquityConf(lendApplyBo.fetchLendRecordDataBo().getBank(), uid, equityInfo.getExposeEquityProductClass());
        if (equityHoldConf == null || !BooleanUtils.isTrue(equityHoldConf.getIsHold())) {
            return false;
        }
        // 4. 判断条件 （当前时间 - 订单生成时间 < (hold时间+延时时间)）
        long intervalSecond = (System.currentTimeMillis() - lendApplyBo.getTime().getApplyTime().getTime()) / 1000;
        return intervalSecond < equityHoldConf.getHoldSecond() + equityHoldConf.getLendDelaySecond();
    }

    /**
     * hold 处理
     * 修改订单状态，执行 hold，记录 hold 日志 和 订单扩展信息
     *
     * @param lendApplyBo 借款信息
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void equityHoldProcess(LendApplyBo lendApplyBo) {
        // 1. 修改订单状态，执行 hold，
        lendApplyBo.fetchEquityInfo().setEquityHolding(true);
        LendApply lendApply = buildLendApplyForUpdate(lendApplyBo);
        facadeLendApplySpecialRepository.updateLendApplyAfterCreateOrder(lendApply);

        // 2. 记录 hold 日志
        if (lendApplyBo.fetchTime().getEquityHoldBeginTime() == null) {
            lendEngineLogSupport.saveForEquityHold(lendApplyBo.getLendApplyNo(), LogBizActionEnum.EQUITY_HOLD);
            lendApplyBo.fetchTime().setEquityHoldBeginTime(new Date());
        }

        // 3. 记录 hold 扩展信息
        Map<String, Object> extFieldMap = lendApplyBo.getExtField();
        extFieldMap.put(LendExtFieldEnum.EQUITY_HOLD_START.getKey(), DateUtil.convert2Str(lendApplyBo.fetchTime().getEquityHoldBeginTime(), PATTERN_ALL));
        extFieldMap.put(LendExtFieldEnum.HOLD_TYPE.getKey(), OrderHoldTypeEnum.EQUITY_COUNT_DOWN_HOLD.getCode());
        facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(lendApplyBo.fetchLendRecordDataBo().getBizSerial(), extFieldMap);
    }

    /**
     * hold 后置处理
     *
     * @param lendApplyBo 借款信息
     */
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void equityHoldEndProcess(LendApplyBo lendApplyBo) {
        // 判断当前是否正在执行权益hold
        boolean equityHolding = lendApplyBo.fetchEquityInfo().isEquityHolding();
        if (equityHolding) {
            // 1. 如果当前订单正在执行 hold，则打印hold结束日志
            lendEngineLogSupport.saveForEquityHold(lendApplyBo.getLendApplyNo(), LogBizActionEnum.EQUITY_HOLD_END);

            // 2. 记录 hold 扩展信息
            Map<String, Object> extFieldMap = lendApplyBo.getExtField();
            extFieldMap.put(LendExtFieldEnum.EQUITY_HOLD_END.getKey(), DateUtil.convert2Str(new Date(), PATTERN_ALL));
            facadeLendApplySpecialRepository.updateLendApplyExtensionBySerial(lendApplyBo.getParentBizSerial(), extFieldMap);
            // 3. 修改状态为非holding
            lendApplyBo.fetchEquityInfo().setEquityHolding(false);
        }
    }

    /**
     * 构建LendApply对象
     *
     * @param lendApplyBo 借款信息
     * @return LendApply  订单信息
     */
    private LendApply buildLendApplyForUpdate(LendApplyBo lendApplyBo) {
        LendApply lendApply = new LendApply();
        lendApply.setLendApplyNo(lendApplyBo.getLendApplyNo());
        lendApply.setOrderNo(lendApplyBo.getStageOrderNo());
        lendApply.setStatusDesc(holdStatusDesc);
        return lendApply;
    }
}
