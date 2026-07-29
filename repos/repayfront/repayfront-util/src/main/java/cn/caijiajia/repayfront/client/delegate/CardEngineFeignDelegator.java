package cn.caijiajia.repayfront.client.delegate;

import cn.caijiajia.cardengine.common.resp.DefaultDebitCardResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;


@FeignClient(value = "cardengine",path = "/cardengine")
public interface CardEngineFeignDelegator {

    @RequestMapping(value = "/card/debit/default_card", method = RequestMethod.GET)
    DefaultDebitCardResp getDefaultDebitCard(@RequestParam Map<String,Object> params);


}
