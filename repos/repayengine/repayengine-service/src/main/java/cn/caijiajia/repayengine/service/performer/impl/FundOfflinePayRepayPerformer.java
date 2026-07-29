package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.req.FundOfflinePayParams;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductResultMonitor;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.performer.util.BankGatewayPerformerFunctions;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.service.util.BizCodeGather;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.CryptoUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.REUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/04/13 18:20
 */
@Slf4j
@Service("fundOfflinePayRepayPerformer")
public class FundOfflinePayRepayPerformer extends BaseBankGateWayRepayPerformer implements IRepayPerformer {

    private static final String REPAY_FAIL_CODE = "REPAY_FAIL_CODE";
    private static final String FUND_OFFLINE_PAY_PARAMS = "fundOfflinePayParams";

    @Autowired
    private CryptoUtils cryptoUtils;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private BizCodeGather bizCodeGather;

    @Autowired
    private BankGatewayPerformerFunctions bankGatewayPerformerFunctions;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        List<String> stageOrderNoList = fetchBillStageOrderList(deductBill.getRepaymentBillNo());
        List<String> stagePlanNoList = fetchBillStagePlanList(deductBill.getRepaymentBillNo());
        RepayReq repayReq = buildRepayReqForBG(deductBill, stageOrderNoList, stagePlanNoList);
        refreshRepayReq(repayReq,deductBill.getRepayApplyNo());
        CipherRequest request = new CipherRequest();
        String bizCode = bizCodeGather.calcBizCodeV2(deductBill, repayReq);
        REUtils.transMap2Bean(cryptoUtils.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(repayReq)), bizCode), request);
        request.setBizCode(bizCode);
        RepayResp repayResp = bankGateWayClient.repay(request);

        return buildRepayResp(deductBill, repayResp);
    }

    private void refreshRepayReq(RepayReq repayReq,String repayApplyNo) {
        repayReq.setRepayTypeEnum(RepayTypeEnum.OFFLINE);
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyNo, false);
        Map<String, String> extInfoMap = ConvertUtils.convertExtInfo(repayApply.getExtField());
        if(MapUtils.isNotEmpty(extInfoMap) && StringUtils.isNotBlank(extInfoMap.get(FUND_OFFLINE_PAY_PARAMS))){
            FundOfflinePayParams fundOfflinePayParams = JSONObject.parseObject(extInfoMap.get(FUND_OFFLINE_PAY_PARAMS), FundOfflinePayParams.class);
            if(fundOfflinePayParams != null){
                repayReq.getExt().put("repayAccountName", fundOfflinePayParams.getRepayAccountName());
                repayReq.getExt().put("repayAccount", fundOfflinePayParams.getRepayAccount());
                repayReq.getExt().put("dockingSubmitAmt", fundOfflinePayParams.getDockingSubmitAmt());
            }
        }
    }


    private List<String> fetchBillStagePlanList(String repaymentBillNo) {
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(repaymentBillNo, true);
        return repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList());
    }

    private List<String> fetchBillStageOrderList(String repaymentBillNo) {
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(repaymentBillNo, true);
        return repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStageOrderNo).collect(Collectors.toList());
    }

    @Override
    @DeductResultMonitor
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        QueryTradeReq req = new QueryTradeReq();
        req.setBank(deductBill.getAssetBank().name());
        req.setBizSerial(deductBill.getIncomeSerialNo());
        req.setUid(deductBill.getUid());
        req.setForceQuery(false);
        RepayResp repayResp = bankGateWayClient.queryRepayStatus(req);
        return buildRepayResp(deductBill, repayResp);
    }




    private RepayQueryResult buildRepayResp(BaseDeductBill deductBill, RepayResp repayResp) {
        if (repayResp == null) {
            return RepayQueryResult.builder()
                    .result(RepayQueryResult.RepayResult.UNKNOWN)
                    .build();
        }
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(Enums.getIfPresent(RepayQueryResult.RepayResult.class, repayResp.getTransResult()).or(RepayQueryResult.RepayResult.UNKNOWN));
        bankGatewayPerformerFunctions.refreshResult(deductBill, repayResult, repayResp);
        repayResult.fetchExtInfo().setRepayChannel(repayResp.getChannel());
        repayResult.fetchExtInfo().setMessage(repayResp.getMessage());

        if (repayResult.getResult() == RepayQueryResult.RepayResult.FAILED || repayResult.getResult() == RepayQueryResult.RepayResult.UNKNOWN) {
            repayResult.fetchExtInfo().setCode(getDockingFailCode(repayResp.getExt()));
            repayResult.setSuccessAmount(0);
            return repayResult;
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && StringUtils.isBlank(repayResult.fetchExtInfo().getRepayChannel())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "BG");
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && repayResp.getRepayAmount() != null && repayResp.getRepayAmount() > 0) {
            repayResult.setRepaySuccessAmount(repayResp.getRepayAmount());
        }
        return repayResult;
    }

    private String getDockingFailCode(Map<String, Object> ext) {
        if(MapUtils.isEmpty(ext)){
            return null;
        }
        Object ob = ext.get(REPAY_FAIL_CODE);
        if(ob instanceof String){
            return ob.toString();
        }
        return null;
    }
}
