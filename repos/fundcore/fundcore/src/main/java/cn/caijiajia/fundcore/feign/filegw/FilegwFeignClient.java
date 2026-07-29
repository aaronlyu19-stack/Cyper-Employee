package cn.caijiajia.fundcore.feign.filegw;

import cn.caijiajia.filegw.common.req.HistoryDaysTransferReq;
import cn.caijiajia.filegw.common.resp.HistoryDaysTransferResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 文件网关
 * @date 20230329
 * @author cyt
 */
@FeignClient(value = "filegw", path = "/filegw")
public interface FilegwFeignClient {

    /**
     * 历史补传接口
     * @param req
     * @return
     */
    @PostMapping("/mgr/historyDaysTransfer")
    HistoryDaysTransferResp historyDaysTransfer(@Valid @RequestBody HistoryDaysTransferReq req);
}
