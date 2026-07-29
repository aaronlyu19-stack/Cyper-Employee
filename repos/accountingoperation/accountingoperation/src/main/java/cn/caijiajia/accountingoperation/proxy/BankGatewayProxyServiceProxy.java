package cn.caijiajia.accountingoperation.proxy;

import cn.caijiajia.accountingoperation.bo.offlinerepay.RepayResultBo;
import cn.caijiajia.accountingoperation.util.LoanCryptoUtils;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.common.req.LabelOrderInfoReq;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class BankGatewayProxyServiceProxy {
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LoanCryptoUtils loanCryptoUtils;
    public RepayResultBo repay(RepayReq repayReq) {
        RepayResultBo repayResult = RepayResultBo.builder()
                .result(TransResultStatus.UNKNOWN.toString())
                .build();
        //海尔只剩保费或提前结清手续费，直接跳过返回成功
        if (repayReq.getRepayTotal() <= 0) {
            log.info("repayReq.getRepayTotal()<=0");
            repayResult.setResult(TransResultStatus.SUCCESS.toString());
            return repayResult;
        }
        try {
            CipherRequest request = JSONObject.parseObject(JSONObject.toJSONString(loanCryptoUtils.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(repayReq)), repayReq.getBank())), CipherRequest.class);
            request.setBizCode(repayReq.getBank());
            log.info("发起还款申请: bizSerial = {}, uid = {}, accountNo = {}, bank = {}, repayReq = {}",
                    repayReq.getBizSerial(), repayReq.getUid(), repayReq.getAccountNo(), repayReq.getBank(), JSON.toJSONString(repayReq));
            RepayResp repayResp = bankGatewayProxyService.repay(request);
            repayResult.setResult(repayResp.getTransResult());
            setRepayResult(repayResp, repayResult);
        } catch (Exception ex) {
            log.warn("deduct error,transLogId:" + repayReq.getBizSerial(), ex);
            throw new CjjClientException(ex);
        }
        return repayResult;
    }

    public RepayResultBo queryRepayStatus(String uid,
                                          String bank,
                                          String order,
                                          String bizSerial) {
        QueryTradeReq req = new QueryTradeReq();
        req.setBank(bank);
        req.setBizSerial(bizSerial);
        req.setForceQuery(false);
        req.setStageOrderNo(order);
        req.setUid(uid);
        RepayResultBo repayResult = RepayResultBo.builder()
                .result(TransResultStatus.UNKNOWN.toString())
                .build();
        try {
            RepayResp repayResp = bankGatewayProxyService.queryRepayStatus(req);
            repayResult.setResult(repayResp.getTransResult());
            setRepayResult(repayResp, repayResult);
        } catch (Exception ex) {
            log.warn("queryRepayStatus error,transLogId:" + req.getBizSerial(), ex);
        }
        return repayResult;
    }

    private void setRepayResult(RepayResp repayResp, RepayResultBo repayResult) {
        if (TransResultStatus.SUCCESS.toString().equals(repayResp.getTransResult()) && CollectionUtils.isNotEmpty(repayResp.getRepaySuccessPlans())) {
            repayResult.setUseSuccessAmount(true);
            Integer amount = 0;
            for (RepayResp.RepaySuccessPlans plan : repayResp.getRepaySuccessPlans()) {
                amount += plan.getAmount();
            }
            repayResult.setSuccessAmount(amount);
        }
        repayResult.setDeductChannel(repayResp.getChannel());
        // 存在bankStageOrderBo，用于校验loan和haier之间的分期
        if (repayResp.getBankStageOrderBo() != null) {
            repayResult.setBankStageOrderBo(repayResp.getBankStageOrderBo());
        }
    }


    /**
     * 回购标签推送docking
     * @param req
     */
    public void syncLabelOrderInfo(LabelOrderInfoReq req) {
        bankGatewayProxyService.syncLabelOrderInfo(req);
    }




}
