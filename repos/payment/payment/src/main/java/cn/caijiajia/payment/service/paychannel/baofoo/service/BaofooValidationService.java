package cn.caijiajia.payment.service.paychannel.baofoo.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.middleware.paygw.util.PayGwFunctions;
import cn.caijiajia.payment.service.paychannel.baofoo.client.IBaoFooClient;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooCardVerifyReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooCardVerifyResp;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;

import static cn.caijiajia.payment.service.paychannel.baofoo.util.BaoFooBoBuilder.buildBaoFooCardVerifyReq;
import static cn.caijiajia.payment.service.paychannel.baofoo.util.BaoFooBoBuilder.buildCardVerifyRespForRespError;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class BaofooValidationService extends BaseService implements IValidattion {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private IBaoFooClient baoFooClient;

    @Autowired
    private BaofooTransService baofooTransService;

    @Autowired
    private Configs configs;

    @Autowired
    private PayGwFunctions payGwFunctions;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Override
    public ValidationResult validateCardV2(CardValidationRequestForm form) {
        String bizSerial = baofooTransService.querySerialNoV2();
        BaoFooCardVerifyReq req = buildBaoFooCardVerifyReq(form, bizSerial);
        BaoFooCardVerifyResp resp;
        try {
            resp = baoFooClient.cardVerify(req);
        } catch (CjjClientException e) {
            resp = buildCardVerifyRespForRespError(e);
            payGwFunctions.printLog(e, "宝付绑卡普通异常");
        } catch (Exception e) {
            resp = buildCardVerifyRespForRespError(e);
            PAY_LOG.error(e, "宝付绑卡系统异常");
        }

        // todo-gzz: 验卡有轮询落trans_log流水记录
        TransLog transLog = new TransLog();
        transLog.setTransSerial(IDUtils.genUUID());
        transLog.setOrderNo(form.getPaymentTransSerial());
        transLog.setTransType(TransType.VALIDATION_CARD.toString());
        transLog.setUid(form.getUid());
        transLog.setName(form.getName());
        transLog.setCertificateType(form.getCertificateType().toString());
        transLog.setCertificateNo(form.getCertificateNo());
        transLog.setCardType(form.getCardType().toString());
        transLog.setCardNo(form.getCardNo());
        transLog.setBizCode(form.getBizCode());
        transLog.setThirdPartyChannel(ThirdPartyChannel.BAOFOOPAY.toString());
        transLog.setRealChannel(transLog.getThirdPartyChannel());
        transLog.setRealChannelCost(form.getChannelCost());
        transLog.setMerchDate(new Date());
        transLog.setMerchSerial(bizSerial);
        transLog.setThirdPartyResult(StringUtils.left(JSON.toJSONString(resp), 300));
        if (PayStatus.FAILED.equals(resp.getStatus())) {
            transLog.setResult(TransResultStatus.FAILED.toString());
        } else {
            transLog.setResult(TransResultStatus.SUCCESS.toString());
        }
        transLog.setMessage(StringUtils.left(resp.getRetMsg(), 100));
        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(ValidationResultEnum.valueOf(transLog.getResult()), resp.getRetMsg(), ValidationChannel.BAOFOOPAY.name());
        transLog.setHbCode(hbCode);
        transLogMapper.insertSelective(transLog);

        ValidationResult validationResult = ValidationResult.builder()
                .retCode(resp.getRetCode())
                .hbCode(hbCode)
                .thirdPartyMessage(resp.getRetMsg())
                .message(resp.getRetMsg())
                .status(ValidationResultEnum.SUCCESS)
                .transSerialNo(bizSerial)
                .build();
        if (resp.getStatus() != PayStatus.SUCCESS) {
            validationResult.setMessage(throwMsg(form.getCardType(), resp));
            validationResult.setStatus(ValidationResultEnum.FAILED);
        }
        return validationResult;
    }

    private String throwMsg(CardTypeEnum cardType, BaoFooCardVerifyResp resp) {
        if (StringUtils.isNotBlank(resp.getRetMsg())) {
            return resp.getRetMsg();
        }
        Map validationMsg = configs.getValidationMsg();
        Map cardMsg = (Map) validationMsg.get(cardType.toString());
        return (String) cardMsg.get("default");
    }

    @Override
    public ValidationResult preValidationCardV2(CardValidationRequestForm form) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ValidationResult resumeValidationCardV2(CardValidationRequestForm form) {
        throw new UnsupportedOperationException();
    }
}
