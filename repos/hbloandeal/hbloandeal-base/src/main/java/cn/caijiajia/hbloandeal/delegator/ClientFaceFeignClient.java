package cn.caijiajia.hbloandeal.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "clientface", path = "/clientface")
public interface ClientFaceFeignClient {

    @GetMapping("/announcements/{type}")
    Map<String, Object> getAnnouncements(@PathVariable("type") String type);
}
