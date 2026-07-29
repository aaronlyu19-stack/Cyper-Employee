package cn.caijiajia.channelcore.integration.http.feign.etunnel;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author zhajian
 * @description EtunnelFeignClient
 * @date 2021/12/04 3:04 下午
 */
@FeignClient(name = "etunnel", path = "/etunnel")
public interface EtunnelFeignClient {

    @GetMapping({"/outerusers/{identifiers}/tags"})
    List<Map<String, String>> getDecodeData(@PathVariable("identifiers") String identifiers
            , @RequestParam(value = "idType") String idType, @RequestParam(value = "r_e") String r_e);
}
