package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;

import cn.caijiajia.accountbalance.common.constant.LimitDeductTypeEnum;
import cn.caijiajia.accountbalance.common.util.BusinessTypeBindUtil;
import cn.caijiajia.accountingoperation.common.dto.RecoveryLimitSwitchDto;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayPlanDeductStatusService;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.RepayOffStatusEnum;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.common.resp.repay.ConfirmRepayPlanResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.pipeline.AbstractPipelineProcess;
import cn.caijiajia.loanutil.pipeline.PipelineExecStatus;
import cn.caijiajia.loanutil.pipeline.ProcessParameter;
import cn.caijiajia.loanutil.pipeline.ProcessResult;
import cn.caijiajia.riskaccountengine.common.constant.AccountOperationTypeEnum;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@Slf4j
public class OfflineIncomeRecoveryLimitProcess extends AbstractPipelineProcess {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private OfflineRepayPlanDeductStatusService offlineRepayPlanDeductStatusService;
    @Autowired
    private LoanFeignClient loanFeignClient;
    @Autowired
    private ChargeOffProcess chargeOffProcess;
    @Autowired
    private LoanFeignClientProxy loanFeignClientProxy;
    @Autowired
    private BusinessTypeBindUtil businessTypeBindUtil;

    public static final String H5_APPLY = "H5_APPLY";
    public static final String H5_MICROCREDIT = "H5_MICROCREDIT";

    @Override
    public ProcessResult process(ProcessParameter processParameter) {
        RecoveryLimitSwitchDto recoveryLimitSwitchDto = (RecoveryLimitSwitchDto)processParameter.getResultParam();
        if (recoveryLimitSwitchDto != null) {
            ConfirmRepayPlanResp confirmRepayPlanResp =recoveryLimitSwitchDto.getConfirmRepayPlanResp();
            if (recoveryLimitSwitchDto.getIgnoreLimit()) {
                preRecoveryLimitProcess(confirmRepayPlanResp);
            }
        }
        return ProcessResult.builder()
                .processExecStatus(PipelineExecStatus.DONE)
                .nextProcess(chargeOffProcess)
                .build();
    }

    private void preRecoveryLimitProcess(ConfirmRepayPlanResp confirmRepayPlanResp) {
        RepayOffStatusEnum offStatusEnum = confirmRepayPlanResp.getRepayStatus();
        if (offStatusEnum.equals(RepayOffStatusEnum.PARTIAL_REPAYING) || offStatusEnum.equals(RepayOffStatusEnum.PARTIAL_REPAID)
                || offStatusEnum.equals(RepayOffStatusEnum.REPAID)) {
            RepayDetailBo repayDetailBo = confirmRepayPlanResp.getRepayDetailBo();
            List<RepayDetailBo.RepayDetailPlan> detailPlans = repayDetailBo.getRepayDetailPlanList();
            //过滤掉入账不包含本金的分期
            List<RepayDetailBo.RepayDetailPlan> usedRepayDetails = detailPlans.stream()
                    .filter(d -> d.getPrinciple() != null && d.getPrinciple() > 0).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(usedRepayDetails)) {
                Map<String, List<RepayDetailBo.RepayDetailPlan>> map = usedRepayDetails.stream()
                        .collect(Collectors.groupingBy(RepayDetailBo.RepayDetailPlan::getOrderNo));
                //获取订单详情
                StageOrdersResp stageOrdersResp = getOrderInfos(new ArrayList<String>(map.keySet()), repayDetailBo.getUid());
                //恢复额度
                recoveryLimit(stageOrdersResp, map, confirmRepayPlanResp);
            }
        }
    }

    @Override
    public String getName() {
        return "OfflineIncomeRecoveryLimitProcess";
    }

    public StageOrdersResp getOrderInfos(List<String> orderNos,String uid) throws RuntimeException {
        //获取订单详情
        StageOrdersResp stageOrdersResp =loanFeignClientProxy.getOrdersInfo(uid,null,orderNos, null,true,null);
        if (stageOrdersResp == null || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            log.error("还款入账恢复额度获取订单详情失败！！{}",orderNos.toString());
            throw new RuntimeException("还款入账恢复额度获取订单详情失败！！");
        }
        return stageOrdersResp;
    }

    public void recoveryLimit(StageOrdersResp stageOrdersResp, Map<String, List<RepayDetailBo.RepayDetailPlan>> map,
                              ConfirmRepayPlanResp confirmRepayPlanResp) {
        Map<String, OrdersInfo> ordersMap = stageOrdersResp.getOrdersInfoList().stream().
                collect(Collectors.toMap(OrdersInfo::getOrderNo, ordersInfo -> ordersInfo));
        map.forEach((k,v)->{
            OrdersInfo orderInfo = ordersMap.get(k);
            String businessType = orderInfo.getBusinessType();
            if (!BusinessTypeEnum.TT_CASH.toString().equals(businessType) && !BusinessTypeEnum.TRAFFIC_TRANSFER.toString().equals(businessType)) {
                if (isH5APPLY(orderInfo.getChannel())) {
                    String transSerial = H5_MICROCREDIT + "-" + confirmRepayPlanResp.getRepayDetailBo().getIncomeDetail()
                            + "-" +orderInfo.getOrderNo();
                    repay(confirmRepayPlanResp,transSerial,orderInfo,H5_MICROCREDIT,v);
                } else {
                    String transSerial = orderInfo.getAccountNo() + "-" + confirmRepayPlanResp.getRepayDetailBo().getIncomeDetail()
                            + "-" + orderInfo.getOrderNo();
                    repay(confirmRepayPlanResp, transSerial, orderInfo, businessType, v);
                }
            }
        });
    }

    private void repay(ConfirmRepayPlanResp confirmRepayPlanResp, String transSerial, OrdersInfo orderInfo,
                       String businessType, List<RepayDetailBo.RepayDetailPlan> planInfos) {
        // 调用额度恢复接口时需要对 businessType 进行特殊处理。API_ASSET类型需要带上渠道参数。(拍拍贷问题修复)
        String heavyBusinessType = businessTypeBindUtil
                .bindHeavyBusinessType(businessType, orderInfo.getChannel());
        UpdateAvailableLimitReq updateAvailableLimitReq = UpdateAvailableLimitReq.builder()
                .uid(confirmRepayPlanResp.getRepayDetailBo().getUid())
                .transSerial(transSerial)
//                .businessType(businessType)    // 对 businessType 进行特殊处理
                .businessType(heavyBusinessType)
                .limitLockedId(orderInfo.getOrderNo())
                .amount(stageRepaidSum(planInfos))
                .event(AccountOperationTypeEnum.REPAY)
                .limitDeductType(LimitDeductTypeEnum.NORMAL)
                .build();
        creditAccountFeignClient.repay(updateAvailableLimitReq);
    }

    private int stageRepaidSum(List<RepayDetailBo.RepayDetailPlan> planNos){
        return planNos.stream()
                .map(RepayDetailBo.RepayDetailPlan::getPrinciple)
                .reduce(Integer::sum)
                .orElse(0);
    }

    public boolean isH5APPLY(String channel){
        return H5_APPLY.equals(channel);
    }
}
