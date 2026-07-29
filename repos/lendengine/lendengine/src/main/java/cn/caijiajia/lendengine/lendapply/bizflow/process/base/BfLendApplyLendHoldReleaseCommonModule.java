package cn.caijiajia.lendengine.lendapply.bizflow.process.base;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.common.mq.LendOrderHoldMsg;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 借款hold公共类
 *
 * @author 付晓飞
 * @date 2025/7/16 09:53
 */
public abstract class BfLendApplyLendHoldReleaseCommonModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected LendengineProducer lendengineProducer;

    // 12小时毫秒数
    final long twelveHoursMillis = 12 * 60 * 60 * 1000L;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        // 1. 获取当前hold状态，不在hold，直接跳过，超时默认true
        LendApplyBo.OrderHoldInfo orderHoldInfo = context.getLendApplyBo().fetchOrderHoldInfo();
        boolean timeout = true;
        if (orderHoldInfo.getHoldEndTime() != null) {
            timeout = System.currentTimeMillis() >= orderHoldInfo.getHoldEndTime().getTime();
        }
        if (orderHoldInfo.isHoldReleased()) {
            if (orderHoldInfo.isHeld()) {
                releaseProcess(processContext, timeout);
            }
            return createSuccessProcessResult();
        }
        if (timeout) {
            releaseProcess(processContext, true);
            return createSuccessProcessResult();
        }
        // 2. 判断hold结束逻辑
        boolean canRelease = canRelease(processContext);
        // 3. 获取hold结束时间，判断是否可以跳过
        if (!canRelease) {
            // 推单hold使用bizflow自动拉起
            if (orderHoldType() != OrderHoldTypeEnum.PUSH_HOLD) {
                // 发送延时日志，延时时间为 Min(24小时，hold结束时间-当前时间)
                long delayMillis = Math.min(orderHoldInfo.getHoldEndTime().getTime() - System.currentTimeMillis(), twelveHoursMillis);
                lendengineProducer.sendBizFlowDelayPullMsg(processContext.getBizSerial(), processContext.getBizKey(), delayMillis);
            }
            // 不能释放
            return createPausedProcessResult(orderHoldType().getDesc() + "：借款hold中");
        }
        // 4. hold 结束处理：记录上下文；更新状态
        boolean release = releaseProcess(processContext, false);
        if (release) {
            // 5. 释放hold
            orderHoldInfo.release();
        }
        return createSuccessProcessResult();
    }
    /**
     * 创建hold开始消息
     *
     * @param context 上下文
     * @return hold开始消息
     */
    protected LendOrderHoldMsg buildHoldEndMsg(LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        LendApplyBo.OrderHoldInfo orderHoldInfo = lendApplyBo.fetchOrderHoldInfo();
        return LendOrderHoldMsg.builder()
                .uid(context.getInput().getUid())
                .bizSerial(lendApplyBo.getParentBizSerial())
                .orderNo(lendApplyBo.getStageOrderNo())
                .orderHoldScene(orderHoldType().name())
                .exposeEquityProductClass(equityInfo.getExposeEquityProductClass())
                .lastLendRecordBizSerial(lendApplyBo.getLendRecordDataBo().getBizSerial())
                .assetBank(lendApplyBo.fetchLendRecordDataBo().getBank())
                .assetProductId(lendApplyBo.fetchLendRecordDataBo().getAssetId())
                .usedEquity(equityInfo.isHasUsedEquity())
                .holdStartTime(orderHoldInfo.getHoldStartTime())
                .holdStatus("end")
                .holdEndTime(new Date())
                .lendStatus(orderHoldInfo.getCurrentApplyStatus() == null ? null : orderHoldInfo.getCurrentApplyStatus().name())
                .lendAmount(BizFlowFieldGetter.lendAmount(context.getInput(), lendApplyBo))
                .build();
    }
    /**
     * 获取订单hold场景
     *
     * @return hold场景
     */
    protected abstract OrderHoldTypeEnum orderHoldType();

    /**
     * 判断是否可以释放hold
     *
     * @param processContext  bizflow上下文
     * @return true - 可以释放hold; false - 不可以释放hold
     */
    protected abstract boolean canRelease(ProcessContext<LendApplyCommitContext> processContext);

    /**
     * 权益hold结束处理
     *
     * @param processContext   上下文
     * @return 是否释放hold
     */
    protected abstract boolean releaseProcess(ProcessContext<LendApplyCommitContext> processContext, boolean timeout);


}
