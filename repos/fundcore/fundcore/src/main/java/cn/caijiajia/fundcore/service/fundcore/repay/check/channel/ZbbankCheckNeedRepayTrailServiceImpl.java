package cn.caijiajia.fundcore.service.fundcore.repay.check.channel;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.ICheckNeedRepayTrailService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CommonRepayCheckService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 检验是否需要试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZBBANK)
public class ZbbankCheckNeedRepayTrailServiceImpl implements ICheckNeedRepayTrailService {
    @Autowired
    private CommonRepayCheckService commonRepayCheckService;
    @Autowired
    private StagePlanService stagePlanService;

    @Override
    public boolean needRepayTrail(RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        if (dataJson == null) {
            dataJson = new JSONObject();
        }
        //还款类型
        dataJson.put("repayType", getRepayType(repayTransBo));
        repayTransBo.setDataJson(dataJson);
        //众邦银行所有场景都需要试算
        log.info("众邦银行还款类型{}，{}", repayTransBo.getOrderNo(), dataJson.get("repayType"));
        return true;
    }

    private String getRepayType(RepayTransBo repayTransBo) {
        if (commonRepayCheckService.isSettleAdvance(repayTransBo)) {
            repayTransBo.setSettle(true);
            return "ADVANCE";
        }
        List<RepayReq.StagePlanBo> stagePlans = repayTransBo.getRepayReq().getStagePlans();
        RepayReq.StagePlanBo stagePlan = stagePlans.get(0);
        StagePlan queryStagePlan = stagePlanService.getStagePlan(stagePlan.getStageOrderNo(), stagePlan.getStage());
        if (stagePlanService.isOverdue(queryStagePlan)) {
            return "OVERDUE";
        }
        return "ON_TIME";
    }

    @Override
    public void dataMarker(RepayTransBo repayTransBo) {
        JSONObject dataJson = repayTransBo.getDataJson();
        if (dataJson == null) {
            dataJson = new JSONObject();
        }
        //还款类型
        dataJson.put("repayType", getRepayType(repayTransBo));
        repayTransBo.setDataJson(dataJson);
    }
}
