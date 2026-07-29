package cn.caijiajia.channelcore.integration.http.feign.esign;


import cn.caijiajia.esign.common.bo.SnapshotResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "esign", path = "/esign")
public interface EsignFeignClient {

    @GetMapping("/contract/snapshotsByScene")
    List<SnapshotResponse> snapshotsByScene(@RequestParam(value = "source",required = true) String source,
                                            @RequestParam(value = "bizSerial",required = false) String bizSerial,
                                            @RequestParam(value = "templateCode",required = false) String templateCode,
                                            @RequestParam(value = "uid",required = true) String uid,
                                            @RequestParam(value = "sceneCode",required = false) String sceneCode,
                                            @RequestParam(value = "fromApp",required = false) String fromApp,
                                            @RequestParam(value = "apiChannel",required = false) String apiChannel);

}
