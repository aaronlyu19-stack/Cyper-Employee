package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.accountingoperation.common.req.manualdeduction.TradeSubmitReq;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * date 2019/6/24
 * time 下午2:39
 *
 * @author lilongsheng
 */
@FeignClient(value = "tradeorder", path = "/tradeorder")
public interface TradeOrderFeignDelegator {

    @PostMapping(value = "/trade/submit")
    JSONObject tradeSubmit(@RequestBody TradeSubmitReq req);
}
