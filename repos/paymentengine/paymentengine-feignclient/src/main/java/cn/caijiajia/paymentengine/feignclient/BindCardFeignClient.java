package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.BindCardResultResp;
import cn.caijiajia.paymentengine.common.response.ConfirmBindCardResp;
import cn.caijiajia.paymentengine.common.response.ConfirmNoCodeBindCardResp;
import cn.caijiajia.paymentengine.common.response.TryBindCardResp;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;


/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/23 15:29
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/card")
public interface BindCardFeignClient {

    @ApiOperation("银行卡绑定申请")
    @RequestMapping(value = "/tryBindCard", method = RequestMethod.POST)
    TryBindCardResp tryBindCard(@RequestBody TryBindCardReq tryBindCardReq);

    @ApiOperation("银行卡绑定确认")
    @RequestMapping(value = "/confirmBindCard", method = RequestMethod.POST)
    ConfirmBindCardResp confirmBindCard(@RequestBody ConfirmBindCardReq confirmBindCardReq);

    @ApiOperation("银行卡校验绑定,try接口返回hbCode为108030006时调用")
    @RequestMapping(value = "/confirmNoCodeBindCard", method = RequestMethod.POST)
    ConfirmNoCodeBindCardResp confirmNoCodeBindCard(ConfirmNoCodeBindCardReq confirmNoCodeBindCardReq);

    @ApiOperation("绑定确认结果查询")
    @RequestMapping(value = "/bindCard/result", method = RequestMethod.POST)
    BindCardResultResp bindCardResult(BindCardResultReq bindCardResultReq);

    @ApiOperation("设置储蓄卡默认卡")
    @RequestMapping(value = "/bindDefaultCard", method = RequestMethod.POST)
    BaseResp bindDefaultCard(@RequestBody BindDefaultCardReq bindDefaultCardReq);

    @ApiOperation("删除用户的默认借记卡")
    @RequestMapping(value = "/removeDefaultDebitCard/{uid}", method = RequestMethod.PUT)
    void removeDefaultDebitCard(@PathVariable("uid") String uid);

    /**
     * 静默绑卡(支持同步协议信息)
     * @param noCodeBindCardReq 请求对象
     * @return 响应
     */
    @ApiOperation("静默绑卡(支持同步协议信息)")
    @RequestMapping(value = "/noCodeBindCard", method = RequestMethod.POST)
    ConfirmNoCodeBindCardResp noCodeBindCard(NoCodeBindCardReq noCodeBindCardReq);
}
