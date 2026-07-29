package cn.caijiajia.hbloandeal.card.controller;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.flowtrace.aspect.FlowTraceContextThreadLocal;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.AopSlice;
import cn.caijiajia.hbloandeal.annotation.PreLoanAopSlice;
import cn.caijiajia.hbloandeal.annotation.VerifySession;
import cn.caijiajia.hbloandeal.aspect.PreLoanSliceType;
import cn.caijiajia.hbloandeal.aspect.SliceType;
import cn.caijiajia.hbloandeal.bo.card.CardSupportDebitCardBo;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendInput;
import cn.caijiajia.hbloandeal.bo.vcode.VCodeSendOutput;
import cn.caijiajia.hbloandeal.card.req.CardV2BindReq;
import cn.caijiajia.hbloandeal.card.req.CardV2SetCardReq;
import cn.caijiajia.hbloandeal.card.req.PopupBoxForbiddenReq;
import cn.caijiajia.hbloandeal.card.service.CardSupportService;
import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.common.constants.HbloandealServiceMapConstant;
import cn.caijiajia.hbloandeal.common.req.*;
import cn.caijiajia.hbloandeal.common.resp.CardBriefResp;
import cn.caijiajia.hbloandeal.common.resp.CardDetailsResp;
import cn.caijiajia.hbloandeal.common.resp.DefaultCardPageQueryResp;
import cn.caijiajia.hbloandeal.common.resp.OutSideBindCardPageResp;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendReq;
import cn.caijiajia.hbloandeal.lend.req.VcodeSendV2Req;
import cn.caijiajia.hbloandeal.lend.req.VcodeVerifyReq;
import cn.caijiajia.hbloandeal.lend.resp.VcodeSendResp;
import cn.caijiajia.hbloandeal.lend.resp.VcodeVerifyResp;
import cn.caijiajia.hbloandeal.service.PopupBoxService;
import cn.caijiajia.hbloandeal.service.card.CardV2ManageService;
import cn.caijiajia.hbloandeal.service.card.ICardService;
import cn.caijiajia.hbloandeal.service.card.h5.H5CardSupportService;
import cn.caijiajia.hbloandeal.service.card.signcard.ISignCardService;
import cn.caijiajia.hbloandeal.service.card.signcard.util.VCodeSendReqValidor;
import cn.caijiajia.hbloandeal.service.impl.CardManagerServiceImpl;
import cn.caijiajia.hbloandeal.vo.UserCardListVo;
import cn.caijiajia.loanproduct.common.Req.UnbindCardV2Req;
import cn.caijiajia.loanproduct.common.Req.signcard.VerifyVCodeReq;
import cn.caijiajia.loanproduct.common.Resp.BankListResp;
import cn.caijiajia.loanproduct.common.Resp.signcard.VCodeSendResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 卡相关: 卡信息、设置默认卡、卡列表、协议支付动码、解绑卡
 *
 * @author wangtingting
 */
@RestController
@RequestMapping("/card")
@ApiModel(description = "卡相关")
public class CardController {

    @Autowired
    private CardManagerServiceImpl cardManagerService;

    @Autowired
    private ICardService cardService;

    @Autowired
    private ISignCardService signCardService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private CardV2ManageService cardV2ManageService;

    @Autowired
    private H5CardSupportService h5CardSupportService;

    @Autowired
    private CardSupportService cardSupportService;

    @Autowired
    private Configs configs;

    @Autowired
    private PopupBoxService popupBoxService;

    /**
     * 获取卡列表
     *
     * @param debitCardReq debitCardReq
     * @return 需传入资方 把资方不支持的卡置灰
     */
    @ApiOperation("储蓄卡列表")
    @GetMapping(value = "/debitCardList")
    public DebitCardListVo getDebitCardList(@ModelAttribute DebitCardReq debitCardReq) {
        debitCardReq.setUid(ParameterThreadLocal.getUid());
        return cardManagerService.getDebitCardList(debitCardReq.getAssetId(), debitCardReq.getBank(), debitCardReq.getType(), debitCardReq.getProductType(), null);
    }

    @ApiOperation("动码发送-借款1.0")
    @VerifySession
    @PreLoanAopSlice(preLoanSliceType = PreLoanSliceType.INTERVAL)
    @PostMapping(value = "/sendVcode")
    public VcodeSendResp sendVcode(@RequestBody VcodeSendReq vcodeSendReq) {
        VcodeSendResp resp = cardService.signCardVCodeSend(vcodeSendReq);
        if (resp != null && 1 == configs.getAntiFraudPreLendSwitch()) {
            resp.setTradeSafeToken(vcodeSendReq.getTradeSafeToken());
        }
        return resp;
    }

    @ApiOperation("动码发送-借款2.0")
    @VerifySession
    @AopSlice(sliceType = {SliceType.INTERVAL})
    @PostMapping(value = "/v2/sendVcode")
    public VcodeSendResp sendVcode(@RequestBody VcodeSendV2Req vcodeSendV2Req) {
        VcodeSendResp resp = cardService.signCardVCodeSendV2(vcodeSendV2Req);
        if (resp != null && 1 == configs.getAntiFraudPreLendSwitch()) {
            resp.setTradeSafeToken(vcodeSendV2Req.getTradeSafeToken());
        }
        return resp;
    }

    /**
     * 「协议支付」验证动码
     * 包含绑储蓄卡，切换储蓄卡，设置默认卡，补协议支付，借款，还款等场景
     */
    @ApiOperation("验证动码")
    @PostMapping(value = "/verifyVcode")
    public VcodeVerifyResp signCardVCodeVerify(@RequestBody @Valid VcodeVerifyReq verifyVcodeReq) {
        return cardService.signCardVCodeVerify(verifyVcodeReq);
    }

    /**
     * 绑定储蓄卡 老客户端调用
     *
     * @param bindCardReq 绑卡请求
     * @throws Exception 绑卡可能会抛异常
     */
    @Deprecated
    @ApiOperation("储蓄卡绑卡")
    @PostMapping(value = "/debitCardBind")
    public void bindDebitCard(@Valid @RequestBody CardV2BindReq bindCardReq) throws Exception {
        String uid = ParameterThreadLocal.getUid();
        cardV2ManageService.bindCard(bindCardReq, uid);
    }

    /**
     * 绑定信用卡V2
     *
     * @param bindCardReq 绑卡请求
     * @throws Exception 绑卡可能会抛异常
     */
    @ApiOperation("信用卡绑卡")
    @PostMapping(value = "/creditCardBind")
    public void bindCreditCard(@Valid @RequestBody CardV2BindReq bindCardReq) throws Exception {
        String uid = ParameterThreadLocal.getUid();
        cardV2ManageService.bindCard(bindCardReq, uid);
    }

    /**
     * 用户卡列表 验session 客户端调用
     *
     * @return 用户所有卡列表：储蓄卡、信用卡、默认还款卡
     */
    @ApiOperation("用户卡列表")
    @VerifySession
    @GetMapping(value = "/userCardList")
    public UserCardListVo queryUserCardList(String cardId) {
        if (null != cardId) {
            // by cardId查询卡信息
            return cardSupportService.getCardInfo(cardId);
        }
        // 查询卡列表
        return cardV2ManageService.queryUserCardList();
    }

    /**
     * 根据cardId信息查询卡详情
     *
     * @param cardId cardID
     * @return 卡详情信息
     */
    @ApiOperation("根据cardId查询卡详情信息")
    @VerifySession
    @GetMapping(value = "/details/{cardId}")
    public CardDetailsResp queryCardDetails(@PathVariable String cardId) {
        return cardSupportService.getCardDetails(cardId);
    }


    /**
     * 用户卡列表 验session 客户端调用
     *
     * @return 用户所有卡列表：储蓄卡、信用卡、默认还款卡
     */
    @ApiOperation("h5用户卡列表")
    @VerifySession
    @GetMapping(value = "/h5/userCardList")
    public List<CardBriefResp> queryH5UserCardList() {
        return h5CardSupportService.getCardList(ParameterThreadLocal.getUid(), ParameterThreadLocal.getRequestChannel(), BusinessTypeEnum.API_ASSET, null, null);
    }

    /**
     * 用户卡列表 内部调用
     *
     * @return 用户所有卡列表：储蓄卡、信用卡、默认还款卡
     */
    @ApiOperation("用户卡列表")
    @GetMapping(value = "/getUserCardList")
    public UserCardListVo getUserCardList() {
        return cardV2ManageService.queryUserCardList();
    }

    /**
     * 卡解绑
     *
     * @param unbindCardV2Req 要解绑的cardId
     * @throws Exception 可能会抛异常
     */
    @ApiOperation("卡解绑")
    @VerifySession
    @PostMapping(value = "/unbind")
    public void unbind(@Valid @RequestBody UnbindCardV2Req unbindCardV2Req) throws Exception {
        cardV2ManageService.unbind(unbindCardV2Req);
    }

    /**
     * 设置默认卡：借钱和还款是同一张默认卡 仅老版本客户端在调用
     * 新的设置默认卡的逻辑在LendResultMsgConsumer里
     *
     * @param cardSetReq 不同的资方可能有不同的默认卡
     */
    @ApiOperation("设置默认卡")
    @VerifySession
    @PostMapping(value = "/setDefaultCard")
    public void setDefaultCard(@Valid @RequestBody CardV2SetCardReq cardSetReq) throws Exception {
        if (StringUtils.isEmpty(cardSetReq.getBank())) {
            cardSetReq.setBank(cardSetReq.getInstitute());
        }
        cardV2ManageService.setDefaultCard(cardSetReq);
    }

    /**
     * 设置cardinfo卡信息 仅针对信用卡
     *
     * @param cardSetReq 将卡信息通过cardEngine接口更新到card系统
     */
    @ApiOperation("设置cardinfo卡信息")
    @VerifySession
    @PostMapping(value = "/setCardInfo")
    public void setRepayDay(@Valid @RequestBody CardV2SetCardReq cardSetReq) {
        cardSetReq.setUid(ParameterThreadLocal.getUid());
        cardV2ManageService.setRepayDay(cardSetReq);
    }

    /**
     * 获取支持的借记卡银行
     * <p>
     * confplus配置：loanproduct_support_debit_card_bank
     *
     * @return 返回支持的银行信息（从confplus配置中过滤掉轻资产资方不支持的银行）
     */
    @ApiOperation("获取支持的借记卡信息")
    @GetMapping(value = "/getSupportDebitCardBank")
    public CardSupportDebitCardBo getSupportDebitCardBank(String token, String businessType, String loanLifeToken, String bank, String assetId) {
        BankListResp bankListResp = cardV2ManageService.getSupportDebitCardBank(token, businessType, loanLifeToken, bank, assetId);
        Map<String, Object> extendInfo = Maps.newHashMap();
        if (null != bank) {
            cardV2ManageService.pickCardExtendInfo(extendInfo);
        }
        return CardSupportDebitCardBo.builder().banks(bankListResp.getBanks()).extendInfo(extendInfo).build();

    }

    /**
     * 「协议支付」判断是否需要发动码，调用cardEngine的preBindDebitCard
     * 包含绑储蓄卡，切换储蓄卡，设置默认卡，补协议支付，还款等场景
     */
    @ApiOperation("协议支付-发动码")
    @VerifySession
    @PostMapping(value = "/vcode/send")
    @FlowNode(nodeId = HbloandealServiceMapConstant.HBLOANDEAL_REPAY_SEND_VCODE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public VCodeSendResp signCardVCodeSend(@RequestBody @Valid @FlowNodeBizData(type = ContextBizDataType.PROXY) SendVCodeReq sendVCodeReq) {
        FlowTraceContextThreadLocal.addUid(ParameterThreadLocal.getUid());
        VCodeSendInput input = modelMapper.map(sendVCodeReq, VCodeSendInput.class);
        VCodeSendOutput output = signCardService.signCardVCodeSend(input);
        VCodeSendResp resp = VCodeSendResp.builder()
                .needVerifyCode(output.isNeedVerifyCode())
                .needLegacyVerify(BooleanUtils.isTrue(output.getNeedLegacyVerify()))
                .seqNo(output.getSeqNo())
                .tip(output.getTip())
                .mobile(output.getMobile())
                .build();
        if (BooleanUtils.isFalse(resp.getNeedVerifyCode())) {
            resp.setTip(null);
            resp.setSeqNo(null);
            resp.setMobile(null);
        }

        return resp;
    }

    /**
     * 「协议支付」验证动码，调用cardEngine的resumeBindDebitCard
     * 包含绑储蓄卡，切换储蓄卡，设置默认卡，补协议支付，借款，还款等场景
     */
    @ApiOperation("协议支付-验动码")
    @VerifySession
    @PostMapping(value = "/vcode/verify")
    public void signCardVCodeVerify(@RequestBody @Valid VerifyVCodeReq verifyVCodeReq) {
        signCardService.verifyVcode(verifyVCodeReq);
    }


    @InitBinder("sendVCodeReq")
    public void initBinder(WebDataBinder webDataBinder) {
        webDataBinder.addValidators(new VCodeSendReqValidor());
    }

    /**
     * 存重新签约居住地信息
     *
     * @param resignLocationInfoInsertReq
     */
    @PostMapping("/resign/location/info")
    public void insertResignLocationInfo(@RequestBody ResignLocationInfoInsertReq resignLocationInfoInsertReq) {
        signCardService.insertResignLocationInfo(resignLocationInfoInsertReq);
    }

    /**
     * 绑卡跳转第三方绑卡页信息获取
     *
     * @param outSideBindCardPageReq
     * @return
     */
    @GetMapping("/outside/bindPage")
    public OutSideBindCardPageResp outSideBindCardPage(@ModelAttribute OutSideBindCardPageReq outSideBindCardPageReq) {
        outSideBindCardPageReq.setUid(ParameterThreadLocal.getUid());
        return signCardService.outSideBindCardPage(outSideBindCardPageReq);
    }

    /**
     * 默认还款卡设置页展示信息
     *
     * @return
     */
    @GetMapping("/default/page")
    public DefaultCardPageQueryResp defaultCardPageQuery(@RequestParam("cardId") String cardId) {
        return cardManagerService.defaultCardPageQuery(cardId);
    }

    /**
     * 默认还款卡设置页展示信息
     *
     * @return
     */
    @PostMapping("/default/set")
    public void defaultCardSet(@RequestBody @Valid DefaultCardSetReq defaultCardSetReq) {
        cardManagerService.defaultCardSet(defaultCardSetReq);
    }

    /**
     * 弹窗禁用（n日内不再弹出）设置
     *
     * @param popupBoxForbiddenReq 弹窗禁用参数
     */
    @PostMapping("/popupBox/forbidden")
    public void popupBoxForbidden(@RequestBody PopupBoxForbiddenReq popupBoxForbiddenReq) {
        popupBoxService.popupBoxForbidden(popupBoxForbiddenReq);
    }
}
