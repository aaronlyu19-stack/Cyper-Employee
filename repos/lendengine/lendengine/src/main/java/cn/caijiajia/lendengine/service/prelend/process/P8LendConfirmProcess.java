package cn.caijiajia.lendengine.service.prelend.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendRouteVersionEnum;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.common.constant.PreLoanConstant;
import cn.caijiajia.lendengine.common.preloan.*;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.constant.MonitorStepEnum;
import cn.caijiajia.lendengine.lendapply.LendApplyProxyCommitService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.service.EntranceExceptionTraceService;
import cn.caijiajia.lendengine.lendcommonservice.service.cache.BizCacheService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.lend.bo.LendInput;
import cn.caijiajia.lendengine.service.lend.bo.LendResult;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.prelend.BizFlowPreLendService;
import cn.caijiajia.lendengine.service.prelend.PendingLendRequestService;
import cn.caijiajia.lendengine.service.prelend.PreLoanManageService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import cn.caijiajia.loanutil.bo.CardBo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR;
import static cn.caijiajia.lendengine.common.constant.PreLoanConstant.PRE_LOAN_CONFIRM_PROCESS_ERROR;

/**
 * 预借款-借款确认
 *
 * @author gyk
 * @date 2022/4/22 03:24 PM
 */
@Slf4j
@Service
public class P8LendConfirmProcess extends BizFlowPreLendService {

    @Autowired
    private BizCacheService bizCacheService;

    @Autowired
    private PreLoanManageService preLoanManageService;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private ILendApplyService iLendApplyService;

    @Autowired
    private LendApplyProxyCommitService lendApplyProxyCommitService;

    @Autowired
    private PendingLendRequestService pendingLendRequestService;

    /**
     * 构建借出确认响应对象。
     *
     * @param lendResult 借出结果对象，包含借出过程中的各种状态和信息。
     * @return 返回一个构建好的LendConfirmResp对象，包含了借出操作的相关信息。
     */
    private static LendConfirmResp buildLendConfirmResp(LendResult lendResult) {
        // 使用Builder模式构建LendConfirmResp对象
        return LendConfirmResp.builder()
                .assetBank(lendResult.getAssetBank())
                .assetProductId(lendResult.getAssetProductId())
                .orderNo(lendResult.getStageOrder() == null ? "" : lendResult.getStageOrder().getOrderNo())
                .lendResultType(lendResult.getLendResultType() == null ? null : lendResult.getLendResultType().name())
                .lendCardId(lendResult.getLendCardId())
                .loanAuditStatus(lendResult.getLoanAuditStatusEnum() == null ? null : lendResult.getLoanAuditStatusEnum().name())
                .refuseReason(lendResult.getRefuseReason())
                .build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public ProcessResult dealProcess(ProcessContext<PreLoanProcessContext> context) {
        // 获取请求参数中的预确认信息和待处理的借款请求信息
        PreLendExecutionReq req = context.getRequestParam().getPreLendExecutionReq();
        PendingLendRequestBo requestBo = context.getRequestParam().getPendingLendRequestBo();
        Integer availableLimit = context.getRequestParam().getAvailableLimit();

        // 获取缓存里的借款扩展信息
        PreLoanExtendParam extendParam = bizCacheService.queryPendingLendRequestExtend(requestBo.getLendToken());

        // 审核时效过长，超出预定时间
        if (null == extendParam) {
            recordCacheExpire(requestBo.getId(), req.getUid(), req.getLoanLifeToken());
            throw ExceptionUtils.newClientException(PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR);
        }

        // 资金断直连模式
        extendParam.setFundLendMode(context.getRequestParam().getFundLendMode());

        // 借款确认
        LendConfirmResp lendConfirmResp = preLendConfirm(extendParam, requestBo, availableLimit);

        // 成功后更新预借款信息
        pendingLendRequestService.updatePreLoanProcessingAndConfirm(requestBo, lendConfirmResp);

        // 发生预借款操作日志消息
        lendengineProducer.sendPreLoanProcessMsg(LendOperationRecordBo.builder()
                .loanLifeToken(req.getLoanLifeToken())
                .sureStepFrequency(1)
                .build());

        // 返回成功处理结果
        return createSuccessProcessResult();
    }

    /**
     * 记录预借款缓存过期异常
     *
     * @param id            预贷款ID
     * @param uid           用户ID
     * @param loanLifeToken 贷款生命周期令牌
     *                      该方法不返回任何内容，但会记录预贷款失败信息并抛出服务器异常。
     */
    private void recordCacheExpire(Integer id, String uid, String loanLifeToken) {
        log.info(PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR.getMsg());
        // 记录预贷款失败信息，原因为审核时效过长，超出预定时间
        preLoanManageService.preLoanFailedWithReason(uid, loanLifeToken,
                id, null, PreLoanFailReason.FAILED_BY_EXPIRE,
                PreLoanConstant.PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_CODE,
                PreLoanConstant.PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR);
        throw ExceptionUtils.newServerException(PRE_LOAN_CARD_EXPIRE_EXTEND_CACHE_ERROR);
    }

    /**
     * 预借款确认处理
     *
     * @param extendLendParams 扩展的借款参数，包含借款的详细信息
     * @param request          待处理的借款请求信息
     * @param availableLimit   可用的借款限额
     * @return LendConfirmResp 借款确认的响应信息
     * @throws Exception 如果借款确认过程中发生任何异常
     */
    public LendConfirmResp preLendConfirm(PreLoanExtendParam extendLendParams, PendingLendRequestBo request, Integer availableLimit) {
        try {
            // 构建借款确认请求
            LendConfirmReq lendConfirmReq = buildLendConfirmReq(extendLendParams, request, availableLimit);

            log.info("buildLendConfirmReq:{}", JSON.toJSONString(lendConfirmReq));

            // 执行借款确认操作
            LendConfirmResp lendConfirmResp = doLendConfirm(lendConfirmReq);

            // 构建并返回借款确认响应
            return buildLendConfirmResp(lendConfirmResp);
        } catch (Exception e) {
            // 发送神策
            LendExceptionMsg lendExceptionMsg = new LendExceptionMsg();
            preLoanManageService.sendLendExceptionMsg(lendExceptionMsg, PRE_LOAN_CONFIRM_PROCESS_ERROR, request.getUid(), e);

            // 构建落数原因和code
            PreLoanFailReason preLoanFailReason = buildSubmitFailReason(lendExceptionMsg);

            // 记录借款确认失败的原因，并抛出异常
            preLoanManageService.preLoanFailedWithReason(request.getUid(), request.getLendToken(),
                    request.getId(), null, preLoanFailReason,
                    String.valueOf(lendExceptionMsg.getErrorCode()),
                    preLoanFailReason.getCaption());
            throw e;
        }
    }

    /**
     * 根据异常信息构建预借款失败原因
     *
     * @param eMsg 异常信息对象，包含错误代码
     * @return 返回预借款失败原因枚举
     */
    private PreLoanFailReason buildSubmitFailReason(LendExceptionMsg eMsg) {
        try {
            // 获取异常信息中的错误代码
            Integer errorCode = eMsg.getErrorCode();
            // 根据不同的错误代码判断预借款失败的具体原因
            switch (errorCode) {
                case 8429:
                case 102014005:
                    return PreLoanFailReason.FAILED_LOAN_BY_LIMIT_LESS;
                case 102024020:
                    return PreLoanFailReason.FAILED_LOAN_BY_LIMIT_EMPTY;
                case 1002:
                    return PreLoanFailReason.FAILED_LOAN_BY_STAGE_AMOUNT;
                case 8427:
                    return PreLoanFailReason.FAILED_LOAN_BY_MORE_THAN_AMOUNT;
                case 11101:
                    return PreLoanFailReason.FAILED_LOAN_BY_REPEAT_SUBMIT;
                case 102014074:
                    return PreLoanFailReason.FAILED_LOAN_BY_CONNECT;
                default:
                    // 默认返回提交预借款时出错
                    return PreLoanFailReason.FAILED_BY_SUBMIT_PRE_LOAN;
            }
        } catch (Exception e) {
            // 异常处理：记录日志并返回提交预借款时出错
            log.warn("lendExceptionMsg convert preLoanFailReason error");
            return PreLoanFailReason.FAILED_BY_SUBMIT_PRE_LOAN;
        }
    }

    /**
     * 构建确认借款请求
     *
     * @param extendLendParams   延展借款参数
     * @param pendingLendRequest 待处理的借款请求
     * @param availableLimit     可用额度
     * @return LendConfirmReq 确认借款请求对象
     */
    private LendConfirmReq buildLendConfirmReq(PreLoanExtendParam extendLendParams, PendingLendRequestBo pendingLendRequest, Integer availableLimit) {
        LendConfirmReq req = new LendConfirmReq();
        // 生成并设置用户ID
        String uid = pendingLendRequest.getUid();
        req.setUid(uid);
        // 生成并设置借款生命周期令牌
        String loanLifeToken = generateLoanLifeToken(pendingLendRequest.getLendToken(), extendLendParams.getLoanLifeToken());
        // 设置借款来源
        req.setLendSource(generateLendSource());
        // 设置业务类型
        req.setBizType(pendingLendRequest.getBusinessType());
        // 处理确认金额
        dealConfirmAmount(pendingLendRequest, availableLimit, req);
        // 设置阶段
        req.setStage(extendLendParams.getStage());
        // 生成并设置借记卡ID
        req.setLendCardId(generateCardId(pendingLendRequest.getLendCardId(), uid));
        // 生成并设置还款卡ID
        req.setRepayCardId(generateCardId(pendingLendRequest.getRepayCardId(), uid));
        // 设置新路由标志
        req.setNewRouteFlag(true);
        // 设置资产银行
        req.setAssetBank(pendingLendRequest.getAssetBank());
        // 设置资产产品ID
        req.setAssetProductId(pendingLendRequest.getAssetId());
        // 设置优惠券ID
        req.setCouponId(pendingLendRequest.getCouponId());
        // 设置业务序列号
        req.setBizSerial(loanLifeToken);
        // 生成并设置扩展字段
        req.setExtField(generateExtField(uid, loanLifeToken));
        // 设置借款类型
        req.setLendType(LendTypeCode.PRELOAN.name());
        // 设置跳过验证码
        req.setSkipVcode(true);
        // 设置借款用途
        req.setLendPurpose(extendLendParams.getLendUse());
        // 设置资金出借模式
        req.setFundLendMode(extendLendParams.getFundLendMode());
        //设置借款所在地
        req.setLendLocationLabel(extendLendParams.getLendLocationLabel());
        return req;
    }

    /**
     * 处理借出确认请求
     *
     * @param req 借出确认请求参数
     * @return 借出确认响应
     */
    private LendConfirmResp doLendConfirm(LendConfirmReq req) {
        // 设置请求的路由版本
        req.setRouteVersion(LendRouteVersionEnum.V3.name());

        // 发送借出步骤监控消息
        lendengineProducer.sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, JSON.toJSONString(req));

        // 尝试根据业务序列号获取借出申请信息
        LendApply lendApply = iLendApplyService.getByBizSerial(req.getBizSerial(), false);

        // 如果借出申请存在，表示重复确认，抛出异常
        if (lendApply != null) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.REPEAT_LEND_CONFIRM, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR);
        }

        // 构建借出确认输入参数
        LendInput input = lendApplyProxyCommitService.buildLendConfirmInput(req);

        // 封装借出申请提交的输入参数
        LendApplyCommitInput lendApplyCommitInput = EntranceExceptionTraceService.traceForEntranceNotSupport(() ->
                lendApplyProxyCommitService.buildLendApplyCommitInput(input));

        // 提交借出申请
        LendResult lendResult = lendApplyProxyCommitService.commit(lendApplyCommitInput);

        // 构建借出确认响应
        return buildLendConfirmResp(lendResult);
    }

    /**
     * 构建并返回一个LendConfirmResp对象
     *
     * @param lendConfirmResp 一个包含LendConfirmResp相关属性的对象。这些属性将被用来构建新的LendConfirmResp对象。
     * @return 返回一个构建完成的LendConfirmResp对象，包含与传入对象相同的属性值。
     */
    private LendConfirmResp buildLendConfirmResp(LendConfirmResp lendConfirmResp) {
        // 使用LendConfirmResp的builder模式构建一个新的对象，属性值来源于传入的对象
        return LendConfirmResp.builder()
                .assetBank(lendConfirmResp.getAssetBank())
                .assetProductId(lendConfirmResp.getAssetProductId())
                .lendCardId(lendConfirmResp.getLendCardId())
                .loanAuditStatus(lendConfirmResp.getLoanAuditStatus())
                .orderNo(lendConfirmResp.getOrderNo())
                .refuseReason(lendConfirmResp.getRefuseReason())
                .build();
    }

    /**
     * 生成贷款生命周期令牌。
     * <p>
     * 该方法首先检查借出令牌（lendToken）是否为空，如果不为空，则直接返回该令牌。
     * 如果借出令牌为空，则检查贷款生命周期令牌（loanLifeToken）是否为空，如果不为空，则返回该令牌。
     * 如果两个令牌都为空，则生成一个唯一的UUID字符串作为贷款生命周期令牌并返回。
     * </p>
     *
     * @param lendToken     借出令牌，用于贷款过程中的身份验证或授权。
     * @param loanLifeToken 贷款生命周期令牌，用于标识和跟踪一个贷款的完整生命周期。
     * @return 返回生成的贷款生命周期令牌，优先使用借出令牌，其次是贷款生命周期令牌，最后是随机生成的UUID。
     */
    private String generateLoanLifeToken(String lendToken, String loanLifeToken) {
        // 判断借出令牌是否为空，不为空则直接返回
        return StringUtils.isNotBlank(lendToken) ? lendToken : (StringUtils.isNotEmpty(loanLifeToken) ? loanLifeToken : UUID.randomUUID().toString());
    }

    /**
     * 生成借款来源字符串。
     * 这个方法首先将借款渠道设置为LendSourceCode.APP.name()，然后检查ParameterThreadLocal中的请求渠道。
     * 如果请求渠道不为空，就将其转换为大写并作为借款来源返回。
     *
     * @return 返回借款来源的字符串表示，来源可以是预设的APP渠道或其他通过ParameterThreadLocal传入的渠道。
     */
    private String generateLendSource() {
        // 初始化借款来源为APP渠道
        String lendSource = LendSourceCode.APP.name();
        // 如果存在其他请求渠道，则使用其他渠道作为借款来源
        if (StringUtils.isNotEmpty(ParameterThreadLocal.getRequestChannel())) {
            lendSource = ParameterThreadLocal.getRequestChannel().toUpperCase();
        }
        return lendSource;
    }

    /**
     * 处理确认借款金额的逻辑。
     *
     * @param pendingLendRequest 待处理的借款请求对象，包含请求的本金策略和请求的本金金额。
     * @param availableLimit     可用的额度限制。
     * @param req                借款确认请求对象，设置最终的借款金额。
     */
    private void dealConfirmAmount(PendingLendRequestBo pendingLendRequest, Integer availableLimit, LendConfirmReq req) {
        // 根据借款策略、可用额度和请求的本金计算实际本金金额
        Integer actualPrincipal = buildConfirmAmount(pendingLendRequest.getPrincipalStrategy(), availableLimit, pendingLendRequest.getRequestedPrincipal());
        // 设置待处理借款请求的实际本金金额
        pendingLendRequest.setActualPrincipal(actualPrincipal);
        // 设置借款确认请求的借款金额
        req.setLendAmount(actualPrincipal);
    }

    /**
     * 生成卡片ID。
     * 该方法通过传入的卡片ID查询卡片信息，如果查询到结果，则返回查询到的卡片ID，否则返回原输入的卡片ID。
     *
     * @param cardId 原始卡片ID
     * @param uid
     * @return 如果找到对应的卡片信息，则返回该卡片的ID；否则返回输入的原始卡片ID。
     */
    private String generateCardId(String cardId, String uid) {
        CardBo lendCardVo;
        try {
            // 尝试根据卡片ID查询卡片信息
            lendCardVo = preLoanManageService.getCardsByCardId(cardId, uid);
        } catch (Exception e) {
            // 查询发生异常时，返回原始卡片ID
            return cardId;
        }
        if (null == lendCardVo) {
            // 若未查询到卡片信息，返回原始卡片ID
            return cardId;
        }
        // 返回查询到的卡片ID
        return lendCardVo.getCardId();
    }

    /**
     * 生成扩展字段集合。
     * 该方法用于根据用户ID和贷款生命周期令牌生成一个包含特定路由版本、贷款生命周期令牌、以及对应用户的cjjId（可能是指定业务操作人的ID）的扩展字段集合。
     *
     * @param uid           用户的唯一标识符。
     * @param loanLifeToken 贷款生命周期令牌，用于标识贷款过程中的唯一会话。
     * @return 返回一个包含路由版本、贷款生命周期令牌和cjjId的Map对象。
     */
    private Map<String, Object> generateExtField(String uid, String loanLifeToken) {
        // 初始化扩展字段的Map对象
        Map<String, Object> extField = Maps.newHashMap();
        // 设置路由版本
        extField.put("routeVersion", LendRouteVersionEnum.V3.name());
        // 设置贷款生命周期令牌
        extField.put("loanLifeToken", loanLifeToken);
        // 查询并设置用户的cjjId
        extField.put("cjjId", bizCacheService.queryPreLendCjjId(uid));
        return extField;
    }

    /**
     * 构建确认金额
     *
     * @param principalStrategy 主要策略，用于决定资金的使用方式
     * @param availableLimit    可用限制，表示最大的可用金额
     * @param lendAmount        借出金额，希望借出的金额
     * @return 确认的金额。如果借出金额大于可用限制，或者主要策略为全额支出，则返回可用限制；否则返回借出金额。
     */
    private Integer buildConfirmAmount(String principalStrategy, Integer availableLimit, Integer lendAmount) {
        // 当借出金额大于可用限制或主要策略为全额支出时，返回可用限制
        if (lendAmount > availableLimit
                || PrincipalStrategy.FULL_EXPENDITURE.name().equals(principalStrategy)) {
            return availableLimit;
        }
        return lendAmount;
    }

}
