package cn.caijiajia.lendengine.controller;

import cn.caijiajia.lendengine.common.req.lendmgr.PollOrderQueryReq;
import cn.caijiajia.lendengine.common.req.lendmgr.StockOrderDetailQueryReq;
import cn.caijiajia.lendengine.common.req.lendmgr.StockOrderQueryReq;
import cn.caijiajia.lendengine.common.resp.lendmgr.PollOrderQueryResp;
import cn.caijiajia.lendengine.common.resp.lendmgr.StockOrderDetailResp;
import cn.caijiajia.lendengine.common.resp.lendmgr.StockOrderQueryResp;
import cn.caijiajia.lendengine.service.hotfix.FixRequestRiskAccountService;
import cn.caijiajia.lendengine.service.lendmgr.LendmgrService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * Name: cn.caijiajia.lendengine.controller<br>
 * Date: 2020-04-14<br>
 * Time: 15:24<br>
 *
 * @author zhangzhiwei
 */
@RestController
@RequestMapping("/mgr")
@Slf4j
@Api(tags = "le提供给摩卡页面功能")
public class LendMgrController {

    @Resource
    private LendmgrService lendmgrService;

    @Resource
    private FixRequestRiskAccountService fixRequestRiskAccountService;

    @ApiOperation("轮询放款查询")
    @RequestMapping(value = "/pollOrderList", method = RequestMethod.POST)
    public PollOrderQueryResp queryPollOrder(@RequestBody PollOrderQueryReq pollOrderQueryReq) {
        return lendmgrService.queryPollOrder(pollOrderQueryReq);
    }

    @ApiOperation("积压订单报表")
    @RequestMapping(value = "/stockOrderList", method = RequestMethod.POST)
    public StockOrderQueryResp queryStackOrderData(@RequestBody StockOrderQueryReq stockOrderQueryReq) {
        return lendmgrService.queryStackOrderData(stockOrderQueryReq);
    }

    @ApiOperation("积压订单详情")
    @RequestMapping(value = "/stockOrderDetail", method = RequestMethod.POST)
    public StockOrderDetailResp queryStockOrderDetail(@RequestBody StockOrderDetailQueryReq stockOrderDetailQueryReq) {
        return lendmgrService.queryStockOrderDetail(stockOrderDetailQueryReq);
    }

    @RequestMapping(value = "/test/{date}", method = RequestMethod.GET)
    public void test(@PathVariable String date) {
        fixRequestRiskAccountService.execute(date);
    }
}
