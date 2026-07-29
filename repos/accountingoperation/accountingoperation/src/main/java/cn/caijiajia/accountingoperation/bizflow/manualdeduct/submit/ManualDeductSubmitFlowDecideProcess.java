package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ApiChannelEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 提交流程分支
 * @author: moruihai
 * @create: 2021-08-03 10:41
 **/

@Service("manualDeductSubmitFlowDecideProcess")
@Slf4j
public class ManualDeductSubmitFlowDecideProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {

        manualDeductContext.setUid(manualDeductContext.getSubmitReq().getUid());
        corePreFileValue(manualDeductContext);
        boolean includeMeuTuan = manualDeductContext.getOrdersInfoList().stream().allMatch(item -> ApiChannelEnum.MEITUAN.name().equals(item.getChannel()));
        boolean includeTCJR = manualDeductContext.getOrdersInfoList().stream().allMatch(item -> ApiChannelEnum.TCJR.name().equals(item.getChannel()));
        // 分期信息
        List<OrdersInfo> ordersInfoList = manualDeductContext.getOrdersInfoList();
        // 提交的分期中是否含非逾期的分期
        boolean isSettle = isSettle(ordersInfoList, manualDeductContext);

        if(includeMeuTuan){
            return createSuccessProcessFlag(processContext, AccountingoperationConstants.PROCESSID,AccountingoperationConstants.PROCESSID_P004);
        }
        if(includeTCJR){
            return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSID,AccountingoperationConstants.PROCESSID_P005);
        }
        // 标签是逾期查询，且提交的分期中不包含非逾期的分期
        if(DeductTagEnum.O.name().equals(manualDeductContext.getSubmitReq().getDeductTag()) && !isSettle){
            return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSID,AccountingoperationConstants.PROCESSID_P006);
        }
        // 标签是结清查询，或者分期中包含非逾期的分期
        if(DeductTagEnum.A.name().equals(manualDeductContext.getSubmitReq().getDeductTag()) || isSettle){
            return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSID,AccountingoperationConstants.PROCESSID_P007);
        }
        return createErrorProcessResult("未知流程节点");
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitFlowDecideProcess;
    }

    /**
     * 前置赋值
     * @param manualDeductContext
     */
    private void corePreFileValue(ManualDeductContext manualDeductContext){
        List<String> orderNoList = manualDeductContext.getSubmitReq().getTrailOrderInfoList().stream()
                .map(TrailOrderInfo::getOrderNo).distinct().collect(Collectors.toList());
        manualDeductContext.setOrderNoList(orderNoList);
        manualDeductContext.setRequestOrderInfoList(manualDeductContext.getSubmitReq().getTrailOrderInfoList());
        manualDeductContext.setSceneCode(ManualDeductCommonService.convertSceneCode(manualDeductContext.getSubmitReq().getIsRequired()));
        manualDeductContext.setTrailDate(new Date());
        manualDeductContext.setDeductNo(StringUtils.isBlank(manualDeductContext.getDeductNo())?UUID.randomUUID().toString() : manualDeductContext.getDeductNo());
        manualDeductContext.setBatchNo(StringUtils.isBlank(manualDeductContext.getBatchNo())?manualDeductContext.getDeductNo() : manualDeductContext.getBatchNo());

    }

    /**
     * 提交的分期中是否含非逾期的分期
     * @param ordersInfoList
     * @param manualDeductContext
     * @return
     */
    private boolean isSettle(List<OrdersInfo> ordersInfoList, ManualDeductContext manualDeductContext){
        List<TrailOrderInfo> trailOrderInfoList = manualDeductContext.getSubmitReq().getTrailOrderInfoList();
        // 页面提交的分期信息
        List<String> stagePlanNoCollect = trailOrderInfoList.stream().map(TrailOrderInfo::getStagePlanNo).distinct().collect(Collectors.toList());

        for (OrdersInfo ordersInfo: ordersInfoList) {
            Optional<OrdersInfo.PlanInfo> first = ordersInfo.getPlanInfoList().stream()
                    .filter(planInfo -> stagePlanNoCollect.contains(planInfo.getStagePlanNo()))
                    .filter(planInfo -> DateUtil.compareDate(planInfo.getRepaymentDate(), new Date()) > 0)
                    .findFirst();
            if(first.isPresent()){
                log.info("提交的分期中含非逾期的分期");
                return true;
            }
        }
        log.info("提交的分期中没有含非逾期的分期");
        return false;
    }


}
