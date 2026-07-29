package cn.caijiajia.channelcore.difference.defaults.bizflow.process.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepayModeEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderPlanResp;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayCheckService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author wuxiaoxing
 * @date 2022/11/5 17:56
 */
@Slf4j
@Component("repaySubmitParamCheckProcess003")
public class RepaySubmitParamCheckProcess003 extends BaseChannelProcess {

    @Resource
    private IRepayPlanService repayPlanService;
    @Autowired
    private IRepayCheckService repayCheckService;
    @Resource
    private IRepayBasicService repayBasicService;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {

        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        String channel = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CHANNEL.getCode());

        //获取还款计划
        OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().serial(request.getThirdOrderNo()).channel(channel).build());
        List<Integer> stages = Lists.newArrayList();
        RepayModeEnum repayMode;
        if ("all".equals(request.getPeriodNos())) {
            repayMode = RepayModeEnum.PAYOFF;
            List<OrderPlanResp> orderPlanList = orderInfoResp.getPlans();
            Optional<OrderPlanResp> exceedPlanOption = orderPlanList
                    .stream()
                    .filter(plan -> ObjectUtils.notEqual("PAY_OFF", plan.getLendStatus())
                            && ObjectUtils.notEqual("M0", plan.getExceedStatus()))
                    .findAny();
            if (exceedPlanOption.isPresent()) {
                throw new ServiceException(ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getCode(),
                        ChannelBusinessErrorEnum.OVERDURE_REPAY_OFF_ERROR.getMsg());
            }
            stages = orderPlanList.stream()
                    .filter(plan -> "LENDING".equalsIgnoreCase(plan.getLendStatus()))
                    .map(OrderPlanResp::getStageNo)
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(stages)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(),
                        ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
            }

        }  else if(request.getPeriodNos().split(",").length>1) {
            repayMode = RepayModeEnum.MULTI;
            List<OrderPlanResp> notPayoffPlans = orderInfoResp.getPlans()
                    .stream()
                    .filter(planBean -> ObjectUtils.notEqual("PAY_OFF", planBean.getLendStatus()))
                    .sorted(Comparator.comparing(OrderPlanResp::getStageNo))
                    .collect(Collectors.toList());

            if (CollectionUtils.isEmpty(notPayoffPlans)) {
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(),
                        ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
            }
            List<String> notPayoffPlansNos = notPayoffPlans
                    .stream()
                    .map(plan -> plan.getStageNo() + "")
                    .collect(Collectors.toList());
            //提交的还款计划分割排序
            List<String> repayListRequest = Arrays.asList(request.getPeriodNos().split(","));
            List<String> repayStageNos = repayListRequest.stream()
                    .sorted(Comparator.comparing(Integer::valueOf))
                    .collect(Collectors.toList());
            //多期连续期数对比
            if(!repayStageNos.get(0).equals(notPayoffPlansNos.get(0))){
                throw new ServiceException(ChannelBusinessErrorEnum.SINGLE_REPAY_ORDER_ERROR.getCode(), ChannelBusinessErrorEnum.SINGLE_REPAY_ORDER_ERROR.getMsg());
            }
            if (!String.join(",", notPayoffPlansNos).contains(String.join(",", repayStageNos))) {
                throw new ServiceException(ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getCode(), ChannelBusinessErrorEnum.REPAY_LIST_ERROR.getMsg());
            }
            stages = repayStageNos.stream().map(Integer::parseInt).collect(Collectors.toList());
        }else {

            repayMode = RepayModeEnum.SINGLE;
            Integer repayTerm = Integer.parseInt(request.getPeriodNos());
            Optional<OrderPlanResp> optional = orderInfoResp.getPlans()
                    .stream()
                    .filter(planBean -> ObjectUtils.equals(repayTerm, planBean.getStageNo()) && ObjectUtils.notEqual("PAY_OFF", planBean.getLendStatus()))
                    .findAny();

            if (!optional.isPresent()) {
                throw new ServiceException(ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getCode(),
                        ChannelBusinessErrorEnum.NO_CAN_REPAY_PLAN.getMsg());
            }
            stages.add(repayTerm);
        }
        processContext.getRequestParam().setStages(stages);
        processContext.getFacts().put(BizFact.REPAY_MODE.getCode(), repayMode.name());
        // 还款校验
        LendOrder lendOrder = bizContext.getLendOrder();
        repayCheckService.repayCheck(channel, lendOrder.getOrderNo(), stages, null);
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        RepaySubmitRequest request = bizContext.getRepaySubmitRequest();
        String repayMode = FactsUtils.getFactsString(processContext.getFacts(), BizFact.REPAY_MODE.getCode());
        LendOrder lendOrder = bizContext.getLendOrder();
        final List<Integer> stages = processContext.getRequestParam().getStages();
        repayBasicService.logRepaySubmitError(request, lendOrder, stages, repayMode, e.getMessage());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "还款参数校验";
    }
}
