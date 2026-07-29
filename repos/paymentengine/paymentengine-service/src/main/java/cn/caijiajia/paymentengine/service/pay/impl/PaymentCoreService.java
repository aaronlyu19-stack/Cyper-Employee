package cn.caijiajia.paymentengine.service.pay.impl;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.req.UpdateAvailableBalanceReq;
import cn.caijiajia.accountbalance.common.resp.BalanceResp;
import cn.caijiajia.paymentengine.common.enums.StatusEnum;
import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import cn.caijiajia.paymentengine.common.request.ConfirmAndCancelPayReq;
import cn.caijiajia.paymentengine.common.request.TryPayReq;
import cn.caijiajia.paymentengine.common.response.PayResp;
import cn.caijiajia.paymentengine.domain.bo.pay.ConfirmAndCancelPayBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTransLogPo;
import cn.caijiajia.paymentengine.domain.bo.pay.TryPayBo;
import cn.caijiajia.paymentengine.feign.AccountBalanceFeignDelegator;
import cn.caijiajia.paymentengine.feign.PointCoreFeignDelegate;
import cn.caijiajia.paymentengine.repository.dto.PayTransLog;
import cn.caijiajia.pointcore.resp.TransResultResp;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Date:2018/12/13
 * Time:下午3:08
 *
 * @author:lilongsheng
 */
@Slf4j
@Service
public class PaymentCoreService {
    @Autowired
    private TransService transService;

    @Autowired
    private PayTransLogService payTransLogService;

    @Autowired
    private AccountBalanceFeignDelegator accountBalanceRpc;

    @Autowired
    private PointCoreFeignDelegate pointTradeRpc;

    public PayResp tryPay(TryPayReq tryPayReq) {
        TryPayBo tryPayBo = transService.toTryPayBo(tryPayReq);
        payTransLogService.checkAndSetPayTransLogWithBizSerialTry(tryPayBo);
        payTransLogService.insertPayTransLog(tryPayBo);
        PayTransLogPo payTransLogPo = doWithTryPayBo(tryPayBo);
        payTransLogService.updatePayTransLogPo(payTransLogPo);
        return transService.toPayResp(payTransLogPo);
    }

    public PayResp confirmPay(ConfirmAndCancelPayReq confirmAndCancelPayReq) {
        ConfirmAndCancelPayBo confirmAndCancelPayBo = transService.toConfirmOrCancelPayBo(confirmAndCancelPayReq);
        // 拦截
        payTransLogService.checkAndSetPayTransLogWithBizSeriaConfirm(confirmAndCancelPayBo);
        PayTransLogPo payTransLogPo = doWithConfirmPayBo(confirmAndCancelPayReq, confirmAndCancelPayBo);
        payTransLogService.updatePayTransLog(payTransLogPo);
        return transService.toPayResp(payTransLogPo);
    }

    public PayResp cancelPay(ConfirmAndCancelPayReq confirmAndCancelPayReq) {
        ConfirmAndCancelPayBo confirmAndCancelPayBo = transService.toConfirmOrCancelPayBo(confirmAndCancelPayReq);
        List<PayTransLog> payTransLogs = payTransLogService.getPayTransLogsWithBizSerial(confirmAndCancelPayBo.getBizSerial());
        PayResp payResp = new PayResp();
        if (CollectionUtils.isEmpty(payTransLogs)) {
            payResp.setResult(TransResultStatus.SUCCESS);
        } else {
            payTransLogService.setPayTransLogWithBizSeriaCancel(payTransLogs.get(0), confirmAndCancelPayBo);
            PayTransLogPo payTransLogPo = doWithCancelPayBo(confirmAndCancelPayReq, confirmAndCancelPayBo);
            payTransLogService.updatePayTransLog(payTransLogPo);
            payResp = transService.toPayResp(payTransLogPo);
        }
        return payResp;
    }

    private PayTransLogPo doWithCancelPayBo(ConfirmAndCancelPayReq confirmAndCancelPayReq, ConfirmAndCancelPayBo confirmAndCancelPayBo) {
        PayTransLogPo payTransLogPo = new PayTransLogPo();
        switch (confirmAndCancelPayBo.getPayType()) {
            case BALANCE_PAY:
                return doWithCancelPayBalancePay(confirmAndCancelPayReq, confirmAndCancelPayBo);
            case POINT_PAY:
                return doWithCancelPayPointPay(confirmAndCancelPayReq, confirmAndCancelPayBo);
            default:
                break;
        }
        return payTransLogPo;
    }

    private PayTransLogPo doWithCancelPayPointPay(ConfirmAndCancelPayReq confirmAndCancelPayReq, ConfirmAndCancelPayBo confirmAndCancelPayBo) {
        try {
            TransResultResp transResultResp = pointTradeRpc.cancelAddPointTrade(confirmAndCancelPayBo.getBizSerial());
            return transService.toPayTransLogPoWithPointConfirm(confirmAndCancelPayReq, transResultResp, confirmAndCancelPayBo, StatusEnum.CANCEL);
        } catch (Exception e) {
            log.error("积分支付cancel异常,confirmAndCancelPayReq:{}", JSON.toJSONString(confirmAndCancelPayReq));
            throw e;
        }
    }

    private PayTransLogPo doWithCancelPayBalancePay(ConfirmAndCancelPayReq confirmAndCancelPayReq, ConfirmAndCancelPayBo confirmAndCancelPayBo) {
        try {
            accountBalanceRpc.cancelDeductBalance(confirmAndCancelPayBo.getBizSerial());
            return transService.toPayTransLogPoWithBalanceConfirm(confirmAndCancelPayReq, confirmAndCancelPayBo, StatusEnum.CANCEL);
        } catch (Exception e) {
            log.error("余额支付cancel异常,confirmAndCancelPayReq:{}", JSON.toJSONString(confirmAndCancelPayReq));
            throw e;
        }
    }

    private PayTransLogPo doWithConfirmPayBo(ConfirmAndCancelPayReq confirmAndCancelPayReq, ConfirmAndCancelPayBo confirmAndCancelPayBo) {
        PayTransLogPo payTransLogPo = new PayTransLogPo();
        switch (confirmAndCancelPayBo.getPayType()) {
            case BALANCE_PAY:
                return doWithConfirmPayBalancePay(confirmAndCancelPayReq, confirmAndCancelPayBo);
            case POINT_PAY:
                return doWithConfirmPayPointPay(confirmAndCancelPayBo, confirmAndCancelPayReq);
            default:
                break;
        }
        return payTransLogPo;
    }

    private PayTransLogPo doWithConfirmPayBalancePay(ConfirmAndCancelPayReq confirmAndCancelPayReq, ConfirmAndCancelPayBo confirmAndCancelPayBo) {
        try {
            accountBalanceRpc.confirmDeductBalance(confirmAndCancelPayBo.getBizSerial());
            return transService.toPayTransLogPoWithBalanceConfirm(confirmAndCancelPayReq, confirmAndCancelPayBo, StatusEnum.DONE);
        } catch (Exception e) {
            log.error("余额支付confirm异常,confirmAndCancelPayReq:{}", JSON.toJSONString(confirmAndCancelPayReq));
            throw e;
        }
    }

    private PayTransLogPo doWithConfirmPayPointPay(ConfirmAndCancelPayBo confirmAndCancelPayBo, ConfirmAndCancelPayReq confirmAndCancelPayReq) {
        TransResultResp transResultResp;
        try {
            transResultResp = pointTradeRpc.confirmAddPointTrade(confirmAndCancelPayBo.getBizSerial());
            return transService.toPayTransLogPoWithPointConfirm(confirmAndCancelPayReq, transResultResp, confirmAndCancelPayBo, StatusEnum.DONE);
        } catch (Exception e) {
            log.error("积分支付confirm异常,confirmAndCancelPayReq:{}", JSON.toJSONString(confirmAndCancelPayReq));
            throw e;
        }
    }

    private PayTransLogPo doWithTryPayBo(TryPayBo tryPayBo) {
        PayTransLogPo payTransLogPo = new PayTransLogPo();
        switch (tryPayBo.getPayType()) {
            case BALANCE_PAY:
                return doWithTryPayBalancePay(tryPayBo);
            case POINT_PAY:
                return doWithTryPayPointPay(tryPayBo);
            default:
                break;
        }
        return payTransLogPo;
    }

    private PayTransLogPo doWithTryPayPointPay(TryPayBo tryPayBo) {
        try {
            TransResultResp transResultResp = pointTradeRpc.tryAddPointTrade(transService.toTryAddPointTradeReq(tryPayBo));
            return transService.toPayTransLogPoWithPointTry(tryPayBo, transResultResp, StatusEnum.INIT);
        } catch (Exception e) {
            log.error("积分支付try异常,tryPayBo:{}", JSON.toJSONString(tryPayBo));
            throw e;
        }
    }

    private PayTransLogPo doWithTryPayBalancePay(TryPayBo tryPayBo) {
        try {
            String accountNo = tryPayBo.getBalancePayReq().getAccountNo();
            UpdateAvailableBalanceReq req = transService.toTryDeductBalanceReq(tryPayBo);
            BalanceResp resp = AccountTypeEnum.CREDIT.equals(req.getAccountType()) ? this.tryLoan(accountNo, req) : this.tryWithdrawBalance(accountNo, req);
            return transService.toPayTransLogPoWithBalanceTry(tryPayBo, StatusEnum.INIT);
        } catch (Exception e) {
            log.error("余额支付try异常,tryPayBo:{}", JSON.toJSONString(tryPayBo));
            throw e;
        }
    }

    private BalanceResp tryLoan(String accountNo, UpdateAvailableBalanceReq req) {
        return accountBalanceRpc.tryLoan(accountNo, req);
    }

    private BalanceResp tryWithdrawBalance(String accountNo, UpdateAvailableBalanceReq req) {
        return accountBalanceRpc.tryWithdrawBalance(accountNo, req);
    }
}
