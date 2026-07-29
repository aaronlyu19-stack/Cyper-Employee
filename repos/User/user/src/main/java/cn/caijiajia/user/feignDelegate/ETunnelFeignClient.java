package cn.caijiajia.user.feignDelegate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "etunnel", path = "/etunnel")
public interface ETunnelFeignClient {

    @RequestMapping(value = "/outerusers/{identifiers}/tags", method = RequestMethod.GET)
    List<Map<String,String>> getUserTags(@PathVariable("identifiers") String identifiers,
                                         @RequestParam("idType") String idType,
                                         @RequestParam("cols") String cols,
                                         @RequestParam("tagIds")  String tagIds,
                                         @RequestParam("tagIdentifiers") String tagIdentifiers);
}