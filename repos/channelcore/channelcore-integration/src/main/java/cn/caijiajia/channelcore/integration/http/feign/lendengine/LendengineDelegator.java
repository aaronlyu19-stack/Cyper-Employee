package cn.caijiajia.channelcore.integration.http.feign.lendengine;

import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.req.LendSubmitReq;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.common.resp.LendSubmitResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import javax.validation.Valid;
import java.util.Map;


@FeignClient(value = "lendengine", path = "/lendengine")
public interface LendengineDelegator {

    @PostMapping("/lend/lend_submit")
    LendSubmitResp submitLend(@RequestBody LendSubmitReq req);

    @PostMapping("/lend/lend_confirm")
    LendConfirmResp confirmLend(@Valid @RequestBody LendConfirmReq req);

    @GetMapping("/lend/lend_scheme")
    LendSchemeTrailResp trailLendScheme(@RequestParam Map<String,String> params);

}