package cn.caijiajia.accountingoperation.bizflow.manualdeduct.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductTrailService;
import cn.caijiajia.accountingoperation.bo.trail.TrailCommonReq;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailPlanInfoBo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.ProductConfigService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 查询逾期试算
 * @author: moruihai
 * @create: 2021-08-03 11:09
 **/

@Service("manualDeductQueryOverDueTrailProcess")
@Slf4j
public class ManualDeductQueryOverDueTrailProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {
    @Autowired
    private ManualDeductTrailService manualDeductTrailService;
    @Autowired
    private ProductConfigService productConfigService;
    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        List<TrailOrderInfo> trailOrderInfos = manualDeductContext.getRequestOrderInfoList();
        List<TrailOrderInfo> trailOrderInfosNew= filterPayOffOrderInfo(manualDeductContext, trailOrderInfos);
        // 逾期查询试算时，试算不需要逾期、非逾期拆分试算
        TrailCommonReq trailCommonReq = manualDeductCommonService.convertTrailCommonReq(manualDeductContext);
        // 是否包含灵活还款
        boolean containsFreeRepay = isContainsFreeRepay(manualDeductContext);

        Integer submitRepayAmount = null;
        if (containsFreeRepay) {
            // 临时兼容，包含灵活还款订单时，按指定分期金额byAmount提交试算
            submitRepayAmount = trailOrderInfos.stream()
                    .mapToInt(e -> manualDeductContext.getPlanInfoMap().get(e.getStagePlanNo()).getLeftAmount()).sum();
        }
        List<TrailPlanInfoBo> trialResultInfos = manualDeductTrailService
                .callFeecalculatorTrail(trailCommonReq, trailOrderInfosNew, submitRepayAmount);
        if (containsFreeRepay) {
            // 包含灵活还款订单时，按请求过滤响应分期
            List<String> requestPlanNos = trailOrderInfos.stream().map(TrailOrderInfo::getStagePlanNo).collect(Collectors.toList());
            trialResultInfos = trialResultInfos.stream()
                    .filter(e -> requestPlanNos.contains(e.getStagePlanNo())).collect(Collectors.toList());
        }
        manualDeductContext.setTrailPlanInfoBos(trialResultInfos);
        manualDeductContext.setAcutalOrderInfoList(trailOrderInfosNew);
        return createSuccessProcessResult();
    }

    private boolean isContainsFreeRepay(ManualDeductContext manualDeductContext) {
        List<TrailOrderInfo> freeRepayOrders = manualDeductContext.getRequestOrderInfoList().stream().filter(e -> {
            OrdersInfo ordersInfo = manualDeductContext.getOrdersInfoMap().get(e.getOrderNo());
            return productConfigService.isFreeRepayProduct(ordersInfo.getProductCd());
        }).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(freeRepayOrders);
    }

    /**
     * 灵活还款产品试算时，feecalculator会返回所有分期计划，展示时需过滤未选择分期
     * @param manualDeductContext
     * @param trailPlanInfoBos
     * @return
     */
    private List<TrailPlanInfoBo> resultFilter(ManualDeductContext manualDeductContext, List<TrailPlanInfoBo> trailPlanInfoBos) {
        Map<String, TrailOrderInfo> requestPlanInfoMap = manualDeductContext.getRequestOrderInfoList().stream().collect(Collectors.toMap(TrailOrderInfo::getStagePlanNo, e -> e));
        List<TrailOrderInfo> freeRepayOrders = manualDeductContext.getRequestOrderInfoList().stream().filter(e -> {
            OrdersInfo ordersInfo = manualDeductContext.getOrdersInfoMap().get(e.getOrderNo());
            return productConfigService.isFreeRepayProduct(ordersInfo.getProductCd());
        }).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(freeRepayOrders)) {
            trailPlanInfoBos = trailPlanInfoBos.stream().filter(e -> {
                TrailOrderInfo trailOrderInfo = requestPlanInfoMap.get(e.getStagePlanNo());
                return trailOrderInfo != null;
            }).collect(Collectors.toList());
        }
        return trailPlanInfoBos;
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductQueryOverDueTrailProcess;
    }
}
