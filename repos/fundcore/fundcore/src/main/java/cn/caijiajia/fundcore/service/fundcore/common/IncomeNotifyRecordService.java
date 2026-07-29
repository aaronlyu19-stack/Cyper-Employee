package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class IncomeNotifyRecordService {
    @Autowired
    private StagePlanService stagePlanService;
    @Transactional
    public void recoredIncomeNotify(IncomeNotify incomeNotify) {

        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List <StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), notifyPlans.stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()));
        if(notifyPlans.size()==1){
            JSONObject jsonObject = new JSONObject();
            StagePlan stagePlan = new StagePlan();
            stagePlan.setId(stagePlans.get(0).getId());
            jsonObject.put("bankAmount", MoneyUtil.fen2Yuan(incomeNotify.getBankAmount()));
            jsonObject.put("shuheAmount", MoneyUtil.fen2Yuan(incomeNotify.getShuheAmount()));
            stagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
            stagePlan.setHbRepaidTime(new Date());
            stagePlan.setExtraParam(jsonObject.toJSONString());
            stagePlanService.updateStagePlanSelective(stagePlan);
        }else {
            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            notifyPlans.sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
            if(incomeNotify.getBankAmount()==0){
                //说明全部走的是数和
                for (int i = 0; i < stagePlans.size(); i++) {
                    JSONObject jsonObject = new JSONObject();
                    StagePlan stagePlan = stagePlans.get(i);
                    StagePlan updateStagePlan=new StagePlan();
                    updateStagePlan.setId(stagePlan.getId());
                    jsonObject.put("bankAmount", "0");
                    jsonObject.put("shuheAmount", "0");
                    updateStagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                    updateStagePlan.setExtraParam(jsonObject.toJSONString());
                    updateStagePlan.setHbRepaidTime(new Date());
                    stagePlanService.updateStagePlanSelective(updateStagePlan);
                }
                StagePlan stagePlan = stagePlans.get(0);
                StagePlan updateStagePlan=new StagePlan();
                JSONObject jsonObject = new JSONObject();
                updateStagePlan.setId(stagePlan.getId());
                jsonObject.put("bankAmount", "0");
                jsonObject.put("shuheAmount", MoneyUtil.fen2Yuan(incomeNotify.getShuheAmount()));
                updateStagePlan.setExtraParam(jsonObject.toJSONString());
                stagePlanService.updateStagePlanSelective(updateStagePlan);
            }else {
                JSONObject jsonObject;

                Integer totalAmount=incomeNotify.getBankAmount();
                for (Integer i = 0; i < notifyPlans.size(); i++) {
                    jsonObject=new JSONObject();
                    IncomeNotify.NotifyPlan stagePlanBo = notifyPlans.get(i);
                    StagePlan stagePlan=stagePlanService.getStagePlan(incomeNotify.getStageOrderNo(),stagePlanBo.getStageNo());
                    totalAmount -= stagePlan.getPrincipal();
                    jsonObject.put("bankAmount", MoneyUtil.fen2Yuan(stagePlan.getPrincipal()));
                    jsonObject.put("shuheAmount", "0");
                    stagePlan.setExtraParam(jsonObject.toJSONString());
                    stagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                    stagePlan.setHbRepaidTime(new Date());
                    stagePlanService.updateStagePlanSelective(stagePlan);
                }
                jsonObject=new JSONObject();
                StagePlan stagePlan = stagePlans.get(0);
                StagePlan updateStagePlan=new StagePlan();
                updateStagePlan.setId(stagePlan.getId());
                jsonObject.put("bankAmount", MoneyUtil.fen2Yuan(totalAmount+stagePlan.getPrincipal()));
                jsonObject.put("shuheAmount", MoneyUtil.fen2Yuan(incomeNotify.getShuheAmount()));
                updateStagePlan.setExtraParam(jsonObject.toJSONString());
                updateStagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                updateStagePlan.setHbRepaidTime(new Date());
                stagePlanService.updateStagePlanSelective(updateStagePlan);
            }
        }
        return;
    }
}
