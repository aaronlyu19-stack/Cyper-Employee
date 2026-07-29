package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.hbloandeal.common.req.SignPaymentSendReq;
import cn.caijiajia.hbloandeal.common.req.SignPaymentVerifyReq;
import cn.caijiajia.hbloandeal.common.resp.PreSignPaymentResp;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentSendResp;
import cn.caijiajia.hbloandeal.common.resp.SignPaymentVerifyResp;
import cn.caijiajia.hbloandeal.service.SignPaymentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 协议支付前置 -- 为支持重新签约做的
 *
 * @author zhaoyakun
 * @date 2019-05-17
 */
@RestController
@Api("协议支付前置")
@RequestMapping("/sign")
public class SignPaymentController {

    @Autowired
    private SignPaymentService signPaymentService;

    @RequestMapping(value = "/preSign", method = RequestMethod.GET)
    @ApiOperation("协议支付前置主页")
    public PreSignPaymentResp preSign(String cardId, String scene, String assetBank, String assetProductId, String reSignScene, String accountType) {
        return signPaymentService.preSign(cardId, scene, assetBank, assetProductId, reSignScene, accountType);
    }

    /**
     * 线上三天内无调用，是否废弃
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/send", method = RequestMethod.POST)
    @ApiOperation("发送动码")
    public SignPaymentSendResp send(@RequestBody @Valid SignPaymentSendReq req) {
        return signPaymentService.send(req);
    }

    /**
     * 线上三天内无调用，是否废弃
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/verify", method = RequestMethod.POST)
    @ApiOperation("动码验证")
    public SignPaymentVerifyResp verify(@RequestBody @Valid SignPaymentVerifyReq req) {
        return signPaymentService.verify(req);
    }
}
