package cn.caijiajia.payment.controller.fetchresult;

import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoOverviewReq;
import cn.caijiajia.payment.common.req.fetchdata.payconfig.MerchantIdInfoReq;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoOverviewResp;
import cn.caijiajia.payment.common.resp.fetchdata.payconfig.MerchantIdInfoResp;
import cn.caijiajia.payment.service.configmanage.payconfig.IPayConfigOuterFetchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @author chencheng
 * @date 2017/9/12
 */
@RestController
@Api(description = "商户号配置获取")
@RequestMapping("fetchConfig")
public class FetchConfigController {

    @Autowired
    private IPayConfigOuterFetchService payConfigFetchService;

    @PostMapping(value = "/merchantIdInfoOverview")
    @ApiOperation("商户号概览信息")
    public MerchantIdInfoOverviewResp fetchMerchantIdInfoOverview(@Valid @RequestBody MerchantIdInfoOverviewReq req) {
        return payConfigFetchService.fetchMerchantIdInfoOverview(req);
    }

    @PostMapping(value = "/merchantIdInfo")
    @ApiOperation("商户号详情")
    public MerchantIdInfoResp fetchMerchantIdInfo(@Valid @RequestBody MerchantIdInfoReq req) {
        return payConfigFetchService.fetchMerchantIdInfo(req);
    }

}
