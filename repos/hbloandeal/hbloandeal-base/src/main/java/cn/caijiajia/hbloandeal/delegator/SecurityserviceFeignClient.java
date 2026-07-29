package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.hbloandeal.bo.DecryptedRequest;
import cn.caijiajia.hbloandeal.common.bo.CipherTextForm;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(value = "securityservice", path = "/securityservice")
public interface SecurityserviceFeignClient {
    @PostMapping("/decrypt")
    DecryptedRequest decrypt(CipherTextForm cipherTextForm);
}
