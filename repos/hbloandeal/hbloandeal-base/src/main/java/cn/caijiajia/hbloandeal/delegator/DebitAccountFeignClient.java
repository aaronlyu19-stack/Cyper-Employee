package cn.caijiajia.hbloandeal.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * Created by gyk
 */
@FeignClient(name = "debitaccount", path = "/debitaccount")
public interface DebitAccountFeignClient {

    /**
     * 开户 by WEBANK
     */
    @PostMapping("/openAccount")
    void openAccountByWEBANK(@RequestBody Map<String, String> params);
}
