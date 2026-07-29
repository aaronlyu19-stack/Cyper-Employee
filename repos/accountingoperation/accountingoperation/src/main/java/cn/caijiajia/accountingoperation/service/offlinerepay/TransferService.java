package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.bo.offlinerepay.ConfirmRepayPlanBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayOrderInfoBo;
import cn.caijiajia.accountingoperation.bo.offlinerepay.TryRepayPlansBo;
import cn.caijiajia.accountingoperation.common.bo.OfflineRepayOrderInfoTotalBo;
import cn.caijiajia.accountingoperation.common.dto.CustomerDto;
import cn.caijiajia.accountingoperation.common.dto.StagePlanDto;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStageOderResp;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.util.BeanCopyUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loan.common.req.repay.LockPlanReq;
import cn.caijiajia.loan.common.resp.order.StageOrderResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Date:2019/1/15
 * Time:下午6:34
 *
 * @author:lilongsheng
 */
@Service
public class TransferService {

    public List<OfflineStagePlanResp> toOfflineStagePlanResp(StageOrdersResp rpcOrders) {
        List<OfflineStagePlanResp> offlineStagePlanResps = Lists.newArrayList();
        List<OrdersInfo> orderInfos = rpcOrders.getOrdersInfoList();
        if (CollectionUtils.isNotEmpty(orderInfos)) {
            for (OrdersInfo orderInfo : orderInfos) {
                List<OrdersInfo.PlanInfo> planInfoList = orderInfo.getPlanInfoList();
                if (CollectionUtils.isNotEmpty(planInfoList)) {
                    for (OrdersInfo.PlanInfo planInfo : planInfoList) {
                        OfflineStagePlanResp offlineStagePlanResp = new OfflineStagePlanResp();
                        BeanUtils.copyProperties(planInfo, offlineStagePlanResp);
                        offlineStagePlanResp.setStatus(planInfo.getLendStatus());
                        offlineStagePlanResp.setUid(orderInfo.getUid());
                        offlineStagePlanResp.setAccountNo(orderInfo.getAccountNo());
                        offlineStagePlanResp.setOrderNo(orderInfo.getOrderNo());
                        offlineStagePlanResp.setBankName(BankEnum.valueOf(orderInfo.getBank()).getBankName());
                        offlineStagePlanResp.setBank(orderInfo.getBank());
                        offlineStagePlanResp.setAssetId(orderInfo.getAssetId());
                        offlineStagePlanResps.add(offlineStagePlanResp);
                    }
                }
            }
        }
        return offlineStagePlanResps;
    }

    public CustomerDto toCustomerDto(CustomerResp customerResp) {
        CustomerDto customerDto = new CustomerDto();
        BeanUtils.copyProperties(customerResp, customerDto);
        return customerDto;
    }

    public List<StagePlanDto> toStagePlanDto(ArrayList<OfflineStagePlanResp> offlineStagePlanResps) {
        return offlineStagePlanResps.stream().map(this::copyProperties).collect(Collectors.toList());
    }

    private StagePlanDto copyProperties(OfflineStagePlanResp offlineStagePlanResp) {
        StagePlanDto stagePlanDto = new StagePlanDto();
        BeanUtils.copyProperties(offlineStagePlanResp, stagePlanDto);
        return stagePlanDto;
    }

    public LockPlanReq toLockPlanReq(TryRepayPlansBo tryRepayPlansBo) {
        LockPlanReq lockPlanReq = new LockPlanReq();
        BeanUtils.copyProperties(tryRepayPlansBo, lockPlanReq);
        return lockPlanReq;
    }

    public IncomeReq toIncomeReq(ConfirmRepayPlanBo confirmRepayPlanBo) {
        IncomeReq incomeReq = new IncomeReq();
        BeanUtils.copyProperties(confirmRepayPlanBo, incomeReq);
        return incomeReq;
    }

    public List<String> toStagePlanNos(List<StagePlanDto> targetPlanBo) {
        return targetPlanBo.stream().map(StagePlanDto::getStagePlanNo).collect(Collectors.toList());
    }

    public List<OfflineStageOderResp> toOfflineStageOrderResp(List<StageOrderResp> stageOrderRespList) {
        return stageOrderRespList.stream().map(this::copyProperties).collect(Collectors.toList());
    }

    private OfflineStageOderResp copyProperties(StageOrderResp stageOrderResp) {
        OfflineStageOderResp offlineStageOderResp = new OfflineStageOderResp();
        BeanUtils.copyProperties(stageOrderResp, offlineStageOderResp);
        return offlineStageOderResp;
    }

    public List<OfflineRepayOrderInfoBo> toOfflineRepayOrderInfoBo(List<String> stagePlanNos, String workOrderNo, List<OfflineRepayOrderInfoTotalBo> offlineRepayOrderInfoTotalBos) {
        if (CollectionUtils.isNotEmpty(offlineRepayOrderInfoTotalBos)) {
            return BeanCopyUtil.listDepthCopy(offlineRepayOrderInfoTotalBos, OfflineRepayOrderInfoBo.class);
        }
        List<OfflineRepayOrderInfoBo> offlineRepayOrderInfoBos = Lists.newArrayList();
        stagePlanNos.forEach(v -> {
            OfflineRepayOrderInfoBo offlineRepayOrderInfoBo = new OfflineRepayOrderInfoBo();
            offlineRepayOrderInfoBo.setStagePlanNo(v);
            offlineRepayOrderInfoBo.setWorkOrderNo(workOrderNo);
            offlineRepayOrderInfoBos.add(offlineRepayOrderInfoBo);
        });
        return offlineRepayOrderInfoBos;
    }
}
