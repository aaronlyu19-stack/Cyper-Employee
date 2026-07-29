package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BalanceLogTypeEnum;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.paymentcore.common.constant.PayBizTypeCode;
import cn.caijiajia.paymentcore.common.constant.PayTradeHandleStatus;
import cn.caijiajia.paymentcore.common.constant.PayTypeEnum;
import cn.caijiajia.paymentcore.common.req.PayReq;
import cn.caijiajia.paymentcore.common.req.PayResultReq;
import cn.caijiajia.paymentcore.common.req.TryPayReq;
import cn.caijiajia.paymentcore.common.req.internal.BalancePayReq;
import cn.caijiajia.paymentcore.common.resp.PayTradeResp;
import cn.caijiajia.repayengine.client.feign.AccountClient;
import cn.caijiajia.repayengine.client.feign.PaymentCoreClient;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.constants.OverPayResultStatus;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 溢缴款账户扣款及扣款结果查询执行类
 *
 * @author liMingLiang
 * @date 2018/12/5
 */
@Slf4j
@Service("overPayRepayPerformer")
public class OverPayRepayPerformerImpl implements IRepayPerformer {

    @Autowired
    private PaymentCoreClient paymentCoreClient;

    @Autowired
    private AccountClient accountClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        if(configFunctions.checkPaymentcoreOfflineGaryByUid(CommonConst.REPAY,deductBill.getUid())){
            Boolean payResult = accountClient.tryBalance(deductBill.getDeductAmount(), deductBill.getIncomeSerialNo(), deductBill.getPayToolItem().getPayInstrumentNo(), BalanceLogTypeEnum.USE);
            return buildRepayQueryResult(deductBill, Boolean.TRUE.equals(payResult) ? PayTradeResp.builder().handleStatus(PayTradeHandleStatus.SUCCESS).handleDesc("成功").submitTradeNo(deductBill.getIncomeSerialNo()).build()
                    :  PayTradeResp.builder().handleStatus( PayTradeHandleStatus.FAILURE).handleDesc("失败").submitTradeNo(deductBill.getIncomeSerialNo()).build());
        }
        String transSerial = deductBill.getIncomeSerialNo();
        BalancePayReq balancePayReq = BalancePayReq.builder()
                .accountNo(deductBill.getPayToolItem().getPayInstrumentNo())
                .balanceType(AccountTypeEnum.DEBIT)
                .event(BalanceLogTypeEnum.USE)
                .build();
        TryPayReq tryPayReq = TryPayReq.builder()
                .uid(deductBill.getUid())
                .amount(deductBill.getDeductAmount())
                .bizSerial(transSerial)
                .payAccount(deductBill.getPayToolItem().getPayInstrumentNo())
                .payType(PayTypeEnum.BALANCE_PAY)
                .balancePayReq(balancePayReq)
                .build();

        PayTradeResp payTradeResp =
                paymentCoreClient.userPay(buildPayReq(deductBill, transSerial, balancePayReq, tryPayReq));
        return buildRepayQueryResult(deductBill, payTradeResp);
    }

    private PayReq buildPayReq(BaseDeductBill deductBill, String transSerial, BalancePayReq balancePayReq, TryPayReq tryPayReq) {
        return PayReq.builder()
                .uid(deductBill.getUid())
                .bizSerial(transSerial)
                .frontBizNo(transSerial)
                .payBizType(PayBizTypeCode.BALANCE)
                .requestSource(CommonConst.REPAY_ENGINE)
                .largeAmount(Long.valueOf(deductBill.getDeductAmount()))
                .payInfo(JSONObject.parseObject(JSONObject.toJSONString(balancePayReq)))
                .extend(JSONObject.parseObject(JSONObject.toJSONString(tryPayReq)))
                .build();
    }

    @Override
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {

        PayTradeResp payTradeResp =
                paymentCoreClient.queryPayResult(buildQueryOverPayResultReq(deductBill));
        return buildRepayQueryResult(deductBill, payTradeResp);
    }


    private RepayQueryResult buildRepayQueryResult(BaseDeductBill deductBill, PayTradeResp payTradeResp) {
        String handleStatus = payTradeResp.getHandleStatus().name();
        RepayQueryResult.RepayResult result = RepayQueryResult.RepayResult.UNKNOWN;
        if (OverPayResultStatus.SUCCESS.name().equals(handleStatus) || OverPayResultStatus.PART_SUCCESS.name().equals(handleStatus)) {
            // 溢缴款扣款成功处理
            result = RepayQueryResult.RepayResult.SUCCESS;
        }
        if (OverPayResultStatus.FAILURE.name().equals(handleStatus) || OverPayResultStatus.INIT_ABORT.name().equals(handleStatus)) {
            // 溢缴款扣款失败处理
            result = RepayQueryResult.RepayResult.FAILED;
        }
        return buildRepayQueryResult(deductBill, result, payTradeResp);
    }

    private RepayQueryResult buildRepayQueryResult(BaseDeductBill deductBill, RepayQueryResult.RepayResult result, PayTradeResp payTradeResp) {
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(result);
        repayResult.setSuccessAmount(getSuccessAmount(deductBill, result));
        repayResult.fetchExtInfo().setRepayChannel(PayType.BALANCE_PAY.name());
        repayResult.fetchExtInfo().setMessage(payTradeResp.getHandleDesc());
        repayResult.fetchExtInfo().setTradeNo(payTradeResp.getSubmitTradeNo());
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && StringUtils.isBlank(repayResult.fetchExtInfo().getRepayChannel())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "溢缴款");
        }
        return repayResult;
    }

    private PayResultReq buildQueryOverPayResultReq(BaseDeductBill deductBill) {
        return PayResultReq.builder()
                .bizSerial(deductBill.getIncomeSerialNo())
                .build();
    }


    private int getSuccessAmount(BaseDeductBill deductBill, RepayQueryResult.RepayResult result) {
        if (result == RepayQueryResult.RepayResult.SUCCESS) {
            return deductBill.getDeductAmount();
        }
        return 0;
    }
}
