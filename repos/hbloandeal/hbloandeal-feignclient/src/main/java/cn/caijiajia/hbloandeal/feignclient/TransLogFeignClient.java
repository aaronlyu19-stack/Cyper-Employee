package cn.caijiajia.hbloandeal.feignclient;

import cn.caijiajia.hbloandeal.common.bo.RebuildLendRecordResponse;
import cn.caijiajia.hbloandeal.contants.ServiceConstant;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(value = ServiceConstant.SERVICE_NAME, path = ServiceConstant.ROOT_URL)
public interface TransLogFeignClient {

    /**
     * 失败订单重建
     * @parm uid
     * @param orderNo
     * @return
     */
    @PostMapping("/transLog/rebuild/lendRecord")
    RebuildLendRecordResponse transLogList(@RequestParam("uid") String uid, @RequestParam("orderNo") String orderNo);
}
