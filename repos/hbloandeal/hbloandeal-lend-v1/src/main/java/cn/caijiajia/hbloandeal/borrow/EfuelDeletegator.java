package cn.caijiajia.hbloandeal.borrow;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * @author: create by wangtingting
 * @version: v1.0
 * @description: cn.caijiajia.hbloandeal.lend
 * @date:2020/9/3
 **/
@FeignClient(name = "efuel", path = "/efuel")
public interface EfuelDeletegator {

    @GetMapping("/users/{identifier}/tags")
    Map<String, Object> beiDouGrayTag(@PathVariable("identifier") String identifier
            , @RequestParam("idType") String idType
            , @RequestParam("tagIds") String tagIds);
}
