package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.req.FraudOrderQueryReq;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryReq;
import cn.caijiajia.accountingoperation.common.resp.FraudOrderQueryResp;
import cn.caijiajia.accountingoperation.common.resp.OrderInfoQueryResp;
import cn.caijiajia.accountingoperation.constant.ErrorResponseConstants;
import cn.caijiajia.accountingoperation.service.order.orderinfo.StageOrderService;
import cn.caijiajia.framework.exceptions.CjjClientException;
import io.swagger.annotations.Api;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/12 20:25
 */
@Api(description = "订单信息相关")
@RestController
public class OrderViewController {

    @Autowired
    private StageOrderService stageOrderService;

    @Deprecated
    @RequestMapping(value = "/order/getOrderInfos", method = RequestMethod.POST)
    public OrderInfoQueryResp getOrderInfo(@RequestBody OrderInfoQueryReq orderInfoQueryReq) {
        return stageOrderService.getOrderInfo(orderInfoQueryReq);
    }

    @Deprecated
    @RequestMapping(value = "/order/stagePlan", method = RequestMethod.POST)
    public String getOrderDetail(@RequestBody OrderInfoQueryReq orderForm) {
        if (StringUtils.isEmpty(orderForm.getOrderNo())) {
            throw new CjjClientException(ErrorResponseConstants.ORDERNO_NOT_EXIST_CODE, ErrorResponseConstants.ORDERNO_NOT_EXIST_MSG);
        }
        return stageOrderService.getOrderDetail(orderForm.getOrderNo());
    }

    @Deprecated
    @PostMapping("/getFraudOrder")
    public FraudOrderQueryResp getFraudOrder(@RequestBody FraudOrderQueryReq req){
        return stageOrderService.queryFraudOrder(req);
    }

}
