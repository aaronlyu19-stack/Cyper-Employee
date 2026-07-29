package cn.caijiajia.payment.job;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.task.UserPayTaskInput;
import cn.caijiajia.payment.domain.bo.userpay.UserPaySubmitBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 处理代收
 */
@Slf4j
@JobInfo(jobName = "userPayHandleSharingJob")
public class UserPayHandleSharingJob extends JobExecutor {

    /**
     * 单pod单次获取到的event的最大数量
     */
    private static final Integer DEFAULT_EVENT_LIMIT = 1000;

    /**
     * 待处理交易时间跨度
     */
    private static final Integer DEFAULT_CREATED_INTERVAL = -24;

    /**
     * 待处理交易时间跨度结束时间
     */
    private static final Integer DEFAULT_END_CREATED_INTERVAL = -6;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private TaskExecutorService taskExecutorService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String s) {

        // 外部参数
        UserPaySharingJobInput userPaySharingJobInput = StringUtils.isNotBlank(s) ? JSON.parseObject(s, UserPaySharingJobInput.class) : new UserPaySharingJobInput();

        // 当前分片编号
        Integer shardingItem = shardingContext.getShardingItem();
        if (shardingItem == null) {
            shardingItem = 1;
        }
        userPaySharingJobInput.setShardingItem(shardingItem);

        // 分片总数
        Integer shardingTotal = shardingContext.getShardingTotal();
        if (shardingTotal == null || shardingTotal == 0) {
            shardingTotal = 1;
        }
        userPaySharingJobInput.setShardingTotal(shardingTotal);

        try {
            EntityTypeEnum entityTypeEnum = userPaySharingJobInput.getEntityTypeEnum();
            String orderNo = userPaySharingJobInput.getOrderNo();
            if (!StringUtils.isBlank(orderNo)) {
                // 执行单个代收
                handleSingleUserPay(entityTypeEnum, orderNo);
            } else {
                // 批量执行代收,result in (CREATE)
                handleUserPay(entityTypeEnum, userPaySharingJobInput);
            }
        } catch (Exception e) {
            log.error("「ExecuteUserPaySharingJob」处理失败 shardingContext={}, param={}", JSONObject.toJSONString(shardingContext), s, e);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void handleSingleUserPay(EntityTypeEnum entityTypeEnum, String orderNo) {
        PaymentTransInfo paymentTransInfo = mulEntityDataShardingTableService.getByOrderNo(entityTypeEnum, orderNo, TransType.USER_PAY);
        doUserPay(paymentTransInfo);
    }

    private void handleUserPay(EntityTypeEnum entityTypeEnum, UserPaySharingJobInput userPaySharingJobInput) {

        int limitNum = userPaySharingJobInput.getPodLimitOrDefault() * userPaySharingJobInput.getShardingTotal();
        Date beginDate = DateUtil.addAndSubtractHour(userPaySharingJobInput.getCreatedIntervalOrDefault());
        Date endDate = DateUtil.addAndSubtractHour(userPaySharingJobInput.getEndCreatedIntervalOrDefault());
        List<PaymentTransInfo> paymentTransInfoList = mulEntityDataShardingTableService.listTransTypeResultCreatedAscLimit(entityTypeEnum, TransType.USER_PAY, Lists.newArrayList(TransResultStatus.CREATE.name()), beginDate, endDate, limitNum);
        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            log.info("「ExecuteUserPaySharingJob」无待处理任务，eventJobParams={}", JSONObject.toJSONString(userPaySharingJobInput));
            return;
        }

        // 筛选出当前分片要处理的event
        List<PaymentTransInfo> podPaymentTransInfoList = filterPodExecutePaymentTransInfo(userPaySharingJobInput, paymentTransInfoList);

        log.info("「ExecuteUserPaySharingJob」待处理任务，shardingTotal={}, shardingItem={}, totalEventsNum={}, currentExecEventNum={}", userPaySharingJobInput.getShardingTotal(), userPaySharingJobInput.getShardingItem(), paymentTransInfoList.size(), podPaymentTransInfoList.size());

        for (PaymentTransInfo paymentTransInfo : podPaymentTransInfoList) {
            doUserPay(paymentTransInfo);
        }
    }

    private void doUserPay(PaymentTransInfo paymentTransInfo) {
        UserPaySubmitBo userPaySubmitBo = assembleUserPaySubmitBo(paymentTransInfo);
        UserPayForm userPayForm = userPaySubmitBo.getUserPayForm();
        try {
            // 1.组装任务执行参数
            UserPayApplyContext userPayApplyContext = assembleUserPayApplyContextParam(userPaySubmitBo);

            // 2.执行代收任务
            UserPayTaskInput userPayTaskInput = UserPayTaskInput.builder()
                    .userPayApplyContext(userPayApplyContext)
                    .build();
            taskExecutorService.executeUserPayTask(userPayTaskInput);

        } catch (CjjClientException cjjClientException) {

            log.warn("UserPay apply 参数组装异常, bizSerial={}", paymentTransInfo.getBizSerial(), cjjClientException);

            if (ErrorRspCodeEnum.ERR_CARDBIN_INVALID.getMsg().equals(cjjClientException.getMessage())) {
                // 银行卡不支持，payment_trans 更新为失败
                PaymentTransInfo updRecord = new PaymentTransInfo();
                updRecord.setResult(TransResultStatus.FAILED.name());
                updRecord.setThirdPartyCode(String.valueOf(ErrorResponseConstants.CARD_NO_INVALID_CODE));
                updRecord.setThirdPartyMessage(ErrorResponseConstants.CARD_NO_INVALID_MESSAGE);

                Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.FAILED, updRecord.getThirdPartyMessage(), paymentTransInfo.getUid(), paymentTransInfo.getBizSerial(), null);
                updRecord.setHbCode(hbCode);
                mulEntityDataShardingTableService.updateCreateBizSerialTransTypeSelect(userPayForm.getEntityTypeEnum(), paymentTransInfo.getBizSerial(), TransType.USER_PAY, updRecord);
            } else if (ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_CODE == cjjClientException.getCode()
                    && ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_MESSAGE.equals(cjjClientException.getMessage())) {
                // 银行卡信息不存在

                PaymentTransInfo updRecord = new PaymentTransInfo();
                updRecord.setResult(TransResultStatus.FAILED.name());
                updRecord.setThirdPartyCode(String.valueOf(ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_CODE));
                updRecord.setThirdPartyMessage(ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_MESSAGE);

                Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.FAILED, updRecord.getThirdPartyMessage(), paymentTransInfo.getUid(), paymentTransInfo.getBizSerial(), null);
                updRecord.setHbCode(hbCode);
                mulEntityDataShardingTableService.updateCreateBizSerialTransTypeSelect(userPayForm.getEntityTypeEnum(), paymentTransInfo.getBizSerial(), TransType.USER_PAY, updRecord);
            }

        } catch (Exception e) {
            log.error("UserPay apply 异常, bizSerial={}", paymentTransInfo.getBizSerial(), e);
        }
    }


    private UserPaySubmitBo assembleUserPaySubmitBo(PaymentTransInfo paymentTransInfo) {

        String reqParam = paymentTransInfo.getReqParam();
        UserPayForm form = JSON.parseObject(reqParam, UserPayForm.class);
        UserPaySubmitBo userPaySubmitBo = UserPaySubmitBo.buildUserPayForm2This(form, AsyncFlag.SYNC);
        TransInfoBo transInfo = userPaySubmitBo.getTransInfo();
        transInfo.setPaymentTransOrderNoFullParam(paymentTransInfo.getOrderNo());

        return userPaySubmitBo;
    }

    private List<PaymentTransInfo> filterPodExecutePaymentTransInfo(UserPaySharingJobInput eventJobParams, List<PaymentTransInfo> paymentTransInfoList) {

        List<PaymentTransInfo> podPaymentTransInfoList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(paymentTransInfoList)) {
            return podPaymentTransInfoList;
        }

        for (PaymentTransInfo dbPaymentTransInfo : paymentTransInfoList) {
            if (Long.valueOf(dbPaymentTransInfo.getOrderNo()) % eventJobParams.getShardingTotal() == eventJobParams.getShardingItem()) {
                podPaymentTransInfoList.add(dbPaymentTransInfo);
            }
            if (podPaymentTransInfoList.size() >= eventJobParams.getPodLimitOrDefault()) {
                break;
            }
        }
        return podPaymentTransInfoList;
    }

    /**
     * UserPayContext 参数组装
     *
     * @param userPaySubmitBo
     * @return
     */
    private UserPayApplyContext assembleUserPayApplyContextParam(UserPaySubmitBo userPaySubmitBo) {

        // 完善银行卡信息
        fullBankCardInfo(userPaySubmitBo);

        UserPayApplyContext userPayApplyContext = UserPayApplyContext.buildUserPaySubmitBo2This(userPaySubmitBo);

        return userPayApplyContext;
    }

    /**
     * 完善银行卡信息
     *
     * @param userPaySubmitBo
     * @return
     */
    private void fullBankCardInfo(UserPaySubmitBo userPaySubmitBo) {
        BankCardInfoBo bankCardInfoBo = userPaySubmitBo.getBankCardInfo();
        if (StringUtils.isBlank(bankCardInfoBo.getCardNo())) {
            // 银行卡号为空，非银行卡支付不需要填充银行卡信息
            return;
        }

        CardBinBo cardInfo = bankInfoService.getCardInfo(bankCardInfoBo.getCardNo(), bankCardInfoBo.getCardType(), true, false);
        // 填充银行卡信息
        bankCardInfoBo.setBankNameFullParam(cardInfo.getBankName());
        bankCardInfoBo.setCardInfoFullParam(cardInfo);
        // 填充银行卡预留手机号
        UserInfoBo userInfoBo = userPaySubmitBo.getUserInfo();

        TransInfoBo transInfoBo = userPaySubmitBo.getTransInfo();
        EntityTypeEnum entityTypeEnum = transInfoBo.getEntityTypeEnum();
        if (mulEntityDataShardingTableService.useXdDataTable(entityTypeEnum)) {
            UserPayForm userPayForm = userPaySubmitBo.getUserPayForm();
            bankCardInfoBo.setMobileFullParam(userPayForm.getBankCardReservedMobile());
            return;
        }
        CardInfo cardCardInfo = bankInfoService.queryCardInfo(userInfoBo.getUid(), bankCardInfoBo.getCardNo());
        if (Objects.isNull(cardCardInfo)) {
            throw new CjjClientException(ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_CODE, ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_MESSAGE);
        }
        bankCardInfoBo.setMobileFullParam(cardCardInfo.getMobile());
        bankCardInfoBo.setCardIdFullParam(cardCardInfo.getCardId());
    }

    @Data
    public static class UserPaySharingJobInput {

        /**
         * orderNo 编号
         */
        private String orderNo;

        /**
         * 每个分片执行event数量
         */
        private Integer podLimit = 1000;

        /**
         * 当前分片
         */
        private Integer shardingItem;

        /**
         * 分片总数
         */
        private Integer shardingTotal;

        /**
         * 间隔时间,created_at >= now() - createdInterval
         */
        private Integer createdInterval = -24;

        /**
         * 间隔时间,created_at <= now() - createdInterval
         */
        private Integer createdEndInterval = -3;

        /**
         * 主体
         */
        private EntityTypeEnum entityTypeEnum = EntityTypeEnum.SH;

        public Integer getPodLimitOrDefault() {
            return TradeUtils.nvl(podLimit, DEFAULT_EVENT_LIMIT);
        }

        /**
         * 待处理交易时间范围，created_at between now-createdInterval and now
         *
         * @return
         */
        public int getCreatedIntervalOrDefault() {
            if (this.createdInterval == 0) {
                return DEFAULT_CREATED_INTERVAL;
            }
            if (this.createdInterval > 0) {
                return -this.createdInterval;
            }

            return this.createdInterval;
        }

        /**
         * 待处理交易时间范围，created_at between now-createdInterval and now-createdEndInterval
         *
         * @return
         */
        public int getEndCreatedIntervalOrDefault() {
            if (this.createdEndInterval == 0) {
                return DEFAULT_END_CREATED_INTERVAL;
            }
            if (this.createdEndInterval > 0) {
                return -this.createdEndInterval;
            }

            return this.createdEndInterval;
        }
    }
}
