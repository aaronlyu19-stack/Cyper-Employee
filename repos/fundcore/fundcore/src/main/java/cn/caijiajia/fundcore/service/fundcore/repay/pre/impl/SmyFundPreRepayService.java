package cn.caijiajia.fundcore.service.fundcore.repay.pre.impl;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * 亿联资方判断
 *
 * @Author wangjingyuan
 * @Date 2020/8/28 10:25 上午
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.SMYFUND)
public class SmyFundPreRepayService extends CommonPreRepayService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    public PreRepayResp preRepayHandle(PreRepayReq req) {
        // 执行前置逻辑判断
        PreRepayResp preRepayResp = super.preRepayHandle(req);
        // 查询所有还款计划
        String orderNo = req.getStagePlans().get(0).getStageOrderNo();
        List<Integer> stageNos = req.getStagePlans().stream().map(RepayReq.StagePlanBo::getStage).collect(toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNos);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(stageOrder.getFund())
                .stagePlanNos(stagePlans.stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StageOrderStatus.LENDING.name())).map(StagePlan::getFundRepayRequestId).collect(Collectors.toList()))
                .stagePlans(stagePlans)
                .uid(req.getUid()).build();
        RepayTrialResp repayTrialResp;
        if (stageOrder.getTotalStage().equals(stageNos.stream().max(Integer::compareTo).get())) {
            repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        } else {
            repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.SINGLE_REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        }
        if (repayTrialResp != null && StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            preRepayResp.setRepayAmount(repayTrialResp.getTrialAmount().intValue());
        }
        return preRepayResp;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.SMYFUND;
    }
}
