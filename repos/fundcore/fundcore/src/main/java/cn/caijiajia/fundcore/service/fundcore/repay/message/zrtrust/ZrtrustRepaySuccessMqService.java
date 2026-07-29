package cn.caijiajia.fundcore.service.fundcore.repay.message.zrtrust;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.RepayTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@SupportBank(BankEnum.ZRTRUST)
public class ZrtrustRepaySuccessMqService extends AbstractRepaySuccessService {

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {

        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(repaySuccessInfo.getOrderNo());
        stagePlans = stagePlans.stream().filter(x -> repaySuccessInfo.getStageList().contains(x.getStageNo())).collect(Collectors.toList());
        stagePlans.stream().forEach(plan -> updateExtraParam(plan,repaySuccessInfo.getRepayTime()));
    }

    /**
     * 标记线下还款
     * @param plan
     */
    private void updateExtraParam(StagePlan plan, Date repayTime) {
        if (StagePlanStatusEnum.LENDING.name().equalsIgnoreCase(plan.getFundStatus())) {
            JSONObject extParam = new JSONObject();
            extParam.fluentPut("repayType", RepayTypeEnum.OFFLINE.toString());
            StagePlan stagePlan=new StagePlan();
            stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            stagePlan.setFundRepaidTime(repayTime);
            stagePlan.setExtraParam(JSON.toJSONString(extParam));
            stagePlan.setActualAmount(plan.getTotalAmount());
            StagePlanExample stagePlanExample=new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(plan.getStageOrderNo())
                    .andStageNoEqualTo(plan.getStageNo()).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanService.updateStagePlanSelective(stagePlan,stagePlanExample);
        }
    }

    @Override
    protected void doAfterOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(order.getStageOrderNo());
        if (StagePlanStatusEnum.PAY_OFF.toString().equalsIgnoreCase(stageOrder.getHbStatus()) && StagePlanStatusEnum.LENDING.toString().equalsIgnoreCase(stageOrder.getFundStatus())) {
            stageOrderService.updateFundStatusToPayOff(stageOrder.getStageOrderNo());

        }


    }
}
