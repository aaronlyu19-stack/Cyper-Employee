package cn.caijiajia.fundcore.service.pipeline.v2.repay.repaycheck;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createPausedProcessResult;
import static cn.caijiajia.bizflow.process.api.impl.AbstractBizFlowProcess.createSuccessProcessResult;

@Slf4j
@Service
@SupportBank(BankEnum.ZAFR)
public class ZafrRepayPrepareService extends AbstractRepayPrepareService {
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public ProcessResult repayCheck(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        List<Integer> stageNoList = repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        int minStageNo = Collections.min(stageNoList);
        if (checkPreStageNoIsPayOff(repayReq.getOrderNo(), minStageNo)) {
            return createPausedProcessResult("上期未结清");
        }

        if (repayTransBo.getDataJson() == null) {
            repayTransBo.setDataJson(new JSONObject());
        }

        if (!repayTransBo.getDataJson().containsKey("repayType")) {
            repayTransBo.getDataJson().put("repayType", getRepayType(repayTransBo));
        }

        return createSuccessProcessResult();
    }

    private String getRepayType(RepayTransBo repayTransBo) {
        RepayReq repayReq = repayTransBo.getRepayReq();
        List<Integer> stageNoList = repayReq.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);
        boolean settle = stagePlanService.settleAdvance(stagePlans, repayTransBo.getBank());
        //1-正常还款 2-提前还款 3-提前结清 4-逾期还款 7-部分还款
        if (settle) {
            return "3";
        }

        StagePlan stagePlan = stagePlans.get(0);
        if (repayReq.getRepayTotal() < stagePlan.getTotalAmount()) {
            return "7";
        }

        if (DateUtils.compareDate(stagePlan.getRepayDate(), new Date()) < 0) {
            return "4";
        }

        return "1";
    }

    private boolean checkPreStageNoIsPayOff(String orderNo, Integer minStageNo) {
        if (minStageNo > 1) {
            StagePlan stagePlan = stagePlanService.getStagePlan(orderNo, minStageNo - 1);
            if (stagePlan != null && !StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus())) {
                return true;
            }
        }
        return false;
    }
}
