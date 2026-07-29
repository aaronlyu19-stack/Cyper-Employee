package cn.caijiajia.accountingoperation.service.pipeline.offlinerepay;

import cn.caijiajia.accountingoperation.bo.offlinerepay.RepayResultBo;
import cn.caijiajia.accountingoperation.common.resp.offlinerepay.OfflineStagePlanResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.delegator.BankgatewayFeignDelegator;
import cn.caijiajia.accountingoperation.util.LoanCryptoUtils;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Date:2019/1/22
 * Time:上午10:59
 *
 * @author:lilongsheng
 */
@Component
@Slf4j
public class CommonService {

    @Autowired
    private Configs configs;

    @Autowired
    private LoanCryptoUtils loanCryptoUtils;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private BankgatewayFeignDelegator bankgatewayFeignDelegator;

    /**
     * 配置临时分期号列表通过部分还款检查
     *
     * @param stagePlanList 分期列表
     * @return boolean
     */
    public boolean checkTempPassAllPayPlanNo(List<OfflineStagePlanResp> stagePlanList) {
        List<String> tempPassCheckPlanNoList = configs.getTempPassPlanNoList();

        return passCheck(stagePlanList, tempPassCheckPlanNoList);
    }

    /**
     * 配置临时分期号列表跳过通知资金组
     *
     * @param stagePlanList
     * @return
     */
    public boolean checkPassNoticeBankPlanNo(List<OfflineStagePlanResp> stagePlanList) {
        List<String> tempPassCheckPlanNoList = configs.getNotNoticeBankPlanNoList();

        return passCheck(stagePlanList, tempPassCheckPlanNoList);
    }

    public boolean passCheck(List<OfflineStagePlanResp> stagePlanList, List<String> tempPassCheckPlanNoList) {
        List<String> stagePlanNoList = stagePlanList.stream().map(OfflineStagePlanResp::getStagePlanNo).collect(Collectors.toList());
        if (tempPassCheckPlanNoList.containsAll(stagePlanNoList)) {
            log.info("检查到分期号 {} 包含在配置列表 {}，直接通过部分还款检查", stagePlanNoList, tempPassCheckPlanNoList);
            return true;
        }
        return false;
    }

    public RepayResultBo repay(RepayReq repayReq) {
        RepayResultBo repayResult = RepayResultBo.builder()
                .result(TransResultStatus.UNKNOWN.toString())
                .build();
        //海尔只剩保费或提前结清手续费，直接跳过返回成功
        if(repayReq.getRepayTotal()<=0){
            repayResult.setResult(TransResultStatus.SUCCESS.toString());
            return repayResult;
        }
        try {
            CipherRequest request = JSONObject.parseObject(JSONObject.toJSONString(loanCryptoUtils.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(repayReq)), repayReq.getBank())), CipherRequest.class);
            request.setBizCode(repayReq.getBank());
            log.info("发起还款申请: bizSerial = {}, uid = {}, accountNo = {}, bank = {}",
                    repayReq.getBizSerial(), repayReq.getUid(), repayReq.getAccountNo(), repayReq.getBank());
            RepayResp repayResp = bankGatewayProxyService.repay(request);
            repayResult.setResult(repayResp.getTransResult());
            setRepayResult(repayResp, repayResult);
        } catch (Exception ex) {
            log.warn("deduct error,transLogId:" + repayReq.getBizSerial(), ex);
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

    public RepayResultBo queryRepayStatus(QueryTradeReq req) {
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

}