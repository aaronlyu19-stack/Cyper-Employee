package cn.caijiajia.lendengine.lendapply.bizflow.process.base;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.OrderHoldTypeEnum;
import cn.caijiajia.lendengine.common.mq.LendOrderHoldMsg;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Date;

/**
 * 借款hold公共类
 *
 * @author 付晓飞
 * @date 2025/7/16 09:53
 */
public abstract class BfLendApplyLendHoldCommonModule  extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo.OrderHoldInfo orderHoldInfo = context.getLendApplyBo().fetchOrderHoldInfo();
        // 1. 获取是否 需要 hold 和 hold 结束时间
        Pair<Boolean, Long> needHoldAndHoldEndTime = getNeedHoldAndHoldEndTime(processContext);
        boolean needHold = BooleanUtils.isTrue(needHoldAndHoldEndTime.getLeft());
        long holdEndTime = needHoldAndHoldEndTime.getRight() == null ? 0L : needHoldAndHoldEndTime.getRight();
        // 2. 不需要，或者 当前时间 > hold结束时间，直接返回
        if (!needHold || System.currentTimeMillis() > holdEndTime) {
            orderHoldInfo.notHold(orderHoldType());
            return createSuccessProcessResult();
        }
        // 3. hold 处理
        orderHoldInfo.init(orderHoldType());
        orderHoldInfo.setHoldEndTime(new Date(holdEndTime));
        // 4. 记录上下文，并更新订单状态和描述
        orderHoldProcess(context);
        return createSuccessProcessResult();
    }

    /**
     * 创建hold开始消息
     *
     * @param context 上下文
     * @return hold开始消息
     */
    protected LendOrderHoldMsg buildHoldStartMsg(LendApplyCommitContext context) {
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
                .holdStatus("start")
                .holdEndTime(orderHoldInfo.getHoldEndTime())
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
     * 获取是否需要hold 和 hold结束时间
     *
     * @param processContext@return left: 是否需要hold right: hold结束时间
     */
    protected abstract Pair<Boolean, Long> getNeedHoldAndHoldEndTime(ProcessContext<LendApplyCommitContext> processContext);

    /**
     * 订单hold处理
     *
     * @param context   上下文
     */
    protected abstract void orderHoldProcess(LendApplyCommitContext context);

}
