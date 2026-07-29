package cn.caijiajia.paymentengine.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.paymentengine.common.request.CreditBindCardReq;
import cn.caijiajia.paymentengine.common.response.CreditBindCardResp;
import cn.caijiajia.paymentengine.service.card.IBindCreditCardService;
import cn.caijiajia.paymentengine.util.RespUtil;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2022/08/24 18:16
 */
@RequestMapping("/credit")
@RestController
@Slf4j
public class BindCreditCardController {

    @Autowired
    private IBindCreditCardService bindCreditCardService;

    @ApiOperation("信用卡无码绑卡")
    @RequestMapping(value = "/bindCard", method = RequestMethod.POST)
    @LogAopSlice(logBizKey = "paymentengine")
    public CreditBindCardResp bindCard(@Valid @RequestBody CreditBindCardReq req) {
        try {
            String cardId = bindCreditCardService.bindCard(req);
            return RespUtil.createSuccessResp(CreditBindCardResp.builder().cardId(cardId).build());
        } catch (CjjServerException c){
            return RespUtil.createResp(c.getCode(),c.getMessage(),CreditBindCardResp.builder().build());
        } catch (Exception e){
            log.warn("绑卡异常:{}",e.getMessage());
            return RespUtil.createDefalutErrorResp(e.getMessage(),CreditBindCardResp.builder().build());
        }
    }
}
