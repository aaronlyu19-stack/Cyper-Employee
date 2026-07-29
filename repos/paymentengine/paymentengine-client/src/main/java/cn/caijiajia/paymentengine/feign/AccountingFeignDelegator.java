package cn.caijiajia.paymentengine.feign;

import cn.caijiajia.accountbalance.common.req.TradeEventReq;
import cn.caijiajia.accountbalance.common.req.tc.TradeLogReq;
import cn.caijiajia.accountbalance.common.resp.TradeEventResp;
import cn.caijiajia.accountbalance.common.resp.tc.TradeLogResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2019-08-19 10:56
 */
@FeignClient(name = "accounting", path = "/accounting")
public interface AccountingFeignDelegator {

    @RequestMapping(value = "/tradeEvents", method = RequestMethod.POST)
    TradeEventResp tradeEvents(@RequestBody TradeEventReq req);

    @RequestMapping(value = "/batchTradeEvents", method = RequestMethod.POST)
    List<TradeEventResp> batchTradeEvents(@RequestBody List<TradeEventReq> req);

    /**
     * 接收交易记录,生成TC
     *
     * @param tradeLogReqList
     * @return
     */
    @PostMapping("/tc/trade-log")
    List<TradeLogResp> receiveTradeLog(@RequestBody @Valid List<TradeLogReq> tradeLogReqList);
}
