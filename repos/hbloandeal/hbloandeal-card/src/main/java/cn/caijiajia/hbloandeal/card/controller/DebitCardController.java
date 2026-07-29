package cn.caijiajia.hbloandeal.card.controller;

import cn.caijiajia.hbloandeal.bo.card.AsyBindCardResultResp;
import cn.caijiajia.hbloandeal.bo.card.LightBindGrayResp;
import cn.caijiajia.hbloandeal.card.bo.BankInfoReq;
import cn.caijiajia.hbloandeal.card.bo.DebitBindReq;
import cn.caijiajia.hbloandeal.card.bo.VerifyCodeReq;
import cn.caijiajia.hbloandeal.card.req.resp.VerifyVCodeResp;
import cn.caijiajia.hbloandeal.card.service.BurialPointRecordService;
import cn.caijiajia.hbloandeal.card.service.CardSupportService;
import cn.caijiajia.hbloandeal.card.service.DebitCardService;
import cn.caijiajia.hbloandeal.card.vo.SupportBankBindSolutionVo;
import cn.caijiajia.hbloandeal.card.vo.SupportBankBindVo;
import cn.caijiajia.loanproduct.common.Resp.signcard.VCodeSendResp;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

/**
 * 功能描述：
 *
 * @author liuhao
 * @date 2021/10/26 10:22 上午
 */


@Api(description = "卡-储蓄卡相关接口")
@RestController
@RequestMapping("/card/debit")
public class DebitCardController {

    @Resource
    private DebitCardService debitCardService;

    @Autowired
    private CardSupportService cardSupportService;

    @Autowired
    private BurialPointRecordService burialPointRecordService;

    @ApiOperation("获取绑定储蓄卡页信息")
    @GetMapping(value = "/support/bindInfo")
    public SupportBankBindVo debitCardSupportBindInfo(String bank, String assetId, BankInfoReq bankInfoReq) {
        SupportBankBindVo supportBankBindVo = debitCardService.getBindDebitInfoConf(bank);
        supportBankBindVo.setBanks(debitCardService.getSupportBankList(bank,assetId));
        supportBankBindVo.setNotReceived(debitCardService.notReceiveMsg());
        supportBankBindVo.setAccountType(cardSupportService.getAccountType(bank));
        supportBankBindVo.setPopupBox(cardSupportService.getPopupBox());
        burialPointRecordService.cardSupportBindInfoPoint(bankInfoReq);
        return supportBankBindVo;
    }

    @ApiOperation("获取支持银行列表信息")
    @GetMapping(value = "/support/bank")
    public SupportBankBindVo debitCardSupportBankList(String bank, String assetId) {
        return SupportBankBindVo.builder()
                .banks(debitCardService.getSupportBankList(bank,assetId)).build();
    }

    @ApiOperation("解决方案支持文案")
    @GetMapping(value = "/support/solution")
    public SupportBankBindSolutionVo debitCardSupportSolution(String errorCode) {
        return debitCardService.getSolutionPage(errorCode);
    }

    @ApiOperation("储蓄卡绑定,获取动码")
    @PostMapping(value = "/bindvcode")
    public VCodeSendResp debitCardBindVcode(@RequestBody @Valid DebitBindReq debitBindReq) {
        return debitCardService.sendVCode(debitBindReq);
    }


    @ApiOperation("储蓄卡绑卡提交验证")
    @PostMapping(value = "/vcode/verify")
    public VerifyVCodeResp debitCardBindVerify(@RequestBody @Valid VerifyCodeReq verifyVcodeReq) {
        return debitCardService.verifyVCode(verifyVcodeReq);
    }

    @ApiOperation("储蓄卡异步绑卡结果查询")
    @GetMapping(value = "/result/query")
    public AsyBindCardResultResp debitCardResultQuery(String transSerial, boolean isTimeOut) {
        return debitCardService.debitCardResultQuery(transSerial,isTimeOut);
    }

    @ApiOperation("轻资产H5储蓄卡灰度查询")
    @GetMapping(value = "/h5/light/gray")
    public LightBindGrayResp lightBindGray(String bank) {
        return debitCardService.lightBindGray(bank);
    }

}
