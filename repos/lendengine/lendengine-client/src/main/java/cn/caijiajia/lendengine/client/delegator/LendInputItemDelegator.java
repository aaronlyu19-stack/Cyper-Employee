package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.loan.common.req.GetItemValueReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/05.
 */
@FeignClient(value = "loan", path = "/loan")
public interface LendInputItemDelegator {

    @PostMapping("/lend/getInputItemsValue")
    Map<String,Object> getLendItemValues (@RequestBody GetItemValueReq getItemValueReq);

    @GetMapping("/lend/getLendInputParams")
    Map<String, Object> getLendInputParams(@RequestParam(name = "uid") String uid);


}
