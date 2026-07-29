package cn.caijiajia.lendengine.controller;

import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.common.bo.LendEquityBo;
import cn.caijiajia.lendengine.common.bo.StageBo;
import cn.caijiajia.lendengine.common.bo.UserCardBo;
import cn.caijiajia.lendengine.common.bo.UserInfo;
import cn.caijiajia.lendengine.common.constant.*;
import cn.caijiajia.lendengine.common.req.*;
import cn.caijiajia.lendengine.common.resp.*;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.*;
import cn.caijiajia.lendengine.lendapply.LendApplyProxyCommitService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyProxyRepository;
import cn.caijiajia.lendengine.lendapply.repository.LendApplyRebuildRepository;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.service.EntranceExceptionTraceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.lendcommonservice.util.ProductConfigService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.equity.EquityService;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.lendengine.service.lend.ILendService;
import cn.caijiajia.lendengine.service.lend.LendService;
import cn.caijiajia.lendengine.service.lend.bo.*;
import cn.caijiajia.lendengine.service.lend.v4.dto.bo.LendRiskBlockOutputForLendSubmit;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendfaillog.ILendFailLogService;
import cn.caijiajia.lendengine.service.loan.LoanService;
import cn.caijiajia.lendengine.service.stage.IStageService;
import cn.caijiajia.lendengine.service.stage.StageInput;
import cn.caijiajia.lendengine.service.stage.StageOutput;
import cn.caijiajia.lendengine.util.*;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.*;

import static cn.caijiajia.lendengine.common.constant.ErrorRspCode.ERROR_TT_NO_CREDIT;
import static cn.caijiajia.lendengine.controller.util.LERespUtil.*;

/**
 * 完整借款流程
 *
 * @Auther: houjun
 * @Date: 2018/6/8 11:41
 * @Description:
 */
@RestController
@RequestMapping("/lend")
@Slf4j
@Api(tags = {"借款申请流程"})
public class LendController {

    @Autowired
    private ILendService lendService;


    @Autowired
    private LendengineFunctions functions;

    @Autowired
    private IStageService stageService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ILendApplyService iLendApplyService;

    @Autowired
    private ILendFailLogService iLendFailLogService;

    @Autowired
    private LendengineProducer lendengineProducer;

    @Autowired
    private LoanService loanService;

    @Autowired
    private Configs configs;

    @Autowired
    private LendApplyProxyCommitService lendApplyProxyCommitService;

    @Autowired
    private ProductConfigService productConfigService;

    @Autowired
    private LendApplyProxyRepository lendApplyProxyRepository;

    @Autowired
    private LendApplyRebuildRepository lendApplyRebuildRepository;

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private EquityService equityService;

    @Autowired
    private LendService lendCommonService;

    private static LendConfirmResp buildLendConfirmResp(LendResult lendResult) {
        return LendConfirmResp.builder()
                .assetBank(lendResult.getAssetBank())
                .assetProductId(lendResult.getAssetProductId())
                .orderNo(lendResult.getStageOrder() == null ? "" : lendResult.getStageOrder().getOrderNo())
                .lendResultType(lendResult.getLendResultType() == null ? null : lendResult.getLendResultType().name())
                .lendCardId(lendResult.getLendCardId())
                .loanAuditStatus(lendResult.getLoanAuditStatusEnum() == null ? null : lendResult.getLoanAuditStatusEnum().name())
                .refuseReason(lendResult.getRefuseReason())
                .annualFeeRate(lendResult.getAnnualFeeRate())
                .actualAnnualFeeRate(lendResult.getActualAnnualFeeRate())
                .build();
    }

    /**
     * 构建借款确认返回结果
     * @param lendApply     借款订单
     * @return  借款确认返回结果
     */
    private static LendConfirmResp buildLendConfirmResp(LendApply lendApply) {
        LendApplyStatus applyStatus = lendApply.getApplyStatus();
        LoanAuditStatusEnum loanAuditStatus = LendApplyStatus.isRejected(applyStatus) ? LoanAuditStatusEnum.REJECT :
                LendApplyStatus.isAuditing(applyStatus) ? LoanAuditStatusEnum.AUDIT :
                LendApplyStatus.isLending(applyStatus) || LendApplyStatus.isLent(applyStatus)
                        || LendApplyStatus.isAudited(applyStatus) ? LoanAuditStatusEnum.PASS : null;
        return LendConfirmResp.builder()
                .orderNo(lendApply.getOrderNo())
                .assetBank(lendApply.getAssetBank())
                .assetProductId(lendApply.getAssetProductId())
                .loanAuditStatus(loanAuditStatus == null ? null : loanAuditStatus.name())
                .lendResultType(loanAuditStatus == LoanAuditStatusEnum.AUDIT ? LendResultType.AUDITING.name() : LendResultType.COMMON.name())
                .lendCardId(lendApply.getLendCardId())
                .annualFeeRate(lendApply.getCustomerIrr())
                .actualAnnualFeeRate(lendApply.getLendFeeRate())
                .build();
    }

    private static ApplyLendResp buildApplyLendResp(LendResult lendResult) {
        return ApplyLendResp.builder()
                .loanAuditStatus(lendResult.getLoanAuditStatusEnum().name())
                .assetBank(lendResult.getAssetBank())
                .assetProductId(lendResult.getAssetProductId())
                .orderNo(lendResult.getStageOrder() == null ? "" : lendResult.getStageOrder().getOrderNo())
                .applyLendAmount(lendResult.getApplyLendAmount())
                .realLendAmount(lendResult.getRealLendAmount())
                .build();
    }


    /**
     * 获取用户借款相关信息
     * <p>主要返回以下信息</p>
     * <li>额度</li>
     * <li>分期列表及默认分期</li>
     * <li>放款方及放款方产品（如果有）</li>
     *
     * @param req
     * @return
     */
    @LogAopSlice(logBizKey = "le_user_lend_data")
    @RequestMapping(value = "/user_lend_data", method = RequestMethod.GET)
    public LendGetUserLendDataResp getUserLendData(LendGetUserLendDataReq req) {
        try {
            lendengineProducer.sendLendStepMonitorMsg(MonitorStepEnum.USER_LEND_DATA, JSON.toJSONString(req));

            checkTTNoCredit(req.getUid(), req.getBizType());
            UserLendDataInput input = new UserLendDataInput();
            input.setUid(req.getUid());
            input.setBizType(BizTypeCode.valueOf(req.getBizType()));
            input.setLendSource(LEGraySwitchUtil.convertLendSource(LendSourceService.transferToAlias(LendSourceService.forName(req.getLendSource()))
                    , req.getUid(), configs.getFunGraySwitchNew()));
            input.setFirstLend(req.getFirstLend());
            input.setFlowSwitch(req.getFlowSwitch() != null && req.getFlowSwitch());
            input.setBizSerial(req.getBizSerial());

            String lendExtChannelRoute = StringUtils.isEmpty(req.getLendExtChannelRoute()) ? "" : req.getLendExtChannelRoute();
            HashMap<String, Object> extField = Maps.newHashMap();
            extField.put(Var.lendExtChannelRoute, lendExtChannelRoute);
            input.setExtField(extField);

            UserLendData userLendData = lendService.getUserLendData(input);
            if (LendSourceService.isH5(req.getLendSource()) || LendSourceService.isCallbox(req.getLendSource()) || LendSourceService.isApi(req.getLendSource())) {
                if (userLendData.isBlocked())
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.USER_BLOCKED, BlockedSenceConstants.LOAN_STEP_ONE_BLOCK_CODE);
                if (userLendData.isIdInValid())
                    throw MonitorExceptionUtil.newClientException(ErrorRspCode.ID_UN_VALID, BlockedSenceConstants.LOAN_STEP_ONE_IDENTITY_NOT_PASS);
            }
            return respSuccess(buildLendGetUserLendDataResp(userLendData));
        } catch (Exception e) {
            if (LendSourceService.isApi(req.getLendSource())) {
                return respFail(e, LendGetUserLendDataResp.class);
            } else {
                throw e;
            }
        }
    }

    /**
     * 试算借款方案
     * <p>主要返回以下信息</p>
     * <li>还款计划</li>
     * <li>费率相关</li>
     *
     * @param req 借款试算请求参数
     * @return 借款试算返回
     */
    @LogAopSlice(logBizKey = "le_lend_scheme")
    @RequestMapping(value = "/lend_scheme", method = RequestMethod.GET)
    @ApiOperation("借款试算")
    public LendSchemeTrailResp trailLendScheme(@Valid LendSchemeTrailReq req) {
        try {
            // 借款试算处理
            LendSchemeTrailResp resp = lendCommonService.trialScheme(req);
            return respSuccess(resp);

        } catch (Exception e) {
            if (LendSourceService.isApi(req.getLendSource())) {
                return respFail(e, LendSchemeTrailResp.class);
            } else {
                throw e;
            }
        }
    }


    /**
     * 获取分期列表信息
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/stage_list", method = RequestMethod.GET)
    public LendGetStageListResp getStageList(@Valid LendGetStageListReq req) {
        try {
            StageInput input = new StageInput();
            input.setUid(req.getUid());
            input.setAssetBank(req.getAssetBank());
            input.setAssetProductId(req.getAssetProductId());
            input.setBizType(BizTypeCode.valueOf(req.getBizType()));
            input.setLendAmount(req.getLendAmount());
            input.setLendType(LendTypeCode.LOAN);
            input.setSplitResultBo(functions.getSplitResultBo(req.getToken()));
            StageOutput stageOutput = stageService.calcStageList(input);
            return respSuccess(LendGetStageListResp.builder()
                    .stageBos(ConvertUtils.convertByMapper(stageOutput.getStageList(), StageBo.class, modelMapper))
                    .stages(LendUtils.getStages(stageOutput.getStageList()))
                    .build());
        } catch (Exception e) {
            if (LendSourceService.isApi(req.getLendSource())) {
                return respFail(e, LendGetStageListResp.class);
            } else {
                throw e;
            }
        }
    }

    /**
     * 获取用户的卡相关信息
     *
     * @param req
     * @return
     */
    @LogAopSlice(logBizKey = "le_user_cards")
    @RequestMapping(value = "/user_cards", method = RequestMethod.GET)
    public LendGetUserCardDataResp getUserCards(@Valid LendGetUserCardDataReq req) {
        try {
            lendengineProducer.sendLendStepMonitorMsg(MonitorStepEnum.USER_CARDS, JSON.toJSONString(req));

            UserCardDataInput input = UserCardDataInput.builder()
                    .assetBank(req.getAssetBank())
                    .assetProductId(req.getAssetProductId())
                    .lendSource(LendSourceService.forName(req.getLendSource()))
                    .bizType(BizTypeCode.valueOf(req.getBizType()))
                    .uid(req.getUid())
                    .bizSerial(req.getBizSerial())
                    .splitResultBo(functions.getSplitResultBo(req.getToken()))
                    .build();
            UserCardData userCardData = lendService.getUserCardData(input);
            return respSuccess(buildLendGetUserCardDataResp(userCardData));
        } catch (Exception e) {
            if (LendSourceService.isApi(req.getLendSource())) {
                return respFail(e, LendGetUserCardDataResp.class);
            } else {
                throw e;
            }
        }
    }

    /**
     * 提交借款数据
     *
     * @param req
     * @return
     */
    @ApiOperation("借款申请提交")
    @LogAopSlice(logBizKey = "le_lend_submit")
    @RequestMapping(value = "/lend_submit", method = RequestMethod.POST)
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LEND_VALIDATE, contextSourceType = ContextSourceType.METHOD_PARAM)
    public LendSubmitResp submitLend(@RequestBody @FlowNodeBizData(type = ContextBizDataType.PROXY) LendSubmitReq req) {
        try {
            lendengineProducer.sendLendStepMonitorMsg(MonitorStepEnum.LEND_SUBMIT, JSON.toJSONString(req));


            LendApplyInput input = LendApplyInput.builder()
                    .lendCardId(req.getLendCardId())
                    .assetBank(req.getAssetBank())
                    .assetProductId(req.getAssetProductId())
                    .lendAmount(req.getLendAmount())
                    .stage(req.getStage())
                    .uid(req.getUid())
                    .bizType(BizTypeCode.valueOf(req.getBizType()))
                    .bizTypeTag(req.getBizTypeTag())
                    .lendSource(LendSourceService.forName(LEGraySwitchUtil.convertLendSource(req.getLendSource(), req.getUid(), configs.getFunGraySwitchNew())))
                    .lendAccountType(req.getLendAccountType())
                    .repayCardId(req.getRepayCardId())
                    .couponId(req.getCouponId())
                    .extField(req.getExtField())
                    .lendType(StringUtils.isBlank(req.getLendType()) ? LendTypeCode.LOAN : EnumUtils.getIfPresent(LendTypeCode.class, req.getLendType()).orElse(LendTypeCode.LOAN))
                    .bizSerial(req.getBizSerial())
                    .productCd(req.getProductCd())
                    .cycleInterval(req.getCycleInterval())
                    .cycleType(req.getCycleType())
                    .limitLessGrayFlag(req.getLimitLessGrayFlag())
                    .build();
            input.setBizTypeTag(LeBizTypeTagUtils.fixBizTypeTag(input.getBizTypeTag()));
            LendApplyResult lendApplyResult = lendService.submitLendApply(input);
            return respSuccess(buildLendSubmitResp(lendApplyResult));
        } catch (Exception e) {
            loanMapService.lendValidateQuit(req.getUid(), req.getBizSerial());
            if (LendSourceService.isApi(req.getLendSource())) {
                return respFail(e, LendSubmitResp.class);
            } else {
                throw e;
            }
        }
    }

    /**
     * 确认借款数据
     *
     * @param req
     * @return
     */
    @ApiOperation("借款申请确认")
    @LogAopSlice(logBizKey = "le_lend_confirm")
    @RequestMapping(value = "/lend_confirm", method = RequestMethod.POST)
    public LendConfirmResp confirmLend(@Valid @RequestBody LendConfirmReq req) {
        try {
            lendengineProducer.sendLendStepMonitorMsg(MonitorStepEnum.LEND_CONFIRM, JSON.toJSONString(req));
            // 白条不需要传借款卡Id
            if (!BizTypeCode.CREDIT_TRANSACTION.name().equals(req.getBizType()) && StringUtils.isEmpty(req.getLendCardId())) {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_CARD_ID_NULL, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR);
            }

            // 数据校验
            if (BooleanUtils.isTrue(req.getHasUsedEquity()) && (StringUtils.isBlank(req.getEquityProductCd()) || StringUtils.isBlank(req.getEquityToken()))) {
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.PARAM_ERROR, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR);
            }

            // 当前直销相关业务会传 productCd「DS_开头」
            if (!Strings.isNullOrEmpty(req.getProductCd())) {
                req.setBizType(productConfigService.getBizTypeByProductCd(req.getProductCd()));
                req.setProduct(productConfigService.getProductByProductCd(req.getProductCd()));
                req.setBizTypeTag(productConfigService.getTagByProductCd(req.getProductCd(), req.getBizTypeTag()));
            }

            LendConfirmResp lendConfirmResp;
            LendApply lendApply = iLendApplyService.getByBizSerial(req.getBizSerial(), false);
            if (lendApply != null) {
                lendConfirmResp = buildLendConfirmResp(lendApply);
            } else {
                LendInput input = lendApplyProxyCommitService.buildLendConfirmInput(req);
                LendResult lendResult = confirmLendApply(input);
                lendConfirmResp = buildLendConfirmResp(lendResult);
            }
            return respSuccess(lendConfirmResp);
        } catch (Exception e) {
            if (LendSourceService.isApi(req.getLendSource())) {
                return respFail(e, LendConfirmResp.class);
            } else {
                // 特殊处理code
                if (e instanceof CjjClientException && confirmsErrorCods.contains(((CjjClientException) e).getCode())) {
                    return respFail(e, LendConfirmResp.class);
                }
                if (e instanceof CjjClientException && configs.getLendConfirmThrowErrorCode().contains(((CjjClientException) e).getCode())) {
                    throw e;
                }
                // 开关配置
                return respFail(e, LendConfirmResp.class);
            }
        }
    }


    /**
     * 权益通知接口
     *
     * @param req
     * @return
     */
    @ApiOperation("权益通知接口")
    @RequestMapping(value = "/equity_notice", method = RequestMethod.POST)
    public LendengineBaseResp equityNotice(@RequestBody @Valid EquityNoticeReq req) {
        // 数据校验
        if (req.getHasUsedEquity() && (StringUtils.isBlank(req.getEquityProductCd()) || StringUtils.isBlank(req.getEquityToken()))) {
            return respFail(new LendengineBaseResp(), ErrorRspCode.ENE_PARAM_ERROR);
        }
        return equityService.equityNotice(req);
    }

    private LendResult confirmLendApplyForApplyLend(LendInput input) {
        LendApply lendApply = iLendApplyService.getByBizSerial(input.getBizSerial(), false);
        if (lendApply != null) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.REPEAT_LEND_CONFIRM, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR);
        }
        return confirmLendApply(input);
    }

    private LendResult confirmLendApply(LendInput input) {
        LendApplyCommitInput lendApplyCommitInput = EntranceExceptionTraceService.traceForEntranceNotSupport(() ->
                lendApplyProxyCommitService.buildLendApplyCommitInput(input));
        return lendApplyProxyCommitService.commit(lendApplyCommitInput);
    }

    /**
     * 还享花 【 商城 & 闪付 】 确认申请
     *
     * @param req
     * @return
     */
    @LogAopSlice(logBizKey = "le_monitor_lend_apply_lend_response")
    @RequestMapping(value = "/apply_lend", method = RequestMethod.POST)
    @ApiOperation("借款申请确认「还享花」")
    public ApplyLendResp applyLend(@Valid @RequestBody ApplyLendReq req) {
        try {
            LendInput input = LendInput.builder()
                    .bizSerial(req.getBizSerial())
                    .assetBank(null)
                    .assetProductId(null)
                    .lendAmount(req.getLendAmount())
                    .uid(req.getUid())
                    .bizType(BizTypeCode.valueOf(req.getBizType()))
                    .lendSource(LendSourceService.forName(req.getLendSource()))
                    .repayCardId(req.getRepayCardId())
                    .product(req.getProduct())
                    .stage(req.getStage())
                    .merchantNo(req.getMerchantNo())
                    .extField(req.getExtField())
                    .requestSource(req.getRequestSource())
                    .couponId(req.getCouponId())
                    .productCd(req.getProductCd())
                    .build();

            //flash_pay场景
            if (input.getStage() == null) {
                input.setStage(loanService.queryEnjoyPayCanUseStage(input));
            }

            input.setBizTypeTag(LeBizTypeTagUtils.fixBizTypeTag(input.getBizTypeTag()));
            LendResult lendResult = confirmLendApplyForApplyLend(input);

            return respSuccess(buildApplyLendResp(lendResult));
        } catch (Exception e) {
            if (LendSourceService.isApi(req.getLendSource())) {
                return respFail(e, ApplyLendResp.class);
            } else {
                throw e;
            }
        }
    }

    /**
     * 借款结果
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/lend_result", method = RequestMethod.GET)
    @ApiOperation("借款申请结果查询")
    public GetLendResultResp getLendResult(@Valid GetLendResultReq req) {
        LendApply lendApply;
        if (StringUtils.isNotBlank(req.getBizSerial())) {
            lendApply = iLendApplyService.getByBizSerialCompatible(req.getBizSerial(), true);
        } else {
            lendApply = iLendApplyService.getByOrderNoCompatible(req.getOrderNo(), true);
        }
        if (lendApply == null) {
            return null;
        }
        LendStatusCode lendStatusCode = calLendStatusCode(lendApply.getApplyStatus());

        GetLendResultResp getLendResultResp = GetLendResultResp.builder()
                .assetBank(lendApply.getAssetBank())
                .assetProductId(lendApply.getAssetProductId())
                .statusDesc(lendApply.getStatusDesc())
                .lendStatus(lendStatusCode)
                .orderNo(lendApply.getOrderNo())
                .couponId(lendApply.getCouponId())
                .bizSerial(lendApply.getBizSerial())
                .realLendStatus(lendApply.getApplyStatus().name())
                .build();

        assembleLendRecordData(getLendResultResp, lendApply);

        getLendResultResp.setRiskGuideLoanFlag(getRiskGuideLoanFlag(lendApply));

        return respSuccess(getLendResultResp);
    }

    /**
     * 借款结果集合查询
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "/list/lend_result", method = RequestMethod.GET)
    @ApiOperation("借款结果集合查询")
    public List<GetLendResultResp> getLendResultList(GetLendResultListReq req) {
        log.info("GetLendResultListReq:{}", JSON.toJSONString(req));
        if (null == req || StringUtils.isEmpty(req.getBizSerialList())) {
            return null;
        }
        List<String> bizSerialList = Arrays.asList(req.getBizSerialList().split(","));
        List<LendApply> lendApplyList = iLendApplyService.getByBizSerialList(bizSerialList);
        if (CollectionUtils.isEmpty(lendApplyList)) {
            return null;
        }
        List<GetLendResultResp> result = Lists.newArrayList();
        lendApplyList.forEach(lendApply -> {
            LendStatusCode lendStatusCode = calLendStatusCode(lendApply.getApplyStatus());
            GetLendResultResp getLendResultResp = GetLendResultResp.builder()
                    .assetBank(lendApply.getAssetBank())
                    .assetProductId(lendApply.getAssetProductId())
                    .statusDesc(lendApply.getStatusDesc())
                    .lendStatus(lendStatusCode)
                    .orderNo(lendApply.getOrderNo())
                    .couponId(lendApply.getCouponId())
                    .bizSerial(lendApply.getBizSerial())
                    .realLendStatus(lendApply.getApplyStatus().name())
                    .build();
            assembleLendRecordData(getLendResultResp, lendApply);
            result.add(getLendResultResp);
        });
        return result;
    }

    private LendStatusCode calLendStatusCode(LendApplyStatus applyStatus) {
        LendStatusCode lendStatusCode;
        if (LendApplyStatus.isLendFailed(applyStatus) || LendApplyStatus.isCanceled(applyStatus)) {
            lendStatusCode = LendStatusCode.lendFailed;
        } else if (LendApplyStatus.isLent(applyStatus) || LendApplyStatus.isPayOff(applyStatus)) {
            lendStatusCode = LendStatusCode.lent;
        } else if (LendApplyStatus.isRejected(applyStatus)) {
            lendStatusCode = LendStatusCode.rejected;
        } else {
            lendStatusCode = LendStatusCode.lending;
        }
        return lendStatusCode;
    }

    private boolean getRiskGuideLoanFlag(LendApply lendApply) {
        LendApplyStatus applyStatus = lendApply.getApplyStatus();
        boolean riskGuideLoanFlag = false;
        if (LendApplyStatus.isRejected(applyStatus)) {
            Object riskTEFlagCode = Optional.ofNullable(lendApply.getExtField())
                    .filter(map -> map.containsKey(LEConstants.LE_STORE_RISK_AUDIT_TE_FLAG_KEY))
                    .map(map -> map.get(LEConstants.LE_STORE_RISK_AUDIT_TE_FLAG_KEY))
                    .orElse(null);

            // 判断交易码是否在降额范围内
            if (riskTEFlagCode != null && configs.getRealRiskTECodeList() != null) {
                riskGuideLoanFlag = configs.getRealRiskTECodeList().contains(riskTEFlagCode.toString());
            }
        }
        return riskGuideLoanFlag;
    }

    /**
     * 借款结果v2
     *
     * @param req
     * @return
     */
    @RequestMapping(value = "v2/lend_result", method = RequestMethod.GET)
    @ApiOperation("借款申请结果查询V2")
    public GetLendResultV2Resp getLendResultV2(@Valid GetLendResultV2Req req) {
        LendApply lendApply = lendApplyRebuildRepository.queryLendApplyByParentBizSerial(req.getSubmitBizSerial());
        if (lendApply == null) {
            return null;
        }
        LendStatusCode lendStatusCode = calLendStatusCode(lendApply.getApplyStatus());
        GetLendResultV2Resp getLendResultV2Resp = GetLendResultV2Resp.builder()
                .assetBank(lendApply.getAssetBank())
                .assetProductId(lendApply.getAssetProductId())
                .statusDesc(lendApply.getStatusDesc())
                .lendStatus(lendStatusCode.name())
                .orderNo(lendApply.getOrderNo())
                .couponId(lendApply.getCouponId())
                .submitBizSerial(lendApply.getParentBizSerial())
                .realBizSerial(lendApply.getBizSerial())
                .realLendStatus(lendApply.getApplyStatus().name())
                .build();
        assembleLendRecordDataV2(lendApply, getLendResultV2Resp);
        getLendResultV2Resp.setRiskGuideLoanFlag(getRiskGuideLoanFlag(lendApply));
        return respSuccess(getLendResultV2Resp);
    }

    private void assembleLendRecordDataV2(LendApply lendApply, GetLendResultV2Resp getLendResultV2Resp) {
        GetLendResultResp getLendResultResp = new GetLendResultResp();
        assembleLendRecordData(getLendResultResp, lendApply);
        //如果使用权益则查询权益订单号
        if (StringUtils.contains(lendApply.getBizTypeTag(), BizTypeTagCode.USED_EQUITY.getTag())) {
            List<LendEquityBo> equityList = equityService.queryEquity(Collections.singletonList(lendApply.getOrderNo()));
            getLendResultV2Resp.setEquityOrderNo(CollectionUtils.isEmpty(equityList) ? null : equityList.get(0).getEquityOrderNo());
        }
        getLendResultV2Resp.setApplyLendAmount(getLendResultResp.getApplyLendAmount());
        getLendResultV2Resp.setRealLendAmount(getLendResultResp.getRealLendAmount());
    }

    private void assembleLendRecordData(GetLendResultResp getLendResultResp, LendApply lendApply) {
        lendApplyProxyRepository.fetchLendRecordByLendApply(lendApply).ifPresent(lendRecord -> {
            LendApplyBo lendApplyBo = JSON.parseObject(lendRecord.getLendSnapshot(), LendApplyBo.class);
            if (lendApplyBo != null) {
                assembleLendResultResp(getLendResultResp, lendApplyBo, lendApply);
            }
        });
    }

    private void assembleLendResultResp(GetLendResultResp getLendResultResp, LendApplyBo lendApplyBo, LendApply lendApply) {
        getLendResultResp.setApplyLendAmount(lendApply.getLendAmount());
        getLendResultResp.setRealLendAmount(lendApply.getLendAmount());

        getLendResultResp.setApplyLendAmount(TradeUtils.nvl(lendApplyBo.fetchAmount().getApplyPrincipal(), getLendResultResp.getApplyLendAmount()));
        getLendResultResp.setRealLendAmount(TradeUtils.nvl(lendApplyBo.fetchAmount().getLendAmount(), getLendResultResp.getRealLendAmount()));

//        getLendResultResp.setLendRecordStatus(lendRecord.getLendStatus().name());
    }

    /**
     * 借款失败原因查询
     *
     * @param reasonReq
     * @return
     */
    @RequestMapping(value = "/lend_fails_reasons", method = RequestMethod.POST)
    public LendFailReasonResp queryLendFailReasons(@RequestBody @Valid QueryLendFailReasonReq reasonReq) {

        return iLendFailLogService.queryLendFailReasons(reasonReq);
    }

    private LendSubmitResp buildLendSubmitResp(LendApplyResult lendApplyResult) {
        UserCardBo userCardBo = new UserCardBo();
        UserInfo userInfo = new UserInfo();
        modelMapper.map(lendApplyResult.getLendCard(), userCardBo);
        modelMapper.map(lendApplyResult.getUserInfo(), userInfo);
        LendSubmitResp lendSubmitResp = LendSubmitResp.builder()
                .assetBank(lendApplyResult.getAssetBank())
                .assetProductId(lendApplyResult.getAssetProductId())
                .lendCard(userCardBo)
                .needSelectContract(lendApplyResult.getNeedSelectContract() == null || lendApplyResult.getNeedSelectContract())
                .needShowAssetBank(lendApplyResult.getNeedShowAssetBank() == null || lendApplyResult.getNeedShowAssetBank())
                .vcodeScene(VcodeSceneCode.DEFAULT)
                .vcodeMobile(lendApplyResult.getVcodeMobile())
                .vcodeTemplate(lendApplyResult.getVcodeTemplate())
                .accountType(lendApplyResult.getAccountType())
                .assetBanks(lendApplyResult.getAssetBanks())
                .networkProxy(LendSubmitResp.NetworkProxy.builder()
                        .enabled(lendApplyResult.fetchNetworkProxy().getEnabled())
                        .proxyCode(lendApplyResult.fetchNetworkProxy().getProxyCode())
                        .codeDesc(lendApplyResult.fetchNetworkProxy().getCodeDesc())
                        .build())
                .build();
        LendRiskBlockOutputForLendSubmit riskBlockOutput = lendApplyResult.getLendRiskBlockOutput();
        if (riskBlockOutput != null) {
            LendSubmitResp.LendRiskBlockRespForLendSubmit riskBlockResp = new LendSubmitResp.LendRiskBlockRespForLendSubmit();
            riskBlockResp.setRiskRespCode(riskBlockOutput.getRiskRespCode());
            riskBlockResp.setRiskBlockType(Optional.ofNullable(riskBlockOutput.getRiskBlockType()).map(Enum::name).orElse(null));
            riskBlockResp.setExecutionItemV2List(riskBlockOutput.getExecutionItemV2List());
            lendSubmitResp.setLendRiskBlockResp(riskBlockResp);
        }
        return lendSubmitResp;
    }

    private LendGetUserCardDataResp buildLendGetUserCardDataResp(UserCardData userCardData) {
        List<UserCardBo> creditCards = ConvertUtils.convertByMapper(userCardData.getCreditCardList(), UserCardBo.class, modelMapper);
        List<UserCardBo> debitCards = ConvertUtils.convertByMapper(userCardData.getDebitCardList(), UserCardBo.class, modelMapper);
        return LendGetUserCardDataResp.builder()
                .creditCardList(creditCards)
                .debitCardList(debitCards)
                .build();
    }

    private LendGetUserLendDataResp buildLendGetUserLendDataResp(UserLendData userLendData) {
        return LendGetUserLendDataResp.builder()
                .assetBank(userLendData.getAssetBank())
                .assetProductId(userLendData.getAssetProductId())
                .availableLimit(userLendData.getAvailableLimit())
                .defaultStage(LendUtils.getDefaultStage(userLendData.getStageList()))
                .stageBos(ConvertUtils.convertByMapper(userLendData.getStageList(), StageBo.class, modelMapper))
                .stages(LendUtils.getStages(userLendData.getStageList()))
                .lendAccountType(userLendData.getLendAccType() == null ? null : userLendData.getLendAccType().name())
                .blocked(userLendData.isBlocked())
                .idInValid(userLendData.isIdInValid())
                .idCardInValidReason(userLendData.getIdCardInValidReason())
                .useDebitCardLend(LEUtils.nvl(userLendData.getUseDebitCardLend(), false))
                .blockedCodes(userLendData.getBlockedCodes())
                .blockedMsg(userLendData.getBlockedMsg())
                .bankLoanPageText(userLendData.getBankLoanPageText())
                .lendPurpose(userLendData.getLendPurpose())
                .announcement(userLendData.getAnnouncement())
                .lendQuestions(userLendData.getLoanQuestions())
                .assetBanks(userLendData.getAssetBanks())
                .splitFlag(userLendData.isSplitFlag())
                .token(userLendData.getToken())
                .unionLoanAssetIdList(userLendData.getUnionLoanAssetIdList())
                .product(userLendData.getProduct())
                .build();
    }

    /**
     * 临时逻辑，下一版本会被移除掉
     * <p>
     * lp有对ttnocredit类的用户的完整处理流程，这类用户不应该进入到外呼借款流程，
     * 其次借款引擎的ttnocredit的处理流程还不完善，因此这里先临时限制一下
     * </p>
     *
     * @param uid
     */
    @Deprecated
    private void checkTTNoCredit(String uid, String businessType) {
        if (UserAccTypeCode.isLightAsset(functions.getCurrentAccountType(uid, businessType))
                && !functions.isTTCredited(uid) && !functions.isCanUseHeavyAsset(uid))
            throw ExceptionUtils.newClientException(ERROR_TT_NO_CREDIT, uid);
    }
}
