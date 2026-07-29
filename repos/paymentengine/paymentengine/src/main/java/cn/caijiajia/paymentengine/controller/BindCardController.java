package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.request.*;
import cn.caijiajia.paymentengine.common.response.*;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;
import cn.caijiajia.paymentengine.common.vo.CardInfoVo;
import cn.caijiajia.paymentengine.service.bo.CardInfoBo;
import cn.caijiajia.paymentengine.service.card.IBindCardBizFlowService;
import cn.caijiajia.paymentengine.service.card.ICardDataService;
import cn.caijiajia.paymentengine.util.ConvertUtils;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * @description: 绑卡
 * @author: wuqingwu
 * @create: 2021/11/22 18:58
 */
@Slf4j
@RequestMapping("/card")
@RestController
public class BindCardController {

    @Autowired
    private IBindCardBizFlowService bindCardBizFlowService;

    @Autowired
    private ICardDataService cardDataService;

    @ApiOperation("银行卡绑定申请")
    @RequestMapping(value = "/tryBindCard", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public TryBindCardResp tryBindCard(@Valid @RequestBody TryBindCardReq tryBindCardReq){
        return bindCardBizFlowService.tryBindCard(tryBindCardReq);
    }

    @ApiOperation("银行卡绑定确认")
    @RequestMapping(value = "/confirmBindCard", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public ConfirmBindCardResp confirmBindCard(@Valid @RequestBody ConfirmBindCardReq confirmBindCardReq){
        return bindCardBizFlowService.confirmBindCard(confirmBindCardReq);
    }

    @ApiOperation("银行卡校验绑定")
    @RequestMapping(value = "/confirmNoCodeBindCard", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public ConfirmNoCodeBindCardResp confirmNoCodeBindCard(@Valid @RequestBody ConfirmNoCodeBindCardReq confirmNoCodeBindCardReq){
        try {
            String cardId = bindCardBizFlowService.confirmNoCodeBindCard(confirmNoCodeBindCardReq.getBizSerial());
            return RespUtil.createSuccessResp(ConfirmNoCodeBindCardResp.builder().cardId(cardId).build());
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),ConfirmNoCodeBindCardResp.builder().build());
        } catch (Exception e){
            log.warn("查询异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),ConfirmNoCodeBindCardResp.builder().build());
        }
    }

    @ApiOperation("绑定确认结果查询")
    @RequestMapping(value = "/bindCard/result", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public BindCardResultResp bindCardResult(@Valid @RequestBody BindCardResultReq bindCardResultReq){
        return bindCardBizFlowService.bindCardResult(bindCardResultReq);
    }

    @ApiOperation("设置储蓄卡默认卡")
    @RequestMapping(value = "/bindDefaultCard", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = CommonConst.PAYMENT_ENGINE)
    public BaseResp bindDefaultCard(@Valid @RequestBody BindDefaultCardReq bindDefaultCardReq){
        bindDefaultCardReq.initialize();
        return bindCardBizFlowService.bindDefaultCard(bindDefaultCardReq);
    }

    @ApiOperation("删除用户的默认借记卡")
    @RequestMapping(value = "/removeDefaultDebitCard/{uid}", method = RequestMethod.PUT)
    public void removeDefaultDebitCard(@PathVariable("uid") String uid) {
        cardDataService.removeDefaultDebitCard(uid);
    }


    /**
     * 静默绑卡(支持同步协议信息)
     * @param noCodeBindCardReq 请求对象
     * @return 响应
     */
    @ApiOperation("静默绑卡(支持同步协议信息)")
    @RequestMapping(value = "/noCodeBindCard", method = RequestMethod.POST)
    public ConfirmNoCodeBindCardResp noCodeBindCard(@Valid @RequestBody NoCodeBindCardReq noCodeBindCardReq){
        return bindCardBizFlowService.noCodeBindCard(noCodeBindCardReq);
    }
}
