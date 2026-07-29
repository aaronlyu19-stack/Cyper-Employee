package cn.caijiajia.payment.service.userpay;

import cn.caijiajia.bizflow.client.api.BizFlowClient;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.bizplanexec.bo.BizSystemBo;
import cn.caijiajia.bizplanexec.bo.SystemPlanExecBo;
import cn.caijiajia.bizplanexec.service.BizSystemTriggerService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IAccountDataSyncPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.client.feign.paygw.IUserPayPayGwClient;
import cn.caijiajia.payment.client.wrapper.account.AccountBalanceRequest;
import cn.caijiajia.payment.client.wrapper.account.AccountBalanceResponse;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import cn.caijiajia.payment.client.wrapper.paygw.PreUserPayPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.PreUserPayPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.QueryAccountBalanceInfoPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayCloseTradeRequest;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayCloseTradeResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayLedgerAccountPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayLedgerAccountPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayLedgerAccountResultQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayLedgerAccountResultQueryPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayQueryPayGwResponse;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayResultQueryPayGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.UserPayResultQueryPayGwResponse;
import cn.caijiajia.payment.common.bo.UserPaySignContractInfoBo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountDataSyncConfig;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfig;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.PaymentConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizFlowKeyCode;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.ExtendKeyCode;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.ReconDiffHandlePlanEnum;
import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.TransResultExtendKeys;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.AccountRole;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.common.enums.ReconResultStatus;
import cn.caijiajia.payment.common.enums.TaskTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.UserPayRealChannelStepEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoInput;
import cn.caijiajia.payment.domain.bo.account.GetDataSourceInfoOutput;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayChannelBankInfo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransShareLogBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayChannelRouterContext;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDealInput;
import cn.caijiajia.payment.domain.bo.common.recon.ReconDiffDetailBo;
import cn.caijiajia.payment.domain.bo.common.task.UserPayTaskInput;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractInfoInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoInput;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoOutput;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountInput;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountOut;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountResultQueryInput;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountResultQueryOut;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCallBackReponse;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCallBackRequest;
import cn.caijiajia.payment.domain.bo.userpay.UserPayChannelSubmitBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayChannelSubmitResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayCloseTradeResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayQueryResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayResultMsg;
import cn.caijiajia.payment.domain.bo.userpay.UserPaySubmitBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPaySubmitResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPayTransDetailBo;
import cn.caijiajia.payment.domain.bo.withdraw.UserPayCollectionAccountWithdrawInput;
import cn.caijiajia.payment.domain.bo.withdraw.UserPayCollectionAccountWithdrawOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawPayeeInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import cn.caijiajia.payment.domain.dto.MerchantIdExtendInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.domain.dto.account.AccountDetailDo;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.impl.PaymentTransXdRepository;
import cn.caijiajia.payment.service.account.IAccountDataService;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.IPayChannelInfoService;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.ITransShareLogService;
import cn.caijiajia.payment.service.common.callback.AppPayCallbackService;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import cn.caijiajia.payment.service.common.factory.ChannelServiceFactory;
import cn.caijiajia.payment.service.common.factory.ReconDiffHandleFactory;
import cn.caijiajia.payment.service.common.producer.PaymentProducer;
import cn.caijiajia.payment.service.common.recon.IReconDiffDealService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.common.task.TaskExecutorService;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.withdraw.IWithdrawService;
import cn.caijiajia.payment.util.BizSerialUtil;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;
import org.joda.time.DateTime;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 代收交易服务
 * 目前支持：银行卡类型 和 App类型代收场景交易
 *
 * @date 2021-09-03 16:18
 */
@Slf4j
public abstract class AbstractUserPayService implements IUserPayService {

    @Autowired
    private ITransShareLogService transShareLogService;

    @Autowired
    private IUserPayPayGwClient userPayPayGwClient;

    @Autowired
    protected PaymentConfigs paymentConfigs;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private ITransService transService;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Autowired
    protected BizFlowClient bizFlowClient;

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Autowired
    protected ISignContractService signContractService;

    @Autowired
    private ChannelServiceFactory channelServiceFactory;

    @Autowired
    private TaskExecutorService taskExecutorService;

    @Autowired
    protected PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IPayChannelInfoService payChannelInfoService;
    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    protected PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private PaymentConfigFunctions configFunctions;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Autowired
    private IAccountDataService accountDataService;

    @Autowired
    private IAccountDataSyncPayGwClient accountDataSyncPayGwClient;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private IWithdrawService withdrawService;

    @Autowired
    private BizSystemTriggerService bizSystemTriggerService;

    @Autowired
    private PaymentProducer paymentProducer;

    @Autowired
    private ReconDiffHandleFactory reconDiffHandleFactory;

    @Autowired
    private IAccountRepository accountRepository;
    @Autowired
    private IAccountManagePayGwClient accountManagePayGwClient;

    @Autowired
    protected IAccountDetailRepository accountDetailRepository;
    /**
     * 苏商代付指定策略码
     */
    private static String SMB_BIZ_CODE = "SSQF";

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;

    @Autowired
    private PaymentTransXdRepository paymentTransXdRepository;

    @Autowired
    private AppPayCallbackService appPayCallbackService;


    /**
     * 交易关闭时渠道返回交易不存在，同步更新 payment 交易状态话术前缀
     */
    private static final String TRADE_CLOSE_NOT_FOUND_FAILED_MESSAGE_PRE = "tradeClose-";

    @Override
    public GetUserPayToolInfoOutput getUserPayToolInfo(GetUserPayToolInfoInput getUserPayToolInfoInput) {
        Map<String, Object> facts = Maps.newHashMap();
        SystemPlanExecBo systemPlanExecBo = SystemPlanExecBo.builder()
                .bizKey(BizFlowConstants.KEY_PAYMENT_USERPAY_CHANNEL_ROUTER_V1_0_0)
                .bizSerial(UUID.randomUUID().toString())
                .facts(facts)
                .build();

        // 执行资金代收渠道路由策略
        BizSystemBo bizSystemBo = bizSystemTriggerService.dealSystemPlanV2(systemPlanExecBo, () -> assembleUserPayChannelRouterContextParam(getUserPayToolInfoInput));

        if (Objects.isNull(bizSystemBo)
                || Objects.isNull(bizSystemBo.getBizflowResp())
                || !BizFlowStatus.SUCCESS.equals(bizSystemBo.getBizflowResp().getResult())) {
            // bizflow 执行失败
            throw new CjjClientException(ErrorResponseConstants.USER_PAY_CHANNEL_ROUTER_BIZFLOW_ERROR_CODE, ErrorResponseConstants.USER_PAY_CHANNEL_ROUTER_BIZFLOW_ERROR_MESSAGE);
        }

        BizflowResp bizflowResp = bizSystemBo.getBizflowResp();
        // 根据 解析策略执行结果 构建输出对象
        GetUserPayToolInfoOutput getUserPayToolInfoOutput = assembleGetUserPayToolInfoOutput(getUserPayToolInfoInput, bizflowResp);
        return getUserPayToolInfoOutput;
    }

    @Override
    public PreUserPayResultBo preApply(PreUserPayBo preUserPayBo) {

        // 关键业务参数校验
        checkPreUserPayParam(preUserPayBo);

        // 业务参数填充
        fullParamPreUserPay(preUserPayBo);

        // 交易幂等
        transactionIdempotent(preUserPayBo.getEntityTypeEnum(), preUserPayBo.getBizSerial());

        // 同一个事务中落 init payment_trans, trans_log, trans_share_log(可选), 查询交易结果event
        preUserPayEvent(preUserPayBo);

        // 预创建申请
        if (needPreCreate4PayChannel(preUserPayBo)) {
            // 预创建申请-调支付机构预创建接口
            UserPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getUserPayConfigV2().getPayGwConfig(preUserPayBo.getThirdPartyChannel(), preUserPayBo.getRealChannel(), UserPayRealChannelStepEnum.PRE_APPLY);
            PreUserPayPayGwRequest preUserPayPayGwRequest = PreUserPayPayGwRequest.mapPreUserPayBo2This(preUserPayBo, payGwConfig.getAppId(), payGwConfig.getInterfaceId());
            PreUserPayPayGwResponse preUserPayGateWayResponse = userPayPayGwClient.preUserPay(preUserPayPayGwRequest);

            // 构建请求
            return buildPreUserPayResultFromPayChannel(preUserPayGateWayResponse, preUserPayBo);
        }

        // 预创建申请-不需要调支付机构任何接口
        return buildPreUserPayResult(preUserPayBo);
    }

    @Override
    public final UserPaySubmitResultBo apply(@Valid UserPaySubmitBo userPaySubmitBo) {

        // 1.参数校验
        checkRepParam(userPaySubmitBo);

        // 2.幂等
        TransInfoBo transInfoBo = userPaySubmitBo.getTransInfo();
        transactionIdempotent(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial());

        // 3.落payment_trans
        saveApply(userPaySubmitBo);

        try {

            // 4.组装任务执行参数
            UserPayApplyContext userPayApplyContext = assembleUserPayApplyContextParam(userPaySubmitBo);

            // 5.执行代收任务
            UserPayTaskInput userPayTaskInput = UserPayTaskInput.builder()
                    .userPayApplyContext(userPayApplyContext)
                    .build();
            taskExecutorService.executeUserPayTask(userPayTaskInput);

        } catch (CjjClientException cjjClientException) {

            log.warn("UserPay apply 参数组装异常, bizSerial={}", transInfoBo.getBizSerial(), cjjClientException);

            if (ErrorRspCodeEnum.ERR_CARDBIN_INVALID.getMsg().equals(cjjClientException.getMessage())) {
                // 银行卡不支持，payment_trans 更新为失败
                PaymentTransInfo updRecord = new PaymentTransInfo();
                updRecord.setResult(TransResultStatus.FAILED.name());
                updRecord.setThirdPartyCode(String.valueOf(ErrorResponseConstants.CARD_NO_INVALID_CODE));
                updRecord.setThirdPartyMessage(ErrorResponseConstants.CARD_NO_INVALID_MESSAGE);

                UserInfoBo userInfo = userPaySubmitBo.getUserInfo();
                Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.FAILED, updRecord.getThirdPartyMessage(), userInfo.getUid(), transInfoBo.getBizSerial(), null);
                updRecord.setHbCode(hbCode);
                mulEntityDataShardingTableService.updateCreateBizSerialTransTypeSelect(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), TransType.USER_PAY, updRecord);
            } else if (ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_CODE == cjjClientException.getCode()
                    && ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_MESSAGE.equals(cjjClientException.getMessage())) {
                // 银行卡信息不存在

                PaymentTransInfo updRecord = new PaymentTransInfo();
                updRecord.setResult(TransResultStatus.FAILED.name());
                updRecord.setThirdPartyCode(String.valueOf(ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_CODE));
                updRecord.setThirdPartyMessage(ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_MESSAGE);

                UserInfoBo userInfo = userPaySubmitBo.getUserInfo();
                Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.FAILED, updRecord.getThirdPartyMessage(), userInfo.getUid(), transInfoBo.getBizSerial(), null);
                updRecord.setHbCode(hbCode);
                mulEntityDataShardingTableService.updateCreateBizSerialTransTypeSelect(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), TransType.USER_PAY, updRecord);
            }

        } catch (Exception e) {
            log.error("UserPay apply 异常, bizSerial={}", transInfoBo.getBizSerial(), e);
        }

        // 5.查询代收结果
        PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), TransType.USER_PAY);

        // 6.build resp bo
        return buildUserPaySubmitRespBo(paymentTransInfoDB);
    }

    @Override
    public UserPayChannelSubmitResultBo applyChannel(@Valid UserPayChannelSubmitBo userPayChannelSubmitBo) {

        // 1.幂等
        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        TransInfoBo transInfoBo = userPayChannelSubmitBo.getTransInfo();
        TransLogInfo transLogInfoDb = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(transInfoBo.getEntityTypeEnum(), transInfoBo.getBizSerial(), channelInfoBo.getRealChannelFullParam(), TransType.USER_PAY);
        if (!Objects.isNull(transLogInfoDb)) {
            // 构建 UserPaySubmitResultBo
            return UserPayChannelSubmitResultBo.buildTransLogInfo2This(transLogInfoDb);
        }

        // 2.落 trans_log
        TransLogInfo transLogInfo = insertTransLog(transInfoBo.getEntityTypeEnum(), userPayChannelSubmitBo);
        if (TransResultStatus.FAILED.equals(transLogInfo.getResult())) {
            // 构建 UserPaySubmitResultBo
            return UserPayChannelSubmitResultBo.buildTransLogInfo2This(transLogInfo);
        }

        // 3.填充参数
        fullParam(userPayChannelSubmitBo, transLogInfo);

        // 5.代扣申请
        UserPayPayGwResponse userPayPayGwResponse = doUserPay(userPayChannelSubmitBo);

        // 6.同步更新代收结果信息到 trans_log
        if (PayUtils.isFinalStatus(userPayPayGwResponse.getTransResultStatusEnum())) {
            // 同步终态
            TransLogInfo updateTransLogInfo = buildTransLogInfoUserPayPayGwResponse(transLogInfo, userPayPayGwResponse);
            // 分账明细信息
            transLogExtendAddShareInfo(transLogInfo, updateTransLogInfo, transInfoBo.getMulShareInfoList());
            mulEntityDataShardingTableService.updateByPrimaryKeySelective(transInfoBo.getEntityTypeEnum(), updateTransLogInfo, TransType.USER_PAY);

            transLogInfo.setResult(updateTransLogInfo.getResult());
            transLogInfo.setThirdPartySerial(updateTransLogInfo.getThirdPartySerial());
            transLogInfo.setCode(updateTransLogInfo.getCode());
            transLogInfo.setMessage(updateTransLogInfo.getMessage());
            transLogInfo.setHbCode(updateTransLogInfo.getHbCode());
        } else if (userPayPayGwResponse.isUnknownRespNeedSyncDB()) {
            // 非终态 状态同步响应需要持久化
            TransLogInfo updateTransLogInfo = buildTransLogInfoUserPayPayGwResponse(transLogInfo, userPayPayGwResponse);
            updateTransLogInfo.setResult(TransResultStatus.UNKNOWN);
            mulEntityDataShardingTableService.updateByPrimaryKeySelective(transInfoBo.getEntityTypeEnum(), updateTransLogInfo, TransType.USER_PAY);
        }

        // 7.构建结果
        UserPayChannelSubmitResultBo userPayChannelSubmitResultBo = UserPayChannelSubmitResultBo.buildTransLogInfo2This(transLogInfo);
        // 分账信息
        userPayChannelSubmitResultBo.setPayChannelMulShareInfo(userPayPayGwResponse.getPayChannelMulShareInfoList());
        // 协议签约对应协议签约id
        userPayChannelSubmitResultBo.setSignContractOrderNo(userPayPayGwResponse.getSignContractOrderNo());

        return userPayChannelSubmitResultBo;
    }

    @Override
    public LedgerAccountOut ledgerAccount(LedgerAccountInput ledgerAccountInput) {
        // 1.查询代收主交易
        LedgerAccountOut ledgerAccountOut = new LedgerAccountOut();
        TransLogInfo transLogInfoDB = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(ledgerAccountInput.getEntityTypeEnum(), ledgerAccountInput.getUserPayBizSerial(), ledgerAccountInput.getUserPayRealChannel(), TransType.USER_PAY);
        if (Objects.isNull(transLogInfoDB) ||
                !TransResultStatus.SUCCESS.equals(transLogInfoDB.getResult())) {

            ledgerAccountOut.setLedgerResult(TransResultStatus.FAILED);
            return ledgerAccountOut;
        }

        // 2.幂等
        List<TransShareLogInfo> transShareLogInfoDBList = mulEntityDataShardingTableService.listByTransLogTransSerial(ledgerAccountInput.getEntityTypeEnum(), transLogInfoDB.getTransSerial());
        if (!CollectionUtil.isEmpty(transShareLogInfoDBList)) {
            // 兼容老逻辑 切 到新逻辑 share_trans_log 未更新情况

            // 3.trans_log 结果同步到 trans_share_log
            long unknownShareRecordCount = transShareLogInfoDBList.stream()
                    .filter(transShareLogInfo -> !PayUtils.isFinalStatus(TransResultStatus.valueOf(transShareLogInfo.getShareStatus())))
                    .count();
            if (unknownShareRecordCount > 0) {
                TransShareLogInfo record = new TransShareLogInfo();
                record.setShareStatus(transLogInfoDB.getResult().toString());
                mulEntityDataShardingTableService.updateTransSerialMerchSerial(ledgerAccountInput.getEntityTypeEnum(), record, transLogInfoDB.getTransSerial(), null);
            }

            ledgerAccountOut.setLedgerResult(TransResultStatus.SUCCESS);
            return ledgerAccountOut;
        }

        // 4.新增分账记录
        ledgerAccountOut.setLedgerResult(TransResultStatus.FAILED);
        if (insertTransShareLog(ledgerAccountInput.getEntityTypeEnum(), ledgerAccountInput.getShareInfoList(), transLogInfoDB) > 0) {
            ledgerAccountOut.setLedgerResult(TransResultStatus.SUCCESS);
        }
        return ledgerAccountOut;
    }

    @Override
    public UserPayQueryResultBo resultQuery(UserPayQueryBo userPayQueryBo) {
        // 1.查库
        EntityTypeEnum entityTypeEnum = userPayQueryBo.getTransInfoBo() != null ? userPayQueryBo.getTransInfoBo().getEntityTypeEnum() : null;
        TransLogInfo transLogInfo = mulEntityDataShardingTableService.getByBizSerialChannelTransType(entityTypeEnum, userPayQueryBo.getBizSerial(), userPayQueryBo.getThirdPartyChannel(), TransType.USER_PAY);
        if (PayUtils.isFinalStatus(transLogInfo.getResult())) {
            // 终态
            return UserPayQueryResultBo.builder()
                    .transResultStatusEnum(transLogInfo.getResult())
                    .merchSerial(transLogInfo.getMerchSerial())
                    .thirdPartyCode(String.valueOf(transLogInfo.getCode()))
                    .thirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()))
                    .thirdPartySerial(transLogInfo.getThirdPartySerial())
                    .transChannelApplyTime(transLogInfo.getCreatedAt())
                    .extend(transLogInfo.fetchExtend())
                    .build();
        }

        // 2.从渠道方同步交易结果
        UserPayQueryPayGwResponse userPayQueryResponse = queryResultFromPayChannel(transLogInfo);

        // 3.更新交易结果
        TransResultStatus transResultStatusEnum = TransResultStatus.UNKNOWN;
        if (PayUtils.isFinalStatus(userPayQueryResponse.getTransResultStatusEnum())) {
            // 更新 trans_log 及 对应的 trans_share_log 为终态状态

            // response --> updateTransLog
            TransLogInfo updateRecord = buildUpdateResponse2TransLog(userPayQueryResponse, transLogInfo.getExtend());
            // primary key
            updateRecord.setTransSerial(transLogInfo.getTransSerial());

            if (transService.updateFinalResultByPrimaryKey(entityTypeEnum,updateRecord, true) > 0) {
                // 更新成功
                transResultStatusEnum = userPayQueryResponse.getTransResultStatusEnum();
            }
        }

        // 4.构建 service 响应（UserPayQueryResultBo）
        UserPayQueryResultBo userPayQueryResultBo = UserPayQueryResultBo.builder()
                .transResultStatusEnum(transResultStatusEnum)
                .merchSerial(transLogInfo.getMerchSerial())
                .transChannelApplyTime(transLogInfo.getCreatedAt())
                .thirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()))
                .build();
        userPayQueryResultBo.setThirdPartyCode(userPayQueryResponse.getThirdPartyCode());
        userPayQueryResultBo.setThirdPartySerial(userPayQueryResponse.getThirdPartySerial());
        userPayQueryResultBo.setThirdPartyMessage(userPayQueryResponse.getThirdPartyMessage());
        userPayQueryResultBo.setExtend(userPayQueryResponse.getExtend());
        return userPayQueryResultBo;
    }

    @Override
    public UserPayQueryResultBo resultQueryV2(UserPayQueryBo userPayQueryBo) {
        // 1.查库
        EntityTypeEnum entityTypeEnum = userPayQueryBo.getTransInfoBo() != null ? userPayQueryBo.getTransInfoBo().getEntityTypeEnum() : null;
        TransLogInfo transLogInfo = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(entityTypeEnum, userPayQueryBo.getBizSerial(), userPayQueryBo.getRealChannel(), TransType.USER_PAY);
        if (PayUtils.isFinalStatus(transLogInfo.getResult())) {
            // 终态
            return UserPayQueryResultBo.builder()
                    .transResultStatusEnum(transLogInfo.getResult())
                    .merchSerial(transLogInfo.getMerchSerial())
                    .thirdPartyCode(String.valueOf(transLogInfo.getCode()))
                    .thirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()))
                    .realChannel(transLogInfo.getRealChannel())
                    .thirdPartySerial(transLogInfo.getThirdPartySerial())
                    .transChannelApplyTime(transLogInfo.getCreatedAt())
                    .extend(transLogInfo.fetchExtend())
                    .build();
        }

        // 2.填充查询参数
        fullParamResultQuery(userPayQueryBo, transLogInfo);

        // 3.从渠道方同步交易结果
        UserPayResultQueryPayGwResponse userPayQueryResponse = queryResultFromPayChannelV2(userPayQueryBo, transLogInfo.getUid());

        // 4.刷新交易状态
        refreshUserPayQueryStatusV2(userPayQueryResponse, transLogInfo);

        // 5.更新交易结果
        TransResultStatus transResultStatusEnum = TransResultStatus.UNKNOWN;
        Integer hbCode = null;
        if (PayUtils.isFinalStatus(userPayQueryResponse.getTransResultStatusEnum())) {
            // 更新 trans_log

            // response --> updateTransLog
            TransLogInfo updateRecord = buildUserPayResultQueryPayGwResponse2TransLog(userPayQueryResponse, transLogInfo.getExtend());
            TransInfoBo transInfoBo = userPayQueryBo.getTransInfoBo();
            if (transInfoBo != null) {
                // 分账快照信息持久化
                transLogExtendAddShareInfo(transLogInfo, updateRecord, transInfoBo.getMulShareInfoList());
            }
            hbCode = updateRecord.getHbCode();
            if (mulEntityDataShardingTableService.updateResultPrimaryKey(entityTypeEnum, TransResultStatus.UNKNOWN, transLogInfo.getTransSerial(), updateRecord) > 0) {
                // 更新成功
                transResultStatusEnum = userPayQueryResponse.getTransResultStatusEnum();
            }
        }

        // 6.构建 service 响应（UserPayQueryResultBo）
        UserPayQueryResultBo userPayQueryResultBo = UserPayQueryResultBo.builder()
                .transResultStatusEnum(transResultStatusEnum)
                .merchSerial(transLogInfo.getMerchSerial())
                .merchId(transLogInfo.getMerchId())
                .merchDate(transLogInfo.getMerchDate())
                .thirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()))
                .realChannel(transLogInfo.getRealChannel())
                .transChannelApplyTime(transLogInfo.getCreatedAt())
                .thirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()))
                .build();
        userPayQueryResultBo.setThirdPartyCode(userPayQueryResponse.getThirdPartyCode());
        userPayQueryResultBo.setThirdPartySerial(userPayQueryResponse.getThirdPartySerial());
        userPayQueryResultBo.setThirdPartyMessage(userPayQueryResponse.getThirdPartyMessage());
        userPayQueryResultBo.setExtend(userPayQueryResponse.getExtend());
        if (!Objects.isNull(hbCode)) {
            userPayQueryResultBo.setHbCode(hbCode);
        }
        return userPayQueryResultBo;
    }

    @Override
    public UserPayTransDetailBo resultQueryCurrentChannel(UserPayQueryBo userPayQueryBo) {
        // 1.payment 交易状态
        UserPayTransDetailBo userPayTransDetailBo = transDetail(userPayQueryBo.getBizSerial());
        if (!TransResultStatus.UNKNOWN.equals(userPayTransDetailBo.getTransResultStatusEnum())) {
            return userPayTransDetailBo;
        }

        // 2.支付渠道交易状态
        UserPayTransDetailBo.PayChannelTransDetail payChannelTransDetail = payChannelTransDetail(userPayQueryBo.getBizSerial(), userPayTransDetailBo.getPayChannelTransDetail().getPayChannelEnum(),userPayTransDetailBo.getEntityTypeEnum());
        userPayTransDetailBo.setPayChannelTransDetail(payChannelTransDetail);
        return userPayTransDetailBo;
    }

    @Override
    public UserPayCallBackReponse resultCallBack(UserPayCallBackRequest userPayCallBackRequest) {
        Args.notBlank(userPayCallBackRequest.getThirdPartyMerchSerial(), "thirdPartyMerchSerial");
        Args.notNull(userPayCallBackRequest.getThirdPartyChannel(), "thirdPartyChannel");

        // 1.merchSerial + thirdParty幂等，如果已经终态则不处理
        String thirdPartyMerchSerial = userPayCallBackRequest.getThirdPartyMerchSerial();
        ThirdPartyChannel thirdPartyChannel = userPayCallBackRequest.getThirdPartyChannel();

        // 通过商户流水号获取主体信息
        EntityTypeEnum entityTypeEnum = PayUtils.getEntityTypeByMerchSerial(thirdPartyMerchSerial);
        userPayCallBackRequest.setEntityTypeEnum(entityTypeEnum);
        TransLogInfo transLogInfoDB = mulEntityDataShardingTableService.getLogInfoByMerchSerialChannelTransType(entityTypeEnum, thirdPartyMerchSerial, thirdPartyChannel, TransType.USER_PAY);

        UserPayCallBackReponse userPayCallBackReponse = new UserPayCallBackReponse();
        if (transLogInfoDB == null) {
            // 交易不存在
            userPayCallBackReponse.initCallBackSuccess("交易不存在");
            return userPayCallBackReponse;
        }

        if (PayUtils.isFinalStatus(transLogInfoDB.getResult())) {
            // 交易已经终态

            if (TransResultStatus.FAILED.equals(transLogInfoDB.getResult())
                    && TransResultStatus.SUCCESS.equals(userPayCallBackRequest.getThirdPartyResult())) {
                // 还呗单边：即表中交易为失败状态，但是支付渠道返回成功
                callBackResultDiffHandle(userPayCallBackRequest, transLogInfoDB);
            }
            userPayCallBackReponse.initCallBackSuccess(null);
            return userPayCallBackReponse;
        }

        if (!ThirdPartyChannel.isSdkChannel(transLogInfoDB.getRealChannel())
                && userPayCallBackRequest.isV2()
                && TransResultStatus.UNKNOWN.equals(transLogInfoDB.getResult())
                && PayUtils.isFinalStatus(userPayCallBackRequest.getThirdPartyResult())) {
            BizFlowReq<Object> bizFlowReq = BizFlowReq.builder()
                    .bizSerial(transLogInfoDB.getBizSerial())
                    .bizKey(BizFlowKeyCode.USER_PAY_V3.getBizKey())
                    .ignoreNextHandleTime(true)
                    .build();

            try {
                bizFlowClient.runBizFlow(bizFlowReq);
                userPayCallBackReponse.initCallBackSuccess(null);
            } catch (Exception e) {
                userPayCallBackReponse.initCallBackFailed("业务处理失败");
            }
            return userPayCallBackReponse;
        }

        // 2.表中状态为 unknown 且 回调结果为终态更新表中记录
        if (TransResultStatus.UNKNOWN.equals(transLogInfoDB.getResult())
                && PayUtils.isFinalStatus(userPayCallBackRequest.getThirdPartyResult())) {

            PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, transLogInfoDB.getBizSerial(), transLogInfoDB.getTransType());

            // userPayCallBackRequest --> updatePaymentTransInfo
            PaymentTransInfo record = new PaymentTransInfo();
            record.setThirdPartyChannel(thirdPartyChannel.name());
            record.userPayCallBackRequest2This(userPayCallBackRequest, paymentTransInfoDB.getExtend());
            record.setThirdPartyMerchSerial(transLogInfoDB.getMerchSerial());
            record.setThirdPartyMerchId(transLogInfoDB.getMerchId());
            record.setThirdPartyMerchDay(transLogInfoDB.getMerchDate());

            // 需要同步更新trans_share_log记录
            boolean needShareLog = true;
            UserPayConfigV2.RealChannelConfig realChannelConfigMap = paymentConfigs.getUserPayConfigV2().getRealChannelConfigMap(ThirdPartyChannel.valueOf(transLogInfoDB.getThirdPartyChannel()), transLogInfoDB.getRealChannel());
            if (!Objects.isNull(realChannelConfigMap)) {
                if (realChannelConfigMap.isAsyncLedgerAccount()) {
                    // 异步分账，异步分账不需要同步更新分账记录，有单独的分账流程处理
                    needShareLog = false;
                }
            }
            if (mulEntityDataShardingTableService.updateUserPayResultByBizSerial(entityTypeEnum,transLogInfoDB.getBizSerial(), record, needShareLog) > 0) {

                // SDK类发送交易结果消息
                sendSdkUserPayMessage(entityTypeEnum,transLogInfoDB.getBizSerial(), transLogInfoDB.getRealChannel());

                userPayCallBackReponse.initCallBackSuccess(null);
                return userPayCallBackReponse;
            }
        }

        userPayCallBackReponse.initCallBackFailed("业务处理失败");
        return userPayCallBackReponse;
    }

    @Override
    public UserPayCloseTradeResultBo closeTrade(TransLogInfo unknownTransLogInfo) {

        EntityTypeEnum entityTypeEnum = EntityTypeEnum.getByCode(unknownTransLogInfo.getEntityType());
        // 2.关单申请-渠道
        UserPayCloseTradeRequest userPayCloseTradeRequest = buildCloseTradeRequestParam(unknownTransLogInfo);
        UserPayCloseTradeResponse userPayCloseTradeResponse = userPayPayGwClient.userPayClose(userPayCloseTradeRequest);
        if (!TransResultStatus.SUCCESS.equals(userPayCloseTradeResponse.getTransResultStatusEnum())) {
            // 关单失败

            if (TransResultStatus.NOT_FOUND.equals(userPayCloseTradeResponse.getTransResultStatusEnum())) {
                // 关单时返回交易不存在

                UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(unknownTransLogInfo.getThirdPartyChannel()));
                if (thirdPartyChannelConfig != null
                        && UserPayConfig.ThirdPartyConfig.TRADE_CLOSE_NOT_FOUND_DETAIL_ACTION_FAILED.equals(thirdPartyChannelConfig.getTradeCloseNotFoundDetailAction())) {
                    // 同步更新 hb 交易信息为失败状态

                    userPayCloseTradeResponse.setThirdPartyMessage(TRADE_CLOSE_NOT_FOUND_FAILED_MESSAGE_PRE + userPayCloseTradeResponse.getThirdPartyMessage());
                    if (hbTradeInfoClose(userPayCloseTradeResponse, unknownTransLogInfo,entityTypeEnum) > 0) {
                        // 关单成功
                        // sdk 类支付交易发送扣款结果消息
                        sendSdkUserPayMessage(entityTypeEnum, unknownTransLogInfo.getBizSerial(), unknownTransLogInfo.getRealChannel());
                        return UserPayCloseTradeResultBo.buildCloseTradeSuccessResult(userPayCloseTradeResponse.getThirdPartyCode(), userPayCloseTradeResponse.getThirdPartyMessage());
                    }
                }
            }
            return UserPayCloseTradeResultBo.buildCloseTradeFailedResult(BizResponseCodeEnum.PAY_CHANNEL_CLOSE_TRADE_FAILED.getCode(), BizResponseCodeEnum.PAY_CHANNEL_CLOSE_TRADE_FAILED.getMessage(), userPayCloseTradeResponse.getThirdPartyCode(), userPayCloseTradeResponse.getThirdPartyMessage());
        }

        // 3.交易结果查询-渠道
        UserPayQueryBo userPayQueryBo = UserPayQueryBo.builder()
                .bizSerial(unknownTransLogInfo.getBizSerial())
                .thirdPartyChannel(ThirdPartyChannel.valueOf(unknownTransLogInfo.getThirdPartyChannel()))
                .realChannel(unknownTransLogInfo.getRealChannel())
                .transInfoBo(TransInfoBo.builder().entityTypeEnum(entityTypeEnum).build())
                .build();
        UserPayQueryResultBo userPayQueryResultBo;
        if (ThirdPartyChannel.ALIPAY.equals(userPayQueryBo.getThirdPartyChannel().getChannelCode())) {
            userPayQueryResultBo = resultQuery(userPayQueryBo);
        } else {
            userPayQueryResultBo = resultQueryV2(userPayQueryBo);
        }

        if (!PayUtils.isFinalStatus(userPayQueryResultBo.getTransResultStatusEnum())) {
            // 交易查询结果非终态，关单失败
            return UserPayCloseTradeResultBo.buildCloseTradeFailedResult(BizResponseCodeEnum.PAY_CHANNEL_TRADE_RESULT_NOT_FINAL.getCode(), BizResponseCodeEnum.PAY_CHANNEL_TRADE_RESULT_NOT_FINAL.getMessage(), userPayCloseTradeResponse.getThirdPartyCode(), userPayCloseTradeResponse.getThirdPartyMessage());
        }

        // 4.更新交易结果
        // userPayQueryResultBo --> updatePaymentTransInfo
        PaymentTransInfo record = new PaymentTransInfo();
        record.setThirdPartyChannel(userPayQueryResultBo.getThirdPartyChannel().name());
        record.userPayQueryResultBo2This(userPayQueryResultBo, null);
        // update
        if (paymentTransService.updateUnknownTradeBizSerialTransTypeChannel(TransType.USER_PAY, userPayQueryResultBo.getThirdPartyChannel(), unknownTransLogInfo.getBizSerial(), record) <= 0) {
            // payment_trans 更新失败，关单失败
            return UserPayCloseTradeResultBo.buildCloseTradeFailedResult(BizResponseCodeEnum.UPDATE_DATA_FAILED.getCode(), BizResponseCodeEnum.UPDATE_DATA_FAILED.getMessage(), userPayCloseTradeResponse.getThirdPartyCode(), userPayCloseTradeResponse.getThirdPartyMessage());
        }

        // sdk 类支付交易发送扣款结果消息
        sendSdkUserPayMessage(entityTypeEnum,unknownTransLogInfo.getBizSerial(), unknownTransLogInfo.getRealChannel());

        // 5.关单处理结果
        return UserPayCloseTradeResultBo.buildCloseTradeSuccessResult(userPayCloseTradeResponse.getThirdPartyCode(), userPayCloseTradeResponse.getThirdPartyMessage());
    }






    @Override
    public boolean userPayV2Switch(ThirdPartyChannel realChannel, String uid) {
        String grayValue = String.join("-", realChannel.name(), uid);
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.USER_PAY_NEW_BIZ_FLOW_REAL_CHANNEL_UID, grayValue)) {
            // 代收新流程中 申请，查询使用新逻辑

            return true;
        }
        return false;
    }

    @Override
    public LedgerAccountOut ledgerAccountAsync(LedgerAccountInput ledgerAccountInput) {
        // 1.查询代收主交易
        LedgerAccountOut ledgerAccountOut = new LedgerAccountOut();
        TransLogInfo userPayTransLogInfoDB = mulEntityDataShardingTableService.getByBizSerialRealChannelTransType(ledgerAccountInput.getEntityTypeEnum(), ledgerAccountInput.getUserPayBizSerial(), ledgerAccountInput.getUserPayRealChannel(), TransType.USER_PAY);
        if (Objects.isNull(userPayTransLogInfoDB) ||
                !TransResultStatus.SUCCESS.equals(userPayTransLogInfoDB.getResult())) {
            ledgerAccountOut.setLedgerResult(TransResultStatus.FAILED);
            ledgerAccountOut.setLedgerResultDesc("成功状态的代收交易不存在");
            return ledgerAccountOut;
        }
        // 代收交易流水号
        String userPayTransSerial = userPayTransLogInfoDB.getTransSerial();
        ledgerAccountOut.setUserPayTransSerial(userPayTransSerial);

        // 2.幂等
        List<TransShareLogInfo> transShareLogInfoDBList = mulEntityDataShardingTableService.listTransSerial(ledgerAccountInput.getEntityTypeEnum(), userPayTransLogInfoDB.getTransSerial(), null, TransResultStatus.UNKNOWN);
        if (!CollectionUtil.isEmpty(transShareLogInfoDBList)) {
            ledgerAccountOut.setLedgerResult(TransResultStatus.UNKNOWN);
            ledgerAccountOut.setLedgerResultDesc("存在处理中分账交易");
            return ledgerAccountOut;
        }

        // 3.新增分账记录
        // 分账流水号
        String ledgerAccountMerchSerial = getShareInfoMerchSerial(userPayTransLogInfoDB);
        if (insertTransShareLog(ledgerAccountInput.getEntityTypeEnum(), ledgerAccountInput.getShareInfoList(), userPayTransLogInfoDB, ledgerAccountMerchSerial) <= 0) {
            // 分账失败
            ledgerAccountOut.setLedgerResult(TransResultStatus.FAILED);
            ledgerAccountOut.setLedgerResultDesc("DB分账新增失败");
            return ledgerAccountOut;
        }

        // 4.分账申请
        UserPayLedgerAccountPayGwResponse userPayLedgerAccountPayGwResponse = doLedgerAccount(ledgerAccountInput.getShareInfoList(), userPayTransLogInfoDB, ledgerAccountMerchSerial);

        // 5.更新分账同步响应信息
        updateLedgerAccountApplyResponse2DB(ledgerAccountInput.getEntityTypeEnum(), userPayLedgerAccountPayGwResponse, userPayTransSerial, ledgerAccountMerchSerial);

        // 6.构建结果
        ledgerAccountOut = assembleLedgerAccountOut(userPayLedgerAccountPayGwResponse, userPayTransSerial, ledgerAccountMerchSerial);
        return ledgerAccountOut;
    }

    @Override
    public LedgerAccountResultQueryOut ledgerAccountResultQuery(LedgerAccountResultQueryInput ledgerAccountResultQueryInput) {
        // DB中状态
        String userPayTransSerial = ledgerAccountResultQueryInput.getUserPayTransSerial();
        String ledgerMerchSerial = ledgerAccountResultQueryInput.getLedgerMerchSerial();
        List<TransShareLogInfo> transShareLogInfoDBList = mulEntityDataShardingTableService.listTransSerial(ledgerAccountResultQueryInput.getEntityTypeEnum(), userPayTransSerial, ledgerMerchSerial, null);
        if (CollectionUtil.isEmpty(transShareLogInfoDBList)) {
            LedgerAccountResultQueryOut ledgerAccountResultQueryOut = LedgerAccountResultQueryOut.builder()
                    .ledgerResult(TransResultStatus.FAILED)
                    .ledgerResultDesc("DB无分账记录")
                    .build();
            return ledgerAccountResultQueryOut;
        }
        // 未终态
        List<TransShareLogInfo> unknownTransShareLogInfoList = transShareLogInfoDBList.stream()
                .filter(transShareLogInfo -> !PayUtils.isFinalStatus(TransResultStatus.valueOf(transShareLogInfo.getShareStatus())))
                .collect(Collectors.toList());
        if (CollectionUtil.isEmpty(unknownTransShareLogInfoList)) {
            // 不需要查询
            LedgerAccountResultQueryOut ledgerAccountResultQueryOut = LedgerAccountResultQueryOut.builder()
                    .ledgerResult(TransResultStatus.valueOf(transShareLogInfoDBList.get(0).getShareStatus()))
                    .ledgerResultDesc("DB分账交易已终态")
                    .build();
            return ledgerAccountResultQueryOut;
        }

        // 2.结算结果查询
        UserPayLedgerAccountResultQueryPayGwResponse userPayLedgerAccountResultQueryPayGwResponse = doLedgerAccountResultQuery(transShareLogInfoDBList, ledgerAccountResultQueryInput.getThirdPartyChannel(), ledgerAccountResultQueryInput.getThirdPartyRealChannel());

        if (!PayUtils.isFinalStatus(userPayLedgerAccountResultQueryPayGwResponse.getTransResultStatusEnum())) {
            LedgerAccountResultQueryOut ledgerAccountResultQueryOut = LedgerAccountResultQueryOut.builder()
                    .ledgerResult(TransResultStatus.UNKNOWN)
                    .build();
            return ledgerAccountResultQueryOut;
        }

        // 终态终态
        TransShareLogInfo record = new TransShareLogInfo();
        record.setShareStatus(userPayLedgerAccountResultQueryPayGwResponse.getTransResultStatusEnum().name());
        if (mulEntityDataShardingTableService.updateTransSerialMerchSerial(ledgerAccountResultQueryInput.getEntityTypeEnum(), record, userPayTransSerial, ledgerMerchSerial) <= 0) {
            LedgerAccountResultQueryOut ledgerAccountResultQueryOut = LedgerAccountResultQueryOut.builder()
                    .ledgerResult(TransResultStatus.UNKNOWN)
                    .ledgerResultDesc("DB分账记录更新失败")
                    .build();
            return ledgerAccountResultQueryOut;
        }

        // 6.构建结果
        LedgerAccountResultQueryOut ledgerAccountResultQueryOut = LedgerAccountResultQueryOut.builder()
                .ledgerResult(userPayLedgerAccountResultQueryPayGwResponse.getTransResultStatusEnum())
                .build();
        return ledgerAccountResultQueryOut;
    }

    @Override
    public UserPayCollectionAccountWithdrawOutput userPayCollectionAccountWithdraw(UserPayCollectionAccountWithdrawInput userPayCollectionAccountWithdrawInput) {
        Date transDate = userPayCollectionAccountWithdrawInput.getTransDate();

        PayChannelEnum payChannelEnum = userPayCollectionAccountWithdrawInput.getPayChannelEnum();
        Args.notNull(payChannelEnum, "支付渠道");

        // 收款商户信息
        List<MerchantIdInfo> collectionMerchIdInfoList = getCollectionMerchIdInfo(payChannelEnum);
        if (CollectionUtils.isEmpty(collectionMerchIdInfoList)) {
            return null;
        }

        // 提现
        collectionMerchIdInfoWithdraw(collectionMerchIdInfoList, payChannelEnum, transDate);

        return null;
    }




    /**
     * 苏商账户提现
     * @param payChannelEnum 渠道
     * @param accountRoles 需要提现的账号角色
     */
    @Override
    public void smbAccountWithdraw(PayChannelEnum payChannelEnum, List<AccountRole> accountRoles) {
        List<AccountDo> accountDos = accountRepository.getForWithdraw(payChannelEnum,accountRoles);
        if(CollectionUtils.isEmpty(accountDos)){
            return;
        }
        //按照账户循环处理，先查询余额，余额大于0触发提现流程。
        accountDos.forEach(accountDo -> {

            BizCodeConfig smbBizCodeConfig = getSmbBizCodeConfig(accountDo.getAccountChannel());
            // 查询账户额度
            AccountBalanceResponse channelBalance = queryChannelBalance(accountDo,smbBizCodeConfig.getMerchantId());

            if(channelBalance.getAvailableAmount() != null && channelBalance.getAvailableAmount() > 0){
                startApplyWithdraw(accountDo,channelBalance.getAvailableAmount(),smbBizCodeConfig.getMerchantId());
            }
        });

    }

    /**
     * 发起提现
     * @param accountDo 账户信息
     * @param withdrawAmount 提现金额
     * @param merchantId 渠道商户号
     */
    private void startApplyWithdraw(AccountDo accountDo, Long withdrawAmount,String merchantId) {
        AccountDetailDo accountDetailDo = accountDetailRepository.getByAccountId(accountDo.getAccountId());
        WithdrawApplyInput withdrawApplyInput = buildWithdrawApplyInput(accountDo, withdrawAmount, merchantId, accountDetailDo);
        // 发起提现
        withdrawService.apply(withdrawApplyInput);
    }

    /**
     * 构建提现请求参数
     *
     * @param accountDo       账户信息
     * @param withdrawAmount  提现金额单位：分
     * @param merchantId      商户号
     * @param accountDetailDo 账户明细信息
     * @return 提现请求
     */
    private WithdrawApplyInput buildWithdrawApplyInput(AccountDo accountDo, Long withdrawAmount, String merchantId, AccountDetailDo accountDetailDo) {
        WithdrawApplyInput withdrawApplyInput = new WithdrawApplyInput();
        // 交易信息
        WithdrawTransInfo withdrawTransInfo = WithdrawTransInfo.builder()
                .amount(withdrawAmount)
                .bizSerial(UUID.randomUUID().toString())
                .transDate(DateUtil.getNow())
                .transactionChannelSource("payment-job")
                .build();
        withdrawApplyInput.setWithdrawTransInfo(withdrawTransInfo);

        // 渠道信息
        WithdrawChannelInfo withdrawChannelInfo = WithdrawChannelInfo.builder()
                .merchId(merchantId)
                .thirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()))
                .channelMemberNo(accountDo.getChannelMemberNo())
                .channelAccountNo(accountDo.getChannelAccountNo())
                .build();
        withdrawApplyInput.setWithdrawChannelInfo(withdrawChannelInfo);

        // 收款信息
        WithdrawPayeeInfo withdrawPayeeInfo = WithdrawPayeeInfo.builder()
                .payeeCardNo(accountDetailDo.getCorporateAccountCardNo())
                .payeeName(accountDetailDo.getCorporateAccountName())
                .payeeBankName(accountDetailDo.getBankName())
                .bankBranchCode(accountDetailDo.getBankBranchCode())
                .build();
        withdrawApplyInput.setWithdrawPayeeInfo(withdrawPayeeInfo);

        return withdrawApplyInput;
    }

    /**
     * 查询渠道余额信息
     * @param accountDo 账户信息
     * @return 余额信息
     */
    public AccountBalanceResponse queryChannelBalance(AccountDo accountDo,String merchantId){
        //发起余额查询
        AccountBalanceRequest accountBalanceRequest = new AccountBalanceRequest();

        accountBalanceRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(accountDo.getAccountChannel().name()));
        accountBalanceRequest.setOutBizSerial(BizSerialUtil.buildSmbSerial(merchantId));
        accountBalanceRequest.setMerchantId(merchantId);

        accountBalanceRequest.setChannelAccountNo(accountDo.getChannelAccountNo());
        accountBalanceRequest.setChannelMemberNo(accountDo.getChannelMemberNo());
        return accountManagePayGwClient.queryAccountBalance(accountBalanceRequest);
    }

    /**
     * 获取苏商bizCode配置
     * @param payChannel 渠道
     * @return bizCode配置
     */
    public BizCodeConfig getSmbBizCodeConfig(PayChannelEnum payChannel) {
        Optional<BizCodeConfig> bizCodeConfigOptional = bizCodeRepository.getOne(SMB_BIZ_CODE, payChannel, BizTypeEnum.MERCH_PAY, true);
        if(bizCodeConfigOptional.isPresent()){
            return bizCodeConfigOptional.get();
        }
        throw PayExceptionUtils.newServerException(ErrorRspCodeEnum.BIZCODE_NOT_FUND_DOCKER);
    }

    /**
     * 结果回调单边处理
     * trans_log 失败，支付渠道回调成功
     *
     * @param userPayCallBackRequest
     * @param transLogInfo
     */
    private void callBackResultDiffHandle(UserPayCallBackRequest userPayCallBackRequest, TransLogInfo transLogInfo) {
        ThirdPartyChannel thirdPartyChannel = userPayCallBackRequest.getThirdPartyChannel();
        UserPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfigV2().getThirdPartyChannelConfig(thirdPartyChannel);
        if (!thirdPartyChannelConfig.isCallBackResultDiffHandleSwitch()) {
            log.warn("callBackResultDiff payChannel={}, merchSerial={}", userPayCallBackRequest.getThirdPartyChannel().name(), userPayCallBackRequest.getThirdPartyMerchSerial());
            return;
        }

        // 1.组装代收差异处理请求参数
        ReconDiffDetailBo reconDiffDetailBo = ReconDiffDetailBo.builder()
                .merchSerial(userPayCallBackRequest.getThirdPartyMerchSerial())
                .channelAmount(Long.valueOf(transLogInfo.getAmount()))
                .channelStatus(userPayCallBackRequest.getThirdPartyResult())
                .thirdPartyChannel(thirdPartyChannel)
                .diffReason("还呗单边，交易结果回调差异处理")
                .build();
        ReconDiffDealInput reconDiffDealInput = ReconDiffDealInput.builder()
                .reconDiffDetailBoList(Lists.newArrayList(reconDiffDetailBo))
                .transType(TransType.USER_PAY)
                .entityTypeEnum(userPayCallBackRequest.getEntityTypeEnum())
                .build();

        // 2.代收交易状态修复
        ReconDiffHandlePlanEnum reconDiffHandleUDPEnum = ReconDiffHandlePlanEnum.USER_PAY_UDP_DB;
        IReconDiffDealService reconDiffDealUDPService = reconDiffHandleFactory.getReconDiffDealService(reconDiffHandleUDPEnum);
        reconDiffDealUDPService.diffRepair(reconDiffDealInput);

        // 3.代收单边退款
        ReconDiffHandlePlanEnum reconDiffHandleRefundEnum = ReconDiffHandlePlanEnum.USER_PAY_REFUND;
        IReconDiffDealService reconDiffDealRefundService = reconDiffHandleFactory.getReconDiffDealService(reconDiffHandleRefundEnum);
        reconDiffDealRefundService.diffRepair(reconDiffDealInput);
    }

    private GetUserPayToolInfoOutput assembleGetUserPayToolInfoOutput(GetUserPayToolInfoInput getUserPayToolInfoInput, BizflowResp bizflowResp) {
        UserPayChannelRouterContext userPayChannelRouterContext = JSONObject.parseObject(JSONObject.toJSONString(bizflowResp.getRequestParam()), UserPayChannelRouterContext.class);
        PayRouterResultBo payRouterResultFullParam = userPayChannelRouterContext.getPayRouterResultFullParam();
        // 策略输出渠道列表为空
        if (Objects.isNull(payRouterResultFullParam)
                || MapUtils.isEmpty(payRouterResultFullParam.getChannelCostInfoLinkedMap())) {
            // 可用渠道列表为空
            return GetUserPayToolInfoOutput.builder()
                    .payChannelInfoList(null)
                    .build();
        }

        // 无协议签约成功记录
        String uid = getUserPayToolInfoInput.getUid();
        String cardNo = getUserPayToolInfoInput.getCardNo();
        QuerySignContractInfoInput querySignContractInfoInput = QuerySignContractInfoInput.builder()
                .uid(uid)
                .cardNo(cardNo)
                .transResultStatusEnum(TransResultStatus.SUCCESS)
                .build();
        List<SignContractInfoOutput> signContractInfoOutputList = signContractService.list(querySignContractInfoInput);
        if (CollectionUtils.isEmpty(signContractInfoOutputList)) {
            // 无成功签约记录
            return GetUserPayToolInfoOutput.builder()
                    .payChannelInfoList(null)
                    .build();
        }

        // 构建代收工具渠道信息
        LinkedHashMap<String, BigDecimal> channelCostInfoMap = payRouterResultFullParam.getChannelCostInfoLinkedMap();
        List<GetUserPayToolInfoOutput.PayChannelInfo> payChannelInfoList = null;
        // 渠道优先级，序号越小优先级越高
        int orderNum = 0;
        for (Map.Entry<String, BigDecimal> channelCostInfo : channelCostInfoMap.entrySet()) {
            String thirdPartyChannelName = channelCostInfo.getKey();
            if (!EnumUtils.isValidEnum(ThirdPartyChannel.class, thirdPartyChannelName)) {
                continue;
            }

            ThirdPartyChannel thirdPartyChannel = EnumUtils.getEnumIgnoreCase(ThirdPartyChannel.class, thirdPartyChannelName);
            Optional<SignContractInfoOutput> signContractInfoOutputOpt = signContractInfoOutputList.stream().filter(signContractInfoOutput -> thirdPartyChannel.equals(signContractInfoOutput.getThirdPartyChannelEnum())).findFirst();
            if (!signContractInfoOutputOpt.isPresent()
                    || StringUtils.isBlank(signContractInfoOutputOpt.get().getContractNo())) {
                // 协议签约记录不存在 或 协议号不存在
                continue;
            }

            GetUserPayToolInfoOutput.PayChannelInfo payChannelInfo = signContractInfoOutput2PayChannelInfo(signContractInfoOutputOpt.get(), orderNum, channelCostInfo.getValue());

            if (CollectionUtils.isEmpty(payChannelInfoList)) {
                payChannelInfoList = Lists.newArrayList();
            }

            payChannelInfoList.add(payChannelInfo);
            orderNum++;
        }

        GetUserPayToolInfoOutput getUserPayToolInfoOutput = GetUserPayToolInfoOutput.builder()
                .payChannelInfoList(payChannelInfoList)
                .build();
        return getUserPayToolInfoOutput;
    }

    private GetUserPayToolInfoOutput.PayChannelInfo signContractInfoOutput2PayChannelInfo(SignContractInfoOutput signContractInfoOutputDB, int orderNum, BigDecimal channelCostFee) {
        GetUserPayToolInfoOutput.PayChannelInfo payChannelInfo = new GetUserPayToolInfoOutput.PayChannelInfo();

        // 协议签约信息
        GetUserPayToolInfoOutput.SignContractInfo signContractInfo = new GetUserPayToolInfoOutput.SignContractInfo();
        signContractInfo.setContractNo(signContractInfoOutputDB.getContractNo());
        signContractInfo.setSignContractAt(signContractInfoOutputDB.getFinishAt());
        payChannelInfo.setSignContractInfo(signContractInfo);

        // 协议签约时四要素信息
        GetUserPayToolInfoOutput.UserInfo userInfo = new GetUserPayToolInfoOutput.UserInfo();
        userInfo.setName(signContractInfoOutputDB.getName());
        userInfo.setMobile(signContractInfoOutputDB.getMobile());
        userInfo.setCertificateNo(signContractInfoOutputDB.getCertificateNo());
        userInfo.setCertificateType(signContractInfoOutputDB.getCertificateType());
        payChannelInfo.setUserInfo(userInfo);

        payChannelInfo.setOrderNum(orderNum);
        ThirdPartyChannel thirdPartyChannelEnum = signContractInfoOutputDB.getThirdPartyChannelEnum();
        payChannelInfo.setPayChannelCode(cn.caijiajia.payment.common.constant.ThirdPartyChannel.valueOf(thirdPartyChannelEnum.name()));
        BigDecimal channelCostFeeBigDecimal = Objects.isNull(channelCostFee) ? new BigDecimal("0") : channelCostFee;
        payChannelInfo.setFee(channelCostFeeBigDecimal.multiply(new BigDecimal(100)).intValue());

        payChannelInfo.setMerchId(signContractInfoOutputDB.getMerchId());

        return payChannelInfo;
    }

    private void collectionMerchIdInfoWithdraw(List<MerchantIdInfo> collectionMerchIdInfoList, PayChannelEnum payChannelEnum, Date transDate) {

        collectionMerchIdInfoList.forEach(merchantIdInfo -> {
            // 交易日余额
            Long accountBalance = queryCollectionAccountBalance(payChannelEnum, merchantIdInfo, transDate);

            if (!Objects.isNull(accountBalance)
                    && accountBalance > 0L) {
                String merchantId = merchantIdInfo.getMerchantId();
                ThirdPartyChannel thirdPartyChannel = ThirdPartyChannel.valueOf(payChannelEnum.name());
                List<PaymentTransInfo> hisWithdrawPaymentTransInfoList = paymentTransRepository.listUidTransTypeChannelMerchDayNoEqFailedDesc(merchantId, TransType.WITHDRAW, thirdPartyChannel, transDate, Arrays.asList(TransResultStatus.FAILED, TransResultStatus.ABORTED));
                if (CollectionUtils.isEmpty(hisWithdrawPaymentTransInfoList)) {
                    // 交易日无提现记录,发起提现
                    WithdrawApplyInput withdrawApplyInput = new WithdrawApplyInput();
                    WithdrawTransInfo withdrawTransInfo = WithdrawTransInfo.builder()
                            .amount(accountBalance)
                            .bizSerial(UUID.randomUUID().toString())
                            .transDate(transDate)
                            .transactionChannelSource("payment-job")
                            .build();
                    withdrawApplyInput.setWithdrawTransInfo(withdrawTransInfo);

                    WithdrawChannelInfo withdrawChannelInfo = WithdrawChannelInfo.builder()
                            .merchId(merchantId)
                            .thirdPartyChannel(thirdPartyChannel)
                            .build();
                    withdrawApplyInput.setWithdrawChannelInfo(withdrawChannelInfo);

                    String extend = merchantIdInfo.getExtend();
                    MerchantIdExtendInfo merchantIdExtendInfo = JSONObject.parseObject(extend, MerchantIdExtendInfo.class);
                    WithdrawPayeeInfo withdrawPayeeInfo = WithdrawPayeeInfo.builder()
                            .payeeCardNo(merchantIdExtendInfo.getSettleBankAccount())
                            .build();
                    withdrawApplyInput.setWithdrawPayeeInfo(withdrawPayeeInfo);
                    WithdrawApplyOutput withdrawApplyOutput = withdrawService.apply(withdrawApplyInput);
                }
            }

        });
    }

    private List<MerchantIdInfo> getCollectionMerchIdInfo(PayChannelEnum payChannelEnum) {
        List<MerchantIdInfo> collectionMerchIdInfo = null;
        List<MerchantIdInfo> merchantIdInfoList = merchantIdRepository.getByPayChannel(payChannelEnum);
        if (CollectionUtils.isEmpty(merchantIdInfoList)) {
            return collectionMerchIdInfo;
        }

        collectionMerchIdInfo = merchantIdInfoList.stream()
                .filter(merchantIdInfo -> {
                    String merchantSubject = merchantIdInfo.getMerchantSubject();
                    if (StringUtils.isBlank(merchantSubject)
                            || "partner".equals(merchantSubject)) {
                        // 主体非合作方
                        return false;
                    }

                    String extend = merchantIdInfo.getExtend();
                    if (StringUtils.isBlank(extend)) {
                        return false;
                    }

                    MerchantIdExtendInfo merchantIdExtendInfo = JSONObject.parseObject(extend, MerchantIdExtendInfo.class);
                    List<String> payCapacityList = merchantIdExtendInfo.getPayCapacityList();
                    if (CollectionUtils.isEmpty(payCapacityList)) {
                        return false;
                    }

                    List<String> collectionPayCapacityEnumList = Arrays.asList("USER_PAY", "USER_PAY_LEDGER", "USER_PAY_RECEIVE_LEDGER");
                    if (!CollectionUtils.containsAny(payCapacityList, collectionPayCapacityEnumList)) {
                        // 支付能力不包含 代收、代收分账及接收分账
                        return false;
                    }

                    String settleBankAccount = merchantIdExtendInfo.getSettleBankAccount();
                    if (StringUtils.isBlank(settleBankAccount)) {
                        // 结算账号未配置
                        return false;
                    }

                    // 灰度内商户号
                    String merchantId = merchantIdInfo.getMerchantId();
                    String payChannelMerchId = StringUtils.join(payChannelEnum.name(), "-", merchantId);
                    if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.USER_PAY_COLLECTION_WITHDRAW_CHANNEL_MERCHID, payChannelMerchId)) {
                        return true;
                    }
                    return false;
                })
                .collect(Collectors.toList());
        return collectionMerchIdInfo;
    }

    private Long queryCollectionAccountBalance(PayChannelEnum payChannelEnum, MerchantIdInfo merchantIdInfo, Date transDate) {
        String merchantId = merchantIdInfo.getMerchantId();
        QueryAccountBalanceInfoPayGwRequest queryAccountBalanceInfoPayGwRequest = new QueryAccountBalanceInfoPayGwRequest();
        QueryAccountBalanceInfoPayGwRequest.MerchInfo merchInfo = new QueryAccountBalanceInfoPayGwRequest.MerchInfo();
        merchInfo.setMerchId(merchantId);
        merchInfo.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));
        QueryAccountBalanceInfoPayGwRequest.TransInfo transInfo = new QueryAccountBalanceInfoPayGwRequest.TransInfo();
        transInfo.setStartDate(transDate);
        transInfo.setEndDate(transDate);
        transInfo.setTransType(TransType.WITHDRAW);
        QueryAccountBalanceInfoPayGwRequest.ThirdChannelForm thirdChannelForm = new QueryAccountBalanceInfoPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setTransInfo(transInfo);
        thirdChannelForm.setMerchInfo(merchInfo);
        queryAccountBalanceInfoPayGwRequest.setThirdChannelForm(thirdChannelForm);

        AccountInfoDo accountInfoDo = new AccountInfoDo();
        accountInfoDo.setAccountNo(merchantId);
        accountInfoDo.setAccountType(AccountTypeV2Enum.PAY_CHANNEL);
        accountInfoDo.setBankType(payChannelEnum.name());
        GetDataSourceInfoInput getDataSourceInfoInput = GetDataSourceInfoInput.builder()
                .accountInfoDo(accountInfoDo)
                .taskTypeEnum(TaskTypeEnum.ACCOUNT_BALANCE_INFO_SYNC)
                .transDate(transDate)
                .build();
        GetDataSourceInfoOutput dataSourceInfoOutput = accountDataService.getDataSourceInfo(getDataSourceInfoInput);
        AccountDataSyncConfig.DataSourceConfig dataSourceConfig = dataSourceInfoOutput.getDataSourceConfig();
        AccountDataSyncConfig.PayGWDataSourceConfig paygwConfig = dataSourceConfig.getPaygwConfig();
        String paygwAppId = paygwConfig.getAppId();
        String paygwInterfaceId = paygwConfig.getInterfaceId();
        queryAccountBalanceInfoPayGwRequest.setAppId(paygwAppId);
        queryAccountBalanceInfoPayGwRequest.setInterfaceId(paygwInterfaceId);

        QueryAccountBalanceInfoPayGwResponse queryAccountElectronicBillInfoPayGwResponse = accountDataSyncPayGwClient.queryBalanceInfo(queryAccountBalanceInfoPayGwRequest);
        if (!TransResultStatus.SUCCESS.equals(queryAccountElectronicBillInfoPayGwResponse.getTransResultStatusEnum())) {
            return null;
        }

        List<QueryAccountBalanceInfoPayGwResponse.TransactionInfo> detailList = queryAccountElectronicBillInfoPayGwResponse.getDetailList();
        if (CollectionUtils.isEmpty(detailList)) {
            return null;
        }

        QueryAccountBalanceInfoPayGwResponse.TransactionInfo transactionInfo = detailList.get(0);
        return transactionInfo.getAccountBalance();
    }

    /**
     * 需要在渠道方进行订单预创建
     * true：需要，false：不需要
     *
     * @param preUserPayBo
     * @return
     */
    protected boolean needPreCreate4PayChannel(PreUserPayBo preUserPayBo) {
        return true;
    }

    /**
     * payment 交易状态
     *
     * @param bizSerial
     * @return
     */
    private UserPayTransDetailBo transDetail(String bizSerial) {
        EntityTypeEnum entityTypeEnum  = EntityTypeEnum.SH;
        PaymentTransInfo paymentTransInfo = paymentTransService.getByBizSerialTransType(bizSerial, TransType.USER_PAY);
        if (paymentTransInfo == null) {
            // 数禾库中无记录 查找小贷记录
            paymentTransInfo = paymentTransXdRepository.getByBizSerialTransType(bizSerial, TransType.USER_PAY);
            if (paymentTransInfo == null) {
                // 无对应记录
                UserPayTransDetailBo.PayChannelTransDetail payChannelTransDetail = new UserPayTransDetailBo.PayChannelTransDetail();
                payChannelTransDetail.setTransResultStatusEnum(TransResultStatus.NOT_FOUND);

                return UserPayTransDetailBo.builder()
                        .transResultStatusEnum(TransResultStatus.NOT_FOUND)
                        .payChannelTransDetail(payChannelTransDetail)
                        .build();
            }
            entityTypeEnum =  EntityTypeEnum.XD;
        }

        UserPayTransDetailBo.PayChannelTransDetail payChannelTransDetail = new UserPayTransDetailBo.PayChannelTransDetail();
        payChannelTransDetail.setTransResultStatusEnum(TransResultStatus.valueOf(paymentTransInfo.getResult()));
        payChannelTransDetail.setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        payChannelTransDetail.setPayChannelEnum(ThirdPartyChannel.valueOf(paymentTransInfo.getThirdPartyChannel()));

        return UserPayTransDetailBo.builder()
                .code(String.valueOf(paymentTransInfo.getHbCode()))
                .message(paymentTransInfo.getThirdPartyMessage())
                .transResultStatusEnum(TransResultStatus.valueOf(paymentTransInfo.getResult()))
                .payChannelTransDetail(payChannelTransDetail)
                .entityTypeEnum(entityTypeEnum)
                .build();
    }

    /**
     * 同步支付渠道交易状态
     *
     * @param bizSerial
     * @param thirdPartyChannel
     * @return
     */
    private UserPayTransDetailBo.PayChannelTransDetail payChannelTransDetail(String bizSerial, ThirdPartyChannel thirdPartyChannel, EntityTypeEnum entityTypeEnum) {
        // 1.查表
        UserPayTransDetailBo.PayChannelTransDetail payChannelTransDetail = new UserPayTransDetailBo.PayChannelTransDetail();

        TransLogInfo transLogInfo = mulEntityDataShardingTableService.getByBizSerialChannelTransType(entityTypeEnum, bizSerial, thirdPartyChannel, TransType.USER_PAY);
        if (transLogInfo == null
                || !TransResultStatus.UNKNOWN.equals(transLogInfo.getResult())) {
            // not found || !Unknown

            payChannelTransDetail.setTransResultStatusEnum(transLogInfo.getResult());
            payChannelTransDetail.setMerchSerial(transLogInfo.getMerchSerial());
            payChannelTransDetail.setPayChannelEnum(thirdPartyChannel);
            return payChannelTransDetail;
        }

        // 2.从渠道方同步交易结果
        // 查询参数组装
        UserPayQueryPayGwRequest userPayQueryRequest = new UserPayQueryPayGwRequest();
        userPayQueryRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        userPayQueryRequest.setBizTypeEnumV2(BizTypeEnumV2.WITHHOLD_QUERY);
        UserPayQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new UserPayQueryPayGwRequest.ThirdChannelForm();
        userPayQueryRequest.setThirdChannelForm(thirdChannelForm);
        thirdChannelForm.setMerchSerial(transLogInfo.getMerchSerial());
        // todo-gzz: 后续改造为通过体系化取数方式
        thirdChannelForm.setThirdPartyAppId(payChannelConfigGather.safetyAliPayPropertyByMerchantId(transLogInfo.getMerchId()).getAppId());
        thirdChannelForm.setMerchId(transLogInfo.getMerchId());

        // 到渠道方查交易结果
        UserPayQueryPayGwResponse userPayQueryResponse = userPayPayGwClient.userPayQuery(userPayQueryRequest);

        if (userPayQueryResponse == null) {
            userPayQueryResponse = new UserPayQueryPayGwResponse();
            userPayQueryResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
        }

        payChannelTransDetail.setTransResultStatusEnum(userPayQueryResponse.getTransResultStatusEnum());
        payChannelTransDetail.setMerchSerial(transLogInfo.getMerchSerial());
        payChannelTransDetail.setPayChannelEnum(thirdPartyChannel);
        return payChannelTransDetail;
    }

    private TransLogInfo buildCloseResponse2TransLog(UserPayCloseTradeResponse userPayCloseTradeResponse, TransResultStatus transResultStatus) {
        TransLogInfo updateRecord = new TransLogInfo();
        updateRecord.setResult(transResultStatus);
        updateRecord.setMessage(userPayCloseTradeResponse.getThirdPartyMessage());

        try {
            updateRecord.setCode(Integer.valueOf(userPayCloseTradeResponse.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("userPayCloseTradeResponse respCode={} convert error", userPayCloseTradeResponse.getThirdPartyCode(), e);
        }

        return updateRecord;
    }

    private PaymentTransInfo buildCloseResponse2PaymentTrans(UserPayCloseTradeResponse userPayCloseTradeResponse, TransResultStatus transResultStatus) {
        PaymentTransInfo updateRecord = new PaymentTransInfo();

        updateRecord.setResult(transResultStatus.name());
        updateRecord.setThirdPartyCode(userPayCloseTradeResponse.getThirdPartyCode());
        updateRecord.setThirdPartyMessage(userPayCloseTradeResponse.getThirdPartyMessage());

        return updateRecord;
    }

    private TransLogInfo buildUpdateResponse2TransLog(UserPayQueryPayGwResponse userPayQueryResponse, JSONObject sourceExtend) {
        TransLogInfo updateRecord = new TransLogInfo();
        updateRecord.setResult(userPayQueryResponse.getTransResultStatusEnum());
        updateRecord.setThirdPartySerial(userPayQueryResponse.getThirdPartySerial());
        updateRecord.setMessage(userPayQueryResponse.getThirdPartyMessage());

        try {
            updateRecord.setCode(Integer.valueOf(userPayQueryResponse.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("userPayResultQuery respCode={} convert error", userPayQueryResponse.getThirdPartyCode(), e);
        }

        // 扩展信息
        if (userPayQueryResponse.getExtend() != null) {
            if (sourceExtend != null) {
                sourceExtend.putAll(userPayQueryResponse.getExtend());
                updateRecord.setExtend(sourceExtend);
            } else {
                JSONObject extend = updateRecord.fetchExtend();
                extend.putAll(userPayQueryResponse.getExtend());
                updateRecord.setExtend(sourceExtend);
            }
        }

        return updateRecord;
    }

    private TransLogInfo buildUserPayResultQueryPayGwResponse2TransLog(UserPayResultQueryPayGwResponse userPayQueryResponse, JSONObject sourceExtend) {
        TransLogInfo updateRecord = new TransLogInfo();
        updateRecord.setResult(userPayQueryResponse.getTransResultStatusEnum());
        updateRecord.setThirdPartySerial(userPayQueryResponse.getThirdPartySerial());
        updateRecord.setMessage(userPayQueryResponse.getThirdPartyMessage());

        try {
            updateRecord.setCode(Integer.valueOf(userPayQueryResponse.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("userPayResultQuery respCode={} convert error", userPayQueryResponse.getThirdPartyCode(), e);
        }

        Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(userPayQueryResponse.getTransResultStatusEnum(), userPayQueryResponse.getThirdPartyMessage(), null, null, null);
        updateRecord.setHbCode(hbCode);

        // 扩展信息
        if (userPayQueryResponse.getExtend() != null) {
            if (sourceExtend != null) {
                sourceExtend.putAll(userPayQueryResponse.getExtend());
                updateRecord.setExtend(sourceExtend);
            } else {
                JSONObject extend = updateRecord.fetchExtend();
                extend.putAll(userPayQueryResponse.getExtend());
                updateRecord.setExtend(sourceExtend);
            }
        }

        return updateRecord;
    }

    /**
     * 业务参数填充
     *
     * @param preUserPayBo
     */
    protected void fullParamPreUserPay(PreUserPayBo preUserPayBo) {
        // 分账信息填充
        transShareLogService.fullShareInfo4OneChannel(preUserPayBo.getMulShareInfoList(), preUserPayBo.getAmount(), preUserPayBo.getBizCode(), preUserPayBo.getThirdPartyChannel());
    }

    private UserPayQueryPayGwResponse queryResultFromPayChannel(TransLogInfo transLogInfo) {

        // 查询参数组装
        UserPayQueryPayGwRequest userPayQueryRequest = new UserPayQueryPayGwRequest();
        userPayQueryRequest.setThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        userPayQueryRequest.setBizTypeEnumV2(BizTypeEnumV2.WITHHOLD_QUERY);
        UserPayQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new UserPayQueryPayGwRequest.ThirdChannelForm();
        userPayQueryRequest.setThirdChannelForm(thirdChannelForm);
        thirdChannelForm.setMerchSerial(transLogInfo.getMerchSerial());
        thirdChannelForm.setThirdPartyAppId(payChannelConfigGather.safetyAliPayPropertyByMerchantId(transLogInfo.getMerchId()).getAppId());
        thirdChannelForm.setMerchId(transLogInfo.getMerchId());

        // 到渠道方查交易结果
        UserPayQueryPayGwResponse userPayQueryResponse = userPayPayGwClient.userPayQuery(userPayQueryRequest);

        // 刷新交易状态
        refreshUserPayQueryStatus(userPayQueryResponse, transLogInfo);

        return userPayQueryResponse;
    }

    private UserPayResultQueryPayGwResponse queryResultFromPayChannelV2(UserPayQueryBo userPayQueryBo, String uid) {

        // 查询参数组装
        UserPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getUserPayConfigV2().getPayGwConfig(userPayQueryBo.getThirdPartyChannel(), userPayQueryBo.getRealChannel(), UserPayRealChannelStepEnum.QUERY);

        // 灰度控制-网联在线协议支付接口切换京东协议支付
        Optional<UserPayConfigV2.PayGwConfig> optionalGrayscalePayGwConfig = paymentConfigs.getInterfaceSwitchGrayscaleConfig().getPayGwConfig(uid, userPayQueryBo.getRealChannel().name(), UserPayRealChannelStepEnum.QUERY.name());
        if (optionalGrayscalePayGwConfig.isPresent()) {
            payGwConfig = optionalGrayscalePayGwConfig.get();
        }

        UserPayResultQueryPayGwRequest userPayResultQueryPayGwRequest = UserPayResultQueryPayGwRequest.buildUserPayQueryBo2This(userPayQueryBo, payGwConfig.getAppId(), payGwConfig.getInterfaceId());

        // 扩展参数填充
        JSONObject extend = fullUserPayResultQueryPayGwRequestExtendParam(userPayQueryBo, userPayResultQueryPayGwRequest);
        userPayResultQueryPayGwRequest.getThirdChannelForm().setExtend(extend);

        UserPayResultQueryPayGwRequest.TransInfo transInfo = userPayResultQueryPayGwRequest.getThirdChannelForm().getTransInfo();

        // 全局唯一值，用于宝付请求参数。每次请求都不能相同
        transInfo.setTransSerialNo(querySerialNoV2());
        // 到渠道方查交易结果
        UserPayResultQueryPayGwResponse userPayResultQueryPayGwResponse = userPayPayGwClient.userPayQueryV2(userPayResultQueryPayGwRequest);

        return userPayResultQueryPayGwResponse;
    }

    /**
     * 关闭 hb 交易信息
     * payment交易信息更新为失败，更新 trans_log，trans_share_log，payment_trans
     *
     * @param userPayCloseTradeResponse
     * @param unknownTransLogInfo
     * @return
     */
    protected int hbTradeInfoClose(UserPayCloseTradeResponse userPayCloseTradeResponse, TransLogInfo unknownTransLogInfo,EntityTypeEnum entityTypeEnum) {
        // update trans_log
        userPayCloseTradeResponse.setThirdPartyMessage(TRADE_CLOSE_NOT_FOUND_FAILED_MESSAGE_PRE + userPayCloseTradeResponse.getThirdPartyMessage());
        TransLogInfo updateRecord = buildCloseResponse2TransLog(userPayCloseTradeResponse, TransResultStatus.FAILED);
        // primary key
        updateRecord.setTransSerial(unknownTransLogInfo.getTransSerial());
        if (transService.updateFinalResultByPrimaryKey(entityTypeEnum, updateRecord, true) > 0) {
            // update payment_trans
            PaymentTransInfo record = buildCloseResponse2PaymentTrans(userPayCloseTradeResponse, TransResultStatus.FAILED);
            record.setThirdPartyChannel(unknownTransLogInfo.getThirdPartyChannel());
            return  mulEntityDataShardingTableService.updateUnknownTradeBizSerialTransTypeChannel(entityTypeEnum,TransType.USER_PAY, ThirdPartyChannel.valueOf(unknownTransLogInfo.getThirdPartyChannel()), unknownTransLogInfo.getBizSerial(), record);
        }

        return 0;
    }

    /**
     * 关键业务参数校验
     *
     * @param preUserPayBo
     */
    protected void checkPreUserPayParam(PreUserPayBo preUserPayBo) {
        Args.notNull(preUserPayBo, "preUserPayBo");
        Args.notNull(preUserPayBo.getThirdPartyChannel(), "preUserPayBo.thirdPartyChannel");
    }

    /**
     * 交易幂等
     *
     * @param bizSerial
     */
    protected void transactionIdempotent(EntityTypeEnum entityTypeEnum, String bizSerial) {
        PaymentTransInfo paymentTransInfo = mulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, bizSerial, TransType.USER_PAY);

        if (!Objects.isNull(paymentTransInfo)) {
            throw new CjjClientException(ErrorResponseConstants.DUPLICATE_REQUEST_CODE, ErrorResponseConstants.DUPLICATE_REQUEST_MESSAGE);
        }
    }

    /**
     * 构建预申请交易结果 - 根据支付机构响应结果构建
     *
     * @return
     */
    protected PreUserPayResultBo buildPreUserPayResultFromPayChannel(PreUserPayPayGwResponse preUserPayApplyGateWayResponse, PreUserPayBo preUserPayBo) {
        throw new UnsupportedOperationException("UserPayServiceImpl 不支持此业务");
    }

    /**
     * 构建预申请交易结果 - 和支付机构无交互
     *
     * @param preUserPayBo
     * @return
     */
    protected PreUserPayResultBo buildPreUserPayResult(PreUserPayBo preUserPayBo) {
        throw new UnsupportedOperationException("UserPayServiceImpl 不支持此业务");
    }

    /**
     * 关键业务参数校验
     *
     * @param userPaySubmitReqBo
     */
    protected void checkRepParam(UserPaySubmitBo userPaySubmitReqBo) {
    }


    /**
     * 保存INIT 状态 UserPay 类型交易
     *
     * @param userPaySubmitBo
     */
    protected void saveApply(UserPaySubmitBo userPaySubmitBo) {
        // payment_trans order_no
        String paymentTransOrderNo = paymentSequenceService.getPaymentTransSerialNo();
        TransInfoBo transInfoBo = userPaySubmitBo.getTransInfo();
        transInfoBo.setPaymentTransOrderNoFullParam(paymentTransOrderNo);

        PaymentTransInfo paymentTransInfo = PaymentTransInfo.userPaySubmitBo2This(userPaySubmitBo);
        mulEntityDataShardingTableService.insert(transInfoBo.getEntityTypeEnum(), paymentTransInfo);

        // todo:兼容走老逻辑渠道,后续迁移完此逻辑可以下线
        userPaySubmitBo.getUserPayForm().setPaymentTransSerial(paymentTransOrderNo);
    }


    /**
     * 构建 UserPaySubmitRespBo
     *
     * @return
     */
    protected UserPaySubmitResultBo buildUserPaySubmitRespBo(PaymentTransInfo paymentTransInfo) {
        UserPaySubmitResultBo userPaySubmitResultBo = UserPaySubmitResultBo.buildPaymentTransInfo2This(paymentTransInfo);
        if (PayUtils.isUnknownStatus(userPaySubmitResultBo.getTransResultStatus())) {
            userPaySubmitResultBo.setTransResultStatus(TransResultStatus.UNKNOWN);
            userPaySubmitResultBo.setHbCode(PaymentConstants.USER_PAY_UNKNOWN_HB_CODE);
        }
        return userPaySubmitResultBo;
    }

    /**
     * 1.保存 INIT 状态 UserPay 交易类型的payment_trans 及 trans_log
     * 2.如果分账落分账交易记录
     * 3.同时落同步交易结果的event
     *
     * @param preUserPayBo
     */
    protected void preUserPayEvent(PreUserPayBo preUserPayBo) {
        // PreUserPayBo --> PaymentTransInfo
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        paymentTransInfo.preUserPayBo2PaymentTransInfo(preUserPayBo, paymentSequenceService.getPaymentTransSerialNo(), new Date());

        paymentTransService.preUserPayEvent(preUserPayBo.getEntityTypeEnum(), paymentTransInfo);
    }

    /**
     * 构建关单请求参数
     */
    private UserPayCloseTradeRequest buildCloseTradeRequestParam(TransLogInfo unknownTransLogInfo) {
        // 渠道请求参数组装
        UserPayCloseTradeRequest.ThirdChannelForm thirdChannelForm = new UserPayCloseTradeRequest.ThirdChannelForm();
        thirdChannelForm.setOriginMerchSerial(unknownTransLogInfo.getMerchSerial());
        String merchId = unknownTransLogInfo.getMerchId();
        thirdChannelForm.setMerchId(merchId);
        ThirdPartyChannel thirdPartyChannel = EnumUtils.getEnumIgnoreCase(ThirdPartyChannel.class, unknownTransLogInfo.getThirdPartyChannel());
        if (ThirdPartyChannel.ALIPAY.equals(thirdPartyChannel.getChannelCode())) {
            thirdChannelForm.setThirdPartyAppId(payChannelConfigGather.safetyAliPayPropertyByMerchantId(merchId).getAppId());
        }
        
        UserPayCloseTradeRequest userPayCloseTradeRequest = UserPayCloseTradeRequest.buildCloseTradeReuqest(ThirdPartyChannel.valueOf(unknownTransLogInfo.getThirdPartyChannel()), thirdChannelForm);

        return userPayCloseTradeRequest;
    }

    /**
     * 刷新代扣响应结果
     *
     * @param userPayQueryGateWayResponse
     * @param transLogInfo
     * @return
     */
    private void refreshUserPayQueryStatusV2(UserPayResultQueryPayGwResponse userPayQueryGateWayResponse, TransLogInfo transLogInfo) {
        // not found 处理
        if (TransResultStatus.NOT_FOUND.equals(userPayQueryGateWayResponse.getTransResultStatusEnum())) {
            refreshNotFoundStatusV2(userPayQueryGateWayResponse, transLogInfo);
            return;
        }

        // unknown 失败处理
        if (TransResultStatus.UNKNOWN.equals(userPayQueryGateWayResponse.getTransResultStatusEnum())) {
            refreshUnknownStatusV2(transLogInfo, userPayQueryGateWayResponse);
        }
    }

    /**
     * 刷新代扣响应结果
     *
     * @param userPayQueryGateWayResponse
     * @param transLogInfo
     * @return
     */
    private void refreshUserPayQueryStatus(UserPayQueryPayGwResponse userPayQueryGateWayResponse, TransLogInfo transLogInfo) {
        // not found 处理
        if (TransResultStatus.NOT_FOUND.equals(userPayQueryGateWayResponse.getTransResultStatusEnum())) {
            refreshNotFoundStatus(userPayQueryGateWayResponse, transLogInfo);
            return;
        }

        // unknown 失败处理
        if (TransResultStatus.UNKNOWN.equals(userPayQueryGateWayResponse.getTransResultStatusEnum())) {
            refreshUnknownStatus(transLogInfo, userPayQueryGateWayResponse);
        }
    }

    private void refreshUnknownStatus(TransLogInfo transLogInfo, UserPayQueryPayGwResponse userPayQueryGateWayResponse) {

        if (!TransResultStatus.UNKNOWN.equals(userPayQueryGateWayResponse.getTransResultStatusEnum())
                || !TransType.USER_PAY.equals(transLogInfo.getTransType())) {
            return;
        }

        // 渠道维度 unknown 置失败时间判断
        if (!retryUnknown4Channel(transLogInfo)) {
            // 渠道维度 unknown 置失败

            UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
            if (thirdPartyChannelConfig != null
                    && thirdPartyChannelConfig.isUnknownTimeOutCloseTradeSwitch()) {
                // 失败前关单，关单成功后根据重新查询
                UserPayCloseTradeRequest userPayCloseTradeRequest = buildCloseTradeRequestParam(transLogInfo);
                UserPayCloseTradeResponse userPayCloseTradeResponse = userPayPayGwClient.userPayClose(userPayCloseTradeRequest);
                if (!TransResultStatus.SUCCESS.equals(userPayCloseTradeResponse.getTransResultStatusEnum())) {
                    // 关单失败
                    log.warn("UserPay refreshUnknownStatus close trade failed bizSerial={}", transLogInfo.getBizSerial());
                    return;
                }

                // 查询参数组装
                UserPayQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new UserPayQueryPayGwRequest.ThirdChannelForm();
                thirdChannelForm.setMerchSerial(transLogInfo.getMerchSerial());
                thirdChannelForm.setThirdPartyAppId(payChannelConfigGather.safetyAliPayPropertyByMerchantId(transLogInfo.getMerchId()).getAppId());
                thirdChannelForm.setMerchId(transLogInfo.getMerchId());
                UserPayQueryPayGwRequest userPayQueryPayGwRequest = UserPayQueryPayGwRequest.buildUserPayQueryPayGwRequest(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()), thirdChannelForm);

                // 到渠道方查交易结果
                UserPayQueryPayGwResponse closeTradePayQueryGateWayResponse = userPayPayGwClient.userPayQuery(userPayQueryPayGwRequest);
                userPayQueryGateWayResponse.setTransResultStatusEnum(closeTradePayQueryGateWayResponse.getTransResultStatusEnum());
                userPayQueryGateWayResponse.setThirdPartyMessage(closeTradePayQueryGateWayResponse.getThirdPartyMessage());
                userPayQueryGateWayResponse.setThirdPartyCode(closeTradePayQueryGateWayResponse.getThirdPartyCode());
                return;
            }

            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.USERPAY_TIMEOUT_MESSAGE);
            userPayQueryGateWayResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.USERPAY_TIMEOUT_CODE));
            return;
        }

        // 渠道维度不置为失败再判断交易维度
        if (!retryUnknown4Trans(transLogInfo)) {
            // unknown 关闭
            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.USERPAY_TIMEOUT_MESSAGE);
            userPayQueryGateWayResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.USERPAY_TIMEOUT_CODE));
            return;
        }
    }

    private void refreshUnknownStatusV2(TransLogInfo transLogInfo, UserPayResultQueryPayGwResponse userPayQueryGateWayResponse) {

        if (!TransResultStatus.UNKNOWN.equals(userPayQueryGateWayResponse.getTransResultStatusEnum())
                || !TransType.USER_PAY.equals(transLogInfo.getTransType())) {
            return;
        }

        // 渠道维度 unknown 置失败时间判断
        if (!retryUnknown4ChannelV2(transLogInfo)) {
            // 渠道维度 unknown 置失败
            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.USERPAY_TIMEOUT_MESSAGE);
            userPayQueryGateWayResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.USERPAY_TIMEOUT_CODE));
            return;
        }

        // 渠道维度不置为失败再判断交易维度
        if (!retryUnknown4Trans(transLogInfo)) {
            // unknown 关闭
            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.USERPAY_TIMEOUT_MESSAGE);
            userPayQueryGateWayResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.USERPAY_TIMEOUT_CODE));
            return;
        }
    }

    /**
     * unknown 超时 by 渠道维度
     *
     * @param transLogInfo
     * @return
     */
    private boolean retryUnknown4Channel(TransLogInfo transLogInfo) {

        UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig == null
                || thirdPartyChannelConfig.getUnknownRetryTimeInterval() <= 0) {
            return true;
        }

        // 交易创建时间
        DateTime createdTime = new DateTime(transLogInfo.getCreatedAt());
        return createdTime.plusMinutes(thirdPartyChannelConfig.getUnknownRetryTimeInterval()).isAfterNow();
    }

    /**
     * unknown 超时 by 渠道维度
     *
     * @param transLogInfo
     * @return
     */
    private boolean retryUnknown4ChannelV2(TransLogInfo transLogInfo) {

        UserPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfigV2().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig == null
                || thirdPartyChannelConfig.getUnknownRetryTimeInterval() <= 0) {
            return true;
        }

        // 交易创建时间
        DateTime createdTime = new DateTime(transLogInfo.getCreatedAt());
        return createdTime.plusMinutes(thirdPartyChannelConfig.getUnknownRetryTimeInterval()).isAfterNow();
    }

    /**
     * unknown 超时，by 交易维度（所有渠道都适用）
     *
     * @param transLogInfo
     */
    private boolean retryUnknown4Trans(TransLogInfo transLogInfo) {
        // 交易关闭时间
        Integer transactionCloseTimeInterval = paymentConfigs.getUserPayConfig().getTransactionCloseTimeInterval();

        if (transactionCloseTimeInterval <= 0) {
            return true;
        }

        // 超配置时间的订单，直接置为失败
        // 交易请求时间
        DateTime createdTime = new DateTime(transLogInfo.getCreatedAt());
        return createdTime.plusHours(transactionCloseTimeInterval).isAfterNow();
    }

    /**
     * 处理 not found，by 渠道维度
     *
     * @param userPayQueryGateWayResponse
     * @param transLogInfo
     */
    private void refreshNotFoundStatus(UserPayQueryPayGwResponse userPayQueryGateWayResponse, TransLogInfo transLogInfo) {
        // not found
        if (retryNotFound(transLogInfo)) {
            //hold住一段时间
            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            if (StringUtil.isBlank(userPayQueryGateWayResponse.getThirdPartyMessage())) {
                userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.PROCESSING_MESSAGE);
            }
        } else {
            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            if (StringUtil.isBlank(userPayQueryGateWayResponse.getThirdPartyCode())) {
                userPayQueryGateWayResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.TRANS_FAILED_CODE));
            }
            if (StringUtil.isBlank(userPayQueryGateWayResponse.getThirdPartyMessage())) {
                userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.TRANS_FAILED_MESSAGE);
            }
        }
    }

    /**
     * 处理 not found，by 渠道维度
     *
     * @param userPayQueryGateWayResponse
     * @param transLogInfo
     */
    private void refreshNotFoundStatusV2(UserPayResultQueryPayGwResponse userPayQueryGateWayResponse, TransLogInfo transLogInfo) {
        // not found
        if (retryNotFoundV2(transLogInfo)) {
            //hold住一段时间
            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.UNKNOWN);
            if (StringUtil.isBlank(userPayQueryGateWayResponse.getThirdPartyMessage())) {
                userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.PROCESSING_MESSAGE);
            }
        } else {
            userPayQueryGateWayResponse.setTransResultStatusEnum(TransResultStatus.FAILED);
            if (StringUtil.isBlank(userPayQueryGateWayResponse.getThirdPartyCode())) {
                userPayQueryGateWayResponse.setThirdPartyCode(String.valueOf(ErrorResponseConstants.TRANS_FAILED_CODE));
            }
            if (StringUtil.isBlank(userPayQueryGateWayResponse.getThirdPartyMessage())) {
                userPayQueryGateWayResponse.setThirdPartyMessage(ErrorResponseConstants.TRANS_FAILED_MESSAGE);
            }
        }
    }

    /**
     * not found是否继续查询
     *
     * @param transLogInfo
     * @return
     */
    private boolean retryNotFound(TransLogInfo transLogInfo) {
        // 交易创建时间
        DateTime createdTime = new DateTime(transLogInfo.getCreatedAt());

        UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig == null
                || thirdPartyChannelConfig.getNotFoundRetryTimeInterval() <= 0) {
            return true;
        }

        return createdTime.plusMinutes(thirdPartyChannelConfig.getNotFoundRetryTimeInterval()).isAfterNow();
    }

    /**
     * not found是否继续查询
     *
     * @param transLogInfo
     * @return
     */
    private boolean retryNotFoundV2(TransLogInfo transLogInfo) {
        // 交易创建时间
        DateTime createdTime = new DateTime(transLogInfo.getCreatedAt());

        UserPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfigV2().getThirdPartyChannelConfig(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        if (thirdPartyChannelConfig == null
                || thirdPartyChannelConfig.getNotFoundRetryTimeInterval() <= 0) {
            return true;
        }

        return createdTime.plusMinutes(thirdPartyChannelConfig.getNotFoundRetryTimeInterval()).isAfterNow();
    }

    /**
     * 落 trans_log
     *
     * @param userPayChannelSubmitBo
     * @return
     */
    private TransLogInfo insertTransLog(EntityTypeEnum entityTypeEnum, UserPayChannelSubmitBo userPayChannelSubmitBo) {
        // 参数初始化
        TransLogInfo transLogInfo = initTransLogInfo(userPayChannelSubmitBo);

        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        TransInfoBo transInfoBo = userPayChannelSubmitBo.getTransInfo();
        try {
            // 扩展信息
            JSONObject extend = transLogInfo.fetchExtend();
            ThirdPartyChannel channel = channelInfoBo.getRealChannelFullParam();
            extend.put(ExtendKeyCode.REAL_CHANNEL, channel.name());
            Pair<String, Boolean> pair = queryMerchantId(transInfoBo.getBizCode(), channel);
            extend.put("optimize", pair.getRight());

            // 商户号
            transLogInfo.setMerchId(pair.getLeft());
            channelInfoBo.setMerchIdFullParam(pair.getLeft());
            // hb 传给支付公司的交易流水号
            String merchSerial = getMerchSerial(userPayChannelSubmitBo);
            transInfoBo.setMerchSerialFullParam(merchSerial);
            transInfoBo.setCreatedAt(transLogInfo.getCreatedAt());
            transInfoBo.setThirdPartyPayTime(transLogInfo.getThirdPartyPayTime());
            transLogInfo.setMerchSerial(merchSerial);

        } catch (CjjServerException cjjServerException) {
            transLogInfo.setCode(cjjServerException.getCode());
            transLogInfo.setMessage(cjjServerException.getMessage());
            Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.FAILED, transLogInfo.getMessage(), transLogInfo.getUid(), transLogInfo.getBizSerial(), null);
            transLogInfo.setHbCode(hbCode);
            transLogInfo.setResult(TransResultStatus.FAILED);
        } catch (Exception e) {
            // 参数构建失败
            transLogInfo.setCode(ErrorRspCodeEnum.BIZ_FLOW_USER_PAY_PARAM_ERROR.getCode());
            transLogInfo.setMessage(ErrorRspCodeEnum.BIZ_FLOW_USER_PAY_PARAM_ERROR.getMsg());
            Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(TransResultStatus.FAILED, transLogInfo.getMessage(), transLogInfo.getUid(), transLogInfo.getBizSerial(), null);
            transLogInfo.setHbCode(hbCode);
            transLogInfo.setResult(TransResultStatus.FAILED);
        }

        mulEntityDataShardingTableService.insertSelective(entityTypeEnum, transLogInfo);
        return transLogInfo;
    }

    /**
     * 初始化 unknown trans_log
     *
     * @param userPayChannelSubmitBo
     * @return
     */
    private TransLogInfo initTransLogInfo(UserPayChannelSubmitBo userPayChannelSubmitBo) {

        TransLogInfo transLogInfo = new TransLogInfo();
        String transSerial = UUID.randomUUID().toString();
        transLogInfo.setTransSerial(transSerial);
        TransInfoBo transInfoBo = userPayChannelSubmitBo.getTransInfo();
        transLogInfo.setBizSerial(transInfoBo.getBizSerial());
        // 订单流水号
        transLogInfo.setOrderNo(transInfoBo.getPaymentTransOrderNoFullParam());
        transLogInfo.setTransType(TransType.USER_PAY);
        transLogInfo.setBizCode(transInfoBo.getBizCode());
        transLogInfo.setAmount(transInfoBo.getAmount());
        if (!StringUtils.isBlank(transInfoBo.getTransactionChannelSource())) {
            transLogInfo.setTransactionChannelSource(transInfoBo.getTransactionChannelSource());
        }

        UserInfoBo userInfoBo = userPayChannelSubmitBo.getUserInfo();
        transLogInfo.setUid(userInfoBo.getUid());
        transLogInfo.setName(userInfoBo.getName());
        transLogInfo.setCertificateType(userInfoBo.getCertificateType().toString());
        transLogInfo.setCertificateNo(userInfoBo.getCertificateNo());

        BankCardInfoBo bankCardInfoBo = userPayChannelSubmitBo.getBankCardInfo();
        if (!Objects.isNull(bankCardInfoBo)
                && !StringUtils.isBlank(bankCardInfoBo.getCardNo())) {
            transLogInfo.setCardType(bankCardInfoBo.getCardType().toString());
            transLogInfo.setCardNo(bankCardInfoBo.getCardNo());
            transLogInfo.setBankInfo(JSON.toJSONString(bankCardInfoBo.getCardInfoFullParam()));
        }

        // 代收渠道信息
        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        transLogInfo.setThirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam().name());
        transLogInfo.setRealChannel(channelInfoBo.getRealChannelFullParam());
        transLogInfo.setRealChannelCost(channelInfoBo.getHbCost());

        transLogInfo.setCreatedAt(new Date());
        transLogInfo.setResult(TransResultStatus.UNKNOWN);
        transLogInfo.setMerchDate(new Date());
        transLogInfo.setThirdPartyPayTime(new Date());

        return transLogInfo;
    }

    /**
     * 商户号
     *
     * @param bizCode
     * @param channel
     * @return
     */
    private Pair<String, Boolean> queryMerchantId(String bizCode, ThirdPartyChannel channel) {
        Pair<PayChannelEnum, BizTypeEnum> pairChannel = payConfigFunctions.parseChannelForUserPay(channel)
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_PAY_CHANNEL_PARSE_FAILED, channel.name()));
        String merchantId = payConfigGather.merchantIdInitialize(bizCode, pairChannel.getLeft(), pairChannel.getRight())
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_MERCHANT_ID_NOT_FOUND, pairChannel.toString()));
        return Pair.of(merchantId, true);
    }

    /**
     * hb 和支付渠道交互流水号
     *
     * @param userPayChannelSubmitBo
     * @return
     */
    private String getMerchSerial(UserPayChannelSubmitBo userPayChannelSubmitBo) {
        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        IChannelService channelService = channelServiceFactory.getThirdPartyChannelOrDefault(channelInfoBo.getThirdPartyChannelFullParam());

        GetMerchSerialInput getMerchSerialInput = GetMerchSerialInput.builder()
                .thirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam())
                .realChannel(channelInfoBo.getRealChannelFullParam())
                .merchId(channelInfoBo.getMerchIdFullParam())
                .build();
        GetMerchSerialOutput getMerchSerialOutput = channelService.getMerchSerial(getMerchSerialInput);
        return getMerchSerialOutput.getMerchSerial();
    }

    /**
     * hb 和支付渠道交互流水号
     *
     * @param userPayTransLogInfoDB
     * @return
     */
    private String getShareInfoMerchSerial(TransLogInfo userPayTransLogInfoDB) {
        ChannelInfoBo channelInfoBo = new ChannelInfoBo();
        channelInfoBo.setMerchIdFullParam(userPayTransLogInfoDB.getMerchId());
        channelInfoBo.setRealChannelFullParam(userPayTransLogInfoDB.getRealChannel());
        channelInfoBo.setThirdPartyChannelFullParam(ThirdPartyChannel.valueOf(userPayTransLogInfoDB.getThirdPartyChannel()));
        UserPayChannelSubmitBo userPayChannelSubmitBo = new UserPayChannelSubmitBo();
        userPayChannelSubmitBo.setChannelInfoBoFullParam(channelInfoBo);

        String merchSerial = getMerchSerial(userPayChannelSubmitBo);
        return merchSerial;
    }

    private UserPayPayGwResponse doUserPay(UserPayChannelSubmitBo userPayChannelSubmitBo) {

        // 参数填充
        UserPayPayGwRequest.ThirdChannelForm thirdChannelForm = new UserPayPayGwRequest.ThirdChannelForm();
        thirdChannelForm.setUserInfo(assembleUserInfo(userPayChannelSubmitBo));
        UserPayPayGwRequest.CardInfo cardInfo = assemCardInfo(userPayChannelSubmitBo);
        thirdChannelForm.setCardInfo(cardInfo);
        thirdChannelForm.setMerchInfo(assemMerchInfo(userPayChannelSubmitBo));
        ChannelInfoBo channelInfoBoFullParam = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        UserPayConfigV2.RealChannelConfig realChannelConfigMap = paymentConfigs.getUserPayConfigV2().getRealChannelConfigMap(channelInfoBoFullParam.getThirdPartyChannelFullParam(), channelInfoBoFullParam.getRealChannelFullParam());
        thirdChannelForm.setTransInfo(assemTransInfo(userPayChannelSubmitBo, realChannelConfigMap));
        if (!Objects.isNull(channelInfoBoFullParam)) {
            thirdChannelForm.setMulShareInfoConfigList(channelInfoBoFullParam.getMulShareInfosConfigFullParam());
        }
        /**
         * 请求参数透传到 支付渠道
         */
        thirdChannelForm.setPassThroughJson(userPayChannelSubmitBo.getPassThroughJson());
        UserPayPayGwRequest userPayPayGwRequest = new UserPayPayGwRequest();
        userPayPayGwRequest.setThirdChannelForm(thirdChannelForm);
        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        UserPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getUserPayConfigV2().getPayGwConfig(channelInfoBo.getThirdPartyChannelFullParam(), channelInfoBo.getRealChannelFullParam(), UserPayRealChannelStepEnum.APPLY);

        // 灰度控制-网联在线协议支付接口切换京东协议支付
        Optional<UserPayConfigV2.PayGwConfig> optionalGrayscalePayGwConfig = paymentConfigs.getInterfaceSwitchGrayscaleConfig().getPayGwConfig(userPayChannelSubmitBo.getUserInfo().getUid(), channelInfoBo.getRealChannelFullParam().name(), UserPayRealChannelStepEnum.APPLY.name());
        if (optionalGrayscalePayGwConfig.isPresent()) {
            payGwConfig = optionalGrayscalePayGwConfig.get();
        }

        userPayPayGwRequest.setAppId(payGwConfig.getAppId());
        userPayPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());
        UserPayPayGwResponse userPayPayGwResponse = userPayPayGwClient.userPay(userPayPayGwRequest);

        UserPayPayGwRequest.TransInfo uppgrTransInfo = thirdChannelForm.getTransInfo();
        // 分账信息
        userPayPayGwResponse.setPayChannelMulShareInfoList(uppgrTransInfo.getMulShareInfoList());
        userPayPayGwResponse.setSignContractOrderNo(cardInfo.getSignContractOrderNo());
        return userPayPayGwResponse;
    }

    // todo-gzz: erorr 方法名字错误
    private UserPayPayGwRequest.UserInfo assembleUserInfo(UserPayChannelSubmitBo userPayChannelSubmitBo) {

        UserInfoBo userInfoBo = userPayChannelSubmitBo.getUserInfo();
        UserPayPayGwRequest.UserInfo uppgrUserInfo = new UserPayPayGwRequest.UserInfo();

        uppgrUserInfo.setUid(userInfoBo.getUid());
        uppgrUserInfo.setName(userInfoBo.getName());
        uppgrUserInfo.setCertificateNo(userInfoBo.getCertificateNo());
        uppgrUserInfo.setCertificateType(userInfoBo.getCertificateType());

        return uppgrUserInfo;
    }

    private UserPayPayGwRequest.CardInfo assemCardInfo(UserPayChannelSubmitBo userPayChannelSubmitBo) {

        // 渠道信息
        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        UserInfoBo userInfoBo = userPayChannelSubmitBo.getUserInfo();
        BankCardInfoBo bankCardInfoBo = userPayChannelSubmitBo.getBankCardInfo();
        UserPayPayGwRequest.CardInfo uppgrCardInfo = new UserPayPayGwRequest.CardInfo();
        String cardNo = null;
        if (!Objects.isNull(bankCardInfoBo)) {
            uppgrCardInfo.setCardNo(bankCardInfoBo.getCardNo());
            uppgrCardInfo.setMobile(bankCardInfoBo.getMobileFullParam());
            uppgrCardInfo.setBankName(bankCardInfoBo.getBankNameFullParam());
            // 增加银行编码参数
            uppgrCardInfo.setBankCode(bankCardInfoBo.getBankCodeFullParam());
            if (!Objects.isNull(bankCardInfoBo.getCardType())) {
                uppgrCardInfo.setCardType(bankCardInfoBo.getCardType().name());
            }
            cardNo = bankCardInfoBo.getCardNo();
        }

        // 协议签约信息
        TransInfoBo transInfoBo = userPayChannelSubmitBo.getTransInfo();
        SignContractInfoBo signContractInfoBo = signContractService.getUidCardNoChannelStatus(transInfoBo.getEntityTypeEnum(), userInfoBo.getUid(), cardNo, channelInfoBo.getThirdPartyChannelFullParam(), TransResultStatus.SUCCESS);
        if (!Objects.isNull(signContractInfoBo)) {
            uppgrCardInfo.setSignContractOrderNo(signContractInfoBo.getOrderNo());
            String signContractNo = buildContractNo(transInfoBo.getEntityTypeEnum(), bankCardInfoBo, signContractInfoBo.getContractNo(), channelInfoBo.getThirdPartyChannelFullParam());
            uppgrCardInfo.setContractNo(signContractNo);
            uppgrCardInfo.setContractExtend(signContractInfoBo.getExtend());
            uppgrCardInfo.setContractMerchSerial(signContractInfoBo.getThirdPartyMerchSerial());
            // 连连渠道用户user_id 兼容老逻辑取其中一个优先级从上到下
            uppgrCardInfo.setChannelUserId(signContractInfoBo.getSignContractNoLog().getChannelUserId());
            uppgrCardInfo.setThirdPartyMerchSerial(signContractInfoBo.getThirdPartyMerchSerial());
            uppgrCardInfo.setThirdPartySerial(signContractInfoBo.getThirdPartySerial());

            // 银联挂载协议信息
            fullSignContractProtocolInfo(uppgrCardInfo, signContractInfoBo.getSignContractNoLog());
        }

        return uppgrCardInfo;
    }

    /**
     * 填充参数，银联挂载协议信息
     * 使用场景：苏宁协议支付
     *
     * @param targetUppgrCardInfo     目标参数，协议支付请求参数
     * @param sourceSignContractNoLog 源数据，协议签约信息
     */
    private void fullSignContractProtocolInfo(UserPayPayGwRequest.CardInfo targetUppgrCardInfo, PaymentTransInfo.SignContractNoLog sourceSignContractNoLog) {
        if (sourceSignContractNoLog != null
                && CollectionUtils.isNotEmpty(sourceSignContractNoLog.getSingContractProtocolInfoList())) {
            // 银联挂载协议信息
            targetUppgrCardInfo.setSingContractProtocolInfoList(sourceSignContractNoLog.getSingContractProtocolInfoList());
        }
    }

    /**
     * 组装协议号信息
     *
     * @param entityTypeEnum    主体
     * @param bankCardInfoBo    银行卡相关信息
     * @param signContractNo    表中协议号信息
     * @param thirdPartyChannel 渠道
     * @return                  协议号
     */
    private String buildContractNo(EntityTypeEnum entityTypeEnum, BankCardInfoBo bankCardInfoBo, String signContractNo, ThirdPartyChannel thirdPartyChannel) {
        if (!mulEntityDataShardingTableService.useXdDataTable(entityTypeEnum) || CollectionUtils.isEmpty(bankCardInfoBo.getUserPaySignContractInfoBos())) {
            // 非小贷交易直接使用表中协议号信息
            return signContractNo;
        }

        // 小贷交易
        if (bankCardInfoBo == null) {
            return null;
        }
        List<UserPaySignContractInfoBo> userPaySignContractInfoBos = bankCardInfoBo.getUserPaySignContractInfoBos();
        Map<ThirdPartyChannel, UserPaySignContractInfoBo> payChannelSignContractMap = userPaySignContractInfoBos
                .stream()
                .collect(Collectors.toMap(UserPaySignContractInfoBo::getThirdPartyChannel, Function.identity()));
        if (!payChannelSignContractMap.containsKey(thirdPartyChannel)) {
            return null;
        }
        UserPaySignContractInfoBo userPaySignContractInfoBo = payChannelSignContractMap.get(thirdPartyChannel);
        return userPaySignContractInfoBo.getContractNo();
    }

    private UserPayPayGwRequest.TransInfo assemTransInfo(UserPayChannelSubmitBo userPayChannelSubmitBo, UserPayConfigV2.RealChannelConfig realChannelConfigMap) {
        TransInfoBo transInfoBo = userPayChannelSubmitBo.getTransInfo();
        UserPayPayGwRequest.TransInfo uppgrTransInfo = new UserPayPayGwRequest.TransInfo();
        uppgrTransInfo.setMerchSerial(transInfoBo.getMerchSerialFullParam());
        uppgrTransInfo.setAmount(Long.valueOf(transInfoBo.getAmount()));
        uppgrTransInfo.setMulShareInfoList(fullShareInfo(userPayChannelSubmitBo));
        uppgrTransInfo.setCreatedAt(transInfoBo.getCreatedAt());
        uppgrTransInfo.setThirdPartyPayTime(transInfoBo.getThirdPartyPayTime());
        if (!StringUtils.isBlank(realChannelConfigMap.getNotifyUrl())) {
            uppgrTransInfo.setNotifyUrl(realChannelConfigMap.getNotifyUrl());
        }
        return uppgrTransInfo;
    }

    /**
     * 构建分账信息
     *
     * @param userPayChannelSubmitBo
     */
    private List<MulShareInfo> fullShareInfo(UserPayChannelSubmitBo userPayChannelSubmitBo) {

        TransInfoBo transInfoBo = userPayChannelSubmitBo.getTransInfo();
        List<MulShareInfo> mulShareInfoList = transInfoBo.getMulShareInfoList();
        if (CollectionUtil.isEmpty(mulShareInfoList)) {
            // 不需要分账
            return mulShareInfoList;
        }

        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        // payChannel + 业务类型 -> 获取分账商户配置信息(业务类型,商户号)
        Optional<Pair<PayChannelEnum, BizTypeEnum>> pairOptional = payConfigFunctions.parseChannelForUserPay(channelInfoBo.getRealChannelFullParam());
        if (!pairOptional.isPresent()) {
            return mulShareInfoList;
        }
        Pair<PayChannelEnum, BizTypeEnum> pair = pairOptional.get();
        List<MulShareInfo> shareMerchantInfosConfig = payConfigGather.shareMerchantInfos(
                transInfoBo.getBizCode(), pair.getLeft(), pair.getRight());
        if (CollectionUtil.isEmpty(shareMerchantInfosConfig)) {
            // todo-gzz: error Add log
            return mulShareInfoList;
        }

        // 业务类型 - 商户号
        Map<String, String> merchantBizIdConfig = shareMerchantInfosConfig.stream()
                .collect(Collectors.toMap(MulShareInfo::getShareCode, MulShareInfo::getMerchantId));

        // 填充分账商户号
        for (int i = 0; i < mulShareInfoList.size(); i++) {
            MulShareInfo mulShareInfoForm = mulShareInfoList.get(i);
            String merchantIdConfig = merchantBizIdConfig.get(mulShareInfoForm.getShareCode());
            if (StringUtils.isBlank(merchantIdConfig)) {
                // todo-gzz: error 是否抛异常
                continue;
            }
            mulShareInfoList.get(i).setMerchantId(merchantIdConfig);
        }
        return mulShareInfoList;
    }

    private UserPayPayGwRequest.MerchInfo assemMerchInfo(UserPayChannelSubmitBo userPayChannelSubmitBo) {

        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        UserPayPayGwRequest.MerchInfo uppgrMerchInfo = new UserPayPayGwRequest.MerchInfo();
        uppgrMerchInfo.setMerchId(channelInfoBo.getMerchIdFullParam());
        uppgrMerchInfo.setMerchIdInfoJson(JSONObject.toJSONString(channelInfoBo.getMerchantIdInfoFullParam()));
        return uppgrMerchInfo;
    }

    /**
     * 同步响应终态
     *
     * @param transLogInfo
     * @param userPayPayGwResponse
     */
    private TransLogInfo buildTransLogInfoUserPayPayGwResponse(TransLogInfo transLogInfo, UserPayPayGwResponse userPayPayGwResponse) {
        TransLogInfo updateTransLogInfo = new TransLogInfo();
        updateTransLogInfo.setTransSerial(transLogInfo.getTransSerial());
        updateTransLogInfo.setResult(userPayPayGwResponse.getTransResultStatusEnum());
        updateTransLogInfo.setThirdPartySerial(userPayPayGwResponse.getThirdPartySerial());
        try {
            updateTransLogInfo.setCode(Integer.valueOf(userPayPayGwResponse.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("buildTransLogInfoUserPayPayGwResponse transSerial={} code={}", transLogInfo.getTransSerial(), userPayPayGwResponse.getThirdPartyCode(), e);
        }
        updateTransLogInfo.setMessage(userPayPayGwResponse.getThirdPartyMessage());
        Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(userPayPayGwResponse.getTransResultStatusEnum(), userPayPayGwResponse.getThirdPartyMessage(), null, "transSerial:"+transLogInfo.getTransSerial(), null);
        updateTransLogInfo.setHbCode(hbCode);

        JSONObject respExtend = userPayPayGwResponse.getExtend();
        if (!Objects.isNull(respExtend)
                && !CollectionUtils.isEmpty(respExtend.keySet())) {
            // 扩展字段
            JSONObject transLogExtendJson = transLogInfo.fetchExtend();
            respExtend.keySet().forEach(respExtendKey -> {
                // 防止 fundgw 响应报文中扩张字段和 payment set 的扩展字段重复，若重复以首次设置为准
                if (!transLogExtendJson.containsKey(respExtendKey)) {
                    transLogExtendJson.put(respExtendKey, respExtend.get(respExtendKey));
                }
            });
            updateTransLogInfo.setExtend(transLogExtendJson);
        }

        return updateTransLogInfo;
    }

    /**
     * 扩展信息记录分账信息快照
     *
     * @param transLogInfoDb                      数据库中的扩展信息
     * @param payChannelMulShareInfoList    分账信息
     */
    public void transLogExtendAddShareInfo(TransLogInfo transLogInfoDb, TransLogInfo updateTransLogInfo, List<MulShareInfo> payChannelMulShareInfoList) {
        if (CollectionUtils.isEmpty(payChannelMulShareInfoList)) {
            return;
        }

        JSONObject updateTransLogInfoExtend = updateTransLogInfo.getExtend();
        if (updateTransLogInfoExtend == null) {
            // 在原基础上更新
            updateTransLogInfoExtend = transLogInfoDb.fetchExtend();
        }
        // 分账明细信息
        updateTransLogInfoExtend.put(TransLogInfo.EXTEND_KEY_PAY_CHANNEL_MUL_SHARE_INFO_LIST, payChannelMulShareInfoList);
        updateTransLogInfo.setExtend(updateTransLogInfoExtend);
    }

    /**
     * 落分账记录
     *
     * @param entityTypeEnum    主体信息
     * @param mulShareInfoList  分账信息
     * @param transLogInfo      交易信息
     *
     * @return 插入条数
     */
    private int insertTransShareLog(EntityTypeEnum entityTypeEnum, List<MulShareInfo> mulShareInfoList, TransLogInfo transLogInfo) {
        // 刷新分账信息
        List<MulShareInfo> mulShareInfoFullParamList = refreshMulShareInfo(mulShareInfoList, transLogInfo);

        TransShareLogBo transShareLogBo = TransShareLogBo.builder()
                .mulShareInfoList(mulShareInfoFullParamList)
                .shareReconStatus(ReconResultStatus.UNRECON)
                .thirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()))
                .transType(TransType.USER_PAY)
                .build();
        transShareLogBo.transLogInfo2TransShareLogBo(transLogInfo);

        return mulEntityDataShardingTableService.batchInsert(entityTypeEnum, transShareLogBo);
    }

    /**
     * 落分账记录
     *
     * @param mulShareInfoList
     * @param userPayTransLogInfo
     * @param ledgerAccountMerchSerial
     */
    private int insertTransShareLog(EntityTypeEnum entityTypeEnum, List<MulShareInfo> mulShareInfoList, TransLogInfo userPayTransLogInfo, String ledgerAccountMerchSerial) {
        // userPay transLogInfo 2 share transLogInfo
        TransLogInfo shareTransLogInfo = buildShareTransLogInfo(userPayTransLogInfo);

        // 刷新分账信息
        List<MulShareInfo> mulShareInfoFullParamList = refreshMulShareInfo(mulShareInfoList, shareTransLogInfo);

        TransShareLogBo transShareLogBo = TransShareLogBo.builder()
                .mulShareInfoList(mulShareInfoFullParamList)
                .shareReconStatus(ReconResultStatus.UNRECON)
                .thirdPartyChannel(ThirdPartyChannel.valueOf(shareTransLogInfo.getThirdPartyChannel()))
                .transType(TransType.USER_PAY)
                .build();
        transShareLogBo.transLogInfo2TransShareLogBo(shareTransLogInfo, ledgerAccountMerchSerial);

        return mulEntityDataShardingTableService.batchInsert(entityTypeEnum, transShareLogBo);
    }

    /**
     * 添加主商户号分账金额
     *
     * @param mulShareInfoList
     * @param transLogInfo
     * @return
     */
    private List<MulShareInfo> refreshMulShareInfo(List<MulShareInfo> mulShareInfoList, TransLogInfo transLogInfo) {
        if (CollectionUtils.isEmpty(mulShareInfoList)) {
            mulShareInfoList = Lists.newArrayList();
        }

        int shareSum = mulShareInfoList.stream()
                .mapToInt(MulShareInfo::getShareAmount)
                .sum();
        // 主商户号分账金额
        int mainShareAmt = transLogInfo.getAmount() - shareSum;
        // hb分账商户号
        String hbShareMerchId = getHBShareMerchId(transLogInfo);
        MulShareInfo mulShareInfo = MulShareInfo.builder()
                .merchantId(hbShareMerchId)
                .shareAmount(mainShareAmt)
                .shareCode(ShareCodeEnum.HB.name())
                .build();
        mulShareInfoList.add(mulShareInfo);

        return mulShareInfoList;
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

    private UserPayChannelRouterContext assembleUserPayChannelRouterContextParam(GetUserPayToolInfoInput getUserPayToolInfoInput) {

        UserPayChannelRouterContext userPayChannelRouterContext = UserPayChannelRouterContext.buildPreUserPayInput2This(getUserPayToolInfoInput);

        return userPayChannelRouterContext;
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
            // 卡号为空不需要查询银行卡信息
            return;
        }

        CardBinBo cardInfo = bankInfoService.getCardInfo(bankCardInfoBo.getCardNo(), bankCardInfoBo.getCardType(), true, false);
        // 填充银行卡信息
        bankCardInfoBo.setBankNameFullParam(cardInfo.getBankName());
        bankCardInfoBo.setCardInfoFullParam(cardInfo);
        // 填充银行卡预留手机号
        TransInfoBo transInfoBo = userPaySubmitBo.getTransInfo();
        EntityTypeEnum entityTypeEnum = transInfoBo.getEntityTypeEnum();
        if (mulEntityDataShardingTableService.useXdDataTable(entityTypeEnum)) {
            UserPayForm userPayForm = userPaySubmitBo.getUserPayForm();
            bankCardInfoBo.setMobileFullParam(userPayForm.getBankCardReservedMobile());
            return;
        }

        UserInfoBo userInfoBo = userPaySubmitBo.getUserInfo();
        CardInfo cardCardInfo = bankInfoService.queryCardInfo(userInfoBo.getUid(), bankCardInfoBo.getCardNo());
        if (Objects.isNull(cardCardInfo)) {
            throw new CjjClientException(ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_CODE, ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_MESSAGE);
        }
        bankCardInfoBo.setMobileFullParam(cardCardInfo.getMobile());
        bankCardInfoBo.setCardIdFullParam(cardCardInfo.getCardId());
    }

    private void fullParam(UserPayChannelSubmitBo userPayChannelSubmitBo, TransLogInfo transLogInfo) {

        // 完善渠道信息
        fullChannelInfoBo(userPayChannelSubmitBo, transLogInfo);

        // 完善银行卡信息
        fullBankCardInfo(userPayChannelSubmitBo);
    }

    private void fullParamResultQuery(UserPayQueryBo userPayQueryBo, TransLogInfo transLogInfo) {

        // 完善渠道信息
        fullChannelInfoBoResultQuery(userPayQueryBo, transLogInfo);

        // 完善交易信息
        fullTransInfoBoResultQuery(userPayQueryBo, transLogInfo);
    }

    /**
     * 完善渠道信息
     *
     * @param userPayChannelSubmitBo
     * @param transLogInfo
     */
    private void fullChannelInfoBo(UserPayChannelSubmitBo userPayChannelSubmitBo, TransLogInfo transLogInfo) {
        TransInfoBo transInfo = userPayChannelSubmitBo.getTransInfo();
        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(transLogInfo.getRealChannel().getChannelCode().name());
        // 支付渠道信息填充
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, transLogInfo.getMerchId());
        channelInfoBo.setMerchantIdInfoFullParam(merchantIdInfo);

        // bizCode 配置信息
        BizTypeEnum bizTypeEnum = transLogInfo.getRealChannel().getFlag() == 1 ? BizTypeEnum.CONTRACT_WITHHOLD : BizTypeEnum.WITHHOLD;
        Optional<BizCodeConfig> bizCodeConfigOptional = bizCodeRepository.getOne(transLogInfo.getBizCode(), payChannelEnum, bizTypeEnum, true);
        if (bizCodeConfigOptional.isPresent()) {
            BizCodeConfig bizCodeConfig = bizCodeConfigOptional.get();
            BizCodeConfig.ShareMerchInfos shareMerchInfos = bizCodeConfig.getShareMerchInfos();
            if (!Objects.isNull(shareMerchInfos)) {
                // bizCode 配置信息对应的商户信息
                channelInfoBo.setMulShareInfosConfigFullParam(shareMerchInfos.getMulShareInfos());
            }
        }
    }

    /**
     * 完善渠道信息
     *
     * @param userPayQueryBo
     * @param transLogInfo
     */
    private void fullChannelInfoBoResultQuery(UserPayQueryBo userPayQueryBo, TransLogInfo transLogInfo) {
        ChannelInfoBo channelInfoBo = new ChannelInfoBo();
        channelInfoBo.setMerchIdFullParam(transLogInfo.getMerchId());

        // todo-gzz: error 不需要的大字段信息待 remove
        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(transLogInfo.getRealChannel().getChannelCode().name());
        // 支付渠道信息填充
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, transLogInfo.getMerchId());
        channelInfoBo.setMerchantIdInfoFullParam(merchantIdInfo);

        userPayQueryBo.setChannelInfoBoFullParam(channelInfoBo);
    }

    /**
     * 交易结果查询完善交易参数
     *
     * @param userPayQueryBo
     * @param transLogInfo
     */
    private void fullTransInfoBoResultQuery(UserPayQueryBo userPayQueryBo, TransLogInfo transLogInfo) {
        TransInfoBo transInfoBo = new TransInfoBo();
        transInfoBo.setMerchSerialFullParam(transLogInfo.getMerchSerial());

        // 新增查询参数 createdAt,thirdPartyPayTime,mulShareInfoList 王亦非
        transInfoBo.setCreatedAt(transLogInfo.getCreatedAt());
        transInfoBo.setOrderNo(transLogInfo.getOrderNo());
        transInfoBo.setThirdPartyPayTime(transLogInfo.getThirdPartyPayTime() == null ? transLogInfo.getThirdPartyPayTime() : transLogInfo.getCreatedAt());
        // 将上下文中的交易分账信息传入信息的 交易信息中
        List<MulShareInfo> mulShareInfoList = Optional.ofNullable(userPayQueryBo.getTransInfoBo()).map(TransInfoBo::getMulShareInfoList).orElse(null);
        transInfoBo.setMulShareInfoList(mulShareInfoList);

        // 扩展信息
        JSONObject extend = transLogInfo.getExtend();
        if (!Objects.isNull(extend)) {
            transInfoBo.setExtend(extend);
        }

        userPayQueryBo.setTransInfoBo(transInfoBo);
    }

    /**
     * 完善银行卡相关信息
     *
     * @param userPayChannelSubmitBo
     */
    private void fullBankCardInfo(UserPayChannelSubmitBo userPayChannelSubmitBo) {
        BankCardInfoBo bankCardInfoBo = userPayChannelSubmitBo.getBankCardInfo();
        if (Objects.isNull(bankCardInfoBo)
                || StringUtils.isBlank(bankCardInfoBo.getCardNo())) {
            return;
        }

        String bankName = bankCardInfoBo.getBankNameFullParam();

        ChannelInfoBo channelInfoBo = userPayChannelSubmitBo.getChannelInfoBoFullParam();
        ThirdPartyChannel thirdPartyChannel = channelInfoBo.getThirdPartyChannelFullParam();
        PayChannelBankInfo payChannelBankInfo = payChannelInfoService.getMappingBankInfo(bankName, PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name()));
        bankCardInfoBo.setBankCodeFullParam(payChannelBankInfo.getBankCode());
    }

    public String querySerialNoV2() {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(PaymentConstants.BAOFOO_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = "bf" + new SimpleDateFormat("yyyyMMdd").format(merchDate) + String.format("%016d", merchSerial);
        return configFunctions.replaceSerialToken(serialStr, 2);
    }

    private UserPayLedgerAccountPayGwResponse doLedgerAccount(List<MulShareInfo> shareInfoList, TransLogInfo userPayTransLogInfo, String ledgerAccountMerchSerial) {

        UserPayLedgerAccountPayGwRequest userPayLedgerAccountPayGwRequest = new UserPayLedgerAccountPayGwRequest();
        // 支付渠道请求参数
        userPayLedgerAccountPayGwRequest.setThirdChannelForm(assembleLedgerAccountApplyGwThirdChannelForm(shareInfoList, userPayTransLogInfo, ledgerAccountMerchSerial));

        // 接口配置信息
        UserPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getUserPayConfigV2().getPayGwConfig(ThirdPartyChannel.valueOf(userPayTransLogInfo.getThirdPartyChannel()), userPayTransLogInfo.getRealChannel(), UserPayRealChannelStepEnum.LEDGER_ACCOUNT);
        userPayLedgerAccountPayGwRequest.setAppId(payGwConfig.getAppId());
        userPayLedgerAccountPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        // 分账申请
        UserPayLedgerAccountPayGwResponse userPayLedgerAccountPayGwResponse = userPayPayGwClient.ledgerAccount(userPayLedgerAccountPayGwRequest);

        return userPayLedgerAccountPayGwResponse;
    }

    private UserPayLedgerAccountResultQueryPayGwResponse doLedgerAccountResultQuery(List<TransShareLogInfo> transShareLogInfoDBList, ThirdPartyChannel thirdPartyChannel, ThirdPartyChannel thirdPartyRealChannel) {

        UserPayLedgerAccountResultQueryPayGwRequest userPayLedgerAccountResultQueryPayGwRequest = new UserPayLedgerAccountResultQueryPayGwRequest();
        // 网关请求参数
        userPayLedgerAccountResultQueryPayGwRequest.setThirdChannelForm(assembleLedgerAccountQueryGwThirdChannelForm(transShareLogInfoDBList));

        // 接口配置信息
        UserPayConfigV2.PayGwConfig payGwConfig = paymentConfigs.getUserPayConfigV2().getPayGwConfig(thirdPartyChannel, thirdPartyRealChannel, UserPayRealChannelStepEnum.LEDGER_ACCOUNT_QUERY);
        userPayLedgerAccountResultQueryPayGwRequest.setAppId(payGwConfig.getAppId());
        userPayLedgerAccountResultQueryPayGwRequest.setInterfaceId(payGwConfig.getInterfaceId());

        UserPayLedgerAccountResultQueryPayGwResponse userPayLedgerAccountResultQueryPayGwResponse = userPayPayGwClient.ledgerAccountResultQuery(userPayLedgerAccountResultQueryPayGwRequest);

        return userPayLedgerAccountResultQueryPayGwResponse;
    }

    private TransLogInfo buildShareTransLogInfo(TransLogInfo userPayTransLogInfo) {
        TransLogInfo transLogInfo = new TransLogInfo();
        BeanUtils.copyProperties(userPayTransLogInfo, transLogInfo);
        transLogInfo.setResult(TransResultStatus.UNKNOWN);
        return transLogInfo;
    }

    private UserPayLedgerAccountPayGwRequest.MerchInfo assembleLedgerAccountApplyGwMerchIdInfo(TransLogInfo userPayTransLogInfo) {

        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(userPayTransLogInfo.getRealChannel().getChannelCode().name());
        // 支付渠道信息填充
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, userPayTransLogInfo.getMerchId());
        UserPayLedgerAccountPayGwRequest.MerchInfo merchInfoGw = new UserPayLedgerAccountPayGwRequest.MerchInfo();
        merchInfoGw.setMerchId(merchantIdInfo.getMerchantId());
        merchInfoGw.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));

        return merchInfoGw;
    }

    private UserPayLedgerAccountPayGwRequest.TransInfo assembleLedgerAccountApplyGwTransInfo(List<MulShareInfo> shareInfoList, TransLogInfo userPayTransLogInfo, String ledgerAccountMerchSerial) {

        UserPayLedgerAccountPayGwRequest.TransInfo transInfo = new UserPayLedgerAccountPayGwRequest.TransInfo();
        transInfo.setUserPayMulShareInfoList(shareInfoList);
        transInfo.setUserPayThirdPartySerial(userPayTransLogInfo.getThirdPartySerial());
        transInfo.setLedgerAccountMerchSerial(ledgerAccountMerchSerial);

        return transInfo;
    }

    private UserPayLedgerAccountPayGwRequest.ThirdChannelForm assembleLedgerAccountApplyGwThirdChannelForm(List<MulShareInfo> shareInfoList, TransLogInfo userPayTransLogInfo, String ledgerAccountMerchSerial) {

        UserPayLedgerAccountPayGwRequest.ThirdChannelForm thirdChannelForm = new UserPayLedgerAccountPayGwRequest.ThirdChannelForm();
        // 商户配置信息
        thirdChannelForm.setMerchInfo(assembleLedgerAccountApplyGwMerchIdInfo(userPayTransLogInfo));
        // 交易信息
        thirdChannelForm.setTransInfo(assembleLedgerAccountApplyGwTransInfo(shareInfoList, userPayTransLogInfo, ledgerAccountMerchSerial));

        return thirdChannelForm;
    }

    /**
     * 分账同步响应更新到 DB
     * @param userPayLedgerAccountPayGwResponse
     * @param userPayTransSerial
     * @param ledgerAccountMerchSerial
     * @return
     */
    private int updateLedgerAccountApplyResponse2DB(EntityTypeEnum entityTypeEnum, UserPayLedgerAccountPayGwResponse userPayLedgerAccountPayGwResponse, String userPayTransSerial, String ledgerAccountMerchSerial) {
        TransShareLogInfo record = new TransShareLogInfo();
        record.setShareStatus(userPayLedgerAccountPayGwResponse.getTransResultStatusEnum().name());
        TransShareLogInfo.ThirdPartyResult thirdPartyResult = record.fetchThirdPartyResultJson();

        String thirdPartySerial = userPayLedgerAccountPayGwResponse.getThirdPartySerial();
        if (!StringUtils.isBlank(thirdPartySerial)) {
            thirdPartyResult.setThirdPartySerial(thirdPartySerial);
        }

        String userPayThirdPartySerial = userPayLedgerAccountPayGwResponse.getUserPayThirdPartySerial();
        if (!StringUtils.isBlank(userPayThirdPartySerial)) {
            thirdPartyResult.setUserPayThirdPartySerial(userPayThirdPartySerial);
        }

        record.setThirdPartyResultJson(thirdPartyResult);
        return mulEntityDataShardingTableService.updateTransSerialMerchSerial(entityTypeEnum, record, userPayTransSerial, ledgerAccountMerchSerial);
    }

    private LedgerAccountOut assembleLedgerAccountOut(UserPayLedgerAccountPayGwResponse userPayLedgerAccountPayGwResponse, String userPayTransSerial, String ledgerAccountMerchSerial) {
        LedgerAccountOut ledgerAccountOut = new LedgerAccountOut();
        ledgerAccountOut.setLedgerResult(userPayLedgerAccountPayGwResponse.getTransResultStatusEnum());
        ledgerAccountOut.setUserPayTransSerial(userPayTransSerial);
        ledgerAccountOut.setLedgerMerchSerial(ledgerAccountMerchSerial);
        return ledgerAccountOut;
    }

    private UserPayLedgerAccountResultQueryPayGwRequest.MerchInfo assembleLedgerAccountQueryGwMerchIdInfo(TransShareLogInfo transShareLogInfo) {

        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(ThirdPartyChannel.valueOf(transShareLogInfo.getThirdPartyChannel()).getChannelCode().name());
        // 支付渠道信息填充
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, transShareLogInfo.getMemberId());

        UserPayLedgerAccountResultQueryPayGwRequest.MerchInfo merchInfoGw = new UserPayLedgerAccountResultQueryPayGwRequest.MerchInfo();
        merchInfoGw.setMerchId(merchantIdInfo.getMerchantId());
        merchInfoGw.setMerchIdInfoJson(JSONObject.toJSONString(merchantIdInfo));

        return merchInfoGw;
    }

    private UserPayLedgerAccountResultQueryPayGwRequest.TransInfo assembleLedgerAccountApplyGwTransInfo(List<TransShareLogInfo> transShareLogInfoList) {

        UserPayLedgerAccountResultQueryPayGwRequest.TransInfo transInfoGW = new UserPayLedgerAccountResultQueryPayGwRequest.TransInfo();
        List<UserPayLedgerAccountResultQueryPayGwRequest.TransShareLog> transShareLogListGw = transShareLogInfoList.stream()
                .map(transShareLogInfo -> {
                    UserPayLedgerAccountResultQueryPayGwRequest.TransShareLog transShareLogGw = new UserPayLedgerAccountResultQueryPayGwRequest.TransShareLog();
                    BeanUtils.copyProperties(transShareLogInfo, transShareLogGw);
                    if (!Objects.isNull(transShareLogInfo.getThirdPartyResultJson())) {
                        TransShareLogInfo.ThirdPartyResult thirdPartyResultJson = transShareLogInfo.getThirdPartyResultJson();
                        UserPayLedgerAccountResultQueryPayGwRequest.ApplyThirdPartyResult applyThirdPartyResult = new UserPayLedgerAccountResultQueryPayGwRequest.ApplyThirdPartyResult();
                        applyThirdPartyResult.setUserPayThirdPartySerial(thirdPartyResultJson.getUserPayThirdPartySerial());
                        applyThirdPartyResult.setThirdPartySerial(thirdPartyResultJson.getThirdPartySerial());
                        transShareLogGw.setApplyThirdPartyResult(applyThirdPartyResult);
                    }
                    return transShareLogGw;
                })
                .collect(Collectors.toList());
        transInfoGW.setTransShareLogList(transShareLogListGw);

        return transInfoGW;
    }

    private UserPayLedgerAccountResultQueryPayGwRequest.ThirdChannelForm assembleLedgerAccountQueryGwThirdChannelForm(List<TransShareLogInfo> transShareLogInfoList) {

        UserPayLedgerAccountResultQueryPayGwRequest.ThirdChannelForm thirdChannelForm = new UserPayLedgerAccountResultQueryPayGwRequest.ThirdChannelForm();
        // 交易信息
        thirdChannelForm.setTransInfo(assembleLedgerAccountApplyGwTransInfo(transShareLogInfoList));

        // 商户配置信息
        thirdChannelForm.setMerchInfo(assembleLedgerAccountQueryGwMerchIdInfo(transShareLogInfoList.get(0)));

        return thirdChannelForm;
    }

    /**
     * hb分账商户号
     *
     * @param transLogInfo
     * @return
     */
    private String getHBShareMerchId(TransLogInfo transLogInfo) {
        // hb分账商户号，如果bizCode下配置了HB分账商户号则使用配置的二级商户号，否则使用主商户号
        String hbShareMerchId = transLogInfo.getMerchId();

        // payChannel + 业务类型 -> 获取分账商户配置信息(业务类型,商户号)
        Optional<Pair<PayChannelEnum, BizTypeEnum>> pairOptional = payConfigFunctions.parseChannelForUserPay(transLogInfo.getRealChannel());
        if (!pairOptional.isPresent()) {
            return hbShareMerchId;
        }

        Pair<PayChannelEnum, BizTypeEnum> pair = pairOptional.get();
        List<MulShareInfo> shareMerchantInfosConfigList = payConfigGather.shareMerchantInfos(transLogInfo.getBizCode(), pair.getLeft(), pair.getRight());
        if (CollectionUtils.isEmpty(shareMerchantInfosConfigList)) {
            return hbShareMerchId;
        }
        Map<String, String> merchantBizIdConfig = shareMerchantInfosConfigList.stream()
                .collect(Collectors.toMap(MulShareInfo::getShareCode, MulShareInfo::getMerchantId));
        String hbShareMerchIdConfig = merchantBizIdConfig.get(ShareCodeEnum.HB.name());
        if (StringUtils.isBlank(hbShareMerchIdConfig)) {
            return hbShareMerchId;
        }

        return hbShareMerchIdConfig;
    }

    /**
     * UserPayResultQueryPayGwRequest 扩展参填充
     *
     * @param userPayQueryBo
     * @param userPayResultQueryPayGwRequest
     * @return
     */
    private JSONObject fullUserPayResultQueryPayGwRequestExtendParam(UserPayQueryBo userPayQueryBo, UserPayResultQueryPayGwRequest userPayResultQueryPayGwRequest) {
        JSONObject extend = userPayResultQueryPayGwRequest.getThirdChannelForm().getExtend();
        if (Objects.isNull(extend)) {
            extend = new JSONObject();
        }

        UserPayConfigV2.RealChannelConfig realChannelConfigMap = paymentConfigs.getUserPayConfigV2().getRealChannelConfigMap(userPayQueryBo.getThirdPartyChannel(), userPayQueryBo.getRealChannel());
        if (!Objects.isNull(realChannelConfigMap)) {
            Map<String, UserPayConfigV2.RequestChannelConfig> requestChannelConfigMap = realChannelConfigMap.getRequestChannelConfigMap();
            if (!MapUtils.isEmpty(requestChannelConfigMap)) {
                // 请求配置信息
                extend.put("requestChannelConfig", requestChannelConfigMap);
            }
        }

        return extend;
    }

    /**
     * SDK类交易发送代收结果消息
     *
     * @param bizSerial
     * @param realChannel
     */
    protected void sendSdkUserPayMessage(EntityTypeEnum entityTypeEnum, String bizSerial, ThirdPartyChannel realChannel) {
        if (!ThirdPartyChannel.isSdkChannel(realChannel)) {
            // 支付渠道非SDK类
            return;
        }

        // 发送代收结果消息
        PaymentTransInfo paymentTransInfoDB = mulEntityDataShardingTableService.getByBizSerialTransType(entityTypeEnum, bizSerial, TransType.USER_PAY);
        if (!Objects.isNull(paymentTransInfoDB.getResult())
                && PayUtils.isFinalStatus(EnumUtils.getEnumIgnoreCase(TransResultStatus.class, paymentTransInfoDB.getResult()))) {
            UserPayResultMsg userPayResultMsg = buildUserPayResultMsg(paymentTransInfoDB);
            paymentProducer.sendUserPayResult(userPayResultMsg);

            // 发送SDK支付结果消息
            appPayCallbackService.sendAppPayCallback(entityTypeEnum, bizSerial, realChannel);
        }
    }

    /**
     * 代收结果消息
     *
     * @param paymentTransInfoDB
     * @return
     */
    private UserPayResultMsg buildUserPayResultMsg(PaymentTransInfo paymentTransInfoDB) {

        UserPayResultMsg userPayResultMsg = UserPayResultMsg.mappingPaymentTransInfo2This(paymentTransInfoDB);

        UserPayResultMsg.PayChannelInfo payChannelInfo = userPayResultMsg.getPayChannelInfo();
        try {
            payChannelInfo.setCode(Integer.valueOf(paymentTransInfoDB.getThirdPartyCode()));
        } catch (Exception e) {
            log.warn("Data type convert error UserPayResultMsg.code={}", paymentTransInfoDB.getThirdPartyCode(), e);
        }

        userPayResultMsg.setHbCode(paymentTransInfoDB.getHbCode());
        // 轮询渠道列表
        userPayResultMsg.setChannels(Lists.newArrayList(paymentTransInfoDB.getThirdPartyChannel()));

        // 扩展信息
        JSONObject extend = new JSONObject();
        // 代收申请时间
        extend.put(TransResultExtendKeys.TRANS_CHANNEL_APPLY_TIME, paymentTransInfoDB.getCreatedAt());
        // 代收交易完成时间
        extend.put(TransResultExtendKeys.TRANS_CHANNEL_FINAL_TIME, paymentTransInfoDB.getFinishAt());
        userPayResultMsg.setExtend(extend);

        return userPayResultMsg;
    }

}
