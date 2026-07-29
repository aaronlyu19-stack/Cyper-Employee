package cn.caijiajia.channelcore.integration.http.feign.deviceinfo;


import cn.caijiajia.deviceinfo.common.req.ThirdPartyDeviceInfoReq;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(name = "deviceinfo", path = "/deviceinfo")
public interface DeviceInfoFeignClient {

    @PostMapping(value = "/deviceinfo/thirdparty")
    String saveThirdPartyDeviceInfo(@RequestBody ThirdPartyDeviceInfoReq thirdPartyDeviceInfoReq);
}
