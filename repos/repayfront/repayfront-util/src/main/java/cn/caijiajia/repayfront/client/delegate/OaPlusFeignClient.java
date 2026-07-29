package cn.caijiajia.repayfront.client.delegate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;


@FeignClient(value = "oaplus",path = "/oaplus")
public interface OaPlusFeignClient {

    @GetMapping(value = "/work-order-processes/{processKey}/work-orders/{orderNo}")
    String bpmResult(@PathVariable("processKey") String processKey, @PathVariable("orderNo") String orderNo);
}
