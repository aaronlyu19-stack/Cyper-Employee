package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.fetchdata.MerchantStatisticsReq;
import cn.caijiajia.payment.common.resp.fetchdata.MerchantStatisticsResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2019/12/9
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_FETCH_DATA)
public interface PayFetchDataFeignClient {

    /**
     * 商户维度交易统计
     */
    @PostMapping(value = "/merchantTradeStatistics")
    MerchantStatisticsResp merchantTradeStatistics(@Valid @RequestBody MerchantStatisticsReq req);
}
