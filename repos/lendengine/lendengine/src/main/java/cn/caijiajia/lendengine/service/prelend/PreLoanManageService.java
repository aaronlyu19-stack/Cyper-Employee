package cn.caijiajia.lendengine.service.prelend;

import cn.caijiajia.applycenter.common.resp.apply.ApplyStatusInfoResp;
import cn.caijiajia.applycenter.feignclient.ApplycenterApplyFeignClient;
import cn.caijiajia.biz.sys.exec.service.PlanBizSystemTriggerService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.card.common.resp.CardWrapper;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.customercenter.sdk.CustomerCardFeignClientProxy;
import cn.caijiajia.customercenter.sdk.GrayUtil;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.framework.threadlocal.StatisticsThreadLocal;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.common.preloan.*;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.BizCacheService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.util.LogMonitorUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.riskbizcore.common.constant.AuditStatusEnum;
import cn.caijiajia.riskbizcore.common.constant.LimitChangeStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 预借款服务类
 *
 * @author: 郭永康
 * @date 2024-04-15 15:48
 **/
@Slf4j
@Service
public class PreLoanManageService {


    /**
     * A 是ACCEPTED
     * D 是DENIED
     * 前面的是重资产状态，后面的是轻资产状态
     */
    private static final String AUDIT_RESULT_AD = "AD";
    private static final String AUDIT_RESULT_AA = "AA";
    @Autowired
    private Configs configs;
    @Resource
    private PendingLendRequestService pendingLendRequestService;
    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;
    @Autowired
    private LendengineProducer lendengineProducer;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private CardFeignClient cardFeignClient;
    @Autowired
    private CustomerCardFeignClientProxy customerCardFeignClientProxy;
    @Autowired
    private LogMonitorUtils logMonitorUtils;
    @Autowired
    private BizCacheService bizCacheService;
    @Autowired
    private PlanBizSystemTriggerService bizSystemTriggerService;
    @Autowired
    private ApplycenterApplyFeignClient applycenterApplyFeignClient;

    /**
     * 检查用户是否有待处理的预借款数据
     *
     * @param uid 用户唯一标识符
     * @return 如果用户有待处理的预借款请求或最近一次借款申请未完成，返回true；否则返回false
     */
    public boolean hasPreLoanRequest(String uid) {
        // 根据用户ID获取预借款请求列表
        List<PendingLendRequest> preLendRequestList = pendingLendRequestService.getPreLoanRequestListByUid(uid);
        if (CollectionUtils.isEmpty(preLendRequestList)) {
            return false;
        }
        // 查询用户最近一次申请完成的时间
        Date applyFinishTime;
        if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.COLLECTOR_AC_SWITCH_GRAY, uid, configs.getFunGraySwitchNew())) {
            ApplyStatusInfoResp applyStatusInfoResp = applycenterApplyFeignClient.userApplyStatusInfo(uid);
            if (Objects.nonNull(applyStatusInfoResp)) {
                applyFinishTime = applyStatusInfoResp.getApplyFinishedAt();
            } else {
                applyFinishTime = null;
            }
        } else {
            applyFinishTime = applyCollectorFeignClient.getApplyFinishTime(uid);
        }

        if (null == applyFinishTime) {
            // 如果最近一次申请完成时间为空，表示用户最近一次申请未完成，只需判断是否有进行中的预借款请求
            return preLendRequestList.stream().anyMatch(request -> PreLoanStatus.isUnderWay(request.getStatus()));
        }
        // 如果历史有数据，且最近一次申完时间为空或存在创建时间晚于最近一次申请完成时间的预借款请求（表示有新的申请），则返回true
        return preLendRequestList.stream().anyMatch(request -> request.getCreatedAt().getTime() > applyFinishTime.getTime() || PreLoanStatus.isUnderWay(request.getStatus()));
    }

    /**
     * 处理用户预借款被拒绝的场景
     * 对于指定用户的所有未完成的预借款请求，将其状态更新为审核拒绝。
     *
     * @param uid           用户唯一标识符，用于查找该用户的预贷款请求
     * @param loanLifeToken 借款生命周期
     */
    public void dealPreLoanDenied(String uid, String loanLifeToken) {
        // 根据用户ID获取预借款申请列表
        List<PendingLendRequest> preLoanRequestListByUid = pendingLendRequestService.getPreLoanRequestListByUid(uid);
        // 如果没有找到任何预借款数据，则直接返回
        if (CollectionUtils.isEmpty(preLoanRequestListByUid)) {
            return;
        }
        // 遍历所有该用户的预借款请求
        for (PendingLendRequest preLoanRequest : preLoanRequestListByUid) {
            // 如果预借款请求的状态是进行中，标记为审核拒绝
            if (PreLoanStatus.isUnderWay(preLoanRequest.getStatus())) {
                pendingLendRequestService.finishPreLoanStatusAndUserStatus(preLoanRequest.getId(), PreLoanStatus.LEND_FAILED.toString(), AuditStatusEnum.DENIED.name(), PreLoanFailReason.FAILED_BY_AUDIT_DENIED.name());
            }
        }
        // 发送给通知中心进行触达
        lendengineProducer.sendHeavyPreLoanMsg(uid, PreLoanMsgTypeEnum.PRE_LOAN_AUDIT_FAILED);
        // 发送给前置系统
        lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken(loanLifeToken)
                .reasonCode(PreLoanConstant.PRE_LOAN_DENIED_CODE)
                .reasonDesc(PreLoanConstant.PRE_LOAN_DENIED_MESSAGE)
                .build());
    }


    /**
     * 当预借款申请失败时，更新请求状态，发送失败消息，并记录失败原因
     *
     * @param uid           用户唯一标识
     * @param loanLifeToken 贷款生命周期令牌
     * @param pendingId     预贷款请求的待处理ID
     * @param userStatus    用户状态
     * @param reason        预贷款失败的原因
     * @param errorCode     错误码，用于标识具体失败原因
     * @param errorMsg      错误信息，描述失败的详细信息
     */
    public void preLoanFailedWithReason(String uid, String loanLifeToken, Integer pendingId, String userStatus, PreLoanFailReason reason, String errorCode, String errorMsg) {
        // 更新数据库中预贷款请求的状态为失败，并记录用户状态和失败原因
        pendingLendRequestService.finishPreLoanStatusAndUserStatus(pendingId, PreLoanStatus.LEND_FAILED.toString(), userStatus, reason.name());

        // 根据失败原因确定消息类型
        PreLoanMsgTypeEnum msgType = reason == PreLoanFailReason.FAILED_BY_AUDIT_DENIED ? PreLoanMsgTypeEnum.PRE_LOAN_AUDIT_FAILED : PreLoanMsgTypeEnum.PRE_LOAN_FAILED;

        // 向用户发送预贷款失败的消息
        lendengineProducer.sendHeavyPreLoanMsg(uid, msgType);

        // 向前置系统发送失败消息，包括错误码和错误信息
        lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken(loanLifeToken)
                .reasonCode(errorCode)
                .reasonDesc(errorMsg)
                .build());
    }


    /**
     * 更新卡信息
     *
     * @param context              过程上下文，用于存储和传递请求参数及流程相关信息
     * @param pendingLendRequestBo 待处理的贷款请求对象，包含贷款和还款卡片信息
     * @param lendCardId           贷款卡ID
     * @param repayCardId          还款卡ID
     *                             该方法主要用于更新贷款请求中的贷款卡和还款卡的信息，并将更新后的信息保存到数据库中。
     */
    public void updateCardInfo(ProcessContext<PreLoanProcessContext> context, PendingLendRequestBo pendingLendRequestBo, String lendCardId, String repayCardId) {
        // 设置贷款卡和还款卡ID
        pendingLendRequestBo.setLendCardId(lendCardId);
        pendingLendRequestBo.setRepayCardId(repayCardId);
        // 更新请求参数中的待处理贷款请求对象
        context.getRequestParam().setPendingLendRequestBo(pendingLendRequestBo);

        // 创建一个新的PendingLendRequest实例，用于数据库更新
        PendingLendRequest pendingLendRequest = new PendingLendRequest();
        // 使用modelMapper将BO对象映射到DO对象
        modelMapper.map(pendingLendRequestBo, pendingLendRequest);
        // 调用服务层方法，根据主键选择性更新数据库中的贷款请求信息
        pendingLendRequestService.updateByPrimaryKeySelective(pendingLendRequest);
    }


    /**
     * 检查卡是否绑定
     *
     * @param lendCardId  借款片的ID。
     * @param repayCardId 还款卡片的ID。
     * @param uid
     * @return 如果两张卡片都没有绑定任何功能，返回true；否则返回false。
     */
    public boolean cardHasUnbind(String lendCardId, String repayCardId, String uid) {
        // 获取借出卡片的信息
        CardWrapper lendCard;
        if (GrayUtil.inGray(uid)) {
            lendCard = customerCardFeignClientProxy.getCardByCardId(uid, lendCardId);
        } else {
            lendCard = cardFeignClient.getCard(lendCardId);
        }
        // 检查借出卡片是否已经绑定了功能
        boolean cardHasBind = (null != lendCard && null != lendCard.getCard() && null != lendCard.getCard().getFunctions() && lendCard.getCard().getFunctions().size() != 0);

        if (cardHasBind) {
            // 如果借出卡片已绑定功能，获取还回卡片的信息并检查是否也绑定了功能
            CardWrapper repayCard;
            if (GrayUtil.inGray(uid)) {
                repayCard = customerCardFeignClientProxy.getCardByCardId(uid, repayCardId);
            } else {
                repayCard = cardFeignClient.getCard(repayCardId);
            }

            cardHasBind = (null != repayCard && null != repayCard.getCard() && null != repayCard.getCard().getFunctions() && repayCard.getCard().getFunctions().size() != 0);
        }

        // 返回相反的逻辑结果，即如果都没有绑定返回true，否则返回false
        return !cardHasBind;
    }


    /**
     * 根据卡片ID获取卡片信息。
     *
     * @param cardId 卡片的唯一标识符。
     * @param uid
     * @return 如果找到对应的卡片信息，则返回一个CardBo对象；如果未找到或结果为空，则返回null。
     */
    public CardBo getCardsByCardId(String cardId, String uid) {
        // 调用feign客户端获取卡片信息，并将结果转换为JSON字符串
        CardWrapper card;
        if (GrayUtil.inGray(uid)) {
            card = customerCardFeignClientProxy.getCardByCardId(uid, cardId);
        } else {
            card = cardFeignClient.getCard(cardId);
        }
        String result = JSON.toJSONString(card);
        // 检查JSON字符串是否为空
        if (StringUtils.isEmpty(result)) {
            return null;
        }
        // 从JSON字符串中解析出卡片信息，并转换为CardBo对象返回
        return JSON.parseObject(JSONObject.parseObject(result).getString("card"), CardBo.class);
    }

    /**
     * 发送借款异常消息
     *
     * @param lendExceptionMsg 异常信息体
     * @param interceptPhase   拦截阶段，标识异常发生的阶段
     * @param uid              用户标识，用于标识发生异常的用户
     * @param e                异常对象，记录发生的异常信息
     *                         该方法不返回任何内容。
     */
    public void sendLendExceptionMsg(LendExceptionMsg lendExceptionMsg, String interceptPhase, String uid, Exception e) {
        // 初始化日志监控业务对象
        LendLogMonitorBo bo = new LendLogMonitorBo();
        // 使用日志监控工具类填充异常信息
        bo = (LendLogMonitorBo) logMonitorUtils.initExceptionMsg(e, null, bo);
        // 设置异常的错误码
        lendExceptionMsg.setErrorCode(StringUtils.isNotEmpty(bo.getRespCode()) ? isConvertibleToInteger(bo.getRespCode()) : null);
        // 设置异常消息，优先使用响应消息，其次是开发人员消息
        String message = StringUtils.isNotEmpty(bo.getRespMsg()) ? bo.getRespMsg() : bo.getDevMsg();
        lendExceptionMsg.setSourceMsg(message);
        lendExceptionMsg.setReplaceMsg(message);
        lendExceptionMsg.setRawMsg(bo.getDevMsg());
        // 设置用户标识和拦截阶段
        lendExceptionMsg.setUid(uid);
        lendExceptionMsg.setInterceptPhase(interceptPhase);
        // 设置请求相关标识信息
        lendExceptionMsg.setRequestId(ParameterThreadLocal.getRequestId());
        lendExceptionMsg.setRequestApi(StatisticsThreadLocal.getApiName());
        // 设置异常类型
        lendExceptionMsg.setExceptionType(e.getClass().getSimpleName());
        // 发送借阅异常消息
        lendengineProducer.sendLendExceptionMsg(lendExceptionMsg);
    }

    /**
     * 尝试将字符串转换为整数。
     *
     * @param str 输入的字符串。
     * @return 如果字符串可以转换为整数，则返回该整数值；如果转换失败，则返回通用错误代码。
     */
    public Integer isConvertibleToInteger(String str) {
        try {
            // 尝试将字符串转换为整数
            return Integer.parseInt(str);
        } catch (Exception e) {
            // 转换失败时，返回预定义的通用错误代码
            return ErrorRspCode.COMMON_ERROR_CODE.getCode();
        }
    }

    /**
     * 接受风险授信消息管理
     *
     * @param uid    用户编码
     * @param result 风控审核状态
     */
    public void preLoanConsumerManage(String uid, String result) {
        // 基本预借款业务校验
        PendingLendRequest preLoanInfo = pendingLendRequestService.queryInitPreLoanInfo(uid, LendTypeCode.PRELOAN.name());
        if (null == preLoanInfo) {
            return;
        }
        // 审核状态判定
        if (AUDIT_RESULT_AD.equals(result) || AUDIT_RESULT_AA.equals(result)) {
            ParameterThreadLocal.setUid(uid);
            preLoanForAuditMessage(uid, AuditStatusEnum.ACCEPTED, preLoanInfo);
        } else {
            preLoanForAuditMessage(uid, AuditStatusEnum.DENIED, preLoanInfo);
        }
    }

    /**
     * 接受风险授信消息后-放款
     *
     * @param uid,result,preLoanInfo,supplementSerial 用户uid，审核结果，预借款信息，补件流水号
     * @param result                                  风控审核状态
     */
    public void preLoanForAuditMessage(String uid, AuditStatusEnum result, PendingLendRequest preLoanInfo) {
        pendingLendRequestService.updateUserStatus(preLoanInfo.getId(), result);
        if (AuditStatusEnum.DENIED.equals(result)) {
            // 1 更新预借款流程表 ,2 通知中心进行触达,3 通知前置系统更新借款操作表
            dealPreLoanDenied(uid, preLoanInfo.getLendToken());
        }
        if (AuditStatusEnum.ACCEPTED.equals(result)) {
            PreLoanExtendParam extendParam = bizCacheService.queryPendingLendRequestExtend(preLoanInfo.getLendToken());
            // 用户预借款扩展信息失效，暂时不做处理，防止多次通知用户，等后续任务调度处理
            if (Objects.isNull(extendParam)) {
                log.warn("预借款接受风险授信消息后,用户预借款扩展数据缓存失效，放款终止");
                return;
            }
            // 记录预借款操作流程表
            lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                    .loanLifeToken(preLoanInfo.getLendToken())
                    .reasonCode(PreLoanConstant.PRE_LOAN_ACCEPTED_CODE)
                    .reasonDesc(PreLoanConstant.PRE_LOAN_ACCEPTED_MESSAGE)
                    .build());
            // 执行后续放款
            runBizFlow(buildBizFlowParam(uid, extendParam, preLoanInfo, ""), result.name());
        }
    }

    /**
     * 额度重审场景接受风险审核消息后-放款
     *
     * @param uid,result,preLoanInfo,supplementSerial 用户uid，审核结果，预借款信息，补件流水号
     * @param result                                  风控审核状态
     */
    public void preLoanForLimitReviewAuditMessage(String uid, String result, PendingLendRequest preLoanInfo, String supplementSerial) {
        if (LimitChangeStatusEnum.ERROR.name().equals(result) || LimitChangeStatusEnum.V_ERROR.name().equals(result)) {
            // 1 更新预借款流程表 ,2 通知中心进行触达,3 通知前置系统更新借款操作表
            dealPreLoanDenied(uid, preLoanInfo.getLendToken());
        }
        if (LimitChangeStatusEnum.SUCCESS.name().equals(result)) {
            dealPreLoanLimitReviewSuccess(uid, preLoanInfo, supplementSerial);
        }
    }

    /**
     * 额度重审场景接受风险审核消息后-放款
     *
     * @param uid,preLoanInfo,supplementSerial 用户uid，预借款信息，补件流水号
     */
    private void dealPreLoanLimitReviewSuccess(String uid, PendingLendRequest preLoanInfo, String supplementSerial) {
        pendingLendRequestService.updateUserStatus(preLoanInfo.getId(), AuditStatusEnum.ACCEPTED);
        PreLoanExtendParam extendParam = bizCacheService.queryPendingLendRequestExtend(preLoanInfo.getLendToken());
        if (Objects.isNull(extendParam)) {
            log.warn("预借款接受风险授信消息后,用户预借款扩展数据缓存失效，放款终止");
            return;
        }
        // 记录预借款操作流程表
        lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken(preLoanInfo.getLendToken())
                .reasonCode(PreLoanConstant.PRE_LOAN_ACCEPTED_CODE)
                .reasonDesc(PreLoanConstant.PRE_LOAN_ACCEPTED_MESSAGE)
                .build());
        // 执行后续放款
        runBizFlow(buildBizFlowParam(uid, extendParam, preLoanInfo, supplementSerial), LimitChangeStatusEnum.SUCCESS.name());
    }

    /**
     * 构建业务流程参数
     *
     * @param uid         用户唯一标识
     * @param extendParam 借款扩展参数，包括借款本金、借款类型、阶段、贷款生命周期令牌、还款方式类型等
     * @param preLoanInfo 待处理的贷款请求信息，包含 principalStrategy（消息分支标志）、业务类型、优惠券ID、借款卡ID、还款卡ID等
     * @return PreSureReq 对象，封装了上述传入参数的请求对象
     */
    private PreLendExecutionReq buildBizFlowParam(String uid, PreLoanExtendParam extendParam, PendingLendRequest preLoanInfo, String supplementSerial) {
        PreLendExecutionReq req = new PreLendExecutionReq();
        // 基本信息设置
        req.setUid(uid);
        req.setLendAmount(extendParam.getPrinciple());
        req.setLendType(extendParam.getLendType());
        req.setStage(extendParam.getStage());
        req.setLoanLifeToken(extendParam.getLoanLifeToken());
        req.setRepaymentWayType(extendParam.getRepayWayType());

        // 消息分支处理，根据principalStrategy判断是否为全额支出
        req.setAllLoanFlag(PrincipalStrategy.FULL_EXPENDITURE.name().equals(preLoanInfo.getPrincipalStrategy()));

        // 业务类型及相关标识设置
        req.setBizType(preLoanInfo.getBusinessType());
        req.setCouponId(preLoanInfo.getCouponId());
        req.setLendCardId(preLoanInfo.getLendCardId());
        req.setRepayCardId(preLoanInfo.getRepayCardId());

        // 如果是额度重审用户,则需要传参补件流水号
        if (StringUtils.isNotBlank(supplementSerial)) {
            req.setLimitReview(supplementSerial);
        }

        // 异步处理标志设置为true
        req.setAsyProcessFlag(true);

        return req;
    }


    /**
     * 执行业务流程
     *
     * @param preLendExecutionReq 预审核请求对象，包含业务流程开始所需的全部信息
     *                            该方法不返回任何结果，但会根据预审核请求执行相应的业务流程。
     * @param auditStatus         风险授信状态
     */
    public void runBizFlow(PreLendExecutionReq preLendExecutionReq, String auditStatus) {
        // 构建预贷款流程上下文
        PreLoanProcessContext processContext = PreLoanProcessContext.builder().auditStatus(auditStatus).preLendExecutionReq(preLendExecutionReq).build();

        // 从配置中获取业务流程的执行键
        String bizKey = configs.getLendProcessBizFlow().get("lendEngine_preLoan_execution_key");

        // 初始化系统计划执行对象，并设置业务序列号和业务键
        SystemPlanExecBo systemPlanExecBo = new SystemPlanExecBo();
        systemPlanExecBo.setBizSerial(UUID.randomUUID().toString());
        systemPlanExecBo.setBizKey(bizKey);
        systemPlanExecBo.setFacts(Maps.newHashMap());

        // 通过服务处理系统计划，传入上下文和回调函数
        bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> processContext);
    }

    /**
     * 清理预借款数据
     *
     * @param uid 用户ID
     * @return 清理结果
     */
    public String dataClear(String uid) {
        // 输入验证
        if (uid == null || uid.trim().isEmpty()) {
            return "uid不能为空";
        }
        StringBuilder result = new StringBuilder();
        List<PendingLendRequest> list;
        try {
            list = pendingLendRequestService.getPreLoanRequestListByUid(uid);
        } catch (Exception e) {
            return String.format("查询pending_lend_request表中用户%s相关数据失败: %s", uid, e.getMessage());
        }
        if (CollectionUtils.isEmpty(list)) {
            result.append(String.format("pending_lend_request表中，未找到用户%s相关数据", uid))
                    .append("\r\n")
                    .append(String.format("pending_lend_request_extend表中，未找到用户%s相关数据", uid))
                    .append("\r\n");
            return result.toString();
        }

        // 清理extend缓存
        clearExtend(list, uid, result);

        // 清理request表
        clearRequest(uid, result);

        // 日志记录
        log.info("数据清理完成，结果: {}", result);
        return result.toString();
    }

    /**
     * 清理预借款扩展缓存
     *
     * @param list   待清理缓存的待借阅请求列表
     * @param uid    用户ID
     * @param result 用于记录操作结果的字符串构建器
     */
    private void clearExtend(List<PendingLendRequest> list, String uid, StringBuilder result) {
        int extendDeleteNums = 0;
        try {
            List<String> tokens = list.stream().map(PendingLendRequest::getLendToken).collect(Collectors.toList());
            bizCacheService.deletePendingLendRequestExtend(tokens);
            extendDeleteNums = tokens.size();
        } catch (Exception e) {
            result.append(String.format("清除Extend缓存中用户%s数据失败: %s", uid, e.getMessage()));
            return;
        }
        result.append(String.format("Extend缓存中，用户%s数据已清除%s条", uid, extendDeleteNums))
                .append("\r\n");
    }

    /**
     * 清理预借款表数据
     *
     * @param uid    用户ID
     * @param result 用于记录操作结果的字符串构建器
     */
    private void clearRequest(String uid, StringBuilder result) {
        try {
            int deleteCount = pendingLendRequestService.deleteByUid(uid);
            result.append(String.format("pending_lend_request表中，用户%s数据已清除%s条", uid, deleteCount))
                    .append("\r\n");
        } catch (Exception e) {
            result.append(String.format("清除pending_lend_request表中用户%s数据失败: %s", uid, e.getMessage()));
        }
    }

    /**
     * 处理风险额度重审结果
     *
     * @param uid,status,supplementSerial 用户uid,审核状态，补件流水号
     * @param status                      风控额度重审状态
     */
    public void preLoanByLimitReviewResult(String uid, String status, String supplementSerial) {
        // 查询初始化状态的预借款记录,如不存在则返回
        PendingLendRequest preLoanInfo = pendingLendRequestService.queryInitPreLoanInfo(uid, LendTypeCode.PRELOAN.name());
        if (Objects.isNull(preLoanInfo)) {
            return;
        }
        //额度重审场景接受风险审核消息后放款
        preLoanForLimitReviewAuditMessage(uid, status, preLoanInfo, supplementSerial);
    }

    /**
     * 检查用户是否有进行中的预借款数据，状态为INIT或PROCESSING
     *
     * @param uid 用户唯一标识符
     * @return 如果用户有待处理的预借款请求或最近一次借款申请未完成，返回true；否则返回false
     */
    public boolean hasPreLoanRecordsInProcess(String uid) {
        // 根据用户ID获取预借款请求列表
        if (StringUtils.isBlank(uid)) {
            return false;
        }
        List<PendingLendRequest> preLendRequestList = pendingLendRequestService.getPreLoanRequestListByUid(uid);
        if (CollectionUtils.isEmpty(preLendRequestList)) {
            return false;
        }

        // 判断是否有进行中的预借款请求,状态为INIT或PROCESSING
        return preLendRequestList.stream().anyMatch(request -> PreLoanStatus.isUnderWay(request.getStatus()));
    }

    /**
     * 检查用户是否不是额度重申后预借款
     *
     * @param req 预借款放款请求
     * @return true表示不是额度重申后预借款用户，false表示是额度重审后预借款用户
     */
    public boolean notLimitReviewPreLoan(PreLendExecutionReq req) {
        if (Objects.isNull(req)) {
            return true;
        }
        //流程携带补件流水号表示用户是额度重审后预借款,未携带则不是
        return StringUtils.isBlank(req.getLimitReview());
    }

    /**
     * 检查用户是否是额度重申后预借款
     *
     * @param req 预借款放款请求
     * @return true表示是额度重申后预借款用户，false表示不是额度重审后预借款用户
     */
    public boolean isLimitReviewPreLoan(PreLendExecutionReq req) {
        return !notLimitReviewPreLoan(req);
    }
}
