package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.accountbalance.common.constant.BalanceLogTypeEnum;
import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @create 2019-02-19 11:31
 */
@Service
public class BalanceWithdrawResolver extends AbstractCommonPayResolver {

    @Override
    public PayResultBo pay(PayParams payParams) {
        BalanceWithdrawPayInfo balanceWithdrawPayInfo = JSONObject.parseObject(payParams.getPayInfo(), BalanceWithdrawPayInfo.class);
        TryBalanceResult tryBalanceResult = pcFunctions.tryBalance(payParams.getAmount().intValue(), payParams.getPayTradeNo(), balanceWithdrawPayInfo.getAccountNo(), BalanceLogTypeEnum.WITHDRAW);
        if (tryBalanceResult.isSuccess()) {
            return pcFunctions.merchPay(balanceWithdrawPayInfo.getMerchPayReq(), payParams.getPayTradeNo());
        } else {
            return pcFunctions.buildPayResultBo(tryBalanceResult.getMsg(), null, payParams.getPayTradeNo(), null, PayResultCode.FAILURE, null);
        }
    }

    @Override
    public PayTradeOutput dealPayResult(PayResultBo payResultBo) {
        return pcFunctions.dealBalancePayResult(payResultBo);
    }

    @Override
    public PayResultBo getPayResult(PayTradeBo payTradeBo) {
        BalanceWithdrawPayInfo balanceWithdrawPayInfo = JSONObject.parseObject(payTradeBo.getPayInfo(), BalanceWithdrawPayInfo.class);
        return pcFunctions.getPayResult(balanceWithdrawPayInfo.getMerchPayReq().getBizCode(), payTradeBo.getPayTradeNo());
    }
}
