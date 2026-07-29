package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ZyBankRepayLogService extends RepayLogService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private CreditLimitService creditLimitService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = getPlanNos(repayTransBo);
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        // 更新资方还款状态
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoIn(planNos).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setFundRepaidTime(repayTime);
        stagePlanService.updateStagePlanSelective(updateStagePlan, example);
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
        updateTransLog(result, repayTransBo);

        // 还款成功后 通过事件刷新可用额度
        creditLimitService.updateCreditLimitByEventListener(repayTransBo.getBank(), repayTransBo.getUid(), "ZyBankRepayLogService", repayTransBo.getAssetId());
    }

    public void updateTransLog(RepayResult result, RepayTransBo repayTransBo) {
        TransLog updateLog = new TransLog();
        updateLog.setResult(result.getStatus().toString());
        BigDecimal trialAmount = Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount()).orElseGet(() -> new BigDecimal(repayTransBo.getAmount()));
        updateLog.setAmount(trialAmount.intValue());
        updateLog.setSerialNo(repayTransBo.getRepayApplyNo());
        Optional.ofNullable(result.getRetCode()).ifPresent(retCode -> updateLog.setRespCode(result.getRetCode()));
        Optional.ofNullable(result.getRetMsg()).ifPresent(retMsg -> {
            updateLog.setRespInfo(JSONObject.toJSONString(result));
            updateLog.setMessage(retMsg.length() > 45 ? retMsg.substring(0, 44) : retMsg);
        });
        Optional.ofNullable(repayTransBo.getRepayReq().getCardNo()).ifPresent(cardNo -> updateLog.setCardNo(cardNo));
        updateLog.setMerchDate(new Date());
        transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
    }

    public List<Integer> getPlanNos(RepayTransBo repayTransBo){
        if(repayTransBo.getDataJson().getString("repayMode").equalsIgnoreCase("S")){
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(repayTransBo.getOrderNo());
            List<StagePlan> collect = stagePlanList.stream().filter(stagePlan -> StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())).collect(Collectors.toList());
            return Lists.transform(collect, StagePlan::getStageNo);
        }else{
           return Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage);
        }
    }

    @Override
    public String getBank() {
        return BankEnum.ZYBANK.toString();
    }
}
