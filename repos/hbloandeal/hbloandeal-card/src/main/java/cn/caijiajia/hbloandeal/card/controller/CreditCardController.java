package cn.caijiajia.hbloandeal.card.controller;

import cn.caijiajia.hbloandeal.card.bo.BankInfoReq;
import cn.caijiajia.hbloandeal.card.bo.CreditBindReq;
import cn.caijiajia.hbloandeal.card.service.BurialPointRecordService;
import cn.caijiajia.hbloandeal.card.service.CardSupportService;
import cn.caijiajia.hbloandeal.card.service.CreditCardService;
import cn.caijiajia.hbloandeal.card.vo.SupportBankBindVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 功能描述：信用卡服务接口
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/10/26 10:23 上午
 */


@Api("卡-信用卡相关接口")
@RestController
@RequestMapping("/card/credit")
public class CreditCardController {
    @Resource
    private CreditCardService creditCardService;

    @Autowired
    private CardSupportService cardSupportService;

    @Autowired
    private BurialPointRecordService burialPointRecordService;

    @ApiOperation("获取绑定信用卡页信息")
    @GetMapping(value = "/support/bindInfo")
    public SupportBankBindVo creditCardSupportBindInfo(String bank, String assetId, BankInfoReq bankInfoReq) {
        SupportBankBindVo bindCreditInfoConf = creditCardService.getBindCreditInfoConf();
        bindCreditInfoConf.setAccountType(cardSupportService.getAccountType(bank));
        burialPointRecordService.cardSupportBindInfoPoint(bankInfoReq);
        return bindCreditInfoConf;
    }

    @ApiOperation("信用卡绑卡提交")
    @PostMapping(value = "/bind")
    public void bindCreditSubmit(@RequestBody @Valid CreditBindReq creditBindReq) {
        creditCardService.bindCreditCard(creditBindReq);
    }
}
