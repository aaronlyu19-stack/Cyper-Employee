package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.accountsettlement.common.request.settlementnotice.OrderStageReq;
import cn.caijiajia.accountsettlement.common.response.ResponseMessage;
import cn.caijiajia.accountsettlement.feignclient.AccountSettlementFeignClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/9/14
 */
@Component
public class AccountSettlementClient {

    @Autowired
    private AccountSettlementFeignClient accountSettlementFeignClient;

    public void pushIncomeResult(OrderStageReq req) {
        ResponseMessage responseMessage = accountSettlementFeignClient.stagePlanPayOffList(req);
        if (Boolean.TRUE.equals(responseMessage.getSuccess())) {
            return;
        }
        throw REExceptionUtils.newClientExceptionWithDevMsg(ErrorCode.ACCOUNT_SETTLEMENT_CALL_ERROR, JSON.toJSONString(responseMessage));
    }
}
