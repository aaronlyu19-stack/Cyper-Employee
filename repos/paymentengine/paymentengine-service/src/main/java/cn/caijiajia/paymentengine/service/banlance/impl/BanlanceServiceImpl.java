package cn.caijiajia.paymentengine.service.banlance.impl;

import cn.caijiajia.accountbalance.common.constant.BalanceLogTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.req.MerchPayFormReq;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import cn.caijiajia.paymentengine.common.enums.PayResultEnum;
import cn.caijiajia.paymentengine.common.enums.StatusEnum;
import cn.caijiajia.paymentengine.common.request.BanlanceWithDrawReq;
import cn.caijiajia.paymentengine.common.request.QueryPayTransLogReq;
import cn.caijiajia.paymentengine.common.response.BanlanceWithDrawResp;
import cn.caijiajia.paymentengine.common.vo.PayTransLogVo;
import cn.caijiajia.paymentengine.domain.bo.pay.TryBalanceResult;
import cn.caijiajia.paymentengine.feign.AccountBalanceFeignDelegator;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.repository.dto.PayTransLog;
import cn.caijiajia.paymentengine.service.banlance.IBanlanceService;
import cn.caijiajia.paymentengine.service.bo.PayTransLogBo;
import cn.caijiajia.paymentengine.service.common.PCFunctions;
import cn.caijiajia.paymentengine.service.pay.impl.PayTransLogService;
import cn.caijiajia.tradecommon.tradebase.entity.paging.PagingResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/07 17:38
 */
@Service
@Slf4j
public class BanlanceServiceImpl implements IBanlanceService {


    @Autowired
    private PayTransLogService payTransLogService;
    @Autowired
    protected PCFunctions pcFunctions;
    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private AccountBalanceFeignDelegator accountBalanceRpc;

    /**
     * 溢缴款提现
     * @param banlanceWithDrawReq 请求对象
     * @return 申请结果
     */
    @Override
    public BanlanceWithDrawResp banlanceWithDraw(BanlanceWithDrawReq banlanceWithDrawReq) {
        PayTransLog transLog = payTransLogService.getPayTransLogsByBizSerial(banlanceWithDrawReq.getBizSerial());
        if(transLog != null){
            return BanlanceWithDrawResp.builder().bizSerial(transLog.getBizSerial()).handleStatus(transLog.getResult()).handleDesc(transLog.getMessage()).build();
        }
        //插入数据库
        payTransLogService.insert(PayTransLogBo.builder()
                .payType(PayBizTypeCode.BALANCE_WITHDRAW.name())
                .bizSerial(banlanceWithDrawReq.getBizSerial())
                .uid(banlanceWithDrawReq.getUid())
                .payParameter(JSON.toJSONString(banlanceWithDrawReq.getPayInfo()))
                .amount(banlanceWithDrawReq.getAmount())
                .payAccount(banlanceWithDrawReq.getAccountNo()).build());

        try {
            TryBalanceResult tryBalanceResult = pcFunctions.tryBalance(banlanceWithDrawReq.getAmount(), banlanceWithDrawReq.getBizSerial(), banlanceWithDrawReq.getAccountNo(), BalanceLogTypeEnum.WITHDRAW);
            //溢缴款锁定失败，直接返回失败
            if (!tryBalanceResult.isSuccess()) {
                payTransLogService.updByBizSerial(PayTransLogBo.builder().bizSerial(banlanceWithDrawReq.getBizSerial())
                        .status(StatusEnum.CANCEL.name()).result(PayResultEnum.ABORT.name()).message(tryBalanceResult.getMsg()).build());
                return BanlanceWithDrawResp.builder().bizSerial(banlanceWithDrawReq.getBizSerial())
                        .handleStatus(PayResultEnum.ABORT.name()).handleDesc(tryBalanceResult.getMsg()).build();
            }
            //调用支付系统代付
            MerchPayFormReq merchPayFormReq = JSON.toJavaObject(banlanceWithDrawReq.getPayInfo(), MerchPayFormReq.class);
            merchPayFormReq.setBizSerial(banlanceWithDrawReq.getBizSerial());
            paymentValidationClient.merchPayV2(merchPayFormReq);
            //支付系统返回后等待异步查结果
            payTransLogService.updByBizSerial(PayTransLogBo.builder().bizSerial(banlanceWithDrawReq.getBizSerial())
                    .result(PayResultEnum.PROCESSING.name()).message(PayResultEnum.PROCESSING.getCaption()).build());
            return BanlanceWithDrawResp.builder().bizSerial(banlanceWithDrawReq.getBizSerial()).handleStatus(PayResultEnum.PROCESSING.name()).handleDesc(PayResultEnum.PROCESSING.getCaption()).build();

        } catch (Exception e){
            log.warn("溢缴款提现异常:{}",e.getMessage());
            return BanlanceWithDrawResp.builder().bizSerial(banlanceWithDrawReq.getBizSerial()).handleStatus(PayResultEnum.PROCESSING.name()).handleDesc(PayResultEnum.PROCESSING.getCaption()).build();
        }
    }
    /**
     * 溢缴款提现结果查询
     * @param bizSerial 查询流水号
     * @return 提现结果
     */
    @Override
    public BanlanceWithDrawResp banlanceWithDrawResult(String bizSerial) {
        //验重
        PayTransLog transLog = payTransLogService.getPayTransLogsByBizSerial(bizSerial);
        if(transLog == null){
            return BanlanceWithDrawResp.builder().handleStatus(PayResultEnum.ABORT.name()).handleDesc("流水号不存在").bizSerial(bizSerial).build();
        }
        return BanlanceWithDrawResp.builder().handleStatus(transLog.getResult()).handleDesc(transLog.getMessage()).bizSerial(transLog.getBizSerial()).build();
    }

    @Override
    public void schedulerQueryResult(String bizSerial) {
        PayTransLog transLog = payTransLogService.getPayTransLogsByBizSerial(bizSerial);
        if(transLog == null){
            return;
        }
        try {
            TransLogResp transLogResp = paymentValidationClient.searchLogV2(bizSerial, TransType.MERCH_PAY);
            if(transLogResp == null || StringUtils.isBlank(transLogResp.getResult())){
                return;
            }

            if (TransResultStatus.SUCCESS.name().equals(transLogResp.getResult())) {
                accountBalanceRpc.confirmWithdrawBalance(bizSerial);
                payTransLogService.updByBizSerial(PayTransLogBo.builder().bizSerial(bizSerial)
                        .status(StatusEnum.DONE.name()).result(PayResultEnum.SUCCESS.name()).message(PayResultEnum.SUCCESS.getCaption()).build());
            }

            if (TransResultStatus.FAILED.name().equals(transLogResp.getResult())) {
                accountBalanceRpc.cancelWithdrawBalance(bizSerial);
                payTransLogService.updByBizSerial(PayTransLogBo.builder().bizSerial(bizSerial)
                        .status(StatusEnum.CANCEL.name()).result(PayResultEnum.FAILURE.name()).message(transLogResp.getMessage()).build());
            }
        } catch (Exception e){
            log.warn("查询结果job执行异常:{}",e.getMessage());
        }
    }

    /**
     * 分页获取交易记录
     * 支持自定义页数
     * 支持自定义每页条数
     * @param req 请求对象
     * @return 记录
     */
    @Override
    public PagingResult<PayTransLogVo> queryPayTransLog(QueryPayTransLogReq req) {
        //查询交易流程
        return payTransLogService.queryPayTransLog(req);
    }


}
