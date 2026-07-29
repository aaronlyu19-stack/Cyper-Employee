package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.common.bo.LendEquityBo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import cn.caijiajia.lendengine.controller.util.LERespUtil;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendview.ILendViewService;
import cn.caijiajia.lendengine.service.lightasset.ILightAssetService;
import cn.caijiajia.lendengine.service.rebuild.RebuildOrderQueryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * Name: cn.caijiajia.lendengine.controller<br>
 * Date: 2020-04-24<br>
 * Time: 17:09<br>
 *
 * @author zhangzhiwei
 */
@RestController
@RequestMapping("/orderview")
@Api(tags = {"借款订单信息查询"})
public class LendOrderViewController {

    @Resource
    private ILightAssetService lightAssetService;

    @Autowired
    private RebuildOrderQueryService rebuildOrderQueryService;

    @Autowired
    private ILendViewService lendViewService;

    @Autowired
    private ILendRecordService lendRecordService;

    @Autowired
    private EquityService equityService;


    @RequestMapping(value = "/lightAssetOrders/query", method = RequestMethod.POST)
    @ApiOperation("订单信息查询-轻资产")
    public List<LightAssetOrderResp> queryLightAssetOrders(@RequestBody LightAssetOrderReq lightAssetOrderReq) {

        return lightAssetService.queryLightAssetOrderInfo(lightAssetOrderReq);
    }

    /**
     * 重建订单信息查询
     *
     * @param rebuildOrderReq
     * @return
     */
    @RequestMapping(value = "/rebuildOrder/query", method = RequestMethod.GET)
    @ApiOperation("订单信息查询-重建订单")
    public QueryRebuildOrderResp rebuildOrderQuery(@Valid QueryRebuildOrderReq rebuildOrderReq) {
        return rebuildOrderQueryService.rebuildOrderQuery(rebuildOrderReq);
    }

    /**
     * 订单信息查询(轻重，默认不查还享花)
     *
     * @param queryOrderInfoReq
     * @return
     */
    @RequestMapping(value = "/orderInfo/query", method = RequestMethod.POST)
    @ApiOperation("订单信息查询-轻重，默认不查还享花")
    public QueryOrderInfoResp orderInfoQuery(@Valid @RequestBody QueryOrderInfoReq queryOrderInfoReq) {
        return lendViewService.queryOrderInfo(queryOrderInfoReq);
    }

    /**
     * 权益hold单中订单信息查询，不存在权益hold单订单则返回空
     *
     * @param equityOrderInfoReq 权益hold单订单信息查询req
     * @return 权益hold单订单查询返回信息
     */
    @ApiOperation("权益hold单中订单信息查询")
    @RequestMapping(value = "/equityOrder/query", method = RequestMethod.POST)
    public EquityOrderInfoResp equityOrderInfoQuery(@Valid @RequestBody EquityOrderInfoReq equityOrderInfoReq) {
        return lendViewService.queryEquityOrderInfo(equityOrderInfoReq);
    }


    /**
     * 放款记录信息查询(默认不查借款快照大字段)
     *
     * @param queryLendRecordReq
     * @return
     */
    @RequestMapping(value = "/lendRecord/query", method = RequestMethod.POST)
    @ApiOperation("放款记录信息查询-默认不查借款快照大字段")
    public List<LendRecordResp> lendRecordQuery(@RequestBody QueryLendRecordReq queryLendRecordReq) {
        return lendRecordService.getListByOrderNoOrBizSerial(queryLendRecordReq.getOrderNo());
    }

    /**
     * 放款记录信息查询（主要给资金对接小贷和ZHX使用）    *
     *
     * @param queryLendRecordReq
     * @return
     */
    @RequestMapping(value = "/orderInfo", method = RequestMethod.POST)
    @ApiOperation("借款订单信息查询 ")
    public OrderInfoResp lendOrderInfoQuery(@RequestBody QueryLendRecordReq queryLendRecordReq) {
        return lendRecordService.getOrderInfo(queryLendRecordReq.getOrderNo());
    }

    @PostMapping(value = "/lend_equities")
    @ApiOperation("查询借款权益")
    public LendEquitiesResp lendEquity(@RequestBody List<String> orderNos) {
        if (CollectionUtils.isEmpty(orderNos)) {
            return LERespUtil.respSuccess(new LendEquitiesResp());
        }
        if (orderNos.size() > 200) {
            return LERespUtil.respFail(new LendEquitiesResp(), ErrorRspCode.PARAM_ERROR);
        }
        List<LendEquityBo> lendEquityBos = equityService.queryEquity(orderNos);
        return LERespUtil.respSuccess(new LendEquitiesResp(lendEquityBos));
    }

    @RequestMapping(value = "/close/check", method = RequestMethod.GET)
    @ApiOperation("借款订单状态注销校验(包含借款预借款)")
    public OrderStatusCheckResp closeOrderStatusCheck(@RequestParam("uid") String uid) {
        return lendViewService.closeOrderStatusCheck(uid);
    }

}