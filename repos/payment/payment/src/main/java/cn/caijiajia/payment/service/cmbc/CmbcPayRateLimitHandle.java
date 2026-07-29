package cn.caijiajia.payment.service.cmbc;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.payment.bo.bizflow.MerchPayBo;
import cn.caijiajia.payment.common.configuration.entity.CmbcMerchPayLimitConfig;
import cn.caijiajia.payment.common.configuration.entity.PaymentCMBCPayInfoVo;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.service.cmbc.bo.CmbcPayRateLimitHandleReq;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.common.ratelimit.IRateLimitClient;
import cn.caijiajia.payment.service.common.ratelimit.constants.RateLimitEnum;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.paychannel.cmbcpay.CMBCPayImpl;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.TimeUtils;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @description 限流处理 cmbc 代付申请 及 查询
 * @autor GengZhuozhuo
 * @date 2020-11-16
 */
@Slf4j
@Service
public class CmbcPayRateLimitHandle {

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private IRateLimitClient rateLimitClient;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private CMBCPayImpl cmbcPay;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private Configs configs;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private BizFlowEngineService bizFlowEngineService;

    private static final String cmbcPayLockLey = "PAYMENT:MERCH_PAY_CMBC_ORDER_NO:";

    /**
     * 申请操作
     */
    public static final String OPERATING_TYPE_APPLY = "APPLY";

    /**
     * 查询操作
     */
    private static final String OPERATING_TYPE_QUERY = "QUERY";

    /**
     * 处理付款申请
     */
    public void doPayApply(CmbcPayRateLimitHandleReq cmbcPayRateLimitHandleReq) {

        if (cmbcPayDisabled()) {
            log.info("银企直连申请，黑暗期.....");
            return;
        }

        List<PaymentTrans> initPaymentTrans = paymentTransMapper.selectNeedHandleAsyncMerchPay(TransResultStatus.INIT.toString(), ThirdPartyChannel.CMBCPAY.toString(), cmbcPayRateLimitHandleReq.getLimit());

        if (CollectionUtil.isEmpty(initPaymentTrans)) {
            return;
        }

        for (int i = 0; i < initPaymentTrans.size(); i++) {
            PaymentTrans paymentTrans = initPaymentTrans.get(i);

            try {
                // 申请限流 by 前置机登录名
                cmbcRateLimitSleep(paymentTrans.getBizCode(), OPERATING_TYPE_APPLY, paymentTrans.getOrderNo());

                distributedLock.lock(cmbcPayLockLey + paymentTrans.getOrderNo());
                if (occupyInitPay(paymentTrans)) {

                    MerchPayForm form = JSON.parseObject(paymentTrans.getReqParam(), MerchPayForm.class);
                    String transSerial = paymentTrans.getOrderNo();
                    MerchPayBo merchPayBo = MerchPayBo.builder()
                            .merchPayForm(form)
                            .transSerial(transSerial)
                            .merchSerial(paymentTrans.getThirdPartyMerchSerial())
                            .build();
                    if (cmbcPay.overtime(paymentTrans, merchPayBo)) {
                        paymentTransService.updatePaymentTrans(paymentTrans.getOrderNo(), "打款超时取消打款", TransResultStatus.FAILED, null);

                        String reqParam = paymentTrans.getReqParam();
                        MerchPayForm merchPayForm = JSON.parseObject(reqParam, MerchPayForm.class);
                        TransLog transLog = new TransLog();
                        transLog.setTransSerial(merchPayForm.getTransLogTransSerial());
                        transLogService.updateTransLog(transLog, "打款超时取消打款", TransResultStatus.FAILED, null, null, paymentTrans.getThirdPartyMerchId(), null);
                        continue;
                    }

                    merchPayBo.setCmbcV2(true);
                    cmbcPay.merchPayPaymentTrans(paymentTrans, merchPayBo);
                }

            } catch (RuntimeException e) {
                log.error("cmbc 代付申请 执行出现异常，几分钟后重新执行, paymentTrans.orderNo={}", paymentTrans.getOrderNo(), e);
                continue;
            } catch (InterruptedException e) {
                log.error("cmbc 代付申请 线程 执行出现异常，几分钟后重新执行, paymentTrans.orderNo={}", paymentTrans.getOrderNo(), e);
                continue;
            } catch (Exception e) {
                log.error("cmbc 代付申请 执行出现全局异常，几分钟后重新执行, paymentTrans.orderNo={}", paymentTrans.getOrderNo(), e);
                continue;
            } finally {
                distributedLock.unlock(cmbcPayLockLey + paymentTrans.getOrderNo());
            }
        }
    }

    public boolean occupyInitPay(PaymentTrans paymentTrans) {
        PaymentTransExample example = new PaymentTransExample();
        example.createCriteria()
                .andOrderNoEqualTo(paymentTrans.getOrderNo())
                .andResultEqualTo(TransResultStatus.INIT.toString());
        PaymentTrans record = new PaymentTrans();
        record.setResult(TransResultStatus.UNKNOWN.toString());

        int result = paymentTransMapper.updateByExampleSelective(record, example);
        return result == 1;
    }

    /**
     * 处理付款查询
     */
    public void doPayQuery(CmbcPayRateLimitHandleReq cmbcPayRateLimitHandleReq) {
        List<PaymentTrans> unknownPaymentTrans = paymentTransMapper.selectNeedHandleAsyncMerchPay(TransResultStatus.UNKNOWN.toString(), ThirdPartyChannel.CMBCPAY.toString(), cmbcPayRateLimitHandleReq.getLimit());

        if (CollectionUtil.isEmpty(unknownPaymentTrans)) {
            return;
        }

        for (int i = 0; i < unknownPaymentTrans.size(); i++) {
            PaymentTrans paymentTrans = unknownPaymentTrans.get(i);

            BfFlowInfo bizflowInfo = bizFlowEngineService.findBizFlowTaskByBizKeyAndSerial(BizFlowConstants.KEY_PAYMENT_MERCHPAY_V3_0_0, paymentTrans.getBizSerial());
            if (!Objects.isNull(bizflowInfo)) {
                // 代付新流程交易
                continue;
            }

            try {

                // 查询限流 by 前置机登录名
                cmbcRateLimitSleep(paymentTrans.getBizCode(), OPERATING_TYPE_QUERY, paymentTrans.getOrderNo());

                distributedLock.lock(cmbcPayLockLey + paymentTrans.getOrderNo());
                if (PayUtils.isFinalStatus(TransResultStatus.valueOf(paymentTrans.getResult()))) {
                    continue;
                }

                cmbcPay.doGetTransResult(paymentTrans);

            } catch (RuntimeException e) {
                log.error("cmbc 代付查询 执行出现异常，几分钟后重新执行, paymentTrans.orderNo={}", paymentTrans.getOrderNo(), e);
                continue;
            } catch (InterruptedException e) {
                log.error("cmbc 代付查询 线程 执行出现异常，几分钟后重新执行, paymentTrans.orderNo={}", paymentTrans.getOrderNo(), e);
                continue;
            } catch (Exception e) {
                log.error("cmbc 代付查询 执行出现全局异常，几分钟后重新执行, paymentTrans.orderNo={}", paymentTrans.getOrderNo(), e);
                continue;
            } finally {
                distributedLock.unlock(cmbcPayLockLey + paymentTrans.getOrderNo());
            }
        }
    }

    /**
     * 代付是否被禁用,true:禁用
     */
    public boolean cmbcPayDisabled() {
        CmbcMerchPayLimitConfig cmbcMerchPayLimitConfig = configs.getCmbcMerchPayLimitConfig();
        if (cmbcMerchPayLimitConfig == null) {
            return false;
        }
        // todo 营业时间开始时间要在 跨天交易直接失败时间之前，跨天交易直接失败逻辑见cn.caijiajia.payment.service.paychannel.cmbcpay.CMBCPayImpl.overtime(cn.caijiajia.payment.repository.master.dto.PaymentTrans, cn.caijiajia.payment.bo.bizflow.MerchPayBo)
        String start = cmbcMerchPayLimitConfig.getOpenTimeStart();
        String end = cmbcMerchPayLimitConfig.getOpenTimeEnd();
        return TimeUtils.timeNotInRange(start, end);
    }

    /**
     * cmbc限流
     *
     * @param bizCode
     * @param operatingType
     * @return
     */
    public void cmbcRateLimitSleep(String bizCode, String operatingType, String order) throws InterruptedException {
        // 限流key
        String rateLimitKey = getRateLimitKey(bizCode, operatingType);

        // 是否需要进行休眠可配
        if (configs.getCmbcRateLimitSleepTime() > 0) {
            if (!rateLimitClient.strictPass(rateLimitKey)) {
                log.info("银企直连限流-{}，rateLimit---paymentTrans.orderNo={}", operatingType, order);

                // 限流，休眠一段时间
                while (true
                        && configSmartFunctions.isSwitchOn(FunSwitchCode.CMBC_MERCH_PAY_OPEN_RATELIMIT)) {
                    // 休眠
                    Thread.sleep(configs.getCmbcRateLimitSleepTime());
                    if (rateLimitClient.strictPass(rateLimitKey)) {
                        // 获取成功
                        break;
                    }
                }
            }
        }
    }

    /**
     * 从配置中获取限流key
     *
     * @param bizCode
     * @return
     */
    private String getRateLimitKey(String bizCode, String operatingType) {

        // 默认的申请限流key
        String applyRateLimitKey = RateLimitEnum.CMBC_PAY_APPLY.getCode();
        // 默认的查询限流key
        String queryRateLimitKey = RateLimitEnum.CMBC_PAY_QUERY.getCode();

        if (configs.getPaymentCMBCPayInfo().containsKey(bizCode)) {
            // 使用配置中限流key
            PaymentCMBCPayInfoVo paymentCMBCPayInfoVo = configs.getPaymentCMBCPayInfo().get(bizCode);
            if (!StringUtils.isBlank(paymentCMBCPayInfoVo.getApplyRateLimitKey())) {
                // 申请
                applyRateLimitKey = paymentCMBCPayInfoVo.getApplyRateLimitKey();
            }

            if (!StringUtils.isBlank(paymentCMBCPayInfoVo.getQueryRateLimitKey())) {
                // 查询
                queryRateLimitKey = paymentCMBCPayInfoVo.getQueryRateLimitKey();
            }
        }

        if (OPERATING_TYPE_APPLY.equals(operatingType)) {
            return applyRateLimitKey;
        }

        if (OPERATING_TYPE_QUERY.equals(operatingType)) {
            return queryRateLimitKey;
        }

        log.error("CMBC 限流配置错误 bizCode={}, operatingType={}", bizCode, operatingType);
        return applyRateLimitKey;
    }

}
