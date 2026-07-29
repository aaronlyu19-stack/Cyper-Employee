package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.feecalculator.common.bo.AdjustPlanInfoBo;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderReq;
import cn.caijiajia.feecalculator.common.req.repay.IncomeTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RefundTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepayTrialReq;
import cn.caijiajia.feecalculator.common.req.repay.RepaymentTrialReq;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import cn.caijiajia.feecalculator.common.resp.repay.IncomeTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RefundTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepayTrialResp;
import cn.caijiajia.feecalculator.common.resp.repay.RepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v2.req.repay.IncomeTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RefundTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.req.repay.RepaymentTrialReqV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.IncomeTrialRespV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RefundTrialRespV2;
import cn.caijiajia.feecalculator.common.v2.resp.repay.RepaymentTrialRespV2;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.rpc.feign.AdjustOrderFeignClient;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClient;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV2;
import cn.caijiajia.feecalculator.rpc.feign.RepayTrialFeignClientV3;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.wrapper.OrderAdjustWrapper;
import cn.caijiajia.repayengine.domain.StagePlanBO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * feecalculator client
 */
@Service
public class FeecalculatorClient {

    @Autowired
    private RepayTrialFeignClient repayTrialFeignClient;

    @Autowired
    private RepayTrialFeignClientV2 repayTrialFeignClientV2;

    @Autowired
    private RepayTrialFeignClientV3 repayTrialFeignClientV3;

    @Autowired
    private AdjustOrderFeignClient adjustOrderFeignClient;


    /**
     * 还款试算(不支持提前结清的历史版本)
     */
    @Deprecated
    public RepayTrialResp repayTrial(RepayTrialReq repayTrialReq) {
        return repayTrialFeignClient.getLendTrial(repayTrialReq);
    }

    /**
     * 还款试算 v1.0 接口
     */
    @Deprecated
    public RepaymentTrialResp repayAllocateTrial(RepaymentTrialReq request) {
        return repayTrialFeignClient.repaymentTrial(request);
    }

    /**
     * 入账试算 v1.0 接口
     */
    @Deprecated
    public IncomeTrialResp repayIncomeTrial(IncomeTrialReq request) {
        return repayTrialFeignClient.incomeTrial(request);
    }

    /**
     * 返现试算 v1.0 接口
     */
    @Deprecated
    public RefundTrialResp refundTrial(RefundTrialReq request) {
        return repayTrialFeignClient.refundTrial(request);
    }


    /**
     * 还款试算 v2.0 接口
     */
    @Deprecated
    public RepaymentTrialRespV2 repayTrialV2(RepaymentTrialReqV2 repaymentTrialReq) {
        return repayTrialFeignClientV2.repaymentTrial(repaymentTrialReq);
    }

    /**
     * 入账试算 v2.0 接口
     */
    @Deprecated
    public IncomeTrialRespV2 incomeTrialV2(IncomeTrialReqV2 incomeTrialReq) {
        return repayTrialFeignClientV2.incomeTrial(incomeTrialReq);
    }

    /**
     * 返现试算 v2.0 接口
     */
    public RefundTrialRespV2 refundTrialV2(RefundTrialReqV2 refundTrialReq) {
        return repayTrialFeignClientV2.refundTrial(refundTrialReq);
    }


    /**
     * 还款试算与入账试算整合接口 v3.0 接口 分期制
     */
    public RepaymentTrialRespV3 repayTrial4StageV3(RepaymentTrialReqV3 repaymentTrialReq) {
        return repayTrialFeignClientV3.repayTrial(repaymentTrialReq);
    }


    /**
     * 还款试算与入账试算整合接口 v3.0 接口 账期制
     */
    public BillRepaymentTrialResp repayTrial4BillV3(BillRepaymentTrialReq billRepaymentTrialReq) {
        return repayTrialFeignClientV3.billRepayTrial(billRepaymentTrialReq);
    }


    /**
     * 调账试算(多分期)-根据还款总金额反向调整分期信息的场景
     *
     * @param repayAmount   还款总金额
     * @param stagePlanList 分期明细列表
     * @param componentList 待调整科目成分
     */
    public List<OrderAdjustWrapper> adjustStagePlans(Integer repayAmount,
                                                     List<StagePlanBO> stagePlanList,
                                                     List<ComponentsEnum> componentList) {
        AdjustOrderReq request = buildAdjustOrderReq(repayAmount, stagePlanList, componentList);
        AdjustOrderCalculateResp response = adjustOrderFeignClient.adjustOrderByTotalAmount(request);
        if (response == null || CollectionUtils.isEmpty(response.getPlanInfos())) {
            return null;
        }
        return convertOrderAdjustWrapper(response);
    }


    /**
     * 构造调账试算请求对象
     *
     * @param repayAmount   调账总金额，目标金额，以分为单位
     * @param stagePlanList 分期列表
     * @param componentList 待调整科目成分
     */
    private AdjustOrderReq buildAdjustOrderReq(Integer repayAmount,
                                               List<StagePlanBO> stagePlanList,
                                               List<ComponentsEnum> componentList) {
        AdjustOrderReq request = new AdjustOrderReq();
        List<AdjustPlanInfoBo> adjustPlanInfoList = Lists.newArrayList();
        request.setOrderTotalAmount(repayAmount);
        request.setComponents(componentList);
        stagePlanList.stream().forEach(item -> {
                    request.setOrderNo(item.getOrderNo());
                    AdjustPlanInfoBo adjustPlanInfoBo = new AdjustPlanInfoBo();
                    buildAdjustPlanInfoFromStagePlanBo(item, adjustPlanInfoBo);
                    adjustPlanInfoList.add(adjustPlanInfoBo);
                }
        );
        request.setPlanInfos(adjustPlanInfoList);
        return request;
    }

    private void buildAdjustPlanInfoFromStagePlanBo(StagePlanBO item, AdjustPlanInfoBo adjustPlanInfoBo) {
        adjustPlanInfoBo.setStagePlanNo(item.getStagePlanNo());
        adjustPlanInfoBo.setRepaymentDate(item.getRepaymentDate());
        adjustPlanInfoBo.setAmount(item.getLeftAmount());
        adjustPlanInfoBo.setPrincipal(item.getLeftPrincipal());
        adjustPlanInfoBo.setFee(item.getLeftFee());
        adjustPlanInfoBo.setInterest(item.getLeftInterest());
        adjustPlanInfoBo.setLateFee(item.getLeftLateFee());
        adjustPlanInfoBo.setWarrantyFee(item.getLeftWarrantyFee());
    }

    /**
     * 构造订单调整详情
     *
     * @param adjustOrderCalculateResp 调账试算接口返回对象
     */
    private List<OrderAdjustWrapper> convertOrderAdjustWrapper(AdjustOrderCalculateResp adjustOrderCalculateResp) {
        List<OrderAdjustWrapper> orderAdjustWrapperList = Lists.newArrayList();

        if (CollectionUtils.isEmpty(adjustOrderCalculateResp.getPlanInfos())) {
            return orderAdjustWrapperList;
        }
        adjustOrderCalculateResp.getPlanInfos().stream().forEach(stagePlanInfo -> {
            //构造当前分期需要调整的科目明细
            List<OrderAdjustWrapper.AdjustComponent> componentList = stagePlanInfo.getAdjustComponentDetails().stream().map(item ->
                    buildAdjustComponent(item)).collect(Collectors.toList());
            //构造订单明细(订单-分期:一对一关系)
            OrderAdjustWrapper orderAdjustWrapper = OrderAdjustWrapper
                    .builder()
                    .stageOrderNo(adjustOrderCalculateResp.getOrderNo())
                    .stagePlanNo(stagePlanInfo.getStagePlanNo())
                    .acctAdjustDetailList(componentList)
                    .build();
            orderAdjustWrapperList.add(orderAdjustWrapper);
        });
        return orderAdjustWrapperList;
    }

    private OrderAdjustWrapper.AdjustComponent buildAdjustComponent(cn.caijiajia.feecalculator.common.req.adjust.order.AdjustComponentDetail item) {
        return OrderAdjustWrapper.AdjustComponent.builder()
                .direction(item.getDirection())
                .components(item.getComponents())
                .adjustAmount(item.getAmount())
                .build();
    }


}
