package cn.caijiajia.paymentengine.feignclient;

import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardApplyReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardBankListReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardResultReq;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardApplyResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardBankListResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardResultResp;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.validation.Valid;

/**
 * @description: 一键绑卡
 * @author: wuqingwu
 * @create: 2021/11/02 15:02
 */
@FeignClient(name = "paymentengine", path = "/paymentengine/card")
public interface OneClickBindCardFeignClient {

    @ApiOperation("一键绑卡查询支持的银行卡列表")
    @RequestMapping(value = "/oneClickBindCard/getBankList", method = RequestMethod.POST)
    @Deprecated
    OneClickBindCardBankListResp getOneClickBindCardBankList(@RequestBody OneClickBindCardBankListReq oneClickBindCardBankListReq);

    @ApiOperation("一键绑卡申请提交入口")
    @RequestMapping(value = "/oneClickBindCard/submitApply", method = RequestMethod.POST)
    OneClickBindCardApplyResp oneClickBindCardApply(@RequestBody OneClickBindCardApplyReq oneClickBindCardApplyReq);

    @ApiOperation("一键绑卡结果查询")
    @RequestMapping(value = "/oneClickBindCard/queryResult", method = RequestMethod.POST)
    OneClickBindCardResultResp queryResult(@RequestBody OneClickBindCardResultReq oneClickBindCardResultReq);
}
