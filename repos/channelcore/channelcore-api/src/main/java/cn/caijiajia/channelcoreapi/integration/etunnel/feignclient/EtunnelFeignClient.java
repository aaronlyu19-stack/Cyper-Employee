package cn.caijiajia.channelcoreapi.integration.etunnel.feignclient;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 解密md5
 *
 * @author 黄士民
 * @date 2025/1/8 14:31
 */
@FeignClient(name = "etunnel", path = "/etunnel")
public interface EtunnelFeignClient {

    /**
     * 解密md5
     *
     * @param identifiers 主键
     * @param idType      md5类型
     * @param r_e         调用方
     * @return List<Map < String, String>>
     */
    @GetMapping({"/outerusers/{identifiers}/tags"})
    List<Map<String, String>> getDecodeData(@PathVariable("identifiers") String identifiers
            , @RequestParam(value = "idType") String idType, @RequestParam(value = "r_e") String r_e);
}

