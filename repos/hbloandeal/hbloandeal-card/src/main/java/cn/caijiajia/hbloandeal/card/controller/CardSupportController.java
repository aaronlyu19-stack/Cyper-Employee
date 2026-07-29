package cn.caijiajia.hbloandeal.card.controller;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.card.CardMobileResp;
import cn.caijiajia.hbloandeal.bo.repay.PendingUrl;
import cn.caijiajia.hbloandeal.card.bo.BankInfoReq;
import cn.caijiajia.hbloandeal.card.req.resp.GetMobileReq;
import cn.caijiajia.hbloandeal.card.service.CardSupportService;
import cn.caijiajia.hbloandeal.card.vo.BankInfoVo;
import cn.caijiajia.hbloandeal.contants.IdentifyCardNoEnum;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 功能描述：卡相关支持接口
 *
 * @author liuhao
 * @date 2021/10/25 5:34 下午
 */

@Api(hidden = true, description = "卡支持相关接口")
@RestController
@RequestMapping("/card")
public class CardSupportController {
    @Autowired
    private CardSupportService cardSupportService;

    @ApiOperation("根据卡号获取银行信息")
    @GetMapping(value = "/{cardNo}/bankInfo")
    public BankInfoVo cardSupportBankList(@PathVariable String cardNo, @RequestParam(required = false) String cardScene, BankInfoReq bankInfoReq) {
        return cardSupportService.getCardInfoByCardNo(cardNo, cardScene, bankInfoReq);
    }

    @ApiOperation("获取卡流程执行---灰度接口")
    @GetMapping(value = "/support/grayUrl")
    public PendingUrl cardSupportGrayUrl(String cardType, String bank, String assetId) {
        return PendingUrl.builder().url(cardSupportService.getGrayUrl(cardType, bank, assetId)).build();
    }

    @ApiOperation("根据uid || 卡号获取card || User 中手机号")
    @PostMapping(value = "/getMobileInfoByCardId")
    public CardMobileResp getMobileInfoByCardId(@RequestBody @Valid GetMobileReq getMobileReq) {
        getMobileReq.setUid(ParameterThreadLocal.getUid());
        return cardSupportService.getMobileInfoByCardId(getMobileReq);
    }
}
