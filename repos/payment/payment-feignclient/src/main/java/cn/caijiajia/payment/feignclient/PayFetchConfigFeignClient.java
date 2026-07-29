package cn.caijiajia.payment.feignclient;

import cn.caijiajia.payment.common.feignclient.constants.PaymentServiceConstant;
import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoOverviewReq;
import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoReq;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoOverviewResp;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
@FeignClient(value = PaymentServiceConstant.SERVICE_NAME, path = PaymentServiceConstant.URL_FETCH_CONFIG)
public interface PayFetchConfigFeignClient {

    /**
     * 商户号概览信息
     */
    @PostMapping(value = "/merchantIdInfoOverview")
    MerchantIdInfoOverviewResp fetchMerchantIdInfoOverview(@Valid @RequestBody MerchantIdInfoOverviewReq req);

    /**
     * 商户号详情
     */
    @PostMapping(value = "/merchantIdInfo")
    MerchantIdInfoResp fetchMerchantIdInfo(@Valid @RequestBody MerchantIdInfoReq req);
}
