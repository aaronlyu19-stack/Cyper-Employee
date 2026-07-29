package cn.caijiajia.hbloandeal.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "efuel", path = "/efuel")
public interface EfuelFeignClient {

    @GetMapping("/users/{identifier}/tags")
    Map<String, Object> beiDouGrayTag(@PathVariable("identifier") String identifier
            , @RequestParam("idType") String idType
            , @RequestParam("tagIds") String tagIds);
}
