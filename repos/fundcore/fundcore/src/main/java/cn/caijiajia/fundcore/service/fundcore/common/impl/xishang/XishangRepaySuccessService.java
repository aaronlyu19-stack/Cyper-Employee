package cn.caijiajia.fundcore.service.fundcore.common.impl.xishang;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class XishangRepaySuccessService extends RepayLogService {


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    protected CreditInfoService creditInfoService;

    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        log.info("还款成功，更新订单相关数据：{}", JSONObject.toJSONString(repayTransBo));
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        List<Integer> planNos = Optional.ofNullable(result.getPlanNos()).orElseGet(() -> Lists.transform(repayTransBo.getRepayReq().getStagePlans(), RepayReq.StagePlanBo::getStage));
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        // 更新资方还款状态
        StagePlanExample example = new StagePlanExample();
        example.createCriteria().andStageOrderNoEqualTo(orderNo).andStageNoIn(planNos)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setFundRepaidTime(repayTime);
        //线上还款,hb和fund状态都需要更新，如果是线下还款，则不需要更新hb状态
        boolean offline = repayTransBo.getOnLineRepay() != null && repayTransBo.getOnLineRepay() == Boolean.FALSE;
        if (!offline) {
            updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setHbRepaidTime(repayTime);
        }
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
            if (!offline) {
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            }
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

    }

    @Override
    public String getBank() {
        return BankEnum.XISHANG.toString();
    }

}
