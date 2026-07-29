package cn.caijiajia.channelcore.difference.defaults.controller;

import cn.caijiajia.channelcore.entity.webvo.defaults.repay.SoldPayOffRequest;
import cn.caijiajia.channelcore.module.remoting.rpc.BaseController;
import cn.caijiajia.channelcore.service.common.repay.impl.SoldPayOffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;


/**
 * 出让订单接口
 */
@Controller
@RequestMapping("/soldOrder")
public class SoldOrderController extends BaseController {

    @Autowired
    private SoldPayOffService soldPayOffService;

    /**
     * 出让订单结清通知
     *
     * @param soldPayOffRequest 包含还款通知相关信息的请求对象
     */
    @RequestMapping(value = "/payOffNotify", method = RequestMethod.POST)
    @ResponseBody
    public void payOffNotify(@RequestBody SoldPayOffRequest soldPayOffRequest) {
        soldPayOffService.payOffNotify(soldPayOffRequest);
    }


}
