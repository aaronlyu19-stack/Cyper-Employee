package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.constant.TrialTypeEnum;
import cn.caijiajia.feecalculator.common.util.BeanCopyUtil;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentOrderV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentStagePlanV3;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import org.apache.commons.collections4.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P10001")
public class RepayTrialBizFlowP10001Service extends BaseOrderRepayTrialBizFlowProcess {

    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        RepaymentTrialReqV3 repaymentTrialReqV3 = repayBizFlowContext.getRepaymentTrialReqV3();
        //参数校验
        checkParam(repaymentTrialReqV3);

        BizFlowRepaymentTrialBo repaymentTrialBo = getBizFlowRepaymentTrialBo(repaymentTrialReqV3);
        //还款时间转换为日期
        Date repayDay = new DateTime(repaymentTrialBo.getRepayDate()).withTimeAtStartOfDay().toDate();
        repaymentTrialBo.setRepayDate(repayDay);

        repayBizFlowContext.setRepaymentTrialBo(repaymentTrialBo);

        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return "P10001-参数转换";
    }

    private BizFlowRepaymentTrialBo getBizFlowRepaymentTrialBo(RepaymentTrialReqV3 repaymentTrialReqV3) {
        BizFlowRepaymentTrialBo repaymentTrialBo = BeanCopyUtil.depthCopy(repaymentTrialReqV3, BizFlowRepaymentTrialBo.class);

        Map<String, RepaymentOrderV3> orderV3Map = repaymentTrialReqV3.getOrderList()
                .stream()
                .collect(Collectors.toMap(RepaymentOrderV3::getOrderNo, Function.identity()));

        repaymentTrialBo.getOrderList().forEach(orderInfoBo -> {
            RepaymentOrderV3 orderV3 = orderV3Map.get(orderInfoBo.getOrderNo());
            List<String> repayStagePlanList = orderV3.getRepayStagePlanList()
                    .stream()
                    .map(RepaymentStagePlanV3::getStagePlanNo)
                    .collect(Collectors.toList());
            orderInfoBo.setRepayStagePlanNos(repayStagePlanList);
            orderInfoBo.setFundTag(orderV3.getFundTag());
            orderInfoBo.setBill(false);
        });

        return repaymentTrialBo;
    }

    private void checkParam(RepaymentTrialReqV3 repaymentTrialReqV3) {
        if(repaymentTrialReqV3.getTrialType() == TrialTypeEnum.BY_AMOUNT
                && repaymentTrialReqV3.getRepayAmount() == null
                && CollectionUtils.isEmpty(repaymentTrialReqV3.getTrialDeducts())) {
            throw new IllegalArgumentException("根据还款金额试算需传入还款金额或还款单");
        }

        if (CollectionUtils.isNotEmpty(repaymentTrialReqV3.getTrialDeducts())) {
            // 入账场景
            if (TrialTypeEnum.BY_ORDER == repaymentTrialReqV3.getTrialType()) {
                throw new IllegalArgumentException("入账场景不允许以BY_ORDER模式试算");
            }
        }
        // 增加还款分期不连续校验
        repaymentTrialReqV3.getOrderList().forEach(orderInfo->{
            List<Integer> repayStageNos = orderInfo.getRepayStagePlanList().stream().map(RepaymentStagePlanV3::getStageNo).collect(Collectors.toList());
            int minStage = repayStageNos.stream().min(Integer::compareTo).orElseThrow(CjjClientException::new);
            int maxStage = repayStageNos.stream().max(Integer::compareTo).orElseThrow(CjjClientException::new);
            if (maxStage - minStage + 1 != repayStageNos.size()) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_PLAN_NO_CONTINUOUS, String.format("order:%s，本次还款分期不连续，还款分期号:%s", orderInfo.getOrderNo(), repayStageNos));
            }
        });

        if (TrialSceneEnum.INCOME.name().equals(repaymentTrialReqV3.getTrialScene())) {
            if (CollectionUtils.isEmpty(repaymentTrialReqV3.getTrialDeducts())) {
                logMonitorService.logMonitor(LogMonitorKeyEnum.REPAY_INCOME_DEDUCT_BILL_DROP);
            }
        }
    }
}
