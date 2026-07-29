package cn.caijiajia.paymentengine.feign;

import cn.caijiajia.pointcore.req.AddPendingPointTradeReq;
import cn.caijiajia.pointcore.resp.TransResultResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

@FeignClient(value = "pointcore",path = "/pointcore")
public interface PointCoreFeignDelegate {

    @RequestMapping(value = "/pointTrades/{bizSerial}/cancelAdd", method = RequestMethod.DELETE)
    TransResultResp cancelAddPointTrade(@PathVariable("bizSerial") String bizSerial);

    @RequestMapping(value = "/pointTrades/{bizSerial}/confirmAdd", method = RequestMethod.PUT)
    TransResultResp confirmAddPointTrade(@PathVariable("bizSerial") String bizSerial);

    @RequestMapping(value = "/pointTrades/tryAdd", method = RequestMethod.POST)
    TransResultResp tryAddPointTrade(@RequestBody AddPendingPointTradeReq req);

}
