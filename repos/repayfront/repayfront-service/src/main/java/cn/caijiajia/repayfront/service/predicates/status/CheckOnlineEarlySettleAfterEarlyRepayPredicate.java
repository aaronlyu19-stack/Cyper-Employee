package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.client.delegate.TradeOrderFeignDelegator;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.DateUtil;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * @description: 线上- 提前还当前后订单结清
 * @author: wuqingwu
 * @create: 2024/07/15 15:33
 */
@Slf4j
@Component
public class CheckOnlineEarlySettleAfterEarlyRepayPredicate implements Predicate<RepayOrderBo> {

    @Autowired
    private TradeOrderFeignDelegator tradeOrderFeignDelegator;
    @Autowired
    private Configs configs;
    /**
     * 处理还款订单的逻辑。
     *
     * @param repayOrderBo 还款订单对象，包含还款规则和还款计划等信息。
     * @return 返回一个布尔值，如果处理成功则返回true。
     * 如果传入的还款订单对象或其相关规则和计划为空，则直接返回true。
     * 否则，会根据订单的还款规则和计划执行相关的逻辑检查。
     */
    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        if (repayOrderBo == null || repayOrderBo.getRepayRule() == null || CollectionUtils.isEmpty(repayOrderBo.getRepayPlanBoList())) {
            return true;
        }
        //开关未打开。不进行校验
        if(!Constants.OPEN.equals(configs.getNewCheckAccountConf())){
            return true;
        }
        final RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        // 订单提前还款后不支持提前结清
        if (BooleanUtils.isTrue(repayOrderBo.isEarlyClearRepay()) &&
                // 人工&线下还款-提前还款后订单结清配置
                BooleanUtils.isTrue(repayRuleBo.isEarlySettleAfterEarlyRepay())) {
            final boolean checkOrderEarlyRepay = this.checkOrderEarlyRepay(repayOrderBo.getUid(), repayOrderBo.getOrderNo());
            log.info("{} checkOrderEarlyRepay result is {}", repayOrderBo.getOrderNo(), checkOrderEarlyRepay);
            if (BooleanUtils.isTrue(checkOrderEarlyRepay)) {
                throw new RepayFrontBizException(ErrorResponseConstants.EARLY_SETTLE_AFTER_EARLY_REPAY_NOT_SUPPORT);
            }
        }
        return true;
    }

    /**
     * 检查订单是否可以提前还款。
     * 通过调用远程服务查询订单的分期计划，判断当前是否有需要还款的分期，以及是否满足提前还款的条件。
     *
     * @param uid     用户标识。
     * @param orderNo 订单号。
     * @return 如果可以提前还款返回true，否则返回false。
     */
    private boolean checkOrderEarlyRepay(String uid, String orderNo) {
        // 查询分期计划列表
        StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                .uid(uid)
                .orderNoList(Lists.newArrayList(orderNo))
                .fetchPendingPlan(false)
                .allowLooseData(true)
                .build();
        List<StagePlanDom> stagePlanList = tradeOrderFeignDelegator.queryStagePlan(stagePlanQueryReq);
        if (CollectionUtils.isNotEmpty(stagePlanList)) {
            // 订单下应还款日在当天之后的最小期数的分期，不包含最后一期（最后一期若发生部分还款后再次还款不属于提前还款后的订单结清）
            return stagePlanList.stream()
                    .filter(stagePlanDom -> DateUtil.getStartDateTimeOfDay(DateUtil.getNowDate()).compareTo(stagePlanDom.getRepayDate()) < 0)
                    .filter(stagePlanDom -> stagePlanDom.getCurrStage() < stagePlanDom.getTotalStage())
                    .min(Comparator.comparing(StagePlanDom::getCurrStage))
                    .map(stagePlanDom -> !stagePlanDom.getAmount().equals(stagePlanDom.getLeftAmount()))
                    .orElse(false);
        }
        return false;
    }
}
