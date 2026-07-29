package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.util.Args;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.repayengine.util.dto.LogPayLoadInvoke;
import cn.sunline.cls.own.service.api.tfc.repayIncome.proto.FocusRepayIncomeReq;
import cn.sunline.gateway.common.bo.BankStageOrderBo;
import cn.sunline.gateway.common.bo.BatchBankStageOrderBo;
import cn.sunline.gateway.common.constant.TransResultStatus;
import cn.sunline.gateway.common.req.*;
import cn.sunline.gateway.common.resp.BankUserPayResp;
import cn.sunline.gateway.common.resp.RepayResp;
import cn.sunline.gateway.proxy.FocusLoanCoreGatewayProxyService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/11/18
 */
@Slf4j
@Service
public class FocusLoanCoreClient {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private FocusLoanCoreGatewayProxyService focusLoanCoreGatewayProxyService;

    /**
     * 入账结果通知资方
     */
    public void incomeNotify(FocusRepayIncomeReq req) {
        CipherRequest request = new CipherRequest();
        request.setContext(JSON.toJSONString(req));
        RepayResp repayResp = focusLoanCoreGatewayProxyService.repay(request);
        if (TransResultStatus.SUCCESS.toString().equals(repayResp.getTransResult())) {
            return;
        }
        RE_LOG.warn(null, LogPayLoadInvoke.of("focusloancore-incomeNotifyList接口调用发生异常", req, repayResp));
        throw REExceptionUtils.newClientException(ErrorCode.FOCUS_LOAN_CORE_REQUEST_ERROR);
    }

    /**
     * 获取资金账还款计划
     */
    public cn.caijiajia.loanutil.bo.BankStageOrderBo getStageOrder(String uid, String stageOrderNo) {
        BankStageOrderBo bankStageOrderBo = getBgStageOrder(uid, stageOrderNo);
        if (CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, JSON.toJSONString(bankStageOrderBo));
        }
        return JSON.parseObject(JSON.toJSONString(bankStageOrderBo), cn.caijiajia.loanutil.bo.BankStageOrderBo.class);
    }

    /**
     * 获取资金账还款计划「列表」
     */
    public List<cn.caijiajia.loanutil.bo.BankStageOrderBo> getStageOrderList(List<String> stageOrderNoList, List<String> stagePlanNoList) {
        List<BankStageOrderBo> bankStageOrderBoList = getBgStageOrderList(stageOrderNoList, stagePlanNoList);
        return ConvertUtils.convert(bankStageOrderBoList, source -> JSON.parseObject(JSON.toJSONString(source), cn.caijiajia.loanutil.bo.BankStageOrderBo.class));
    }

    /**
     * 还款
     */
    public BankUserPayResp repay(BankUserPayReq bankUserPayReq) {
        return focusLoanCoreGatewayProxyService.bankDeduct(bankUserPayReq);
    }

    /**
     * 还款结果查询
     */
    public BankUserPayResp queryRepayStatus(BankUserPayResultReq bankUserPayResultReq) {
        return focusLoanCoreGatewayProxyService.queryBankDeductResust(bankUserPayResultReq);
    }

    private List<BankStageOrderBo> getBgStageOrderList(List<String> stageOrderNoList, List<String> stagePlanNoList) {
        Args.notEmpty(stageOrderNoList, "stageOrderNoList");
        BatchGetStageOrderReq req = BatchGetStageOrderReq.builder()
                .orderNos(stageOrderNoList)
                .stagePlanNos(stagePlanNoList)
                .build();
        BatchBankStageOrderBo bo = focusLoanCoreGatewayProxyService.batchQueryStageOrder(req);
        List<BankStageOrderBo> bankStageOrderBoList = bo.getBankStageOrderBoList();
        if (stageOrderNoList.size() != bankStageOrderBoList.size()) {
            RE_LOG.warn(null, LogPayLoad.of("focusloancore-getBgStageOrderList接口调用发生异常", req));
            throw REExceptionUtils.newClientException(ErrorCode.FOCUS_LOAN_CORE_REQUEST_ERROR);
        }
        return bankStageOrderBoList;
    }

    private BankStageOrderBo getBgStageOrder(String uid, String stageOrderNo) {
        GetStageOrderReq req = new GetStageOrderReq();
        req.setUid(uid);
        req.setOrderNo(stageOrderNo);
        BankStageOrderBo bo = focusLoanCoreGatewayProxyService.getStageOrder(req);
        if (!StringUtils.equals(stageOrderNo, bo.getOrderNo())) {
            RE_LOG.warn(null, LogPayLoadInvoke.of("focusloancore-getStageOrder接口调用发生异常", req, bo));
            throw REExceptionUtils.newClientException(ErrorCode.FOCUS_LOAN_CORE_REQUEST_ERROR);
        }
        return bo;
    }
}
