package cn.caijiajia.channelcoreapi.service.credit;

import cn.caijiajia.channelcoreapi.api.handler.bean.credit.CreditApplyReq;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.CreditConfig;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.CommonGraySwitch;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.applycenter.CreditAuditStatus;
import cn.caijiajia.channelcoreapi.constants.credit.CreditApplyStatus;
import cn.caijiajia.channelcoreapi.constants.loan.OverdueStage;
import cn.caijiajia.channelcoreapi.constants.pricing.FeeType;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.constants.user.UserStatus;
import cn.caijiajia.channelcoreapi.convertor.CreditApplyRecordMapper;
import cn.caijiajia.channelcoreapi.convertor.CreditQueryMapping;
import cn.caijiajia.channelcoreapi.domain.applycenter.CreditApplyAuditBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditLimitBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditResultBO;
import cn.caijiajia.channelcoreapi.domain.pricing.FeeRateInfo;
import cn.caijiajia.channelcoreapi.domain.pricing.StagePricingBO;
import cn.caijiajia.channelcoreapi.domain.pricing.UserPricingBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.domain.user.UserBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.applycenter.IApplyCenterDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendCheckService;
import cn.caijiajia.channelcoreapi.service.pricing.PricingService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ConfigUtil;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.henginestarter.toolkit.function.BigDecimalUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 * 额度查询相关接口
 * </pre>
 *
 * @author 夏宇
 * @date 2025/1/16
 */
@Slf4j
@Service("apiCreditQueryService")
public class CreditQueryService {

    @Autowired
    private RiskAccountService riskAccountService;
    @Autowired
    private UserService userService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private PricingService pricingService;
    @Autowired
    private LendCheckService lendCheckService;
    @Autowired
    private CreditApplyRepository creditApplyRepository;
    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private ConfigUtil configUtil;

    /**
     * 查找进件记录
     *
     * @param channel              渠道
     * @param channelAccountIdList 渠道账户号
     * @return ApplyRecord
     */
    public List<CreditApplyRecord> findByChannelAndAccount(String channel, List<String> channelAccountIdList) {
        ValidateUtil.checkArgument(CollectionUtils.isNotEmpty(channelAccountIdList), ResponseEnum.PARAM_ERROR, "渠道账户号不能为空");
        return creditApplyRepository.findByChannelAndAccount(channel, channelAccountIdList);
    }

    /**
     * 查找进件记录
     *
     * @param channel     渠道
     * @param applySerial 进件流水号
     * @return ApplyRecord
     */
    public CreditApplyRecord findApplyRecord(String channel, String applySerial) {
        return creditApplyRepository.findByChannelAndRequestSerial(channel, applySerial);
    }


    /**
     * 查找进件记录
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return ApplyRecord
     */
    public CreditApplyRecord findAcceptApplyRecord(String channel, String uid) {
        return creditApplyRepository.findAcceptByChannelAndUid(channel, uid);
    }

    /**
     * 查找进件记录
     *
     * @param uid     用户id
     * @return ApplyRecord
     */
    public List<CreditApplyRecord> findAcceptListByUid(String uid) {
        return creditApplyRepository.findAcceptListByUid(uid);
    }

    /**
     * 查询AC进件审核记录
     *
     * @param creditApplyBO 进件对象
     * @return CreditApplyAuditBO
     */
    @Tracking(trackingNode = TrackingNode.API_APPLY_APPLY_RESULT, respFunction = "fillTrackingByCreditApplyAuditBO")
    public CreditApplyAuditBO getApplySubmitRecord(@TrackingParam(method = "fillTrackingByCreditApplyBO") CreditApplyBO creditApplyBO) {
        final String channel = creditApplyBO.getChannel();
        final String applySerial = creditApplyBO.getApplySerial();
        final CreditApplyRecord creditApplyRecord = creditApplyRepository.findByChannelAndRequestSerialWithoutNull(channel, applySerial);
        final IApplyCenterDelegator applyCenterDelegator = delegatorFactory.getDelegator(IApplyCenterDelegator.class);
        return applyCenterDelegator.getApplySubmitRecord(creditApplyRecord.getUid(), creditApplyRecord.getLawId());
    }

    /**
     * 分区分页查询待提交授信记录
     *
     * @param shardingTotal 总分区
     * @param shardingItem  当前分区
     * @param limit         条数
     * @return List<CreditApplyRecord>
     */
    public List<CreditApplyRecord> getPreProcessData(Integer shardingTotal, Integer shardingItem, int limit) {
        return creditApplyRepository.findPreProcessingRecord(shardingTotal, shardingItem, limit);
    }

    /**
     * 授信结果查询
     *
     * @param channel     渠道
     * @param cuid        渠道用户Id
     * @param applySerial 渠道进件流水号
     * @return CreditLimitBO
     */
    public CreditResultBO queryCreditResult(String channel, String cuid, String applySerial) {
        // 查询进件记录
        final CreditApplyRecord creditApplyRecord = this.findApplyRecord(channel, applySerial);
        if (creditApplyRecord == null) {
            throw new ApiBizException(ResponseEnum.CREDIT_RECORD_EXIST);
        }
        CreditResultBO creditResultBO;
        CreditApplyStatus creditStatus = creditApplyRecord.getCreditStatus();
        // 进件成功查额度
        if (creditStatus == CreditApplyStatus.ACCEPTED) {
            CreditLimitBO creditLimitBO = this.queryCreditLimit(channel, cuid, applySerial);
            creditResultBO = CreditQueryMapping.INSTANCE.convertCreditResultBO(creditLimitBO);
        } else {
            creditResultBO = new CreditResultBO();
            CreditAuditStatus creditAuditStatus = CreditApplyRecordMapper.INSTANCE.mapCreditAuditStatus(creditApplyRecord.getCreditApplyInfo());
            if (creditAuditStatus == CreditAuditStatus.DENIED) {
                enhanceNextApplyTimeAfterReject(channel, creditApplyRecord, creditResultBO);
            }
            creditResultBO.setCuid(cuid);
            creditResultBO.setApplySerial(applySerial);
        }
        final String creditApplyInfo = creditApplyRecord.getCreditApplyInfo();
        if (StrUtil.isNotBlank(creditApplyInfo)) {
        	JSONObject applyJsono = null;
        	try {
        		applyJsono = JSON.parseObject(creditApplyInfo);
        		creditResultBO.setCreditApplyExtendFacts(Optional.ofNullable(applyJsono)
                  	   .map(json-> json.getJSONObject("creditApplyExtendFacts"))
                        .map(json -> json.toJavaObject(CreditApplyReq.CreditApplyChannelExtendFacts.class))
                 	   .orElse(null));
			} catch (Exception e) {
				log.warn("creditApplyInfo invalid error",e);
			}
        }
        creditResultBO.setCode(creditApplyRecord.getCode());
        creditResultBO.setMsg(creditStatus.getMessage());
        creditResultBO.setCreditStatus(creditStatus);
        creditResultBO.setLawId(creditApplyRecord.getLawId());
        creditResultBO.setCuid(creditApplyRecord.getCuid());
        return creditResultBO;
    }

    /**
     * 授信冷静期后的可申请时间
     * @param channel 渠道名
     * @param creditApplyRecord 进件记录
     * @param creditResultBO 授信信息
     */
    private void enhanceNextApplyTimeAfterReject(String channel, CreditApplyRecord creditApplyRecord, CreditResultBO creditResultBO) {
        // 加载渠道配置
        final CreditConfig creditConfig = channelConfigService.getCreditConfig(channel);
        Integer nextApplyTimeAfterReject = creditConfig.getNextApplyTimeAfterReject();
        if(nextApplyTimeAfterReject != null) {
            LocalDateTime nextApplyTime = creditApplyRecord.getCreatedAt().plusDays(nextApplyTimeAfterReject);
            creditResultBO.setNextApplyTimeAfterReject(nextApplyTime);
        }
    }

    /**
     * 查询授信额度
     *
     * @param channel     渠道
     * @param cuid        渠道用户id
     * @param applySerial 渠道进件流水号
     * @return CreditLimitBO
     */
    public CreditLimitBO queryCreditLimit(String channel, String cuid, String applySerial) {
        // 根据cuid 或 applySerial 查询内部uid
        String uid = userService.getUidWithClosedOrThrow(channel, cuid, applySerial);
        // 查询额度信息
        final CreditLimitBO creditLimitBO = this.queryCreditLimit(channel, uid);
        // 设置进件信息
        this.enhanceApplyInfo(channel, uid, creditLimitBO);
        return creditLimitBO;
    }

    /**
     * 查询授信额度
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return CreditLimitBO
     */
    public CreditLimitBO queryCreditLimit(String channel, String uid) {
        // 查询额度账户
        RiskAccountLimitBO riskAccountLimitBO = riskAccountService.queryRiskAccountLimit(channel, uid);
        // 获取定价信息
        UserPricingBO userPricingInfo = pricingService.getUserPricingInfo(uid, channel);
        // 获取用户信息
        UserBO userInfo = userService.getUserInfoUidAndChannel(uid, channel);
        // 转换为业务对象
        ValidateUtil.checkArgument(riskAccountLimitBO != null && userPricingInfo != null && userInfo != null, ResponseEnum.USER_NO_CREDIT);
        return this.convertCreditLimitBO(riskAccountLimitBO, userPricingInfo, userInfo, channel);
    }

    /**
     * 设置进件信息
     *
     * @param channel       渠道
     * @param uid           用户id
     * @param creditLimitBO 授信信息
     */
    private void enhanceApplyInfo(String channel, String uid, CreditLimitBO creditLimitBO) {
        // 获取最新一条授信记录
        CreditApplyRecord creditApplyRecord = creditApplyRepository.findLatestByChannelAndUid(channel, uid);
        ValidateUtil.checkArgument(creditApplyRecord != null, ResponseEnum.USER_NO_CREDIT);
        creditLimitBO.setLawId(creditApplyRecord.getLawId());
        creditLimitBO.setApplySerial(creditApplyRecord.getRequestSerial());
        creditLimitBO.setCuid(creditApplyRecord.getCuid());
    }

    /**
     * @param riskAccountLimitBO 额度对象
     * @param userPricingInfo    定价对象
     * @param userInfo           用户对象
     * @param channel            渠道
     * @return CreditLimitBO
     */
    private CreditLimitBO convertCreditLimitBO(RiskAccountLimitBO riskAccountLimitBO, UserPricingBO userPricingInfo, UserBO userInfo, String channel) {
        final LendConfig lendConfig = channelConfigService.getLendConfig(channel);
        CreditLimitBO creditLimitBO = new CreditLimitBO();
        creditLimitBO.setChannel(channel);
        creditLimitBO.setValidDate(riskAccountLimitBO.getCreatedDate());
        creditLimitBO.setValidDateStamp(DateUtil.toEpochMilli(riskAccountLimitBO.getCreatedDate()));
        // 用户数据
        creditLimitBO.setUid(userInfo.getUid());
        creditLimitBO.setUserStatus(userInfo.getStatus());
        creditLimitBO.setUserAvailable(userInfo.getUserAvailable());
        creditLimitBO.setMobile(userInfo.getMobile());
        // 账户数据
        creditLimitBO.setAccountStatus(riskAccountLimitBO.getAccountStatus());
        creditLimitBO.setCreditLimit(riskAccountLimitBO.getRiskCreditAcl());
        creditLimitBO.setAvailableLimit(riskAccountLimitBO.getRiskAvailableAcl());
        creditLimitBO.setExpireDate(riskAccountLimitBO.getExpireDate());
        creditLimitBO.setExpireDateStamp(DateUtil.toEpochMilli(riskAccountLimitBO.getExpireDate()));
        creditLimitBO.setAccountOpenTime(riskAccountLimitBO.getCreatedDate());
        creditLimitBO.setUsedAmount(riskAccountLimitBO.getUsedLimit());
        creditLimitBO.setBusinessType(riskAccountLimitBO.getBusinessType());
        // 借款金额上下限
        creditLimitBO.setMinLoanAmount(lendConfig.getMinLoanAmount());
        creditLimitBO.setMaxLoanAmount(lendConfig.getMaxLoanAmount());
        creditLimitBO.setLoanAmountStep(lendConfig.getLoanAmountStep());
        // 支持期数列表
        List<Integer> supportPeriods;
        final boolean creditLimitSkipRiskAvailablePeriod = configUtil.commonInGray(CommonGraySwitch.CREDIT_LIMIT_SKIP_RISK_AVAILABLE_PERIOD, channel, userInfo.getUid());
        if (creditLimitSkipRiskAvailablePeriod) {
            // 额度查询跳过风控期数校验
            supportPeriods = lendConfig.getLendStageList();
        } else {
            supportPeriods = lendCheckService.supportStageList(channel, userInfo.getUid(), lendConfig);
        }
        creditLimitBO.setSupportPeriods(supportPeriods);
        // 定价信息
        final List<FeeRateInfo> feeRateInfos = this.enhancePricingInfo(creditLimitBO, userPricingInfo);
        creditLimitBO.setFeeRateInfoList(feeRateInfos);
        // 管制信息
        if (CollectionUtils.isNotEmpty(riskAccountLimitBO.getBlockCodeList())) {
            creditLimitBO.setBlocked(Indicator.Y);
            Date date = riskAccountLimitBO.getBlockCodeList().stream()
                    .max(Comparator.comparing(RiskAccountBlockCodeBO::getExpireDate))
                    .map(RiskAccountBlockCodeBO::getExpireDate).orElse(null);
            creditLimitBO.setBlockEndDate(LocalDateTimeUtil.of(date));
            creditLimitBO.setAvailableLimit(0);
        }
        // 设置逾期
        if (riskAccountLimitBO.getRiskAccount() != null) {
            final String exceedStatus = riskAccountLimitBO.getRiskAccount().getExceedStatus();
            if (OverdueStage.isOverdue(exceedStatus)) {
                creditLimitBO.setAccountStatus(AccountStatus.OVERDUE);
            }
        }
        // 兜底可用额度
        if (userService.isUserUnavailable(userInfo) || !AccountStatus.ACTIVE.equals(creditLimitBO.getAccountStatus())) {
            log.info("AvailableLimit ignore by userStatus={}, accountStatus={}", creditLimitBO.getUserStatus(), creditLimitBO.getAccountStatus());
            creditLimitBO.setAvailableLimit(0);
        }
        return creditLimitBO;
    }


    /**
     * 设置费率信息
     *
     * @param creditLimitBO   额度业务对象
     * @param userPricingInfo 定价业务对象
     */
    private List<FeeRateInfo> enhancePricingInfo(CreditLimitBO creditLimitBO, UserPricingBO userPricingInfo) {
        if (userPricingInfo == null
                || CollectionUtils.isEmpty(userPricingInfo.getStagePricingBOList())
                || CollectionUtils.isEmpty(creditLimitBO.getSupportPeriods())) {
            log.info("enhancePricingInfo ignore by param null: userPricingInfo={}, supportPeriods={}",
                    userPricingInfo, creditLimitBO.getSupportPeriods());
            return Lists.newArrayList();
        }

        // 过滤期数
        final List<StagePricingBO> stagePricingBOList = userPricingInfo.getStagePricingBOList().stream()
                .filter(stagePricingBO -> creditLimitBO.getSupportPeriods().contains(stagePricingBO.getStageNo()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(stagePricingBOList)) {
            final String supportPeriods = creditLimitBO.getSupportPeriods().toString();
            log.info("enhancePricingInfo Not support stageNo {}", supportPeriods);
            return Lists.newArrayList();
        }

        // 兼容渠道定价上限
        pricingService.mergeChannelPricing(creditLimitBO.getChannel(), stagePricingBOList);

        // 构建对象
        List<FeeRateInfo> feeRateInfoList = new ArrayList<>();
        final Map<Integer, List<StagePricingBO>> stagePricingGroup = stagePricingBOList.stream().collect(Collectors.groupingBy(StagePricingBO::getStageNo));

        for (Map.Entry<Integer, List<StagePricingBO>> entry : stagePricingGroup.entrySet()) {
            final List<StagePricingBO> stagePricingList = entry.getValue();
            if (CollectionUtils.isEmpty(stagePricingList)) {
                continue;
            }

            FeeRateInfo feeRateInfo = new FeeRateInfo();
            feeRateInfo.setStage(entry.getKey());

            Optional<StagePricingBO> feeRateOpt = stagePricingList.stream()
                    .filter(stagePricingBO -> FeeType.FEE_RATE.getCode().equals(stagePricingBO.getFeeType()))
                    .findFirst();

            Optional<StagePricingBO> annualFeeRateOpt = stagePricingList.stream()
                    .filter(stagePricingBO -> FeeType.ANNUAL_FEE_RATE.getCode().equals(stagePricingBO.getFeeType()))
                    .findFirst();

            feeRateOpt.ifPresent(stagePricingBO -> {
                BigDecimal feeRate = BigDecimalUtil.Multiply(stagePricingBO.getFeeValue(), 100).setScale(4, RoundingMode.DOWN);
                BigDecimal dayFeeRate = BigDecimalUtil.Divide(feeRate, 30).setScale(4, RoundingMode.DOWN);
                feeRateInfo.setFeeRate(feeRate);
                feeRateInfo.setDayFeeRate(dayFeeRate);
            });

            annualFeeRateOpt.ifPresent(stagePricingBO -> {
                BigDecimal annualFeeRate = BigDecimalUtil.Multiply(stagePricingBO.getFeeValue(), 100).setScale(4, RoundingMode.DOWN);
                feeRateInfo.setAnnualFeeRate(annualFeeRate);
            });

            // 设置默认值
            if (feeRateInfo.getFeeRate() == null) {
                feeRateInfo.setFeeRate(BigDecimal.ZERO);
            }
            if (feeRateInfo.getDayFeeRate() == null) {
                feeRateInfo.setDayFeeRate(BigDecimal.ZERO);
            }
            if (feeRateInfo.getAnnualFeeRate() == null) {
                feeRateInfo.setAnnualFeeRate(BigDecimal.ZERO);
            }

            feeRateInfoList.add(feeRateInfo);
        }

        return feeRateInfoList;
    }

    /**
     * 判断用户是否注销
     *
     * @param userStatus    用户状态
     * @param userAvailable 用户是否可用
     * @return 是否注销
     */
    public boolean isUserCancelled(UserStatus userStatus, Boolean userAvailable) {
        return userService.isUserCancelled(userStatus, userAvailable);
    }

}
