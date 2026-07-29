package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IRepayLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;


@Service
public class SdictktrustRepayLogService implements IRepayLogService {
    @Autowired
    private RepayLogService repayLogService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        repayLogService.updateStagePlanFundStatus(result, repayTransBo);
        RepayReq repayReq = repayTransBo.getRepayReq();
        JSONObject ext = repayReq.getExt();
        if (ext != null && ext.containsKey("hbStatus") && "PAY_OFF".equals(ext.get("hbStatus"))) {
            String stageOrderNo = Optional.ofNullable(repayReq.getOrderNo()).orElse(repayReq.getStagePlans().get(0).getStageOrderNo());
            List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
            Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
            StagePlanExample stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo)
                    .andStageNoIn(planNos)
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setHbRepaidTime(repayTime);
            stagePlanService.updateStagePlanSelective(updateStagePlan, stagePlanExample);

            // 结清更新订单表
            Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
            if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
                StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setSettleUpAt(repayTime);
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }
    }

    @Override
    public String getBank() {
        return BankEnum.SDICTKTRUST.name();
    }
}
