package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.util.PayUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Objects;

/**
 * 处理代收交易结果
 * 两种场景会走到此节点
 * 场景一：有可轮训渠道正常代收结果
 * 场景二：无可用渠道
 * @date 2021-08-31 11:18
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400104)
public class UserPayBizFlow400104ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Autowired
    private ITransService transService;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {

        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        String bizSerial = transInfoBo.getBizSerial();
        try {
            // 1.节点校验，代收结果
            // 交易终态校验
            PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(transInfoBo.getEntityTypeEnum(), bizSerial, TransType.USER_PAY);
            if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTransInfoDB.getResult()))) {
                // 交易已终态
                return createSuccessProcessResult();
            }
            // 扣款渠道列表
            TransResultBo resultFullParam = userPayApplyContext.getResultFullParam();
            if (Objects.isNull(resultFullParam)
                    || !PayUtils.isFinalStatus(resultFullParam.getTransResultStatus())) {
                // 代收非终态
                List<TransLogInfo> transLogInfoDBList = mulEntityDataShardingTableService.listBizSerialTransTypeDesc(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), TransType.USER_PAY);
                if (CollectionUtils.isNotEmpty(transLogInfoDBList)) {
                    TransLogInfo transLogInfoDB = transLogInfoDBList.get(0);
                    resultFullParam = UserPayApplyContext.buildTransLogInfo2TransResult(transLogInfoDB);
                    userPayApplyContext.setResultFullParam(resultFullParam);
                    log.warn("Process={} trans result not final status bizSerial={}, result={}", BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400104, bizSerial, resultFullParam.getTransResultStatus().name());
                } else {
                    return createPausedProcessResult("流程错误");
                }
            }

            // 2.构建待更新的 payment_trans 信息
            PaymentTransInfo updRecord = buildPaymentTransByTransLogInfo(resultFullParam, userPayApplyContext, paymentTransInfoDB);

            // 3.更新订单表中结果字段
            if (mulEntityDataShardingTableService.updatePrepareOrUnknownBizSerialTransTypeSelect(transInfoBo.getEntityTypeEnum(), bizSerial, TransType.USER_PAY, updRecord) < 1) {
                // 订单表结果更新失败
                return createPausedProcessResult("更新 payment_trans 失败");
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("Process={} update paymentTrans order_no={} error", BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400104, bizSerial, e);
            return createPausedProcessResult("更新payment_trans异常");
        }

    }

    /**
     * transLogInfo to PaymentTransInfo
     *
     * @param transResultBo
     * @return
     */
    private PaymentTransInfo buildPaymentTransByTransLogInfo(TransResultBo transResultBo, UserPayApplyContext userPayApplyContext, PaymentTransInfo paymentTransInfoDB) {
        UserInfoBo userInfo = userPayApplyContext.getUserInfo();
        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        PaymentTransInfo updRecord = new PaymentTransInfo();

        updRecord.setResult(transResultBo.getTransResultStatus().name());
        updRecord.setThirdPartyMessage(transResultBo.getMessage());
        // 银行卡预留手机号
        BankCardInfoBo bankCardInfoBo = userPayApplyContext.getBankCardInfo();
        updRecord.setMobile(bankCardInfoBo.getMobileFullParam());

        if (transResultBo.getCode() != null) {
            updRecord.setThirdPartyCode(String.valueOf(transResultBo.getCode()));
        }

        if (!Objects.isNull(transResultBo.getLastThirdPartyChannel())) {
            updRecord.setThirdPartyChannel(transResultBo.getLastThirdPartyChannel().name());
        }

        if (!Objects.isNull(transResultBo.getLastRealChannel())) {
            updRecord.setRealChannel(transResultBo.getLastRealChannel());
        }

        if (StringUtils.isNotBlank(transResultBo.getMerchSerial())) {
            updRecord.setThirdPartyMerchSerial(transResultBo.getMerchSerial());
        }
        if (StringUtils.isNotBlank(transResultBo.getMerchId())) {
            updRecord.setThirdPartyMerchId(transResultBo.getMerchId());
        }
        if (transResultBo.getMerchDate() != null) {
            updRecord.setThirdPartyMerchDay(transResultBo.getMerchDate());
        }

        updRecord.setHbCode(transResultBo.getHbCode());
        if (Objects.isNull(updRecord.getHbCode())
                && TransResultStatus.FAILED.equals(transResultBo.getTransResultStatus())) {

            Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(transResultBo.getTransResultStatus(), transResultBo.getMessage(), userInfo.getUid(), transInfoBo.getBizSerial(), Objects.isNull(transResultBo.getLastRealChannel()) ? null : transResultBo.getLastRealChannel().name());
            updRecord.setHbCode(hbCode);
        }

        // 上下文参数
        PayRouterResultBo payRouterResultFullParam = userPayApplyContext.getPayRouterResultFullParam();
        if (!Objects.isNull(payRouterResultFullParam)) {
            // 策略结果
            if (!CollectionUtils.isEmpty(payRouterResultFullParam.getAvailableChannelList())) {
                updRecord.setChannelList(JSONObject.toJSONString(payRouterResultFullParam.getAvailableChannelList()));
            }

        }

        JSONObject transResultExtend = transResultBo.getExtend();
        if (!Objects.isNull(transResultExtend)
                && !CollectionUtils.isEmpty(transResultExtend.keySet())) {
            PaymentTransInfo.Extend paymentTransExtendDB = paymentTransInfoDB.fetchExtend();
            JSONObject extendJson = paymentTransExtendDB.getExtendJson();
            if (Objects.isNull(extendJson)) {
                extendJson = new JSONObject();
            }
            for (String transResultExtendKey: transResultExtend.keySet()) {
                if (!extendJson.keySet().contains(transResultExtendKey)) {
                    extendJson.put(transResultExtendKey, transResultExtend.get(transResultExtendKey));
                }
            }
            paymentTransExtendDB.setExtendJson(extendJson);
            updRecord.setExtend(paymentTransExtendDB);
        }

        return updRecord;
    }
}

