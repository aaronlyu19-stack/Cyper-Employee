package cn.caijiajia.payment.controller;

import cn.caijiajia.framework.logcontrol.HttpLogControlConfig;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.ReconDiffHandlePlanEnum;
import cn.caijiajia.payment.common.constant.ThirdAppPayBizTypeEnum;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.*;
import cn.caijiajia.payment.common.resp.CloseTradeResponse;
import cn.caijiajia.payment.common.resp.FetchPayChannelResp;
import cn.caijiajia.payment.common.resp.GetUserPayToolInfoResp;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.common.resp.PaymentContractNoResp;
import cn.caijiajia.payment.common.resp.ReconDiffHandleResp;
import cn.caijiajia.payment.common.resp.TransDetailResp;
import cn.caijiajia.payment.common.resp.UserPayResultResp;
import cn.caijiajia.payment.domain.bo.common.CloseTradeBo;
import cn.caijiajia.payment.domain.bo.common.CloseTradeResultBo;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealOutput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDetailBo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoInput;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoOutput;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayTransDetailBo;
import cn.caijiajia.payment.domain.bo.userpay.converter.UserPayToolInfoConverter;
import cn.caijiajia.payment.form.CipherRequestForm;
import cn.caijiajia.payment.service.channel.PaymentService;
import cn.caijiajia.payment.service.common.ICloseTradeService;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.datamanage.FetchDataService;
import cn.caijiajia.payment.service.common.factory.ReconDiffHandleFactory;
import cn.caijiajia.payment.service.common.recon.IReconDiffDealService;
import cn.caijiajia.payment.service.dao.SignContractNoService;
import cn.caijiajia.payment.service.refund.impl.IRefundService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.payment.util.PayChannelBuilder;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PaymentCryptoUtils;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author gogogo
 */
@Slf4j
@RestController
public class PaymentController {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private PaymentCryptoUtils cryptoUtils;

    @Autowired
    private SignContractNoService signContractNoService;

    @Autowired
    private FetchDataService fetchDataService;

    @Autowired
    private ICloseTradeService closeTradeServiceImpl;

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private ReconDiffHandleFactory reconDiffHandleFactory;

    @Autowired
    private UserPayToolInfoConverter userPayToolInfoConverter;

    @Autowired
    private IRefundService refundService;

    /**
     * 用户支付－从用户卡中扣钱
     * 加密方式的接口请求将下线，接口由 userPayV2 代替
     */
    @Deprecated
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/userPay", method = RequestMethod.POST)
    public TransResult userPay(@Valid @RequestBody CipherRequestForm cipher) throws Exception {
        cipher.validate();

        JSONObject decrypt = cryptoUtils.decodeBody(cipher);
        UserPayForm form = JSON.toJavaObject(decrypt, UserPayForm.class);
        PAY_LOG.info(LogPayLoad.of("/userPay", form), form.getUid());
        return paymentService.userPay(form);
    }

    /**
     * 用户支付－从用户卡中扣钱
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/userPayV2", method = RequestMethod.POST)
    public UserPayResultResp userPayV2(@Valid @RequestBody UserPayFormReq userPayFormReq) {

        UserPayForm userPayForm = new UserPayForm();
        BeanUtils.copyProperties(userPayFormReq, userPayForm);

        TransResult transResult = paymentService.userPay(userPayForm);
        UserPayResultResp userPayResultResp = new UserPayResultResp();
        BeanUtils.copyProperties(transResult, userPayResultResp);
        userPayResultResp.setTransResultStatus(transResult.getResult().name());
        return userPayResultResp;
    }

    /**
     * 商户支付－向用户卡中打钱
     * 加密方式的接口请求将下线，接口由 merchPayV2 代替
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/merchPay", method = RequestMethod.POST)
    @ApiOperation(value = "废弃中-代付接口，替代接口：merchPayV2")
    @Deprecated
    public TransResult merchPay(@Valid @RequestBody CipherRequestForm cipher) throws Exception {
        cipher.validate();
        JSONObject decrypt = cryptoUtils.decodeBody(cipher);
        MerchPayForm form = JSON.toJavaObject(decrypt, MerchPayForm.class);
        PAY_LOG.info(LogPayLoad.of("/merchPay", form), form.getUid());
        form.setTransLogTransSerial(IDUtils.genUUID());
        if (Objects.isNull(form.getPayToolEnum())) {
            // 银行卡
            form.setPayToolEnum(PayToolEnum.DEBIT_CARD);
        }

        return paymentTransService.merchPay(form);
    }

    /**
     * 商户支付－向用户卡中打钱
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @ApiOperation(value = "代付申请")
    @RequestMapping(value = "/merchPayV2", method = RequestMethod.POST)
    public MerchPayResultResp merchPayV2(@Valid @RequestBody MerchPayFormReq merchPayFormReq) {
        merchPayFormReq.setTransLogTransSerial(IDUtils.genUUID());

        MerchPayForm merchPayForm = new MerchPayForm();
        BeanUtils.copyProperties(merchPayFormReq, merchPayForm);
        if (Objects.isNull(merchPayForm.getPayToolEnum())) {
            // 银行卡
            merchPayForm.setPayToolEnum(PayToolEnum.DEBIT_CARD);
        }

        TransResult transResult = paymentTransService.merchPay(merchPayForm);
        MerchPayResultResp merchPayResultResp = new MerchPayResultResp();
        BeanUtils.copyProperties(transResult, merchPayResultResp);
        merchPayResultResp.setTransResultStatus(transResult.getResult().name());
        return merchPayResultResp;
    }

    /**
     * 询问是否有渠道能扣满足该笔扣款
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/preUserPay", method = RequestMethod.POST)
    public Object preUserPay(@Valid @RequestBody CipherRequestForm cipher) throws Exception {
        cipher.validate();
        JSONObject decrypt = cryptoUtils.decodeBody(cipher);
        UserPayForm form = JSON.toJavaObject(decrypt, UserPayForm.class);
        PAY_LOG.info(LogPayLoad.of("/preUserPay", form), form.getUid());
        return paymentService.preUserPay(form);
    }

    /**
     * 询问是否有渠道能扣满足该笔扣款「无加密」
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/preUserPayNoEncryption", method = RequestMethod.POST)
    public Object preUserPayNoEncryption(@Valid @RequestBody UserPayForm form) throws Exception {
        return paymentService.preUserPay(form);
    }

    /**
     * 获取代收工具信息
     * 使用场景：
     * 1.资金
     * 1.1.接口响应异常时资金系统会重试一定次数，一定次数后资金扣款失败，走 repayengine 兜底扣;
     * 1.2.接口响应正常，返回渠道列表为空资金扣款失败，走 repayengine 兜底扣;
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/getUserPayToolInfo", method = RequestMethod.POST)
    public GetUserPayToolInfoResp getUserPayToolInfo(@Valid @RequestBody GetUserPayToolInfoReq getUserPayToolInfoReq) {
        GetUserPayToolInfoInput getUserPayToolInfoInput = userPayToolInfoConverter.mappingGetUserPayToolInfoReq2GetUserPayToolInfoInput(getUserPayToolInfoReq);

        GetUserPayToolInfoOutput getUserPayToolInfoOutput = userPayServiceImpl.getUserPayToolInfo(getUserPayToolInfoInput);

        GetUserPayToolInfoResp getUserPayToolInfoResp = userPayToolInfoConverter.mappingGetUserPayToolInfoOutput2GetUserPayToolInfoResp(getUserPayToolInfoOutput);
        return getUserPayToolInfoResp;
    }

    /**
     * 询问是否有分账渠道能扣满足该笔扣款
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/preLedgerUserPay", method = RequestMethod.POST)
    public Boolean preLedgerUserPay(@Valid @RequestBody UserPayReq userPayReq) throws Exception {
        return paymentService.preLedgerUserPay(userPayReq);
    }


    /**
     * 获取扣款渠道
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/getThirdPartyChannel", method = RequestMethod.GET)
    public String getThirdPartyChannelByTransSerial(String transSerial) {
        if (StringUtils.isEmpty(transSerial)) {
            throw new CjjClientException(ErrorResponseConstants.INVALID_TRANS_SERIAL_CODE, ErrorResponseConstants.INVALID_TRANS_SERIAL_MESSAGE);
        }

        return paymentService.getThirdPartyChannelByTransSerial(transSerial);
    }

    /**
     * 用户支付－从用户卡中扣钱
     * 加密方式的接口请求将下线，接口由 asyncUserPayV2 代替
     */
    @Deprecated
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/asyncUserPay", method = RequestMethod.POST)
    public TransResult asyncUserPay(@Valid @RequestBody CipherRequestForm cipher) throws Exception {
        cipher.validate();
        JSONObject decrypt = cryptoUtils.decodeBody(cipher);
        UserPayForm form = JSON.toJavaObject(decrypt, UserPayForm.class);
        PAY_LOG.info(LogPayLoad.of("/asyncUserPay", form), form.getUid());
        return paymentService.asyncUserPay(form);
    }

    /**
     * 用户支付－从用户卡中扣钱
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/asyncUserPayV2", method = RequestMethod.POST)
    public UserPayResultResp asyncUserPayV2(@Valid @RequestBody UserPayFormReq userPayFormReq) throws Exception {

        UserPayForm userPayForm = new UserPayForm();
        BeanUtils.copyProperties(userPayFormReq, userPayForm);

        TransResult transResult = paymentService.asyncUserPay(userPayForm);
        UserPayResultResp userPayResultResp = new UserPayResultResp();
        BeanUtils.copyProperties(transResult, userPayResultResp);
        userPayResultResp.setTransResultStatus(transResult.getResult().name());
        return userPayResultResp;
    }

    /**
     * 根据卡号获取用户的协议支付号列表
     */
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/card/{cardNo}/contractNo", method = RequestMethod.GET)
    public List<PaymentContractNoResp> getContractNosByCardNo(@PathVariable("cardNo") String cardNo) {

        List<PaymentContractNoResp> paymentContractNoResps = signContractNoService.getContractNoListByCardNoV2(cardNo);

        if (CollectionUtils.isEmpty(paymentContractNoResps)) {
            return Lists.newArrayList();
        }
        return paymentContractNoResps.stream()
                .sorted((o1, o2) -> o2.getCreatedAt().compareTo(o1.getCreatedAt()))
                .collect(Collectors.toList());
    }

    @HttpLogControlConfig(sampleRate = 1)
    @RequestMapping(value = "/fetchPayChannels", method = RequestMethod.POST)
    public FetchPayChannelResp fetchPayChannels(@Valid @RequestBody FetchPayChannelReq req) {
        List<FetchPayChannelResp.PayChannel> list = PayChannelBuilder.getPayChannelList();
        if (req.isOnlyFetchContractPayChannel()) {
            list = list.stream().filter(FetchPayChannelResp.PayChannel::isSupportContract).collect(Collectors.toList());
        }
        if (req.isOnlyFetchEnabledChannel()) {
            list = list.stream().filter(FetchPayChannelResp.PayChannel::isEnabled).collect(Collectors.toList());
        }
        return new FetchPayChannelResp(list);
    }

    @GetMapping(value = "/queryChannelSerialNo")
    public String queryChannelSerialNo(@RequestParam ThirdPartyChannel channel, @RequestParam(defaultValue = "PAY") ThirdAppPayBizTypeEnum bizType) {
        return fetchDataService.queryChannelSerialNo(channel, bizType);
    }

    /**
     * 关单接口
     *
     * @param closeTradeRequest
     * @return
     */
    @RequestMapping(value = "/closeTrade", method = RequestMethod.POST)
    public CloseTradeResponse closeTrade(@RequestBody @Valid CloseTradeRequest closeTradeRequest) {

        CloseTradeBo closeTradeBo = CloseTradeBo.builder()
                .bizSerial(closeTradeRequest.getBizSerial())
                .transType(closeTradeRequest.getTransType())
                .build();

        CloseTradeResultBo closeTradeResultBo = closeTradeServiceImpl.closeTrade(closeTradeBo);

        CloseTradeResponse closeTradeResponse = CloseTradeResponse.builder()
                .closeTradeResult(closeTradeResultBo.getTransResultStatus().name())
                .code(closeTradeResultBo.getCode())
                .message(closeTradeResultBo.getMessage())
                .thirdPartyCode(closeTradeResultBo.getThirdPartyCode())
                .thirdPartyMessage(closeTradeResultBo.getThirdPartyMessage())
                .build();
        return closeTradeResponse;
    }

    /**
     * 获取交易结果详情请求
     * 返回payment 交易结果信息 以及 当前支付渠道对应的结果信息
     * 不推荐使用该接口，支付宝时效提升临时方案
     * 适用场景：支付宝代扣
     *
     * @param transDetailReq
     * @return
     */
    @Deprecated
    @ApiOperation(value = "获取交易结果详情")
    @PostMapping("/getTransDetail")
    public TransDetailResp getTransDetail(@RequestBody @Valid TransDetailReq transDetailReq) {

        UserPayQueryBo userPayQueryBo = UserPayQueryBo.builder()
                .bizSerial(transDetailReq.getBizSerial())
                .build();
        UserPayTransDetailBo userPayTransDetailBo = userPayServiceImpl.resultQueryCurrentChannel(userPayQueryBo);

        UserPayTransDetailBo.PayChannelTransDetail userPayChannelTransDetail = userPayTransDetailBo.getPayChannelTransDetail();
        TransDetailResp.PayChannelTransDetail payChannelTransDetail = new TransDetailResp.PayChannelTransDetail();
        payChannelTransDetail.setMerchSerial(userPayChannelTransDetail.getMerchSerial());
        payChannelTransDetail.setPayChannelTransResult(userPayChannelTransDetail.getTransResultStatusEnum().name());
        if (userPayChannelTransDetail.getPayChannelEnum() != null) {
            payChannelTransDetail.setThirdPartyChannel(userPayChannelTransDetail.getPayChannelEnum().name());
        }

        return TransDetailResp.builder()
                .code(userPayTransDetailBo.getCode())
                .message(userPayTransDetailBo.getMessage())
                .transResult(userPayTransDetailBo.getTransResultStatusEnum().name())
                .payChannelTransDetail(payChannelTransDetail)
                .build();
    }

    @ApiOperation(value = "对账结果差异处理")
    @PostMapping("/reconDiffHandle")
    public ReconDiffHandleResp reconDiffHandle(@RequestBody @Valid ReconDiffHandleReq reconDiffHandleReq) {

        // 修复方案
        ReconDiffHandlePlanEnum reconDiffHandlePlanEnum = reconDiffHandleReq.getReconDiffHandlePlanEnum();
        IReconDiffDealService reconDiffDealService = reconDiffHandleFactory.getReconDiffDealService(reconDiffHandlePlanEnum);

        List<ReconDiffHandleDetailReq> reconDiffHandleDetailReqList = reconDiffHandleReq.getReconDiffHandleDetailReqList();
        List<ReconDiffDetailBo> reconDiffDetailBoList = reconDiffHandleDetailReqList.stream()
                .map(reconDiffHandleDetailReq -> ReconDiffDetailBo.builder()
                        .merchSerial(reconDiffHandleDetailReq.getMerchSerial())
                        .channelAmount(reconDiffHandleDetailReq.getChannelAmount())
                        .channelStatus(reconDiffHandleDetailReq.getChannelStatus())
                        .thirdPartyChannel(reconDiffHandleDetailReq.getThirdPartyChannel())
                        .diffReason(reconDiffHandleDetailReq.getDiffReason())
                        .build()
                )
                .collect(Collectors.toList());

        ReconDiffDealInput reconDiffDealInput = ReconDiffDealInput.builder()
                .reconDiffDetailBoList(reconDiffDetailBoList)
                .transType(reconDiffHandleReq.getTransType())
                .build();
        ReconDiffDealOutput reconDiffDealOutput = reconDiffDealService.diffRepair(reconDiffDealInput);

        return ReconDiffHandleResp.builder()
                .result(reconDiffDealOutput.getTransResultStatus().name())
                .message(reconDiffDealOutput.getDesc())
                .build();
    }


    /**
     * 退款接口
     *
     * @param refundReq  退款请求
     * @return 退款结果
     */
    @ApiOperation(value = "退款接口")
    @PostMapping("/refund")
    public MerchPayResultResp refund(@Valid @RequestBody RefundReq refundReq) {
        return refundService.refund(refundReq);
    }

}
