package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.zbank;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.bo.creditlimit.CreditLimitAccountantContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CompensatoryReconService;
import cn.caijiajia.fundcore.service.standard.creditlimit.CreditLimitAccountantHandler;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static cn.caijiajia.bankgateway.common.constant.ReconConstants.BANK_DATA;

@Slf4j
@Service
public class ZbankCompensatoryReconService extends CompensatoryReconService {


    @Autowired
    private CreditLimitAccountantHandler creditLimitAccountantHandler;

    @Override
    protected Integer getFreeFeeDays() {
        return 3;
    }

    @Override
    protected BankEnum getBank() {
        return BankEnum.ZBANK;
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        List<StagePlan> stagePlanList = stagePlanMapper.selectOverdueList(orderDate, getFreeFeeDays(), getBank().toString(), ReconResultStatus.UNRECON.toString());
        for (StagePlan stagePlan : stagePlanList) {
            if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                continue;
            }
            reconCounts.getHbCompensatoryCount().getAndIncrement();
            reconCounts.getHbCompensatoryAmt().getAndAdd(stagePlan.getTotalAmount());
            reconCounts.getBankCompensatorySingleOutCount().getAndIncrement();
            Map<String, Object> map = Maps.newHashMap();
            map.put(ReconConstants.STAGE_PLAN, stagePlan);
            map.put(ReconConstants.RECON_TYPE, ReconType.MARGIN.toString());
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL);
            saveDif2DB(map, orderDate);
        }
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        if (map.get(ReconConstants.STAGE_PLAN) == null) {
            return;
        }
        JSONObject object = (JSONObject) map.get(BANK_DATA);
        StagePlan stagePlan = (StagePlan) map.get(ReconConstants.STAGE_PLAN);
        StagePlan newStagePlan = new StagePlan();
        newStagePlan.setId(stagePlan.getId());
        Optional.ofNullable(map.get(ReconConstants.RECON_STATUS)).ifPresent(state -> newStagePlan.setReconState(state.toString()));
        if (object != null) {
            if (TransResultStatus.SUCCESS.toString().equals(object.get(ReconConstants.TRANS_STATUS).toString())) {
                newStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                newStagePlan.setActualAmount(object.getInteger(ReconConstants.TRANS_AMT));
                newStagePlan.setFundRepaidTime(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
                newStagePlan.setIsMargin(true);

                //最后一期代偿更新订单
                if (stagePlan.getTotalStage().equals(stagePlan.getStageNo())) {
                    StageOrder updateOrder = new StageOrder();
                    updateOrder.setSettleUpAt(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateOrder.setFundRepayTime(getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
                    stageOrderService.updateOrderByOrderNo(updateOrder, stagePlan.getStageOrderNo());
                }
            }
            stagePlanService.updateByPrimaryKeySelective(newStagePlan);
            if (TransResultStatus.SUCCESS.toString().equals(object.get(ReconConstants.TRANS_STATUS).toString())) {
                // 查询对应的订单信息
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
                // 代偿成功后，发起刷新可用额度事件
                creditLimitService.updateCreditLimitByEventListener(stageOrder.getFund(), stageOrder.getUid(), "ZbankCompensatoryReconService", stageOrder.getAssetId());

                if (BankEnum.DYCCB.name().equals(stageOrder.getFund())) {
                    creditLimitAccountantHandler.handle(CreditLimitAccountantContext.builder().assetId(stageOrder.getAssetId()).mBank(BankEnum.DYCCB.name()).mUid(stageOrder.getUid()).build());
                }
            }
        } else {
            log.info("代偿数据异常:" + JSONObject.toJSONString(map));
        }


    }

}
