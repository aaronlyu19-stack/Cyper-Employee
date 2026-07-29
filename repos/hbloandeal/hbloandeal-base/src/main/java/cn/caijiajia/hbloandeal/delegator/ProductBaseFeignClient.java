package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.productbase.common.req.GetVCodeV2Req;
import cn.caijiajia.productbase.common.req.ValidVCodeReq;
import cn.caijiajia.productbase.common.resp.GetVCodeResp;
import cn.caijiajia.productbase.common.resp.ValidVCodeResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * LoanStageOrderFeignClient
 *
 * @author: huang_jiangling
 * @date: 2019-08-22
 **/
@FeignClient(name = "productbase", path = "/productbase")
public interface ProductBaseFeignClient {

    @PostMapping("/vcode/send/v2")
    GetVCodeResp getVCodeV2(@RequestBody GetVCodeV2Req getVCodeV2Req);

    @PostMapping("/vcode/valid")
    ValidVCodeResp validVCodeAndBindCard(@RequestBody ValidVCodeReq validVCodeReq);
}
