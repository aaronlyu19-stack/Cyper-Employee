package cn.caijiajia.lendengine.service.impl.lend.resolver;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.card.feignclient.CardFeignClient;
import cn.caijiajia.insure.feignclient.InsureFeignDelegator;
import cn.caijiajia.lendengine.bo.AssetBankBo;
import cn.caijiajia.lendengine.bo.CardDom;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.client.delegator.LoanRpc;
import cn.caijiajia.lendengine.client.delegator.RaiseCreditDelegator;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendAccountTypeCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.service.loanwrapper.LoanWrapperService;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitService;
import cn.caijiajia.lendengine.service.availablelimit.IAvailableLimitServiceV2;
import cn.caijiajia.lendengine.service.event.IEventService;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lend.bo.UserLendData;
import cn.caijiajia.lendengine.service.lend.bo.UserLendDataInput;
import cn.caijiajia.lendengine.service.lend.resolver.ILendResolver;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.querycard.CardQueryInput;
import cn.caijiajia.lendengine.service.querycard.ICardQueryService;
import cn.caijiajia.lendengine.service.route.IRouteService;
import cn.caijiajia.lendengine.service.splitorder.ILendSplitRecordService;
import cn.caijiajia.lendengine.service.stage.IStageService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.MonitorExceptionUtil;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.loanutil.enums.AuditStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.feignclient.ProductConfigFeignClient;
import cn.caijiajia.realrisk.common.req.ChannelBlockCodeReq;
import cn.caijiajia.realrisk.common.req.RealTimeRiskReq;
import cn.caijiajia.realrisk.feignclient.BlockCodeFeignClient;
import cn.caijiajia.realrisk.feignclient.LoanAuditFeignClient;
import cn.caijiajia.realrisk.feignclient.RealRiskFeignClient;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Auther: houjun
 * @Date: 2018/5/18 11:43
 * @Description:
 */
@Slf4j
@Service
public abstract class LendResolverBase implements ILendResolver {

    @Autowired
    protected InsureFeignDelegator insureRpc;
    @Autowired
    protected LendResolverFactory resolverFactory;
    @Autowired
    protected Configs configs;
    @Autowired
    protected BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    protected BlockCodeFeignClient blockCodeRpc;
    @Autowired
    protected RiskBizCoreService riskBizCoreService;
    @Autowired
    protected ILendApplyService lendApplyService;
    @Autowired
    protected LoanWrapperService loanWrapperService;
    @Autowired
    protected LendengineProducer lendengineProducer;
    @Autowired
    protected LoanAuditFeignClient loanAuditRpc;

    @Autowired
    protected LendengineFunctions functions;

    @Autowired
    protected RaiseCreditDelegator raiseCreditRpc;
    @Autowired
    protected CardFeignClient cardRpc;
    @Autowired
    protected ProductConfigFeignClient productConfigRpc;

    @Autowired
    protected IStageService stageService;
    @Autowired
    protected IAvailableLimitService availableLimitService;

    @Autowired
    protected ICardQueryService cardQueryService;

    @Autowired
    protected IRouteService routeService;

    @Autowired
    protected SafetyRpc safetyRpc;

    @Autowired
    protected ModelMapper modelMapper;

    @Autowired
    protected LendengineFunctions lendengineFunctions;

    @Autowired
    protected DistributedLock distributedLock;

    @Autowired
    protected IEventService eventService;

    @Autowired
    protected ILendRecordService lendRecordService;

    @Autowired
    protected ILendSplitRecordService splitRecordService;

    @Autowired
    protected RealRiskFeignClient realriskRpc;

    @Autowired
    protected LoanRpc loanRpc;

    @Autowired
    protected IAvailableLimitServiceV2 newAvailableLimitService;

    @Autowired
    protected ConfigFunctions configFunctions;

    @Autowired
    protected FundConfigService fundConfigService;

    protected AvailableLimitInput buildAvailableInput(UserLendDataInput input,
                                                      AssetBankBo assetBankBo,
                                                      LendAccountTypeCode lendAccountType, String accountType) {
        AvailableLimitInput availableLimitInput = new AvailableLimitInput();
        availableLimitInput.setUid(input.getUid());
        availableLimitInput.setBizType(input.getBizType());
        availableLimitInput.setLendSource(LendSourceService.transferToAlias(input.getLendSource()));
        if (assetBankBo != null && lendAccountType.isTtCredited()) { // TT已授信
            availableLimitInput.setAssetBank(assetBankBo.getAssetBank());
            availableLimitInput.setAssetProductId(assetBankBo.getAssetProductId());
        } else if (lendAccountType.isBt()) { // BT
            availableLimitInput.setAddUpLimit(false);
        }
        availableLimitInput.setAccountType(accountType);

        return availableLimitInput;
    }

    protected CardBo getRepayCard(String uid, String assetBank, String assetProductId, String repayCardId, String lendSource, CardBo lendCard, BizTypeCode bizTypeCode) {
        if (!LendSourceService.isSomApi(lendSource, LendSourceCode.API_BAIDU.name())) {
            if (lendCard != null && CardType.DEBIT.name().equals(lendCard.getCardType())) {
                return lendCard;
            } else {
                return checkAndGetRepayCard(uid, assetBank, assetProductId, repayCardId, lendSource, bizTypeCode);
            }
        }
        return null;
    }

    protected CardBo checkAndGetRepayCard(String uid, String assetBank, String assetProductId, String repayCardId, String lendSource, BizTypeCode bizTypeCode) {
        CardBo debitCard = null;
        if (StringUtils.isNotBlank(repayCardId)) {
            //根据repayCardId查询还款卡
            debitCard = safetyRpc.getCardByCardId(repayCardId);
            if (debitCard == null)
                throw ExceptionUtils.newClientException(ErrorRspCode.DEBIT_CARD_NOT_BOUND, "uid:" + uid);
        } else {

            //查询该次借款默认卡
            BankEnum bank = null;
            String assetId = null;
            if (StringUtils.isNotEmpty(assetBank)) {
                bank = BankEnum.valueOf(assetBank);
                assetId = assetProductId;
            }
            CardQueryInput defaultDebitCardInfoQueryBo = CardQueryInput.builder()
                    .uid(uid)
                    .assetBank(bank)
                    .assetProductId(assetId)
                    .lendSource(lendSource)
                    .bizType(bizTypeCode)
                    .build();

            CardDom defaultDebitCardInfo = cardQueryService.getLendDefaultDebitCard(defaultDebitCardInfoQueryBo);
            if (null == defaultDebitCardInfo) {
                throw ExceptionUtils.newClientException(ErrorRspCode.DEBIT_CARD_NOT_BOUND);
            }

            debitCard = safetyRpc.getCardByCardId(defaultDebitCardInfo.getCardId());
        }
        return debitCard;
    }

    protected void checkUserAuditStatus(UserInfo userInfo, String lendSource, LendStepEnum lendStepEnum) {
        //蓝山的用户在借款流程中可能并未实名 不能去校验用户的实名状态
        if (!LendSourceService.isLanshan(lendSource)) {
            if (userInfo == null || (!AuditStatus.ACCEPTED.toString().equals(userInfo.getAuditStatus()))) {
                Integer seq_no = null;
                if (LendStepEnum.loan_step_one.equals(lendStepEnum)) {
                    seq_no = BlockedSenceConstants.LOAN_STEP_ONE_AUDITING_NOT_PASS;
                } else if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
                    seq_no = BlockedSenceConstants.LOAN_STEP_THREE_USER_AUDIT_NOT_PASS;
                } else if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
                    seq_no = BlockedSenceConstants.LOAN_STEP_END_USER_AUDIT_NOT_PASS;
                }
                throw MonitorExceptionUtil.newClientException(ErrorRspCode.AUDIT_CANT_LEND, seq_no);
            }
        }
    }

    protected void checkAccountBlocked(String uid, String accountType, String lendSource) {
        if (configFunctions.isSwitchOnV2(LEFunSwitchCode.REALRISK_BLOCK_CODE, uid)) {
            return;
        }
        ChannelBlockCodeReq req = new ChannelBlockCodeReq();
        req.setUid(uid);
        req.setChannel(LendSourceService.getChannel(LendSourceService.forName(lendSource)));
        req.setAccountType(accountType);
        riskBizCoreService.validateUserCode(req);
    }

    protected void checkLimit(Integer principle, Integer availableLimit, LendStepEnum lendStepEnum, Integer customerAvailableLimit, Boolean limitLessGrayFlag) {
        Integer seq_no = null;
        if (LendStepEnum.loan_step_end.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_END_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT;
        } else if (LendStepEnum.loan_step_three.equals(lendStepEnum)) {
            seq_no = BlockedSenceConstants.LOAN_STEP_THREE_LEND_AMOUNT_MORE_THAN_AVAILABLELIMIT;
        }
        // 借款降额
        checkLimitLess(limitLessGrayFlag, principle, availableLimit, seq_no);

        // 借款金额大于可用额度
        if (principle > availableLimit) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.EXCEED_LIMIT, seq_no);
        }
    }


    protected boolean userLendDataCheck(UserLendDataInput input, UserLendData userLendData) {
        //app会自己调用，这里就不再调用了
        if (!LendSourceService.isApp(input.getLendSource())) {
            //调用风控对用户分群
            RealTimeRiskReq realTimeRiskReq = new RealTimeRiskReq();
            realTimeRiskReq.setUid(input.getUid());
            realriskRpc.realTimeRisk(realTimeRiskReq);
        }

        UserInfo userInfo = safetyRpc.getUserFromUserLoan(input.getUid(), LendStepEnum.loan_step_one);
        input.setUserInfo(userInfo);
        input.refreshChannel();

        String idCardInValidReason = getIdCardInValidReason(input.getUid());
        if (idCardInValidReason != null) {
            userLendData.setIdInValid(true);
            userLendData.setBlocked(true);
            userLendData.setIdCardInValidReason(idCardInValidReason);
            userLendData.setBlockedMsg("为了您的账户安全，请重新验证身份证信息");
            return true;
        }

        checkUserAuditStatus(userInfo, StringUtils.isBlank(input.getLendSource()) ? null : LendSourceService.transferToAlias(input.getLendSource()), LendStepEnum.loan_step_one);
        return false;
    }

    /**
     * 获取身份信息失效原因，为空表示有效
     *
     * @return
     */
    private String getIdCardInValidReason(String uid) {
        if (Boolean.valueOf(LEUtils.nvl(configs.getIdValidSwitcher(), "false"))) {
            String idCardValidReason = raiseCreditRpc.checkIdCardValid(uid);
            if (StringUtils.isNotEmpty(idCardValidReason)) {
                return idCardValidReason;
            }
        }
        return null;
    }

    protected void checkLimitLess(Boolean limitLessGrayFlag, Integer principle, Integer availableLimit, Integer seq_no) {
        if (BooleanUtils.isNotTrue(limitLessGrayFlag)) {
            return;
        }
        if (principle > availableLimit) {
            throw MonitorExceptionUtil.newClientException(ErrorRspCode.LEND_SUBMIT_AMOUNT_OUT_OF_RANGE_ERROR, seq_no, availableLimit);
        }
    }
}
