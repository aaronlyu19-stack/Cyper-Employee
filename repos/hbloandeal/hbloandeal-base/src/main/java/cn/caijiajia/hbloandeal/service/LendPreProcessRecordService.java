package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSchemeReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSubmitReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreSureReq;
import cn.caijiajia.hbloandeal.bo.preloan.req.PreTryLendReq;
import cn.caijiajia.hbloandeal.common.enums.LendTypeEnum;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.StringUtil;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import cn.sunline.common.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 预借款流水记录处理
 *
 * @author 郭永康
 * @date 2024-07-31 10:58
 **/
@Slf4j
@Service
public class LendPreProcessRecordService {

    public static String LEND_STEP_TRY_LEND = "预借款前置第一步";

    public static String LEND_STEP_TRIAL_SCHEME = "预借款试算第二步";

    public static String LEND_STEP_PRE_LEND = "预借款提交第三步";

    public static String LEND_STEP_CONFIRM_LEND = "预借款确认第四步";

    public static String LEND_VERSION_V4 = "4";

    public static String LEND_VERSION_V5 = "5";

    public static final String PRELOAN_TAG_LIMIT_REVIEW = "limitReview"; //额度重审用户preloanTag的值为limitReview




    /**
     * 构建基础借贷前置记录。
     * 该方法用于创建一个借贷前置记录对象，并根据传入的参数或线程局部变量的值来设置对象的属性。
     * 如果传入的参数为空或空字符串，某些属性会从线程局部变量中获取默认值。
     *
     * @param uid         用户ID，如果为空，则从线程局部变量中获取。
     * @param bizType     业务类型，如果为空，则默认为现金业务类型。
     * @param accountType 账户类型，如果为空，则默认为重贷账户类型。
     * @param lendType    借贷类型，如果为空，则默认为预借贷类型。
     * @return 返回构建好的借贷前置记录对象。
     */
    private LendPrepositionRecord buildBase(String uid, String bizType, String accountType, String lendType) {
        LendPrepositionRecord record = new LendPrepositionRecord();
        // 设置用户ID，如果传入的uid为空，则使用线程局部变量中的用户ID。
        record.setUid(StringUtil.isNullOrEmpty(uid) ? ParameterThreadLocal.getUid() : uid);
        // 设置设备ID
        record.setCjjId(ParameterThreadLocal.getCjjId());
        // 设置操作系统类型
        record.setOsType(ParameterThreadLocal.getOs());
        // 设置内部版本号
        record.setInnVer(StringUtil.IntegerToString(ParameterThreadLocal.getIv()));
        // 设置业务类型，如果传入的bizType为空，则默认为现金业务类型。
        record.setBsyType(StringUtil.isNullOrEmpty(bizType)
                ? BizTypeCode.CASH.name() : bizType);
        // 设置账户类型链接，如果传入的accountType为空，则默认为重贷账户类型。
        record.setAccountTypeLink(StringUtil.isNullOrEmpty(accountType)
                ? AccountType.ACCOUNT_TYPE_HEAVY : accountType);
        // 设置借贷类型，如果传入的lendType为空，则默认为预借贷类型。
        record.setLendType(StringUtil.isNullOrEmpty(lendType)
                ? LendTypeEnum.PRELOAN.name() : lendType);
        // 设置应用渠道。
        record.setAppChannel(ParameterThreadLocal.getRequestChannel());
        // 设置借贷版本号。
        record.setBorrowVersion(StringUtil.IntegerToString(ParameterThreadLocal.getBorrowVersion()));
        return record;
    }


    /**
     * 尝试创建预借款记录。
     * <p>
     * 该方法用于根据请求参数初始化一个预借款记录，并执行一些必要的设置，如设置借款步骤、业务序列号等。
     * 完成初始化后，通过发送指标日志记录该操作。
     * 如果在初始化过程中发生异常，方法将捕获异常并记录相关日志，然后返回一个空的预借款记录。
     *
     * @param req 预借款请求对象，包含用户ID、业务类型、账户类型和借款类型等信息。
     */
    public void tryLendRecord(PreTryLendReq req) {
        try {
            // 根据请求参数构建基础的预借款记录
            LendPrepositionRecord record = buildBase(req.getUid(), req.getBizType(), req.getAccountType(), req.getLendType());
            // 设置借款步骤为尝试借款
            record.setLendStep(LEND_STEP_TRY_LEND);
            // 设置业务序列号
            record.setBizSerial(req.getLoanLifeToken());
            // 根据请求标志决定使用V4还是V5的借款流程版本
            record.setLendProcessVersion(BooleanUtils.isTrue(req.getLendV5Flag()) ? LEND_VERSION_V5 : LEND_VERSION_V4);
            // 设置额度重审后预借款客户标识
            setPreloanTagForLimitReview(record,req.getLimitReview());
            // 发送指标日志
            sendMetricsLogger(record);
        } catch (Exception e) {
            // 捕获并记录初始化过程中的异常
            log.info("预借款第一步流水记录处理-初始化异常: uid-{},reqId-{},", req.getUid(), ParameterThreadLocal.getRequestId());
        }
    }

    /**
     * 根据预借款方案请求，构建预借款记录。
     * <p>
     * 该方法用于处理预借款方案的记录初始化，根据传入的请求信息，构建相应的预借款记录，并设置相关属性。
     * 如果在构建过程中发生异常，将会捕获异常并记录日志，然后返回一个新的空的预借款记录。
     *
     * @param req 预借款方案请求对象，包含预借款相关的请求信息。
     */
    public void schemeLendRecord(PreSchemeReq req) {
        try {
            // 构建基础的预借款记录对象，设置用户ID、业务类型、阶段类型和借款类型。
            LendPrepositionRecord record = buildBase(req.getUid(), req.getBizType(), null, req.getLendType());

            // 设置预借款流程步骤为试算方案阶段。
            record.setLendStep(LEND_STEP_TRIAL_SCHEME);

            // 设置业务序列号，用于跟踪和标识具体的业务操作。
            record.setBizSerial(req.getLoanLifeToken());
            record.setLendAmount(StringUtil.isNotEmptyToString(req.getLendAmount()));
            record.setStage(StringUtil.isNotEmptyToString(req.getStage()));
            record.setRepayType(StringUtil.isNotEmptyToString(req.getRepaymentWayType()));

            // 根据请求中的标志位，决定预借款流程的版本，可能是V4或V5。
            record.setLendProcessVersion(BooleanUtils.isTrue(req.getLendV5Flag()) ? LEND_VERSION_V5 : LEND_VERSION_V4);
            // 设置额度重审后预借款客户标识
            setPreloanTagForLimitReview(record,req.getLimitReview());
            // 发送指标记录到日志系统。
            sendMetricsLogger(record);
        } catch (Exception e) {
            // 捕获任何异常，记录日志，并返回空的预借款记录对象。
            log.info("预借款第二步流水记录处理-初始化异常: uid-{},reqId-{},", req.getUid(), ParameterThreadLocal.getRequestId());
        }
    }

    /**
     * 提交借呗记录预处理信息。
     * <p>
     * 该方法用于根据前端请求的参数，构建并返回一个借呗记录的预处理信息对象。
     * 如果在处理过程中发生异常，将会记录日志，并返回一个空的借呗记录预处理信息对象。
     *
     * @param req 前端请求对象，包含提交借呗记录所需的用户信息、业务类型、借贷类型等。
     */
    public void submitLendRecord(PreSubmitReq req) {
        try {
            // 根据请求参数构建借呗记录的基础信息
            LendPrepositionRecord record = buildBase(req.getUid(), req.getBizType(), null, req.getLendType());
            // 设置借呗记录的状态为预借贷
            record.setLendStep(LEND_STEP_PRE_LEND);
            // 设置业务序列号，用于跟踪和标识具体的业务操作
            record.setBizSerial(req.getLoanLifeToken());
            // 根据请求参数中的标志位，决定使用借呗的V4还是V5版本流程
            record.setLendProcessVersion(BooleanUtils.isTrue(req.getLendV5Flag()) ? LEND_VERSION_V5 : LEND_VERSION_V4);
            // 设置额度重审后预借款客户标识
            setPreloanTagForLimitReview(record,req.getLimitReview());
            // 发送指标记录到日志系统
            sendMetricsLogger(record);
        } catch (Exception e) {
            // 记录异常信息，包括用户的UID和请求ID，帮助定位和解决问题
            log.info("预借款第三步流水记录处理-初始化异常: uid-{},reqId-{},", req.getUid(), ParameterThreadLocal.getRequestId());
        }
    }

    /**
     * 确认借款记录的方法。
     * 该方法用于根据请求信息创建并返回一个借款预记录，记录了借款的相关信息和状态。
     * 如果在处理过程中发生异常，将捕获异常并返回一个空的借款预记录。
     *
     * @param req 借款确认请求对象，包含了借款人的标识、业务类型、借款类型等信息。
     */
    public void sureLendRecord(PreSureReq req) {
        try {
            // 构建基础的借款预记录信息，包括借款人ID、业务类型等。
            LendPrepositionRecord record = buildBase(req.getUid(), req.getBizType(), null, req.getLendType());
            // 设置借款预记录的状态为确认借款。
            record.setLendStep(LEND_STEP_CONFIRM_LEND);
            // 设置借款预记录的业务序列号。
            record.setBizSerial(req.getLoanLifeToken());
            // 设置借款金额，如果请求中存在。
            record.setLendAmount(StringUtil.isNotEmptyToString(req.getLendAmount()));
            // 设置分期信息，如果请求中存在。
            record.setStage(StringUtil.isNotEmptyToString(req.getStage()));
            // 设置还款方式，如果请求中存在。
            record.setRepayType(StringUtil.isNotEmptyToString(req.getRepaymentWayType()));
            // 根据请求中的标志位，决定使用借款流程的版本。
            record.setLendProcessVersion(BooleanUtils.isTrue(req.getLendV5Flag()) ? LEND_VERSION_V5 : LEND_VERSION_V4);
            // 设置额度重审后预借款客户标识
            setPreloanTagForLimitReview(record,req.getLimitReview());
            // 发送指标记录到日志系统。
            sendMetricsLogger(record);
        } catch (Exception e) {
            // 捕获处理过程中的异常，并记录日志。
            log.info("预借款第四步流水记录处理-初始化异常: uid-{},reqId-{},", req.getUid(), ParameterThreadLocal.getRequestId());
        }
    }

    /**
     * 发送记录到Metrics日志系统。
     * 该方法用于在记录租借位置信息时，一并记录当前时间戳，然后将记录以JSON格式发送到Metrics日志系统。
     * 这有助于监控和分析租借位置的变化情况。
     *
     * @param record 租借位置记录对象，包含租借位置的相关信息。
     *               通过设置createdAt和updatedAt属性，确保记录的时间准确性。
     */
    public void sendMetricsLogger(LendPrepositionRecord record) {
        // 设置记录的创建时间和更新时间为当前时间，以确保时间的准确性。
        record.setCreatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
        record.setUpdatedAt(DateUtil.convert2Str(new Date(), DateUtil.ALL_2));
        // 将租借位置记录以JSON格式发送到Metrics日志系统进行记录。
        MetricsLogger.logJson("lend_preposition_record", record);
    }

    /**
     * 设置额度重审后预借款客户标识
     *
     * @param limitReview 额度重审用户标识，值为补件流水号
     * @param record 记录对象
     */
    private void setPreloanTagForLimitReview(LendPrepositionRecord record, String limitReview) {
        //如果预借款请求中额度重审用户标识即补件流水号不为空，则设置预借款客户标识为额度重审
        if (StringUtils.isNotBlank(limitReview)) {
            record.setPreloanTag(PRELOAN_TAG_LIMIT_REVIEW);
        }
    }

}
