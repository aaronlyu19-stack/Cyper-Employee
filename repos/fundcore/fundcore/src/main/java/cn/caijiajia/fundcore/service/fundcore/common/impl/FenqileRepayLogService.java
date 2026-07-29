package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
@SupportBank(value = BankEnum.FENQILEFUND)
public class FenqileRepayLogService extends RepayLogService {

    @Resource
    private StageOrderService stageOrderService;
    @Resource
    private StagePlanService stagePlanService;
    @Resource
    private TransLogService transLogService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        String orderNo = result.getOrderNo();
        List<RepayResult.RepayStagePlan> repayStagePlanList = result.getRepayStagePlanList();
        log.info("orderNo=[{}]", orderNo);
        if (StringUtils.isBlank(orderNo) || CollectionUtils.isEmpty(repayStagePlanList)) {
            throw new CjjClientException(ErrorResponse.SYSTEM_ERROR_CODE, "资方还款结果接口返回报文异常");
        }
        Date repayTime = repayStagePlanList.get(0).getRepaidTime();
        //更新trans_log
        TransLog transLog = new TransLog();
        transLog.setResult(TransResultStatus.SUCCESS.toString());
        transLog.setMerchDate(repayTime);
        transLogService.updateTransLogByBizSerial(transLog, repayTransBo.getBizSerial());

        //更新还款计划
        for (RepayResult.RepayStagePlan repayStagePlan : repayStagePlanList) {
            StagePlan stagePlan = stagePlanService.getStagePlan(orderNo, repayStagePlan.getStageNo());
            // 只有本地还款计划的资方状态是LENDING 且 资方还款计划的的资方状态为PAY_OFF，才更新本地还款计划
            log.info("stagePlan=[{}]", JSONObject.toJSONString(stagePlan));
            if (stagePlan != null && StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus())
                    && StagePlanStatusEnum.PAY_OFF.name().equals(repayStagePlan.getStageStatus())) {
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setId(stagePlan.getId());
                updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setHbRepaidTime(repayStagePlan.getRepaidTime());
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundRepaidTime(repayStagePlan.getRepaidTime());
                updateStagePlan.setActualAmount(repayStagePlan.getStageRepayAmount());
                stagePlanService.updateStagePlanSelective(updateStagePlan);
            }
        }

        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = repayStagePlanList.stream().map(RepayResult.RepayStagePlan::getStageNo).max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            updateOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    @Override
    public String getBank() {
        return BankEnum.FENQILEFUND.toString();
    }
}
