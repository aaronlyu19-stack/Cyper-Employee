package cn.caijiajia.paymentengine.service.common;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.constant.BalanceLogTypeEnum;
import cn.caijiajia.accountbalance.common.req.UpdateAvailableBalanceReq;
import cn.caijiajia.accountbalance.common.resp.BalanceResp;
import cn.caijiajia.accountsettlement.common.constant.DepositStatusEnum;
import cn.caijiajia.accountsettlement.common.dto.deposit.DepositSummaryDto;
import cn.caijiajia.accountsettlement.common.request.deposit.UpdateDepositStatusRequest;
import cn.caijiajia.accountsettlement.common.response.CodeMessage;
import cn.caijiajia.accountsettlement.common.response.GenericResponse;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.req.MerchPayReq;
import cn.caijiajia.payment.common.req.PaymentCipherReq;
import cn.caijiajia.payment.common.req.PaymentResultReq;
import cn.caijiajia.payment.common.req.corporatemerchpay.CorporateMerchPayResultReq;
import cn.caijiajia.payment.common.req.corporatemerchpay.CorporateMerchPaySubmitReq;
import cn.caijiajia.payment.common.resp.PaymentResultResp;
import cn.caijiajia.payment.common.resp.corporatemerchpay.CorporateMerchPayResultResp;
import cn.caijiajia.payment.common.resp.corporatemerchpay.CorporateMerchPaySubmitResp;
import cn.caijiajia.paymentengine.common.enums.DepositHandleStatusEnum;
import cn.caijiajia.paymentengine.common.enums.DepositHandleSubStatusEnum;
import cn.caijiajia.paymentengine.common.enums.PayResultCode;
import cn.caijiajia.paymentengine.common.enums.PayTradeHandleStatus;
import cn.caijiajia.paymentengine.domain.bo.deposit.CorporateBatchDataBo;
import cn.caijiajia.paymentengine.domain.bo.deposit.DepositPayRespBo;
import cn.caijiajia.paymentengine.domain.bo.pay.*;
import cn.caijiajia.paymentengine.domain.dto.deposit.DepositOutput;
import cn.caijiajia.paymentengine.feign.AccountBalanceFeignDelegator;
import cn.caijiajia.paymentengine.feign.AccountSettlementFeignDelegate;
import cn.caijiajia.paymentengine.feign.PaymentFeignDelegate;
import cn.caijiajia.paymentengine.repository.manager.IDepositTradeRepository;
import cn.caijiajia.paymentengine.repository.manager.IPayTradeRepository;
import cn.caijiajia.paymentengine.util.CryptoUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.*;

/**
 * @author wuxiaoxing
 * @create 2019-02-12 10:51
 */
@Component
@Slf4j
public class PCFunctions {
    @Autowired
    private PaymentFeignDelegate paymentRpc;

    @Autowired
    private CryptoUtil cryptoUtil;

    @Autowired
    private AccountBalanceFeignDelegator accountBalanceRpc;

    @Autowired
    private IPayTradeRepository payTradeRepository;

    @Autowired
    private IDepositTradeRepository depositTradeRepository;

    @Autowired
    private PaymentFeignDelegate paymentDelegator;

    @Autowired
    private PaymentFeignDelegate corporatePayRpc;

    @Autowired
    private AccountSettlementFeignDelegate settlementRpc;

    public PayResultBo getAppPayResult(PayTradeBo payTradeBo) {
        AppPayParams appPayParams = JSONObject.parseObject(payTradeBo.getPayInfo(), AppPayParams.class);
        return this.getPayResult(appPayParams.getBizCode(), payTradeBo.getPayTradeNo());
    }

    public PayResultBo getAppPayParams(PayParams payParams) {
        AppPayParams appPayParams = JSONObject.parseObject(payParams.getPayInfo(), AppPayParams.class);
        Map<String, String> requestParams = new HashMap<String, String>();
        DecimalFormat df = new DecimalFormat("0.00");
        requestParams.put("subject", appPayParams.getSubject());
        requestParams.put("totalAmount", df.format(appPayParams.getTotalAmount().doubleValue() / 100));
        requestParams.put("outTradeNo", appPayParams.getOutTradeNo());
        requestParams.put("passbackParams", appPayParams.getPassbackParams());
        requestParams.put("thirdPayType", appPayParams.getThirdPayType());
        requestParams.put("body", appPayParams.getBody());
        requestParams.put("bizCode", appPayParams.getBizCode());
        requestParams.put("clientIp", appPayParams.getClientIp());
        requestParams.put("bizSerial", payParams.getPayTradeNo());
        requestParams.put("transDetail", appPayParams.getTransDetail());
        Map<String, String> payParam = paymentDelegator.getAppPayParam(requestParams);
        if (!MapUtils.isEmpty(payParam)) {
            payParam.put("bizSerial", payParams.getPayTradeNo());
            return this.buildPayResultBo(null, null, payParams.getPayTradeNo(), null, PayResultCode.PROCESSING, payParam);
        } else {
            return this.buildPayResultBo("客户端唤起参数获取失败", null, payParams.getPayTradeNo(), null, PayResultCode.FAILURE, null);
        }
    }

    public PayTradeOutput updateStatusAndReturnOutput(PayResultBo payResultBo) {
        payTradeRepository.updateHandleStatus(payResultBo.getPayTradeNo(), PayTradeHandleStatus.valueOf(payResultBo.getPayResultCode().name()), StringUtils.left(payResultBo.getMessage(), 128), payResultBo.getBackendBizNo(), JSONObject.toJSONString(payResultBo.getPayDigest()));
        return PayTradeOutput.builder()
                .handleDesc(payResultBo.getMessage())
                .handleStatus(PayTradeHandleStatus.valueOf(payResultBo.getPayResultCode().name()))
                .submitTradeNo(payResultBo.getPayTradeNo())
                .payDigest(payResultBo.getPayDigest())
                .resultParams(payResultBo.getResultParams())
                .build();
    }

    public PayResultBo getTryPayResult(PayTradeBo payTradeBo) {
        PayResultBo payResultBo = PayResultBo.builder()
                .message(payTradeBo.getHandleDesc())
                .backendBizNo(payTradeBo.getBackendBizNo())
                .payTradeNo(payTradeBo.getPayTradeNo())
                .payDigest(StringUtils.isNotBlank(payTradeBo.getPayDigest()) ? JSON.parseObject(payTradeBo.getPayDigest()) : null)
                .build();
        switch (payTradeBo.getHandleStatus()) {
            case SUCCESS:
                payResultBo.setPayResultCode(PayResultCode.SUCCESS);
                break;
            case FAILURE:
                payResultBo.setPayResultCode(PayResultCode.FAILURE);
                break;
            default:
                payResultBo.setPayResultCode(PayResultCode.NOT_FOUND);
                break;
        }
        return payResultBo;
    }

    public PayTradeOutput dealBalancePayResult(PayResultBo payResultBo) {
        if (PayResultCode.isNotFound(payResultBo.getPayResultCode())) {
            payResultBo.setPayResultCode(PayResultCode.PROCESSING);
        }
        if (PayResultCode.isSuccess(payResultBo.getPayResultCode())) {
            accountBalanceRpc.confirmWithdrawBalance(payResultBo.getPayTradeNo());
        } else if (PayResultCode.isFailure(payResultBo.getPayResultCode())) {
            accountBalanceRpc.cancelWithdrawBalance(payResultBo.getPayTradeNo());
        }
        return this.updateStatusAndReturnOutput(payResultBo);
    }

    public PayResultBo buildPayResultBo(String message, String backendBizNo, String payTradeNo, JSONObject payDigest, PayResultCode payResultCode, Object resultParams) {
        return PayResultBo.builder()
                .message(message)
                .backendBizNo(backendBizNo)
                .payTradeNo(payTradeNo)
                .payDigest(payDigest)
                .resultParams(resultParams)
                .payResultCode(payResultCode).build();
    }

    public TryBalanceResult tryBalance(Integer amount, String payTradeNo, String accountNo, BalanceLogTypeEnum balanceLogTypeEnum) {
        try {
            UpdateAvailableBalanceReq updateAvailableBalanceReq = UpdateAvailableBalanceReq.builder()
                    .accountType(AccountTypeEnum.DEBIT)
                    .amount(amount)
                    .event(balanceLogTypeEnum)
                    .transSerial(payTradeNo).build();
            BalanceResp balanceResp = accountBalanceRpc.tryWithdrawBalance(accountNo, updateAvailableBalanceReq);
            if (Objects.isNull(balanceResp)) {
                return TryBalanceResult.builder()
                        .msg("accountBalanceRpc.tryWithdrawBalance 无返回失败")
                        .success(false).build();
            }
        } catch (Exception e) {
            return TryBalanceResult.builder()
                    .msg(e.getMessage())
                    .success(false).build();
        }
        return TryBalanceResult.builder()
                .msg("溢缴款支付成功")
                .success(true).build();
    }

    public PayResultBo merchPay(MerchPayReq merchPayReq, String payTradeNo) {
        merchPayReq.setBizSerial(payTradeNo);
        Map<String, Object> map = cryptoUtil.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(merchPayReq)), merchPayReq.getBizCode());
        PaymentCipherReq paymentCipherReq = PaymentCipherReq.builder()
                .bizCode(merchPayReq.getBizCode())
                .context(String.valueOf(map.get("context")))
                .version(String.valueOf(map.get("version")))
                .build();
        PaymentResultResp paymentResultResp = paymentRpc.merchPay(paymentCipherReq);
        return this.dealPaymentResultResp(paymentResultResp, payTradeNo);
    }

    public PayResultBo getPayResult(String bizCode, String payTradeNo) {
        PaymentResultReq paymentResultReq = PaymentResultReq.builder()
                .bizCode(bizCode)
                .bizSerial(payTradeNo)
                .build();
        Map<String, String> parameters = Maps.newHashMap();
        parameters.put("bizSerial", paymentResultReq.getBizSerial());
        parameters.put("bizCode", paymentResultReq.getBizCode());
        parameters.put("transSerial", paymentResultReq.getTransSerial());
        PaymentResultResp paymentResultResp = paymentRpc.getPaymentResult(parameters);
        return this.dealPaymentResultResp(paymentResultResp, payTradeNo);
    }

    public PayResultBo dealPaymentResultResp(PaymentResultResp paymentResultResp, String payTradeNo) {
        PayResultCode payResultCode = this.convertResultCode(paymentResultResp);
        JSONObject payDigest = null;
        if (PayResultCode.isFinalStatus(payResultCode)) {
            payDigest = JSONObject.parseObject(JSONObject.toJSONString(paymentResultResp));
        }
        return PayResultBo.builder()
                .message(Objects.isNull(paymentResultResp) ? null : paymentResultResp.getMessage())
                .backendBizNo(Objects.isNull(paymentResultResp) ? null : paymentResultResp.getTransSerial())
                .payTradeNo(payTradeNo)
                .payResultCode(payResultCode)
                .payDigest(payDigest)
                .build();
    }

    public PayResultCode convertResultCode(PaymentResultResp paymentResultResp) {
        if (Objects.isNull(paymentResultResp)) {
            return PayResultCode.NOT_FOUND;
        } else {
            return this.convertPayResultCode(paymentResultResp.getResult());
        }
    }

    public PayResultCode convertResultCode(WeChatTransResult transResult) {
        if (Objects.isNull(transResult)) {
            return PayResultCode.NOT_FOUND;
        } else {
            return this.convertPayResultCode(transResult.getResult());
        }
    }


    public PayResultBo corporateMerchPay(CorporateMerchPaySubmitReq corporateMerchPaySubmitReq, String payTradeNo) {
        corporateMerchPaySubmitReq.setBizSerial(payTradeNo);
        Map<String, Object> map = cryptoUtil.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(corporateMerchPaySubmitReq)), corporateMerchPaySubmitReq.getBizCode());
        PaymentCipherReq paymentCipherReq = buildPaymentCipherReq(map, corporateMerchPaySubmitReq.getBizCode());
        CorporateMerchPaySubmitResp corporateMerchPaySubmitResp = corporatePayRpc.merchPaySubmit(paymentCipherReq);
        CorporatePayResultBo corporatePayResultBo = new CorporatePayResultBo();
        corporatePayResultBo.setThirdPartySerial(corporateMerchPaySubmitResp.getBackendTradeNo());
        BeanUtils.copyProperties(corporateMerchPaySubmitResp, corporatePayResultBo);
        return this.dealCorporatePayResultResp(corporatePayResultBo, payTradeNo);

    }


    public PayResultBo getCorporatePayResult(String payTradeNo) {
        CorporateMerchPayResultReq corporateMerchPayResultReq = CorporateMerchPayResultReq.builder()
                .bizSerial(payTradeNo).build();
        CorporateMerchPayResultResp corporateMerchPayResultResp = corporatePayRpc.merchPayResult(corporateMerchPayResultReq);
        CorporatePayResultBo corporatePayResultBo = new CorporatePayResultBo();
        BeanUtils.copyProperties(corporateMerchPayResultResp, corporatePayResultBo);
        corporatePayResultBo.setThirdPartySerial(corporateMerchPayResultResp.getBackendTradeNo());
        return this.dealCorporatePayResultResp(corporatePayResultBo, payTradeNo);
    }

    public PayResultBo dealCorporatePayResultResp(CorporatePayResultBo corporatePayResultBo, String payTradeNo) {
        PayResultCode payResultCode = this.convertCorporateResultCode(corporatePayResultBo);
        JSONObject payDigest = null;
        if (PayResultCode.isFinalStatus(payResultCode)) {
            payDigest = JSONObject.parseObject(JSONObject.toJSONString(corporatePayResultBo));
        }
        return PayResultBo.builder()
                .message(Objects.isNull(corporatePayResultBo) ? null : corporatePayResultBo.getPayDesc())
                .backendBizNo(Objects.isNull(corporatePayResultBo) ? null : corporatePayResultBo.getBizSerial())
                .payTradeNo(payTradeNo)
                .payResultCode(payResultCode)
                .payDigest(payDigest)
                .build();
    }

    public PayResultCode convertCorporateResultCode(CorporatePayResultBo corporatePayResultBo) {
        if (Objects.isNull(corporatePayResultBo)) {
            return PayResultCode.NOT_FOUND;
        } else {
            return this.convertCorporatePayResultCode(corporatePayResultBo.getPayStatus());
        }
    }

    public List<CorporateBatchDataBo> getUnDepositedDataList() {
        GenericResponse<List<DepositSummaryDto>> response = settlementRpc.getUnDepositedDataList();
        if (response.getCode() != 0) {
            return null;
        }
        List<DepositSummaryDto> summaryDtos = response.getData();
        return convertDepositSummaryDtoToDepositBo(summaryDtos);

    }

    public Boolean noticeSettlementDepositResult(String subDepositStatus, String bizSerial, String thirdPartySerial) {
        UpdateDepositStatusRequest request = new UpdateDepositStatusRequest();
        request.setBizSerial(bizSerial);
//        request.setStatus(convertsubDepositStatus2DepositStatusEnum(subDepositStatus));
        request.setThirdPartySerial(thirdPartySerial);
        GenericResponse<Boolean> response = settlementRpc.updateDepositStatus(request);
        if (response.getCode() == CodeMessage.SUCCESS.getCode() || response.getCode() == CodeMessage.REPEATED_SUBMISSION_ERROR.getCode()) {
            return true;
        }
        return false;
    }

    /**
     * 这个方法目前参数只有成功或者失败，其他不可用
     */
    private DepositStatusEnum convertsubDepositStatus2DepositStatusEnum(String subDepositStatus) {
        if (DepositHandleSubStatusEnum.isPaySuccess(subDepositStatus)) {
            return DepositStatusEnum.SUCCESS;
        } else if (DepositHandleSubStatusEnum.isPayFail(subDepositStatus)) {
            return DepositStatusEnum.FAILED;
        } else if (DepositHandleSubStatusEnum.isInit(subDepositStatus)) {
            return DepositStatusEnum.DOING;
        }
        return null;
    }

    private List<CorporateBatchDataBo> convertDepositSummaryDtoToDepositBo(List<DepositSummaryDto> summaryDtos) {
        List<CorporateBatchDataBo> corporateBatchDataBos = new ArrayList<>();
        summaryDtos.forEach(depositSummaryDto -> {
            CorporateBatchDataBo corporateBatchDataBo = CorporateBatchDataBo.builder().bizSerial(depositSummaryDto.getBizSerial())
                    .bizCode(depositSummaryDto.getBizCode())
                    .amount(depositSummaryDto.getAmount())
                    .product(depositSummaryDto.getProduct())
                    .partner(depositSummaryDto.getSettlementName())
                    .id(depositSummaryDto.getId()).build();
            corporateBatchDataBos.add(corporateBatchDataBo);

        });
        return corporateBatchDataBos;

    }


    public DepositOutput updateDepositStatusAndReturnOutput(DepositPayRespBo depositPayRespBo) {
        depositTradeRepository.updateHandleStatus(depositPayRespBo.getApplyNo(), depositPayRespBo.getHandleStatus().name(), depositPayRespBo.getHandleDesc(), null, null);
        return DepositOutput.builder()
                .applyNo(depositPayRespBo.getApplyNo())
                .handleStatus(convertDepositHandleStatus(depositPayRespBo.getHandleStatus()).name())
                .handleDesc(depositPayRespBo.getHandleDesc()).build();
    }

    public DepositHandleStatusEnum convertDepositHandleStatus(PayTradeHandleStatus result) {
        DepositHandleStatusEnum depositHandleStatus;
        switch (result) {
            case SUCCESS:
                depositHandleStatus = DepositHandleStatusEnum.SUCCESS;
                break;
            case FAILURE:
            case PART_SUCCESS:
            case INIT_ABORT:
                depositHandleStatus = DepositHandleStatusEnum.FAILURE;
                break;
            default:
                depositHandleStatus = DepositHandleStatusEnum.PROCESSING;
                break;
        }
        return depositHandleStatus;
    }

    private PaymentCipherReq buildPaymentCipherReq(Map<String, Object> map, String bizCode) {
        return PaymentCipherReq.builder()
                .bizCode(bizCode)
                .context(String.valueOf(map.get("context")))
                .version(String.valueOf(map.get("version")))
                .build();
    }


    private PayResultCode convertPayResultCode(TransResultStatus result) {
        PayResultCode payResultCode;
        switch (result) {
            case SUCCESS:
                payResultCode = PayResultCode.SUCCESS;
                break;
            case FAILED:
                payResultCode = PayResultCode.FAILURE;
                break;
            case NOT_FOUND:
                payResultCode = PayResultCode.NOT_FOUND;
                break;
            default:
                payResultCode = PayResultCode.PROCESSING;
                break;
        }
        return payResultCode;
    }

    private PayResultCode convertCorporatePayResultCode(PayStatus result) {
        PayResultCode payResultCode;
        switch (result) {
            case SUCCESS:
                payResultCode = PayResultCode.SUCCESS;
                break;
            case FAILED:
                payResultCode = PayResultCode.FAILURE;
                break;
            default:
                payResultCode = PayResultCode.PROCESSING;
                break;
        }
        return payResultCode;
    }
}
