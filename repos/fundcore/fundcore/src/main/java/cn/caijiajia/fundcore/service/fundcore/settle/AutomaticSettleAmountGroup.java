package cn.caijiajia.fundcore.service.fundcore.settle;

import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AutomaticSettleAmountGroup extends SettleAmountRegister implements SettleAmountGroup {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    public void setSettleAmountService(List<SettleAmountService> settleAmountService) {
        for (SettleAmountService amountService : settleAmountService) {
            if (amountService instanceof SettleAmountNode) {
                ((SettleAmountNode) amountService).register(this);
            } else {
                register(amountService);
            }
        }
    }

    @Override
    public FundCanSettleResp getFundCanSettleAmount(FundCanSettleReq fundCanSettleReq) {
        SettleAmountService service = service(fundCanSettleReq.getBank());
        if (service == null) {
            service = service(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        if (service == null) {
            throw new CjjClientException(1001, "不支持该bank的服务器类型 bank=" + fundCanSettleReq.getBank());
        }
        if (SettleAmountUtils.isFullService(service, "getFundCanSettleAmount", FundCanSettleReq.class)) {
            return service.getFundCanSettleAmount(fundCanSettleReq);
        }
        if (!(service instanceof SettleAmountNode)) {
            return service.getFundCanSettleAmount(fundCanSettleReq);
        }
        FundCanSettleResp fundCanSettleResp = defaultFundCanSettleAmount(fundCanSettleReq);
        ((SettleAmountNode) service).getFundCanSettleAmount(fundCanSettleResp, fundCanSettleReq);
        return fundCanSettleResp;
    }

    private FundCanSettleResp defaultFundCanSettleAmount(FundCanSettleReq fundCanSettleReq) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNoThrowError(fundCanSettleReq.getOrderNo());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(fundCanSettleReq.getOrderNo(), fundCanSettleReq.getStageNos());
        FundCanSettleResp fundCanSettleResp = new FundCanSettleResp();
        fundCanSettleResp.setOrderNo(stageOrder.getStageOrderNo());
        fundCanSettleResp.setStageAccountDetails(stagePlans.stream().map(plan -> {
            FundCanSettleResp.StageAccountDetail stageAccountDetail = new FundCanSettleResp.StageAccountDetail();
            stageAccountDetail.setStageNo(plan.getStageNo());
            stageAccountDetail.setTotalAmount((StagePlanStatus.PAY_OFF.toString().equals(plan.getFundStatus()) || StagePlanStatus.FAILED.toString().equals(plan.getFundStatus())) ? 0 : plan.getTotalAmount());
            stageAccountDetail.setFundFee(plan.getPrincipal());
            stageAccountDetail.setFundInterest(plan.getInterest());
            stageAccountDetail.setPlanStatus(plan.getFundStatus());
            stageAccountDetail.setActualAmounts(plan.getActualAmount() == null ? 0 : plan.getActualAmount());
            stageAccountDetail.setCanSettlement(!(StagePlanStatus.PAY_OFF.toString().equals(plan.getFundStatus()) || StagePlanStatus.FAILED.toString().equals(plan.getFundStatus())));
            return stageAccountDetail;
        }).collect(Collectors.toList()));
        fundCanSettleResp.setTodaySynced(true);
        fundCanSettleResp.setOrderStatus(stageOrder.getFundStatus());
        fundCanSettleResp.setExt(stageOrder.getStageOrderNo());
        return fundCanSettleResp;
    }

}
