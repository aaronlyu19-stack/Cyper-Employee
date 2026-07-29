package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.resp.CardBinResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 银行卡bin信息的feignclient
 * @version 1.0.0
 * @date 2021/9/26
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_CARD_BIN)
public interface CardBinFeignClient {

    @GetMapping("/getCardBin/{cardNo}")
    CardBinResp getCardBin(@PathVariable("cardNo") String cardNo);
}
