package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardApplyReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardBankListReq;
import cn.caijiajia.paymentengine.common.request.OneClickBindCardResultReq;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardApplyResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardBankListResp;
import cn.caijiajia.paymentengine.common.response.OneClickBindCardResultResp;
import cn.caijiajia.paymentengine.service.card.IOneClickBindCardService;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;


/**
 * @description: 一键绑卡
 * @author: wuqingwu
 * @create: 2021/11/02 11:30
 */
@RequestMapping("/card")
@RestController
public class OneClickBindCardController {

    @Autowired
    private IOneClickBindCardService oneClickBindCardService;

    @ApiOperation("一键绑卡查询支持的银行卡列表")
    @RequestMapping(value = "/oneClickBindCard/getBankList", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    @Deprecated
    public OneClickBindCardBankListResp getBankList(@Valid @RequestBody OneClickBindCardBankListReq oneClickBindCardBankListReq){
        try {
            OneClickBindCardBankListResp bankListResp = oneClickBindCardService.getBankList(oneClickBindCardBankListReq);
            return RespUtil.createSuccessResp(bankListResp);
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),OneClickBindCardBankListResp.builder().build());
        } catch (Exception e){
            return RespUtil.createDefalutErrorResp(e.getMessage(),OneClickBindCardBankListResp.builder().build());
        }
    }

    @ApiOperation("一键绑卡申请提交入口")
    @RequestMapping(value = "/oneClickBindCard/submitApply", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public OneClickBindCardApplyResp submitApply(@Valid @RequestBody OneClickBindCardApplyReq oneClickBindCardApplyReq){
        return oneClickBindCardService.submitApply(oneClickBindCardApplyReq);
    }


    @ApiOperation("一键绑卡结果查询")
    @RequestMapping(value = "/oneClickBindCard/queryResult", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public OneClickBindCardResultResp queryResult(@Valid @RequestBody OneClickBindCardResultReq oneClickBindCardResultReq){
        try {
            return oneClickBindCardService.queryResult(oneClickBindCardResultReq);
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),OneClickBindCardResultResp.builder().build());
        } catch (Exception e){
            return RespUtil.createDefalutErrorResp(e.getMessage(),OneClickBindCardResultResp.builder().build());
        }
    }



}
