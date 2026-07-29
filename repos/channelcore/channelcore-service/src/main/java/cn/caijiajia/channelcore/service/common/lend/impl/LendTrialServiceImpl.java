package cn.caijiajia.channelcore.service.common.lend.impl;

import cn.caijiajia.channelcore.constants.enums.LendBizActionCode;
import cn.caijiajia.channelcore.dal.mybatis.dao.LendTrailLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.LendConfig;
import cn.caijiajia.channelcore.entity.config.LendRouteConfig;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.enums.ApiBusinessTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.enums.LendTrialStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.feecalculator.FeeCalculatorDelegator;
import cn.caijiajia.channelcore.integration.http.feign.lendengine.LendengineDelegator;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.UserTradBusineTypeOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialInBo;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialReq;
import cn.caijiajia.channelcore.service.bo.lend.LendTrialResp;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendTrialService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.LendScene;
import cn.caijiajia.channelcore.service.difference.lend.LendTrackingService;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendTrailActuator;
import cn.caijiajia.channelcoreapi.domain.equity.EquityLendTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialApplyBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendTrialResultBO;
import cn.caijiajia.channelcoreapi.service.FeeCalculatorService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendTrialService;
import cn.caijiajia.channelcoreapi.util.NumberUtil;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.req.LendSchemeTrailReq;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.lendengine.common.util.LendengineCommonUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 借款试算服务实现
 *
 * @author wangtaotao
 */
@Service
public class LendTrialServiceImpl implements ILendTrialService {

    /**
     * 预借款最小借款金额
     */
    private static final int PRE_MIN_LEND_AMOUNT = 50000;
    /**
     * 预借款最大借款金额
     */
    private static final int PRE_MAX_LEND_AMOUNT = 5000000;
    /**
     * 预借款借款金额步长
     */
    private static final int PRE_LEND_STEP = 10000;

    protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private LendengineDelegator lendengineDelegator;
    @Resource
    private LendTrailLogMapper lendTrailLogMapper;
    @Autowired
    private Configs configs;
    @Autowired
    private LendTrackingService lendTrackingService;
    @Autowired
    private FeeCalculatorDelegator feeCalculatorDelegator;
    @Autowired
    private EquityServiceProxy equityServiceProxy;

    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private LendTrialService lendTrialService;
    @Autowired
    private FeeCalculatorService feeCalculatorService;

    @Override
    public LendTrialResp lendTrial(LendTrialReq lendTrialReq, UserTradBusineTypeOutBo userTradBusType) {
        String channel = lendTrialReq.getChannel();
        LendRouteOutBo lendRouteOutBo = null;
        LendSchemeTrailResp lendSchemeTrailResp = null;
        EquityLendTrialBO equityLendTrialBO = null;
        String status = LendTrialStatusEnum.FAIL.name();
        String message = LendTrialStatusEnum.FAIL.getDescribe();
        try {
            // 是否选择权益判断
            cn.caijiajia.channelcoreapi.config.LendConfig lendConfig = getLendConfig(channel);
            Indicator chooseEquityLend = equityServiceProxy.canUseEquityLend(channel, lendTrialReq.getUid(), lendTrialReq.getChannelSupportEquityLend(), lendConfig);
            // 借款路由
            LendTrialInBo lendTrialInBo = new LendTrialInBo()
                    .setLendTrialReq(lendTrialReq)
                    .setUserTradBusType(userTradBusType)
                    .setChannel(channel)
                    .setChooseEquityLend(chooseEquityLend)
                    .setLendConfigNew(lendConfig);
            lendRouteOutBo = lendTrackingService.tracking(lendTrialInBo, this::lendRoute,
                    LendBizActionCode.TRADE_APILEND_TRIAL_ROUTE,lendTrialReq.getUid(),channel,lendTrialReq.getLoanLifeToken());

            // 借款试算
            lendTrialInBo.setLendRouteOutBo(lendRouteOutBo);
            lendSchemeTrailResp = lendTrackingService.tracking(lendTrialInBo, this::lendSchemeTrailProxy,
                    LendBizActionCode.TRADE_APILEND_TRIAL_REPAYPLAN,lendTrialReq.getUid(),channel,lendTrialReq.getLoanLifeToken());

            message = LendTrialStatusEnum.SUCCESS.getDescribe();
            status = LendTrialStatusEnum.SUCCESS.name();
            // 权益借款试算结果
            if (chooseEquityLend == Indicator.Y && Indicator.Y == lendRouteOutBo.getCanUseEquity()) {
                equityLendTrialBO = equityServiceProxy.getEquityLendTrialBO(lendTrialReq, lendConfig, lendRouteOutBo);
                if (equityLendTrialBO == null) {
                    logger.error("权益借款试算结果为空");
                }
            }
        } catch (Exception se) {
            if (se instanceof ServiceException) {
                message = ((ServiceException) se).getMessage();
            } else {
                message = se.getMessage();
            }
            throw se;
        } finally {
            LendRouteConfig lendRouteConfig = configs.getLendRouteConfig().get(channel);
            // 记录试算日志
            LendTrailLog lendTrailLog = new LendTrailLog();
            lendTrailLog.setSerial(lendTrialReq.getSerial());
            lendTrailLog.setChannel(lendTrialReq.getChannel());
            lendTrailLog.setUid(lendTrialReq.getUid());
            lendTrailLog.setCuid(lendTrialReq.getCuid());
            lendTrailLog.setAmount(lendTrialReq.getAmount().longValue());
            lendTrailLog.setStage(lendTrialReq.getStage());
            if (lendRouteOutBo != null) {
                lendTrailLog.setBank(lendRouteOutBo.getAssetBank());
                lendTrailLog.setAssetId(lendRouteOutBo.getAssetProductId());
                //是否借款提交取试算路由结果
                if (Objects.nonNull(lendRouteConfig)) {
                    lendTrailLog.setLendRoute(JSON.toJSONString(lendRouteOutBo));
                }
            }
            lendTrailLog.setStatus(status);
            lendTrailLog.setMessage(message);
            lendTrailLog.setExtInfo(lendTrialReq.getExtInfo());
            if (equityLendTrialBO != null && equityLendTrialBO.getEquityInfo() != null && equityLendTrialBO.getEquityInfo().getChannelEquitySubItem() != null) {
                lendTrailLog.setEquityToken(equityLendTrialBO.getEquityInfo().getEquityToken());
                lendTrailLog.setProductCode(equityLendTrialBO.getEquityInfo().getProductCode());
                lendTrailLog.setEquityCode(equityLendTrialBO.getEquityInfo().getChannelEquitySubItem().getEquityCode());
            }
            lendTrailLogMapper.insertSelective(lendTrailLog);
        }
        List<LendTrialResp.PlanResp> list = Lists.newArrayList();
        for (RepayPlanBo plan : lendSchemeTrailResp.getRepayPlans()) {
            list.add(LendTrialResp.PlanResp.builder()
                    .fee(plan.getFee())
                    .amount(plan.getRepayAmount())
                    .repaymentDate(plan.getRepayDate().getTime())
                    .principal(plan.getLendAmount())
                    .period(plan.getStageIdx())
                    .warrantyFee(plan.getWarrantyFee())
                    .preferential(plan.getPreferential())
                    .amcFee(plan.getAmcFee())
                    .originalAmcFee(plan.getOriginalAmcFee())
                    .couponAmcFee(plan.getCouponAmcFee())
                    .build());
        }

        LendTrialResp lendTrialResp = LendTrialResp.builder()
                .fee(lendSchemeTrailResp.getTotalFee())
                .feeRate(calMonthFeeRate(lendSchemeTrailResp.getTotalRepayAmount() - lendSchemeTrailResp.getTotalLendAmount(), lendSchemeTrailResp.getTotalLendAmount(), lendSchemeTrailResp.getRepayPlans().size()))
                .totalLendAmount(lendSchemeTrailResp.getTotalLendAmount())
                .totalRepayAmount(lendSchemeTrailResp.getTotalRepayAmount())
                .totalAmcFee(lendSchemeTrailResp.getTotalAmcFee())
                .feeType(lendSchemeTrailResp.getFeeType())
                .assetBank(lendRouteOutBo.getAssetBank())
                .customerIRR(lendSchemeTrailResp.getCustomerIRR())
                .realAnnualFeeRate(lendSchemeTrailResp.getRealAnnualFeeRate())
                .actualAnnualFeeRate(lendSchemeTrailResp.getActualAnnualFeeRate())
                .planResps(list)
                .totalPrincipal(lendSchemeTrailResp.getTotalLendAmount())
                .totalWarrantyFee(lendSchemeTrailResp.getTotalWarrantyFee())
                .totalFee(lendSchemeTrailResp.getTotalFee())
                .capitalIRRPreposition(lendSchemeTrailResp.getCapitalIRRPreposition())
                .totalStage(lendTrialReq.getStage())
                .build();
        if (equityLendTrialBO != null) {
            EquityLendTrialVO equityLendTrialVO = JSON.parseObject(JSON.toJSONString(equityLendTrialBO), EquityLendTrialVO.class);
            lendTrialResp.setEquityLendTrialInfo(equityLendTrialVO);
        }
        return lendTrialResp;
    }

    private cn.caijiajia.channelcoreapi.config.LendConfig getLendConfig(String channel) {
        try {
            cn.caijiajia.channelcoreapi.config.LendConfig lendConfig = channelConfigService.getLendConfig(channel);
            return lendConfig;
        } catch (Exception e) {
            logger.error("渠道配置获取失败channel[]",  channel);
            return null;
        }
    }


    @Override
    public LendTrialResp lendTrialWithoutUid(LendTrialReq lendTrialReq) {
        LoanTrialResp loanTrialResp = this.loanTrial(lendTrialReq);
        // 还款计划映射
        List<LendTrialResp.PlanResp> lendTrialPlanList = Lists.newArrayList();
        final List<TrialStagePlan> trialStagePlans = loanTrialResp.getTrialStagePlans();
        for (TrialStagePlan plan : trialStagePlans) {
            final LendTrialResp.PlanResp lendTrialPlan = LendTrialResp.PlanResp.builder()
                    .fee(plan.getInterest())
                    .amount(plan.getTotalAmount())
                    .repaymentDate(Optional.ofNullable(plan.getRepaymentDate()).map(Date::getTime).orElse(null))
                    .principal(plan.getPrincipal())
                    .period(plan.getStageNo())
                    .warrantyFee(plan.getWarrantyFee())
                    .preferential(plan.getCouponPrincipal() + plan.getCouponInterest() + plan.getCouponWarrantyFee())
                    .build();
            lendTrialPlanList.add(lendTrialPlan);
        }
        // 试算结果映射
        LendTrialResp lendTrialResp = new LendTrialResp();
        lendTrialResp.setFee(loanTrialResp.getTotalInterest());
        lendTrialResp.setFeeRate(Optional.ofNullable(loanTrialResp.getAnnualFeeRate()).map(it -> it.divide(BigDecimal.valueOf(12), 4, RoundingMode.HALF_UP)).map(BigDecimal::doubleValue).orElse(null));
        lendTrialResp.setCustomerIRR(loanTrialResp.getAnnualFeeRate());
        lendTrialResp.setTotalRepayAmount(loanTrialResp.getTotalAmount());
        lendTrialResp.setTotalLendAmount(loanTrialResp.getApplyPrincipal());
        lendTrialResp.setActualAnnualFeeRate(loanTrialResp.getActualAnnualFeeRate());
        lendTrialResp.setRealAnnualFeeRate(loanTrialResp.getRealAnnualFeeRate());
        lendTrialResp.setTotalPrincipal(loanTrialResp.getPrincipal());
        lendTrialResp.setTotalFee(loanTrialResp.getTotalInterest());
        lendTrialResp.setTotalWarrantyFee(loanTrialResp.getTotalWarrantyFee());
        lendTrialResp.setTotalStage(loanTrialResp.getTotalStage());
        lendTrialResp.setPlanResps(lendTrialPlanList);
        return lendTrialResp;
    }

    /**
     * 借款试算-feecalculato
     *
     * @param lendTrialReq
     * @return LoanTrialResp
     */
    private LoanTrialResp loanTrial(LendTrialReq lendTrialReq) {
        final String channel = lendTrialReq.getChannel();
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        final String lendProduct = channelConfig.getLendConfig().getLendProduct();
        String status = LendTrialStatusEnum.FAIL.name();
        String message = LendTrialStatusEnum.FAIL.getDescribe();
        LoanTrialResp loanTrialResp;
        try {
            this.verifyParameter(lendTrialReq);
            loanTrialResp = feeCalculatorDelegator.getLoanTrial(lendTrialReq.getSerial(), channel, lendTrialReq.getUid(), lendTrialReq.getAmount(),
                    lendTrialReq.getStage(), lendTrialReq.getAnnualFeeRate(), lendProduct);
            message = LendTrialStatusEnum.SUCCESS.getDescribe();
            status = LendTrialStatusEnum.SUCCESS.name();
        } catch (Exception e) {
            logger.warn("feecalculator借款试算失败-试算异常", e);
            String code =ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode();
            message = ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg();
            if  (e instanceof ServiceException) {
                ServiceException se = (ServiceException) e;
                code = se.getErrorCode();
                message = se.getMessage();
            }
            throw new ServiceException(code,message);
        } finally {
            // 记录试算日志
            LendTrailLog lendTrailLog = new LendTrailLog();
            lendTrailLog.setSerial(lendTrialReq.getSerial());
            lendTrailLog.setChannel(lendTrialReq.getChannel());
            lendTrailLog.setUid(lendTrialReq.getUid());
            lendTrailLog.setCuid(lendTrialReq.getCuid());
            lendTrailLog.setAmount(lendTrialReq.getAmount().longValue());
            lendTrailLog.setStage(lendTrialReq.getStage());
            lendTrailLog.setStatus(status);
            lendTrailLog.setMessage(message);
            lendTrailLog.setExtInfo(lendTrialReq.getExtInfo());
            lendTrailLog.setLendScene(LendScene.PRE_LEND.name());
            lendTrailLogMapper.insertSelective(lendTrailLog);
        }
        if (null == loanTrialResp || CollectionUtils.isEmpty(loanTrialResp.getTrialStagePlans())) {
            logger.warn("feecalculator借款试算失败-试算结果为空");
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode(), ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg());
        }
        return loanTrialResp;
    }

    private void verifyParameter(LendTrialReq request) {
        // 金额校验
        final Integer amount = request.getAmount();
        if (amount < PRE_MIN_LEND_AMOUNT || amount > PRE_MAX_LEND_AMOUNT) {
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "不支持借据金额");
        }
        // 校验借款步长
        if (amount % PRE_LEND_STEP != 0) {
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "借据金额需要是100的倍数");
        }
        // 期数校验
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(HttpReqContextLocal.getChannel());
        final List<Integer> supportStageList = Optional.ofNullable(channelConfig).map(ChannelConfig::getLendConfig).map(LendConfig::getStageList).orElse(Lists.newArrayList());
        if (!supportStageList.contains(request.getStage())) {
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "不支持的期数");
        }
    }

    /**
     * 借款试算
     * @param lendTrialInBo
     * @return
     */
    private LendSchemeTrailResp lendSchemeTrail(LendTrialInBo lendTrialInBo){
        UserTradBusineTypeOutBo userTradBusType = lendTrialInBo.getUserTradBusType();
        LendTrialReq lendTrialReq = lendTrialInBo.getLendTrialReq();
        String channel = lendTrialInBo.getChannel();
        LendRouteOutBo lendRouteOutBo = lendTrialInBo.getLendRouteOutBo();
        LendSchemeTrailResp lendSchemeTrailResp;
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(channel);
        LendSchemeTrailReq lendSchemeTrailReq = new LendSchemeTrailReq();
        lendSchemeTrailReq.setAssetBank(lendRouteOutBo.getAssetBank());
        lendSchemeTrailReq.setAssetProductId(lendRouteOutBo.getAssetProductId());
        lendSchemeTrailReq.setLendAmount(lendTrialReq.getAmount());
        lendSchemeTrailReq.setStage(lendTrialReq.getStage());
        //lendSchemeTrailReq.setLendAccountType(lendTrialReq.getPrePayType());
        lendSchemeTrailReq.setUid(lendTrialReq.getUid());
        lendSchemeTrailReq.setBizType(lendTrialReq.getPrePayType());
        lendSchemeTrailReq.setBizSerial(lendBasicService.refreshLendBizSerial(channel, lendTrialReq.getUid(), false));
        lendSchemeTrailReq.setLendSource(channelConfig.getLendConfig().getLendSource());
        //2021-5-24账户隔离后需要传产品
        if (userTradBusType != null && ApiBusinessTypeEnum.API_ASSET.name().equals(userTradBusType.getBusineType())
                && Objects.nonNull(channelConfig.getLendConfig())) {
            String lendProduct = channelConfig.getLendConfig().getLendProduct();
            lendSchemeTrailReq.setProduct(lendProduct);
            lendSchemeTrailReq.setProductCd(lendProduct);
        }
        lendSchemeTrailReq.setCouponId(lendRouteOutBo.getCouponId());
        if (Indicator.isTrue(lendTrialInBo.getChooseEquityLend())) {
            lendSchemeTrailReq.setSupportEquity(Boolean.TRUE);
        }

        try {
            lendSchemeTrailResp = lendengineDelegator.trailLendScheme(LendengineCommonUtils.toMap(JSON.toJSONString(lendSchemeTrailReq)));
        } catch (Exception e) {
            logger.warn("lendengine借款试算失败", e);
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode(), ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg());
        }

        if (null == lendSchemeTrailResp || lendSchemeTrailResp.getRespCode() != 200) {
            logger.warn("lendengine借款试算失败");
            throw new ServiceException(ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getCode(), lendSchemeTrailResp != null ? lendSchemeTrailResp.getRespMsg() : ChannelBusinessErrorEnum.LEND_TRIAL_FAIL.getMsg());
        }

        return lendSchemeTrailResp;
    }

    /**
     * 借款路由
     * @param lendTrialInBo
     * @return
     */
    private LendRouteOutBo lendRoute(LendTrialInBo lendTrialInBo){
        UserTradBusineTypeOutBo userTradBusType = lendTrialInBo.getUserTradBusType();
        LendTrialReq lendTrialReq = lendTrialInBo.getLendTrialReq();
        String channel = lendTrialInBo.getChannel();
        LendRouteOutBo lendRouteOutBo;
        if (userTradBusType != null && ApiBusinessTypeEnum.API_LIGHT.name().equals(userTradBusType.getBusineType())) {
            lendRouteOutBo = lendBasicService.getLendRoute(lendTrialReq.getUid(), channel, lendTrialReq.getAmount(), lendTrialReq.getStage()
                    , userTradBusType.getBusineType(), userTradBusType.getLightAssetChannel(), lendTrialReq.getCouponId(), lendTrialInBo.getChooseEquityLend());
        } else
            lendRouteOutBo = lendBasicService.getLendRoute(lendTrialReq.getUid(), channel, lendTrialReq.getAmount(),
                    lendTrialReq.getStage(), null, null, lendTrialReq.getCouponId(), lendTrialInBo.getChooseEquityLend());
        //校验期数
        lendBasicService.lendRouteCheckStageV2(lendRouteOutBo, lendTrialReq.getStage(), channel);
        return lendRouteOutBo;
    }

    private Double calMonthFeeRate(Integer totalFee, Integer totalLendAmount, Integer months) {
        BigDecimal feeDecimal = new BigDecimal(totalFee);
        BigDecimal lendAmount = new BigDecimal(totalLendAmount * months);
        Double value = feeDecimal.divide(lendAmount, 5, BigDecimal.ROUND_HALF_UP).setScale(4, RoundingMode.HALF_EVEN).doubleValue();
        return value;
    }


    /**
     * 借款试算
     * @param lendTrialInBo 借款试算业务对象
     * @return 借款试算结果
     */
    private LendSchemeTrailResp lendSchemeTrailProxy(LendTrialInBo lendTrialInBo){
        LendTrialApplyBO lendTrialApplyBO = this.convertLendTrialApplyBO(lendTrialInBo);
        // 设置试算执行方
        lendTrialApplyBO = lendTrialService.fillLendTrialActuator(lendTrialApplyBO);
        if (LendTrailActuator.BY_SELF.equals(lendTrialApplyBO.getLendTrailActuator())) {
            // 自行试算,直接调用feecalculator
            final LendTrialResultBO lendTrialResultBO = feeCalculatorService.getLoanTrial(lendTrialApplyBO, lendTrialInBo.getLendConfigNew());
            return this.convertLendSchemeTrailResp(lendTrialResultBO);
        }
        // 默认调用lendengine
        return lendSchemeTrail(lendTrialInBo);
    }

    /**
     * 转换借款试算结果
     *
     * @param lendTrialResultBO 还款试算结果
     * @return LendSchemeTrailResp
     */
    private LendSchemeTrailResp convertLendSchemeTrailResp(LendTrialResultBO lendTrialResultBO) {
        LendSchemeTrailResp lendSchemeTrailResp = new LendSchemeTrailResp();
        lendSchemeTrailResp.setFeeRate(NumberUtil.divide(lendTrialResultBO.getInterestRate(), new BigDecimal(12)).toString());
        lendSchemeTrailResp.setTotalLendAmount(lendTrialResultBO.getPrincipal());
        lendSchemeTrailResp.setTotalRepayAmount(lendTrialResultBO.getAmount());
        lendSchemeTrailResp.setTotalInterest(lendTrialResultBO.getFee());
        lendSchemeTrailResp.setTotalFee(lendTrialResultBO.getFee());
        lendSchemeTrailResp.setTotalWarrantyFee(lendTrialResultBO.getWarrantyFee());
        lendSchemeTrailResp.setRealAnnualFeeRate(lendTrialResultBO.getInterestRate());
        lendSchemeTrailResp.setActualAnnualFeeRate(lendTrialResultBO.getInterestRate());
        lendSchemeTrailResp.setCustomerIRR(NumberUtil.multiply(lendTrialResultBO.getInterestRate(), new BigDecimal(100), 4));
        lendSchemeTrailResp.setRespCode(Optional.ofNullable(lendTrialResultBO.getCode()).map(ResponseEnum::getCode).orElse(200));
        lendSchemeTrailResp.setRespMsg(lendTrialResultBO.getMsg());
        // 还款计划映射
        final List<RepayPlanBo> repayPlanBoList = lendTrialResultBO.getRepayPlanList().stream().map(repayPlan -> {
            RepayPlanBo repayPlanBo = new RepayPlanBo();
            repayPlanBo.setStageIdx(repayPlan.getStageNo());
            repayPlanBo.setRepayAmount(repayPlan.getAmount());
            repayPlanBo.setRepayDate(new Date(repayPlan.getDueDate()));
            repayPlanBo.setPrinciple(repayPlan.getPrincipal());
            repayPlanBo.setLendAmount(repayPlan.getPrincipal());
            repayPlanBo.setWarrantyFee(repayPlan.getWarrantyFee());
            repayPlanBo.setFee(repayPlan.getFee());
            return repayPlanBo;
        }).collect(Collectors.toList());
        lendSchemeTrailResp.setRepayPlans(repayPlanBoList);
        return lendSchemeTrailResp;
    }

    /**
     * 转换LendTrialApplyBO
     *
     * @param lendTrialInBo 借款试算业务对象
     * @return LendTrialApplyBO
     */
    private LendTrialApplyBO convertLendTrialApplyBO(LendTrialInBo lendTrialInBo) {
        LendTrialApplyBO lendTrialApplyBO = new LendTrialApplyBO();
        final LendTrialReq lendTrialReq = lendTrialInBo.getLendTrialReq();
        if (lendTrialReq != null) {
            lendTrialApplyBO.setChannel(lendTrialReq.getChannel());
            lendTrialApplyBO.setCuid(lendTrialReq.getCuid());
            lendTrialApplyBO.setUid(lendTrialReq.getUid());
            lendTrialApplyBO.setChannelLendTrialSerial(lendTrialReq.getSerial());
            lendTrialApplyBO.setAmount(lendTrialReq.getAmount());
            lendTrialApplyBO.setStage(lendTrialReq.getStage());
            lendTrialApplyBO.setCouponId(lendTrialReq.getCouponId());
        }
        final LendRouteOutBo lendRouteOutBo = lendTrialInBo.getLendRouteOutBo();
        if (lendRouteOutBo != null) {
            lendTrialApplyBO.setLendRouteSuccess(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
            if (Indicator.isTrue(lendRouteOutBo.getCanUseEquity())) {
                lendTrialApplyBO.setUseEquityLend(cn.caijiajia.channelcoreapi.constants.Indicator.Y);
            }
        } else {
            lendTrialApplyBO.setLendRouteSuccess(cn.caijiajia.channelcoreapi.constants.Indicator.N);
        }
        lendTrialApplyBO.setChannelSupportEquityLend(Indicator.isTrue(lendTrialInBo.getChooseEquityLend()) ?
                cn.caijiajia.channelcoreapi.constants.Indicator.Y : cn.caijiajia.channelcoreapi.constants.Indicator.N);

        lendTrialApplyBO.setLendConfig(lendTrialInBo.getLendConfigNew());
        return lendTrialApplyBO;
    }

}
