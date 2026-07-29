package cn.caijiajia.paymentengine.service.pay.impl;

import cn.caijiajia.accountbalance.common.req.UpdateAvailableBalanceReq;
import cn.caijiajia.paymentengine.common.enums.StatusEnum;
import cn.caijiajia.paymentengine.common.enums.TransResultStatus;
import cn.caijiajia.paymentengine.common.request.BalancePayReq;
import cn.caijiajia.paymentengine.common.request.ConfirmAndCancelPayReq;
import cn.caijiajia.paymentengine.common.request.PointCorePayReq;
import cn.caijiajia.paymentengine.common.request.TryPayReq;
import cn.caijiajia.paymentengine.common.response.PayResp;
import cn.caijiajia.paymentengine.domain.bo.pay.ConfirmAndCancelPayBo;
import cn.caijiajia.paymentengine.domain.bo.pay.PayTransLogPo;
import cn.caijiajia.paymentengine.domain.bo.pay.TryPayBo;
import cn.caijiajia.pointcore.req.AddPendingPointTradeReq;
import cn.caijiajia.pointcore.resp.TransResultResp;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Date:2018/12/16
 * Time:下午7:59
 *
 * @author:lilongsheng
 */
@Service
public class TransService {
    public TryPayBo toTryPayBo(TryPayReq tryPayReq) {
        TryPayBo tryPayBo = new TryPayBo();
        BeanUtils.copyProperties(tryPayReq, tryPayBo);
        return tryPayBo;
    }

    public ConfirmAndCancelPayBo toConfirmOrCancelPayBo(ConfirmAndCancelPayReq confirmAndCancelPayReq) {
        ConfirmAndCancelPayBo confirmAndCancelPayBo = new ConfirmAndCancelPayBo();
        BeanUtils.copyProperties(confirmAndCancelPayReq, confirmAndCancelPayBo);
        return confirmAndCancelPayBo;
    }

    public UpdateAvailableBalanceReq toTryDeductBalanceReq(TryPayBo tryPayBo) {
        UpdateAvailableBalanceReq updateAvailableBalanceReq = new UpdateAvailableBalanceReq();
        BalancePayReq balancePayReq = tryPayBo.getBalancePayReq();
        checkBalanceParameter(balancePayReq);
        updateAvailableBalanceReq.setTransSerial(tryPayBo.getBizSerial());
        updateAvailableBalanceReq.setAmount(tryPayBo.getAmount());
        updateAvailableBalanceReq.setAccountType(balancePayReq.getBalanceType());
        updateAvailableBalanceReq.setEvent(balancePayReq.getEvent());
        return updateAvailableBalanceReq;
    }

    private void checkBalanceParameter(BalancePayReq balancePayReq) {
        Preconditions.checkNotNull(balancePayReq.getAccountNo(), "amount 不能为空");
        Preconditions.checkNotNull(balancePayReq.getBalanceType(), "balanceType 不能为空");
        Preconditions.checkNotNull(balancePayReq.getEvent(), "event 不能为空");
    }

    public AddPendingPointTradeReq toTryAddPointTradeReq(TryPayBo tryPayBo) {
        AddPendingPointTradeReq addPendingPointTradeReq = new AddPendingPointTradeReq();
        PointCorePayReq pointCorePayReq = tryPayBo.getPointCorePayReq();
        checkPointTradeParameter(pointCorePayReq);
        BeanUtils.copyProperties(pointCorePayReq, addPendingPointTradeReq);
        addPendingPointTradeReq.setBizSerial(tryPayBo.getBizSerial());
        addPendingPointTradeReq.setUid(tryPayBo.getUid());
        addPendingPointTradeReq.setValue(tryPayBo.getAmount());
        addPendingPointTradeReq.setTcCode(pointCorePayReq.getTcCode().getCode());
        return addPendingPointTradeReq;
    }

    private void checkPointTradeParameter(PointCorePayReq pointCorePayReq) {
        Preconditions.checkNotNull(pointCorePayReq.getTcCode());
    }

    public PayTransLogPo toPayTransLogPoWithBalanceTry(TryPayBo tryPayBo, StatusEnum statusEnum) {
        PayTransLogPo payTransLogPo = new PayTransLogPo();
        setTryPayPoWithTryPayBo(tryPayBo, payTransLogPo, statusEnum);
        payTransLogPo.setPayParameter((JSONObject) JSON.toJSON(tryPayBo.getBalancePayReq()));
        payTransLogPo.setResult(TransResultStatus.SUCCESS);
        // message 目前未使用
        payTransLogPo.setMessage("");
        return payTransLogPo;
    }

    private void setTryPayPoWithTryPayBo(TryPayBo tryPayBo, PayTransLogPo payTransLogPo, StatusEnum statusEnum) {
        if (tryPayBo.getInsertFlag()) {
            BeanUtils.copyProperties(tryPayBo, payTransLogPo);
            payTransLogPo.setPayId(UUID.randomUUID().toString());
        } else {
            payTransLogPo.setPayType(tryPayBo.getPayType());
            payTransLogPo.setBizSerial(tryPayBo.getBizSerial());
        }
        payTransLogPo.setStatus(statusEnum);
    }

    public PayTransLogPo toPayTransLogPoWithPointTry(TryPayBo tryPayBo, TransResultResp transResultResp, StatusEnum statusEnum) {
        PayTransLogPo payTransLogPo = new PayTransLogPo();
        setTryPayPoWithTryPayBo(tryPayBo, payTransLogPo, statusEnum);
        payTransLogPo.setPayParameter((JSONObject) JSON.toJSON(tryPayBo.getPointCorePayReq()));
        setResultAndMessage(transResultResp, payTransLogPo);
        return payTransLogPo;
    }

    public PayResp toPayResp(PayTransLogPo payTransLogPo) {
        PayResp payResp = new PayResp();
        BeanUtils.copyProperties(payTransLogPo, payResp);
        payResp.setPayChannel(payTransLogPo.getPayType().name());
        return payResp;
    }

    public PayTransLogPo toPayTransLogPoWithBalanceConfirm(ConfirmAndCancelPayReq confirmAndCancelPayReq, ConfirmAndCancelPayBo confirmAndCancelPayBo, StatusEnum status) {
        PayTransLogPo payTransLogPo = setPayTransLogPo(confirmAndCancelPayBo, status);
        payTransLogPo.setResult(TransResultStatus.SUCCESS);
        // message 目前未使用
        payTransLogPo.setMessage("");
        payTransLogPo.setPayParameter((JSONObject) JSON.toJSON(confirmAndCancelPayReq));
        return payTransLogPo;
    }

    public PayTransLogPo toPayTransLogPoWithPointConfirm(ConfirmAndCancelPayReq confirmAndCancelPayReq, TransResultResp transResultResp, ConfirmAndCancelPayBo confirmAndCancelPayBo, StatusEnum status) {
        PayTransLogPo payTransLogPo = setPayTransLogPo(confirmAndCancelPayBo, status);
        setResultAndMessage(transResultResp, payTransLogPo);
        payTransLogPo.setPayParameter((JSONObject) JSON.toJSON(confirmAndCancelPayReq));
        return payTransLogPo;
    }

    private void setResultAndMessage(TransResultResp transResultResp, PayTransLogPo payTransLogPo) {
        if (transResultResp != null) {
            if (transResultResp.getStatus() != null) {
                payTransLogPo.setResult(TransResultStatus.valueOf(transResultResp.getStatus().name()));
            }
            payTransLogPo.setMessage(transResultResp.getMessage());
        }
    }

    private PayTransLogPo setPayTransLogPo(ConfirmAndCancelPayBo confirmAndCancelPayBo, StatusEnum status) {
        PayTransLogPo payTransLogPo = new PayTransLogPo();
        payTransLogPo.setBizSerial(confirmAndCancelPayBo.getBizSerial());
        payTransLogPo.setPayId(confirmAndCancelPayBo.getPayId());
        payTransLogPo.setPayType(confirmAndCancelPayBo.getPayType());
        payTransLogPo.setStatus(status);
        return payTransLogPo;
    }
}
