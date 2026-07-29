package cn.caijiajia.lendengine.client.delegator;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

/**
 * Created by zengxiaojie on 2019/08/05.
 */
@FeignClient(value = "adlink", path = "/adlink")
public interface AdLinkDelegator {

    /**
     * 获取DSP数据
     *
     * @param params 请求参数
     * @return DSP数据
     */
    @GetMapping("/dsp/trace")
    Map<String, Object> dspTrace(@RequestParam Map<String, String> params);

}
