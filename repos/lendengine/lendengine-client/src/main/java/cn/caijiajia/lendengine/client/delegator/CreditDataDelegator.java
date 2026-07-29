package cn.caijiajia.lendengine.client.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Created by zengxiaojie on 2019/08/06.
 */
//@FeignClient(name = "creditdata")
//@RequestMapping("/creditdata")
public interface CreditDataDelegator {

//    @GetMapping("/rhReport/source/{uid}")
    String getRhReportSource(@PathVariable("uid") String uid);
}
