package cn.caijiajia.fundcore.service.fundcore.common.impl.xmgj;


import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@Slf4j
@SupportBank(value = BankEnum.XMGJBANK)
public class XmgjRepayLogService extends RepayLogService {

    @Autowired
    private RepayLogService repayLogService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CommonConfigs commonConfigs;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {

        if(TransType.REPAY.name().equals(repayTransBo.getTransType()) &&
                commonConfigs.getFundRepayNotChangeFundStatus().contains(repayTransBo.getBank())){
            List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
            Integer minStageNo = planNos.stream().min(Integer::compareTo).get();
            StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getOrderNo(),minStageNo);
            Integer actualAmount = repayTransBo.getRepayTrialResp().getTrialAmount().intValue();
            Integer repayTotal = repayTransBo.getRepayReq().getRepayTotal();
            Integer shuheAmount = repayTotal - actualAmount;
            JSONObject jsonObject = new JSONObject();
            jsonObject.put(SplitAmountConstant.BANK_AMOUNT, actualAmount);
            jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, shuheAmount > 0 ? shuheAmount : 0);
            stagePlan.setExtraParam(jsonObject.toJSONString());
            log.info("XmgjRepayLogService_updateStagePlanFundStatus,{}",JSONObject.toJSONString(stagePlan));
            stagePlanService.updateByPrimaryKeySelective(stagePlan);
            return;
        }
        repayLogService.updateStagePlanFundStatus(result,repayTransBo);
        if (repayTransBo.getIsMargin() != null
                && repayTransBo.getIsMargin()){
            JSONObject dataJson = repayTransBo.getDataJson();
            String fundPreStatus = (String) Optional.ofNullable(dataJson).map(v -> v.get("fundPreStatus")).orElse("");
            if(StringUtils.isNotBlank(fundPreStatus) && Objects.equals(fundPreStatus, BuybackTagEnum.BUYBACK.name())){
                //回购更新stageplan
                List<StagePlan> stagePlans = convertStagePlanBuyBack(result,repayTransBo);
                for(StagePlan plan : stagePlans){
                    stagePlanService.updateByPrimaryKeySelective(plan);
                }
            }else {
                //代偿更新stageplan
                StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getOrderNo(), repayTransBo.getStageNoList().get(0));
                if (stagePlan != null) {
                    stagePlan.setIsMargin(Boolean.TRUE);
                    stagePlan.setFee(result.getFee());
                    stagePlan.setActualAmount(Integer.valueOf(result.getRepayAmount().toString()));
                    stagePlanService.updateByPrimaryKey(stagePlan);
                }
            }
        }
    }

    private List<StagePlan> convertStagePlanBuyBack(RepayResult result, RepayTransBo repayTransBo){
        List<StagePlan> convertPlan = new ArrayList<>();

        List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        //最小回购期数
        Integer minStageNo = planNos.stream().min(Integer::compareTo).get();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(repayTransBo.getOrderNo())
                .andStageNoGreaterThanOrEqualTo(minStageNo)
                .andFundEqualTo(repayTransBo.getBank());
        List<StagePlan> stagePlanBuyBacks = stagePlanService.getStagePlanByExample(stagePlanExample);
        for(StagePlan stagePlan : stagePlanBuyBacks){
            StagePlan buyBack = new StagePlan();
            if(stagePlan.getStageNo().equals(minStageNo)){
                buyBack.setFee(result.getFee());
            }
            buyBack.setIsMargin(true);
            buyBack.setFundPreStatus(TransType.BUY_BACK.name());
            buyBack.setStageOrderNo(stagePlan.getStageOrderNo());
            buyBack.setStageNo(stagePlan.getStageNo());
            buyBack.setId(stagePlan.getId());
            convertPlan.add(buyBack);
        }

        return convertPlan;
    }

    @Override
    public String getBank() {
        return BankEnum.XMGJBANK.toString();
    }
}