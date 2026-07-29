package cn.caijiajia.channelcore.integration.http.feign.productbase;

import cn.caijiajia.productbase.common.resp.UserProductInfoResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;


@FeignClient(name="productbase", path = "/productbase")
public interface ProductBaseFeignClient {


    @GetMapping(value = "/user/productInfo/{uid}")
    UserProductInfoResp getUserProductInfo(@PathVariable("uid") String uid);

}
