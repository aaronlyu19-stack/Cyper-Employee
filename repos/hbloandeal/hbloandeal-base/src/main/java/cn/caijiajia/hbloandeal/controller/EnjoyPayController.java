package cn.caijiajia.hbloandeal.controller;

import cn.caijiajia.applycenter.common.req.IDCardInfoReq;
import cn.caijiajia.applycenter.common.vo.SubmitSupplementDataResp;
import cn.caijiajia.debitaccount.common.resp.GetCardsResp;
import cn.caijiajia.debitaccountengine.common.resp.PreOpenResp;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.card.req.VerifyVCodeEnjoyPayReq;
import cn.caijiajia.hbloandeal.card.req.VerifyVDebitCardEnjoyPayReq;
import cn.caijiajia.hbloandeal.common.bo.QuickAction;
import cn.caijiajia.hbloandeal.common.req.OpenAccountReq;
import cn.caijiajia.hbloandeal.common.req.PreOpenAccountReq;
import cn.caijiajia.hbloandeal.common.req.enjoypay.QrcodePwdVoucherReq;
import cn.caijiajia.hbloandeal.common.resp.enjoypay.*;
import cn.caijiajia.hbloandeal.enjoypay.EnjoyPayAccountPageVo;
import cn.caijiajia.hbloandeal.enjoypay.EnjoyPayHomePageVo;
import cn.caijiajia.hbloandeal.enjoypay.FetchQRCodeReq;
import cn.caijiajia.hbloandeal.enjoypay.FetchQRCodeResultReq;
import cn.caijiajia.hbloandeal.service.CcpBaseService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayAccountService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayHomePageService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayQrCodeService;
import cn.caijiajia.hbloandeal.service.enjoypay.support.EnjoyPaySupportService;
import cn.caijiajia.hbloandeal.service.security.UserSecurityService;
import cn.caijiajia.loanproduct.common.Req.signcard.SendVCodeReq;
import cn.caijiajia.loanproduct.common.Resp.signcard.VCodeSendResp;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.Map;


@RestController
@RequestMapping("/enjoyPay/v2")
public class EnjoyPayController {

    @Autowired
    private CcpBaseService ccpBaseService;

    @Autowired
    private EnjoyPayHomePageService enjoyPayHomePageService;

    @Autowired
    private EnjoyPayAccountService enjoyPayAccountService;

    @Autowired
    private EnjoyPayQrCodeService enjoyPayQrCodeService;

    @Autowired
    private EnjoyPaySupportService enjoyPaySupportService;

    @Autowired
    private UserSecurityService userSecurityService;

    @ApiOperation("还享花主页V2")
    @RequestMapping(value = "/home/page", method = RequestMethod.GET)
    public EnjoyPayHomePageVo enjoyPayMainPage() {
        String uid = ParameterThreadLocal.getUid();
        ccpBaseService.verifySession();
        return enjoyPayHomePageService.enjoyPayHomePage(uid);
    }

    @ApiOperation("还享花-开户&绑定页面")
    @RequestMapping(value = "/account/page", method = RequestMethod.GET)
    public EnjoyPayAccountPageVo enjoyPayAccountPage() {
        String uid = ParameterThreadLocal.getUid();
        if (StringUtils.isNotEmpty(uid)) {
            userSecurityService.verifyToken();
        }
        return enjoyPayAccountService.enjoyPayAccountPage(uid);
    }

    @ApiOperation("开户查询-微众&百信")
    @RequestMapping(value = "/account/query", method = RequestMethod.GET)
    public OpenAccountQueryInfoResp enjoyPayAccountQuery (String accountType) {
        String uid = ParameterThreadLocal.getUid();
        ccpBaseService.verifySession();
        return enjoyPayAccountService.queryAccount(uid,accountType);
    }

    @ApiOperation("预开户-百信")
    @RequestMapping(value = "/account/pre/open", method = RequestMethod.POST)
    public PreOpenResp enjoyPayAccountPreOpen (@RequestBody PreOpenAccountReq preOpenAccountReq) {
        String uid = ParameterThreadLocal.getUid();
        ccpBaseService.verifySession();
        return enjoyPayAccountService.preOpenAccount(uid,preOpenAccountReq.getAccountType(),preOpenAccountReq.getMobile());
    }

    @ApiOperation("开户-微众&百信")
    @RequestMapping(value = "/account/open", method = RequestMethod.POST)
    public void enjoyPayAccountOpen (@RequestBody OpenAccountReq openAccountReq) {
        String uid = ParameterThreadLocal.getUid();
        ccpBaseService.verifySession();
        enjoyPayAccountService.openAccount(uid,openAccountReq);
    }

    @ApiOperation("获取二维码")
    @RequestMapping(value = "/paymentCode/fetch", method = RequestMethod.GET)
    public QrCodeInfoResp fetchQRCode (String accountType,String deviceId, String longitude,String latitude) {
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayQrCodeService.fetchQrCode(uid,accountType,deviceId,longitude,latitude);
    }

    @ApiOperation("获取二维码-POST")
    @RequestMapping(value = "/paymentCode/fetch", method = RequestMethod.POST)
    public QrCodeInfoResp fetchQRCode (@RequestBody FetchQRCodeReq req) {
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayQrCodeService.fetchQrCodeForPost(uid,req);
    }

    @ApiOperation("获取二维码支付交易结果")
    @RequestMapping(value = "/paymentCode/tradeResult", method = RequestMethod.GET)
    public QrCodeTradeResultResp queryQrCodePayResult (String qrNos) {
        return enjoyPayQrCodeService.queryQrCodePayResult(qrNos);
    }

    @ApiOperation("获取二维码支付交易结果-POST")
    @RequestMapping(value = "/paymentCode/tradeResult", method = RequestMethod.POST)
    public QrCodeTradeResultResp queryQrCodePayResult (@RequestBody FetchQRCodeResultReq req) {
        return enjoyPayQrCodeService.queryQrCodePayResultForPost(req);
    }

    @ApiOperation("选择动码场景")
    @RequestMapping(value = "/choice/vCodeScene", method = RequestMethod.GET)
    public Map<String,String> choiceVCodeScene (String accountType) {
        return enjoyPaySupportService.choiceVCodeScene(accountType);
    }

    /**
     * 还享花二维码展示
     */
    @RequestMapping(value = "/display/qrCode", method = RequestMethod.GET)
    public QuickAction getQuickAction(){
        ccpBaseService.verifySession();
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayQrCodeService.getQuickAction(uid);
    }

    /**
     * 还享花开户流程上传身份证
     */
    @VerifySession
    @RequestMapping(value = "/saveIdCardInfo",method = RequestMethod.POST)
    public SubmitSupplementDataResp saveIdCardInfo(@RequestBody IDCardInfoReq idCardInfoReq){
        return enjoyPayAccountService.saveIdCardInfo(idCardInfoReq);
    }

    /**
     * 还享花开户流程-银行卡列表
     */
    @RequestMapping(value = "/cards", method = RequestMethod.GET)
    public GetCardsResp getCards(String bankSource){
        ccpBaseService.verifySession();
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayAccountService.getCards(bankSource,uid);
    }

    /**
     * 还享花开户流程-动码验证
     * ps：「协议支付」判断是否需要发动码，新加还享花开户场景
     */
    @VerifySession
    @RequestMapping(value = "/vcode/send", method = RequestMethod.POST)
    public VCodeSendResp bindCardVCodeSend(@RequestBody @Valid SendVCodeReq sendVCodeReq){
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayAccountService.bindCardVCodeSend(sendVCodeReq,uid);
    }

    /**
     * 还享花开户流程-绑卡确定
     * ps :「协议支付」验证动码，新加还享花开户场景
     */
    @VerifySession
    @RequestMapping(value = "/vcode/verify", method = RequestMethod.POST)
    public BindCardResp bindCardVCodeVerify(@RequestBody @Valid VerifyVCodeEnjoyPayReq verifyVCodeReq){
        String uid = ParameterThreadLocal.getUid();
        return enjoyPayAccountService.bindCardVCodeVerify(verifyVCodeReq,uid);
    }

    /**
     * 还享花开户流程-发动码前验证是否支持该储蓄卡
     */
    @VerifySession
    @RequestMapping(value = "/debitCard/verify", method = RequestMethod.POST)
    public void verifySupportDebitCard(@RequestBody VerifyVDebitCardEnjoyPayReq debitCardEnjoyPayReq){
        enjoyPayAccountService.verifySupportDebitCard(debitCardEnjoyPayReq);
    }

    @ApiOperation("获取二维码交易密码展示结果")
    @RequestMapping(value = "/paymentCode/pwd/disPlay", method = RequestMethod.GET)
    public QrCodePwdInfoResp queryQrCodePwdDisPlay (String qrNos) {
        return enjoyPayQrCodeService.queryQrCodePwdDisPlay(qrNos);
    }

    @ApiOperation("获取二维码交易密码展示结果-POST")
    @RequestMapping(value = "/paymentCode/pwd/disPlay", method = RequestMethod.POST)
    public QrCodePwdInfoResp queryQrCodePwdDisPlay (@RequestBody FetchQRCodeResultReq req) {
        return enjoyPayQrCodeService.queryQrCodePwdDisPlayForPost(req);
    }

    @ApiOperation("获取用户交易密码凭证")
    @RequestMapping(value = "/paymentCode/pwd/voucher", method = RequestMethod.POST)
    public void queryQrCodePwdVoucher (@RequestBody QrcodePwdVoucherReq req) {
        enjoyPayQrCodeService.queryQrCodePwdVoucher(req);
    }
}

