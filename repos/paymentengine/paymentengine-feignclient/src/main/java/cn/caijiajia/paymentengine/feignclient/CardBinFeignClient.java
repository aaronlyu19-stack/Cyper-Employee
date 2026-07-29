package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.response.CardBinResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = "paymentengine", path = "/paymentengine/cardBin")
public interface CardBinFeignClient {

    /**
     * 银行卡bin查询
     * @param cardNo 卡号，必传
     * @param cardType 卡类型，可为空。
     *                 优先查卡系统；查询不到时，通过payment系统查询银联获取
     * @return 卡bin信息
     */
    @GetMapping("/getCardBin")
    CardBinResp getCardBin(@RequestParam("cardNo") String cardNo,
                           @RequestParam(name = "cardType",required = false) String cardType,@RequestParam(name = "validateLength",required = false) Boolean validateLength);
}
