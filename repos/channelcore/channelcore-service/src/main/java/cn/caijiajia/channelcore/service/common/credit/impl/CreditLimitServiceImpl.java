package cn.caijiajia.channelcore.service.common.credit.impl;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountDetailOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeInBo;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo.StageBo;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.common.account.impl.AccountServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.ICreditLimitService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.henginestarter.toolkit.function.BigDecimalUtil;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CreditLimitServiceImpl implements ICreditLimitService {
    protected final Logger log = LoggerFactory.getLogger(getClass());
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private IAccountService accountService;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private AccountServiceImpl accountServiceImpl;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
    private RiskBizCoreDelegator riskBizCoreDelegator;
    @Autowired
    private IUserService userService;
    @Autowired
    private CreditQueryService creditQueryService;
    @Autowired
    private PricingService pricingService;

    @Override
    public CreditLimitResponse creditLimitQuery(String uid, String channel) {
        // 切换到新流程查询额度信息
        final boolean creditLimitQuerySwitchV2 = configsUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_QUERY_SWITCH_V2, channel, uid);
        if (creditLimitQuerySwitchV2) {
            return this.creditLimitQueryV2(uid, channel);
        }

        UserApply ua = this.getUserApply(uid, channel);
        UserTradBusineTypeOutBo userTradBusType = accountServiceImpl.routeTradBusType(UserTradBusineTypeInBo.builder()
                .uid(uid).channel(channel).build());
        UserApiAccountOutBo account = accountService.getAccount(uid, channel, userTradBusType.getBusineType()
                , null);
        if (null == account) {
            throw new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST);
        }
        HttpReqContextLocal.getArgs().put("account",account);
        HttpReqContextLocal.getArgs().put("businessType", account.getBusinessType());
        HttpReqContextLocal.getArgs().put("lastNodeBusinessType", account.getLastNodeBusinessType());
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUserId(ua.getCuid());
        creditLimitResponse.setLawId(ua.getLawid());
        creditLimitResponse.setApplyNo(ua.getSerial());
        creditLimitResponse.setCreditAmount(NumberUtil.divide(account.getAclLimit(), 100));
        creditLimitResponse.setFrozenAmount(BigDecimal.valueOf(0.00));
        creditLimitResponse.setAvailableAmount(NumberUtil.divide(account.getAclAvailableLimit(), 100));
        creditLimitResponse.setStartLoanAmount(NumberUtil.divide(500, 1));
        creditLimitResponse.setUid(ua.getUid());
        if (!account.getAccounts().isEmpty()) {
            AccountDetailOutBo accountDetail = account.getAccounts().get(0);
            creditLimitResponse.setUsedAmount(NumberUtil.divide(accountDetail.getUsedLimit(), 100));
            creditLimitResponse.setEffectiveDate(DateUtil.formatDate(accountDetail.getAccoCreatedDate(), "yyyy-MM-dd"));
            creditLimitResponse.setExpireDate(DateUtil.formatDate(accountDetail.getAccoExpireDate(), "yyyy-MM-dd"));
            creditLimitResponse.setAccoCreatedDate(accountDetail.getAccoCreatedDate());
            creditLimitResponse.setAccoExpireDate(accountDetail.getAccoExpireDate());
            creditLimitResponse.setStatus("ACTIVE".equals(accountDetail.getAccountStatus()) ? 1 : 0);
            creditLimitResponse.setAccountStatus(accountDetail.getAccountStatus());
        }
        // 判断用户是否注销,注销后更新状态和可用额度
        if (userService.isClosed(uid)) {
            log.info("用户id:{} channel:{} 已注销..", uid, channel);
            creditLimitResponse.setClosed(Indicator.Y.name());
            creditLimitResponse.setAvailableAmount(BigDecimal.ZERO);
        }
        Integer maxLoanPeriods = 0;
        //支持的期数
        final ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        List<Integer> enableList = Optional.ofNullable(channelConfig.getLendConfig().getStageList()).orElse(new ArrayList<>());
        // 借款路由耗时较高,部分渠道对响应时间敏感,不再调用资方路由,最大借款期数取渠道配置
        final boolean maxLoanPeriodsSkipLendRoute = configsUtil.commonInGray(CommonGraySwitch.MAX_LOAN_PERIODS_SKIP_LEND_ROUTE, channel, uid);
        //防止因为额度不足调用资方路由报错，先设置最大借款期数默认为12期
        if (account.getAclAvailableLimit() >= 50000 && !maxLoanPeriodsSkipLendRoute) {
            LendRouteOutBo lendRouteOut = lendBasicService.getLendRoute(uid, channel, null, null, userTradBusType.getBusineType()
                    , userTradBusType.getLightAssetChannel(), null, null);
            enableList = Lists.newArrayList();

            if (lendRouteOut != null && !CollectionUtils.isEmpty(lendRouteOut.getStageList())) {
                creditLimitResponse.setStartLoanAmount(NumberUtil.divide(lendRouteOut.getMinLend(), 100));
                for (StageBo stageBo : lendRouteOut.getStageList()) {
                    if (stageBo.isEnable()) {
                        enableList.add(stageBo.getStage());
                        maxLoanPeriods = maxLoanPeriods > stageBo.getStage() ? maxLoanPeriods : stageBo.getStage();
                    }
                }
            }
        }

        creditLimitResponse.setMaxLoanPeriods(maxLoanPeriods == 0 ? enableList.stream().max(Comparator.comparing(i -> i)).get() : maxLoanPeriods);
        if (configsUtil.filterRiskPeriodChannels(channel)) {
            // 过滤风险期数
            final List<Integer> riskAvailablePeriod = riskBizCoreDelegator.riskAvailablePeriod(uid, ua.getLawid(), channel);
            creditLimitResponse.setSupportPeriods(enableList.stream().filter(stage -> CollectionUtils.isEmpty(riskAvailablePeriod) || riskAvailablePeriod.contains(stage)).collect(Collectors.toList()));
        } else {
            creditLimitResponse.setSupportPeriods(enableList);
        }

        if (CollectionUtils.isNotEmpty(account.getAclFeeRates())) {
            final List<CreditLimitResponse.FeeRateResp> feeRateRespList = account.getAclFeeRates().stream().map(e ->
                    CreditLimitResponse.FeeRateResp.builder()
                            .annualFeeRate(e.getAnnualFeeRate())
                            .stage(e.getStage())
                            .feeRate(e.getFeeRate())
                            .build()).collect(Collectors.toList());
            // 兼容渠道定价上限
            pricingService.mergeCreditLimitChannelPricing(channel, feeRateRespList);
            creditLimitResponse.setFeeRateInfoList(feeRateRespList);
        }


        return creditLimitResponse;
    }

    @Override
    public CreditLimitResponse creditLimitQueryV2(String uid, String channel) {
        UserApply ua = this.getUserApply(uid, channel);
        CreditLimitResponse creditLimitResponse = new CreditLimitResponse();
        creditLimitResponse.setUserId(ua.getCuid());
        creditLimitResponse.setApplyNo(ua.getSerial());
        creditLimitResponse.setLawId(ua.getLawid());
        // 查询授信额度相关信息
        final CreditLimitBO creditLimitBO = creditQueryService.queryCreditLimit(channel, uid);
        if (creditLimitBO != null) {
            // 设置额度
            creditLimitResponse.setCreditAmount(NumberUtil.divide(NumberUtil.val(creditLimitBO.getCreditLimit()), 100));
            creditLimitResponse.setUsedAmount(NumberUtil.divide(NumberUtil.val(creditLimitBO.getUsedAmount()), 100));
            creditLimitResponse.setAvailableAmount(NumberUtil.divide(NumberUtil.val(creditLimitBO.getAvailableLimit()), 100));
            creditLimitResponse.setStartLoanAmount(NumberUtil.divide(NumberUtil.val(creditLimitBO.getMinLoanAmount()), 100));
            creditLimitResponse.setEffectiveDate(DateUtil.format(creditLimitBO.getAccountOpenTime(), "yyyy-MM-dd"));
            creditLimitResponse.setExpireDate(DateUtil.format(creditLimitBO.getExpireDate(), "yyyy-MM-dd"));
            creditLimitResponse.setAccoExpireDate(DateUtil.localDateTimeToDate(creditLimitBO.getExpireDate()));
            creditLimitResponse.setAccoCreatedDate(DateUtil.localDateTimeToDate(creditLimitBO.getAccountOpenTime()));
            creditLimitResponse.setStatus(AccountStatus.ACTIVE.equals(creditLimitBO.getAccountStatus()) ? 1 : 0);
            creditLimitResponse.setSupportPeriods(creditLimitBO.getSupportPeriods());
            if (CollectionUtils.isNotEmpty(creditLimitBO.getSupportPeriods())) {
                creditLimitResponse.setMaxLoanPeriods(creditLimitBO.getSupportPeriods().stream().max(Comparator.comparing(Integer::intValue)).orElse(null));
            }
            creditLimitResponse.setAccountStatus(Optional.ofNullable(creditLimitBO.getAccountStatus()).map(AccountStatus::name).orElse(null));
            creditLimitResponse.setUid(uid);
            // 设置定价
            if (CollectionUtils.isNotEmpty(creditLimitBO.getFeeRateInfoList())) {
                final List<CreditLimitResponse.FeeRateResp> feeRateRespList = creditLimitBO.getFeeRateInfoList().stream().map(feeRateInfo -> CreditLimitResponse.FeeRateResp.builder()
                                .stage(feeRateInfo.getStage())
                                .annualFeeRate(Optional.ofNullable(feeRateInfo.getAnnualFeeRate())
                                        .map(rate -> BigDecimalUtil.Divide(rate, 100).setScale(4, RoundingMode.DOWN)).map(BigDecimal::floatValue).orElse(0F))
                                .feeRate(Optional.ofNullable(feeRateInfo.getFeeRate())
                                        .map(rate -> BigDecimalUtil.Divide(rate, 100).setScale(4, RoundingMode.DOWN)).map(BigDecimal::floatValue).orElse(0F))
                                .build()
                        )
                        .collect(Collectors.toList());
                creditLimitResponse.setFeeRateInfoList(feeRateRespList);
            }
            // 注销
            if (creditQueryService.isUserCancelled(creditLimitBO.getUserStatus(), creditLimitBO.getUserAvailable())) {
                creditLimitResponse.setClosed(Indicator.Y.name());
            }
            // 管制
            creditLimitResponse.setBlocked(Optional.ofNullable(creditLimitBO.getBlocked()).map(cn.caijiajia.channelcoreapi.constants.Indicator::name).orElse(null));
        }
        return creditLimitResponse;
    }

    /**
     * 获取授信成功记录
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 授信记录
     */
    private UserApply getUserApply(String uid, String channel) {
        UserApply ua = userApplyWrapMapper.getUserApply(uid, channel);
        if (null == ua) {
            log.info("用户id:{} channel:{} 不存在授信记录..", uid, channel);
            throw new ServiceException(ChannelBusinessErrorEnum.USER_NOT_EXIST);
        }
        if (!CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus())) {
            log.info("用户id:{} channel:{} 最新授信记录未通过", uid, channel);
            throw new BizException(ChannelBusinessErrorEnum.CREDIT_NOT_PASS);
        }
        return ua;
    }
}
