package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.request.CardInfoReq;
import cn.caijiajia.paymentengine.common.request.CardTransReq;
import cn.caijiajia.paymentengine.common.request.DefaultDebitCardReq;
import cn.caijiajia.paymentengine.common.response.CardInfoResp;
import cn.caijiajia.paymentengine.common.response.CardTransResp;
import cn.caijiajia.paymentengine.common.response.DefaultDebitCardResp;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/03 16:55
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/card/data")
public interface CardDataFeignClient {

    @ApiOperation("查询卡交易记录列表")
    @RequestMapping(value = "/getCardTransList", method = RequestMethod.POST)
    CardTransResp getCardTransList(@RequestBody CardTransReq cardTransReq);

    @ApiOperation("查询卡列表,包含预绑卡")
    @RequestMapping(value = "/getCardInfoList", method = RequestMethod.POST)
    CardInfoResp getCardInfoList(@Valid @RequestBody CardInfoReq cardInfoReq);

    @ApiOperation("查询储蓄卡默认卡列表")
    @RequestMapping(value = "/getDefaultDebitCardList", method = RequestMethod.POST)
    DefaultDebitCardResp getDefaultDebitCardList(DefaultDebitCardReq defaultCardReq);
}
