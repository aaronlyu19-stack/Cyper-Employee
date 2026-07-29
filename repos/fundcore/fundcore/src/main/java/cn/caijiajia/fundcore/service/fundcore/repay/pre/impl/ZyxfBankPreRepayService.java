package cn.caijiajia.fundcore.service.fundcore.repay.pre.impl;

import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * 中原分润批扣处理中，客户还款返回失败
 *
 * @Author wuhw
 * @Date 2021/9/24 14:25
 * @Version 1.0
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.ZYXFBANK, supportBanks = {BankEnum.ZYXJBANK})
public class ZyxfBankPreRepayService extends CommonPreRepayService {

    @Autowired
    private IObtainDataService obtainDataService;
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
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        JSONObject dataJson = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
        JSONObject reqJson = new JSONObject();
        reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
        reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
        reqJson.put(GwParamKeyConstant.DATA, dataJson);
        RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY, JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
        if (repayPlanStoreResult != null && repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS) {
            if (CommonConstant.ORDER_IS_REPAYING.equals(repayPlanStoreResult.getLoanPaySts())) {
                throw new CjjClientException(ErrorResponse.ORDER_IS_REPAYING_CODE, ErrorResponse.ORDER_IS_REPAYING_MSG);
            }
        }
        return preRepayResp;
    }

    @Override
    public BankEnum getBank() {
        return BankEnum.ZYXFBANK;
    }
}
