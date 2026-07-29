package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.standingbook.common.req.DeductEventReq;
import cn.caijiajia.standingbook.common.req.banksplitprofits.BankSplitProfitsReq;
import cn.caijiajia.standingbook.common.resp.splitprofit.ResponseMessage;
import cn.caijiajia.standingbook.feignclient.BankSplitProfitsFeignClient;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2020/7/16
 */
@Component
public class StandingBookClient {

    @Autowired
    private StandingBookFeignClient standingBookFeignClient;

    @Autowired
    private BankSplitProfitsFeignClient bankSplitProfitsFeignClient;

    public void deductResultNotice(DeductEventReq req) {
        standingBookFeignClient.receiveDeductionRecord(req);
    }

    public void pushClearingResult(BankSplitProfitsReq req) {
        ResponseMessage responseMessage = bankSplitProfitsFeignClient.receiveBankSplitProfits(req);
        if (responseMessage == null || BooleanUtils.isNotTrue(responseMessage.getSuccess())) {
            throw REExceptionUtils.newClientException(ErrorCode.RPC_RESPONSE_ERROR, "StandingBook-receiveBankSplitProfits");
        }
    }
}
