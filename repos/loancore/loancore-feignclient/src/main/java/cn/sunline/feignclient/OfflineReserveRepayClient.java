package cn.sunline.feignclient;

import cn.sunline.cls.own.service.api.tfc.repay.proto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

/**
 * <pre>
 * 预约线下还款feignclient
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/6/28
 */
@ResponseBody
@FeignClient(name = "loancore", path = "/loancore")
public interface OfflineReserveRepayClient {

    /**
     * 线下预约还款
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/saveOfflineRepayReserveInfo", method = RequestMethod.POST)
    OfflineReserveRepayResp offlineReserveRepay(@RequestBody OfflineReserveRepayReq req);

    /**
     * 更新预约明细
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/updateReserveDetail", method = RequestMethod.POST)
    OfflineReserveDetailResp updateReserveDetail(@RequestBody OfflineReserveDetailReq req);

    /**
     * 查询线下预约还款信息
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "query/offlineRepayReserveInfo", method = RequestMethod.POST)
    OfflineReserveRepayQueryResp queryOfflineRepayReserveInfo(@RequestBody OfflineReserveRepayQueryReq req);

    /**
     * 分页查询线下预约还款信息
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "query/page/offlineRepayReserveInfo", method = RequestMethod.POST)
    OfflineReserveRepayPageQueryResp queryPageOfflineRepayReserveInfo(@RequestBody OfflineReserveRepayPageQueryReq req);

}
