package cn.caijiajia.lendengine.feignclient;

import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * @author handian
 * @Date 2021/11/23 19:40
 * @Description:
 */
@FeignClient(value = "lendengine", path = "/lendengine/orderview")
public interface LendViewFeignClient {

    /**
     * 重建订单信息查询
     *
     * @param params request对象 {@link QueryRebuildOrderReq}
     * @return
     */
    @ApiModelProperty("request对象是：QueryRebuildOrderReq")
    @GetMapping(value = "/rebuildOrder/query")
    QueryRebuildOrderResp rebuildOrderQuery(@RequestParam Map<String, String> params);

    /**
     * 轻资产订单查询
     *
     * @param req
     * @return
     */
    @PostMapping("/lightAssetOrders/query")
    List<LightAssetOrderResp> lightAssetOrderQuery(@Valid @RequestBody LightAssetOrderReq req);

    /**
     * 订单信息查询
     *
     * @param queryOrderInfoReq
     * @return
     */
    @PostMapping(value = "/orderInfo/query")
    QueryOrderInfoResp orderInfoQuery(@Valid @RequestBody QueryOrderInfoReq queryOrderInfoReq);

    /**
     * 权益hold单订单查询
     *
     * @param equityOrderInfoReq 权益hold单订单查询参数
     * @return 订单信息
     */
    @RequestMapping(value = "/equityOrder/query", method = RequestMethod.POST)
    EquityOrderInfoResp equityOrderInfoQuery(@Valid @RequestBody EquityOrderInfoReq equityOrderInfoReq);

    /**
     * 放款记录查询-默认不查询借款快照大字段
     *
     * @param queryLendRecordReq
     * @return
     */
    @PostMapping(value = "/lendRecord/query")
    List<LendRecordResp> lendRecordQuery(@RequestBody QueryLendRecordReq queryLendRecordReq);


    /**
     * 放款记录信息查询（主要给资金对接小贷和ZHX使用）
     *
     * @param queryLendRecordReq 查新信息
     * @return 订单信息
     */
    @PostMapping(value = "/orderInfo")
    OrderInfoResp lendOrderInfoQuery(@RequestBody QueryLendRecordReq queryLendRecordReq);

    /**
     * 查询借款权益
     *
     * @param orderNos 借款订单号
     * @return 权益信息
     */
    @PostMapping(value = "/lend_equities")
    LendEquitiesResp lendEquity(@RequestBody List<String> orderNos);

    /**
     * 借款订单状态注销校验(包含借款预借款)
     *
     * @param uid 用户uid
     * @return 校验结果
     */
    @GetMapping(value = "/close/check")
    OrderStatusCheckResp closeOrderStatusCheck(@RequestParam("uid") String uid);
}
