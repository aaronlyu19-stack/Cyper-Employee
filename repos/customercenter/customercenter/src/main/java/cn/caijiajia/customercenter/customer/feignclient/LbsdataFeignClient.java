package cn.caijiajia.customercenter.customer.feignclient;

import cn.caijiajia.customercenter.customer.feignclient.reps.LbsInfoBO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 调用 lbsdata 接口
 *
 * @author 付晓飞
 * @date 2024/10/30 19:29
 */
@FeignClient(name = "${feign.lbsdata.name:lbsdata}",path = "/${feign.lbsdata.name:lbsdata}")
public interface LbsdataFeignClient {

    /**
     * 根据 uid 查询 LBS 信息
     *
     * @param uid 用户 uid
     * @return LBS 信息
     */
    @GetMapping("/lbs/getLbsByUid")
    LbsInfoBO getLbsByUid(@RequestParam(value = "uid") String uid);
}