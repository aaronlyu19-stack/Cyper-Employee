package cn.caijiajia.paymentengine.service.resolver;

import cn.caijiajia.accountbalance.common.constant.BalanceLogTypeEnum;
import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.service.base.AbstractCommonPayResolver;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

/**
 * @author wuxiaoxing
 * @create 2019-02-28 16:12
 */
@Service
public class BalancePayResolver extends AbstractCommonPayResolver {

    @Override
    public PayResultBo pay(PayParams payParams) {
        JSONObject jsonObject = JSON.parseObject(payParams.getPayInfo());
        TryBalanceResult tryBalanceResult = pcFunctions.tryBalance(payParams.getAmount().intValue(), payParams.getPayTradeNo(), jsonObject.getString("accountNo"), BalanceLogTypeEnum.USE);
        if (tryBalanceResult.isSuccess()) {
            return pcFunctions.buildPayResultBo(tryBalanceResult.getMsg(), null, payParams.getPayTradeNo(), JSON.parseObject(JSON.toJSONString(tryBalanceResult)), PayResultCode.SUCCESS, null);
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
        return pcFunctions.getTryPayResult(payTradeBo);
    }
}
