package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PaymentCMBCPayInfoVo;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.merchpay.CmbcMergePayInput;
import cn.caijiajia.payment.domain.bo.merchpay.CmbcMergePayJobInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayForm;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.cmbc.CmbcPayRateLimitHandle;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.paychannel.cmbcpay.CMBCPayImpl;
import cn.caijiajia.payment.service.paychannel.cmbcpay.service.CMBCPayTransService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * cmbc by 收款账号合并出款 job
 */
@Slf4j
@JobInfo(jobName = "cmbcMergePayHandleJob")
public class CmbcMergePayHandleJob extends JobExecutor {

    @Autowired
    private PayPropertyValidator payPropertyValidator;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private CmbcPayRateLimitHandle cmbcPayRateLimitHandle;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private CMBCPayImpl cmbcPay;

    @Autowired
    private CMBCPayTransService cmbcPayTransService;

    @Override
    public JobResult execute(String externalData) {
        CmbcMergePayJobInput cmbcMergePayJobInput = CmbcMergePayJobInput.string2This(externalData);
        validateInput(cmbcMergePayJobInput);

        if (cmbcPayRateLimitHandle.cmbcPayDisabled()) {
            log.info("银企直连申请，黑暗期.....");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 1.待出款明细
        List<PaymentTransInfo> paymentTransInfoList = paymentTransService.listTransTypeChannelResultCardNoLimitAsc(TransType.MERCH_PAY, ThirdPartyChannel.CMBCPAY,
                Lists.newArrayList(TransResultStatus.CREATE), null, cmbcMergePayJobInput.getAccountNo(), cmbcMergePayJobInput.getNumLimit());
        if (CollectionUtil.isEmpty(paymentTransInfoList)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 2.待出款交易信息
        List<CmbcMergePayInput> cmbcMergePayInputList = assembleCmbcMergePayInput(paymentTransInfoList, cmbcMergePayJobInput);

        // 3.合并出款
        for (int i = 0; i < cmbcMergePayInputList.size(); i++) {
            CmbcMergePayInput cmbcMergePayInput = cmbcMergePayInputList.get(i);

            try {
                // 申请限流 by 前置机登录名
                cmbcPayRateLimitHandle.cmbcRateLimitSleep(cmbcMergePayInput.getBizCode(), CmbcPayRateLimitHandle.OPERATING_TYPE_APPLY, cmbcMergePayInput.getMerchSerial());

                // 3.1.抢占待出款交易明细
                if (occupyCreatePaymentInfo(cmbcMergePayInput)) {

                    // 3.2.出款申请
                    cmbcPay.merchCmbcMergePay(cmbcMergePayInput);
                }

            } catch (Exception e) {
                log.error("cmbc 代付申请 执行出现全局异常，几分钟后重新执行, cmbcMergePayInput={}", cmbcMergePayInput, e);
                continue;
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 入参校验
     *
     * @param cmbcMergePayJobInput
     */
    private void validateInput(CmbcMergePayJobInput cmbcMergePayJobInput) {
        payPropertyValidator.validate(cmbcMergePayJobInput);
    }

    private List<CmbcMergePayInput> assembleCmbcMergePayInput(List<PaymentTransInfo> paymentTransInfoList, CmbcMergePayJobInput cmbcMergePayJobInput) {
        if (0 == cmbcMergePayJobInput.getTimeIntervalLimitMinute()) {
            // 不进行合并出款
            List<CmbcMergePayInput> cmbcMergePayInputList = paymentTransInfoList.stream()
                    .map(paymentTransInfo -> {
                        MerchPayForm merchPayForm = JSON.parseObject(paymentTransInfo.getReqParam(), MerchPayForm.class);
                        CmbcMergePayInput cmbcMergePayInput = CmbcMergePayInput.builder()
                                .merchSerial(cmbcPayTransService.querySerialNo())
                                .accountNo(paymentTransInfo.getCardNo())
                                .bizCode(paymentTransInfo.getBizCode())
                                .amount(paymentTransInfo.getAmount())
                                .remark(merchPayForm.getRemark())
                                .paymentTransOrderNoDetailList(Lists.newArrayList(paymentTransInfo.getOrderNo()))
                                .build();
                        return cmbcMergePayInput;
                    })
                    .collect(Collectors.toList());
            return cmbcMergePayInputList;
        }

        // 出款交易明细
        List<String> orderNoList = paymentTransInfoList.stream()
                .map(PaymentTransInfo::getOrderNo)
                .collect(Collectors.toList());
        // 出款总金额
        long sumAmount = paymentTransInfoList.stream()
                .mapToLong(PaymentTransInfo::getAmount)
                .sum();

        // 时间间隔
        PaymentTransInfo paymentTransInfoFirst = paymentTransInfoList.get(0);
        PaymentTransInfo paymentTransInfoLast = paymentTransInfoList.get(paymentTransInfoList.size() - 1);
        long minuteDiffAbs = Math.abs(Duration.between(paymentTransInfoFirst.getCreatedAt().toInstant(), paymentTransInfoLast.getCreatedAt().toInstant()).toMinutes());
        // now - lastTime
        long minuteDiffLNAbs = Math.abs(Duration.between(paymentTransInfoLast.getCreatedAt().toInstant(), Instant.now()).toMinutes());

        if (orderNoList.size() < cmbcMergePayJobInput.getNumLimit()
                && sumAmount < cmbcMergePayJobInput.getAmountLimit()
                && minuteDiffAbs < cmbcMergePayJobInput.getTimeIntervalLimitMinute()
                && minuteDiffLNAbs < cmbcMergePayJobInput.getTimeIntervalLimitMinute()) {
            // 不满足合并出现条件：笔数限制 金额限制 时间跨度限制
            return Lists.newArrayList();
        }

        // 合并出款，<交易日，交易明细>，跨日交易不能混在一起出款
        Map<String, List<PaymentTransInfo>> datePaymentTransInfoMap = paymentTransInfoList.stream()
                .collect(Collectors.groupingBy(paymentTransInfo -> DateUtil.dateToString(paymentTransInfo.getThirdPartyMerchDay(), null)));
        List<CmbcMergePayInput> cmbcMergePayInputList = datePaymentTransInfoMap.values().stream()
                .map(datePaymentTransInfoList -> {
                    long sumAmt = datePaymentTransInfoList.stream()
                            .mapToLong(PaymentTransInfo::getAmount)
                            .sum();
                    List<String> dateOrderNoList = datePaymentTransInfoList.stream()
                            .map(PaymentTransInfo::getOrderNo)
                            .collect(Collectors.toList());
                    PaymentTransInfo paymentTransInfo = datePaymentTransInfoList.get(0);
                    PaymentCMBCPayInfoVo paymentCMBCPayInfoVo = paymentConfigs.getPaymentCMBCPayInfo().get(paymentTransInfo.getBizCode());
                    CmbcMergePayInput cmbcMergePayInput = CmbcMergePayInput.builder()
                            .merchSerial(cmbcPayTransService.querySerialNo())
                            .accountNo(cmbcMergePayJobInput.getAccountNo())
                            // todo 坑 若后续一个出款账号（accountNo）对应多个bizCode，此处需要修改，目前会根据此 bizCode 从 confplus 中找对应的配置
                            .bizCode(paymentTransInfo.getBizCode())
                            .amount(sumAmt)
                            .remark(cmbcMergePayJobInput.getRemark())
                            .configMerchId(paymentCMBCPayInfoVo.getMerchantId())
                            .paymentTransOrderNoDetailList(dateOrderNoList)
                            .build();
                    return cmbcMergePayInput;
                })
                .collect(Collectors.toList());

        return cmbcMergePayInputList;
    }

    public boolean occupyCreatePaymentInfo(CmbcMergePayInput cmbcMergePayInput) {
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.UNKNOWN.name());
        record.setThirdPartyMerchSerial(cmbcMergePayInput.getMerchSerial());
        record.setThirdPartyMerchId(cmbcMergePayInput.getConfigMerchId());

        int updateCount = paymentTransRepository.batchUpdateOrderNoResultSelective(cmbcMergePayInput.getPaymentTransOrderNoDetailList(), TransResultStatus.CREATE.name(), record);

        return updateCount == cmbcMergePayInput.getPaymentTransOrderNoDetailList().size();
    }

}
