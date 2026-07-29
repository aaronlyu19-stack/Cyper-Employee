package cn.caijiajia.hbloandeal.service.lendv3;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.FreeRepayConfigInfo;
import cn.caijiajia.hbloandeal.bo.FreeRepayConfigV2Info;
import cn.caijiajia.hbloandeal.bo.LendPrepositionRecord;
import cn.caijiajia.hbloandeal.bo.configs.H5LendPageConfig;
import cn.caijiajia.hbloandeal.bo.constant.HbloandealCommonConstant;
import cn.caijiajia.hbloandeal.common.bo.OtherFeeDetailsBo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.RepaymentMethodEnum;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendSchemeConfigs;
import cn.caijiajia.hbloandeal.constants.AccountType;
import cn.caijiajia.hbloandeal.contants.RepaymentWay;
import cn.caijiajia.hbloandeal.lend.h5.H5RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.h5.H5StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentMethodInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.StageInfo;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2Info;
import cn.caijiajia.hbloandeal.lend.v2.common.TryLendV2NextStep;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Req;
import cn.caijiajia.hbloandeal.lend.v2.trylend.TryLendV2Resp;
import cn.caijiajia.hbloandeal.lend.v3.BankLightBorrowInfo;
import cn.caijiajia.hbloandeal.lend.v3.RepayPlanLightInfo;
import cn.caijiajia.hbloandeal.service.LendPrepositionRecordService;
import cn.caijiajia.hbloandeal.service.LendV5SupportService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv4.LoanAmountService;
import cn.caijiajia.hbloandeal.service.lendv4.trialScheme.LendRouteManage;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import cn.caijiajia.pricing.common.req.UserPricingGetReq;
import cn.caijiajia.pricing.common.vo.StagePricingBo;
import cn.caijiajia.pricing.common.vo.UserLevelPricingBo;
import cn.caijiajia.pricing.feignclient.PricingFeignClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * @author: gyk
 * @describle: h5借款
 **/
@Slf4j
@Service
public class LendH5Manage {

    @Autowired
    private Configs configs;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private LendV2CacheService cacheService;

    @Autowired
    private LendPrepositionRecordService lendPrepositionRecordService;

    @Autowired
    private PricingFeignClient pricingFeignClient;

    @Autowired
    private LendRouteManage lendRouteManage;

    @Autowired
    private LoanAmountService loanAmountService;

    @Autowired
    private LendSchemeConfigs schemeConfigs;

    @Autowired
    private LendV5SupportService lendV5SupportService;

    private static String CHANNEL_APP = HbloandealCommonConstant.CHANNEL_NAME_APP;

    private static String CHANNEL_H5 = "H5";

    private static String HEAVY_FIRST_TIME_TO_LEND = "HEAVY_FIRST_TIME_TO_LEND";

    private static final DecimalFormat ANNUAL_DF = new DecimalFormat("0.00%");


    /**
     * 总入口处理
     *
     * @param req,resp
     * @param resp
     */
    public TryLendV2Resp resolveLendProcess(TryLendV2Resp resp, TryLendV2Req req) {
        //轻资产
        if (AccountType.ACCOUNT_TYPE_LIGHT.equals(req.getAccountType())) {
            return lightProcess(resp);
        }
        //重资产
        return heavyProcess(resp, req);
    }


    /**
     * 轻资产流程
     *
     * @param resp
     * @param resp
     */
    private TryLendV2Resp lightProcess(TryLendV2Resp resp) {
        if (0 == configs.getLightH5GraySwitch()) {
            //记录前置表
            recordChannel(CHANNEL_APP);
            return resp;
        }
        //只对借款2.0正常借款数据做处理
        if (!TryLendV2NextStep.NEXT_STEP_LEND_LOGIC.equals(resp.getNextStep())) {
            //记录前置表
            recordChannel(CHANNEL_APP);
            return resp;
        }
        try {
            //定义为H5返回步骤
            resp.setNextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC_MPAAS);
            H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
            //添加H5跳转链接
            resp.setMpaasRouteUrl(h5LendConfig.getLightMPassRouteUrl());
            TryLendV2Info lendInfo = resp.getLendInfo();
            BankLightBorrowInfo bankBorrowInfo = lendInfo.getBankBorrowInfo();
            if (CollectionUtils.isEmpty(bankBorrowInfo.getBanksInfo())) {
                throw new CjjClientException(ErrorResponseConstants.LIGHT_BANK_NULL_ERROR_CODE, ErrorResponseConstants.LIGHT_BANK_NULL_ERROR_MESSAGE);
            }
            bankBorrowInfo.getBanksInfo().forEach(bankInfo -> {
                //处理分期计划
                bankInfo.setH5LightStageInfo(buildLightH5StageInfo(lendInfo, bankInfo));
                //处理还款方式
                bankInfo.setH5LightRepaymentMethodInfo(buildLightH5Repayment(bankInfo));
            });
            //记录前置表
            recordChannel(CHANNEL_H5);
            return resp;
        } catch (Exception e) {
            log.info("轻资产资产借款第一步，构建h5页面数据异常:{}", JSON.toJSONString(resp), e);
        }
        //记录前置表
        recordChannel(CHANNEL_APP);
        return resp;
    }

    /**
     * 重资产流程
     *
     * @param resp,req
     * @param resp
     */
    private TryLendV2Resp heavyProcess(TryLendV2Resp resp, TryLendV2Req req) {
        //只对借款2.0正常借款数据做处理
        if (!TryLendV2NextStep.NEXT_STEP_LEND_LOGIC.equals(resp.getNextStep())) {
            //记录前置表
            recordChannel(CHANNEL_APP);
            //首借不启用自动跳转试算
            if (StringUtils.isNotEmpty(req.getLendSituation()) && HEAVY_FIRST_TIME_TO_LEND.equals(req.getLendSituation())) {
                resp.setNextStep(TryLendV2NextStep.NEXT_STEP_LEND_FIRST_USELESS);
                lendPrepositionRecordService.firstLendRecord(req, false, "0");
            }
            return resp;
        }
        try {
            //定义为H5返回步骤
            resp.setNextStep(TryLendV2NextStep.NEXT_STEP_LEND_LOGIC_MPAAS);
            H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
            //添加H5跳转链接
            resp.setMpaasRouteUrl(h5LendConfig.getMPassRouteUrl());
            TryLendV2Info lendInfo = resp.getLendInfo();
            //处理分期计划
            lendInfo.setH5StageInfo(buildH5StageInfo(lendInfo));
            //金额焦点
            Integer lendAmountFocus = configs.getTryLendPageLendAmountFocus();
            if (1 == lendAmountFocus) {
                lendInfo.setLendAmountFocus(true);
            }
            //处理还款方式
            lendInfo.setH5RepaymentMethodInfo(buildH5RepaymentInfoForTryLend(lendInfo));
            resp.setLendInfo(lendInfo);

            //处理首借启用自动跳转试算
            lendFirstAutoDeal(req, resp);
            //记录前置表
            recordChannel(CHANNEL_H5);
            return resp;
        } catch (Exception e) {
            log.info("重资产借款第一步，构建h5页面数据异常:{}", JSON.toJSONString(resp), e);
        }
        //记录前置表
        recordChannel(CHANNEL_APP);
        return resp;
    }


    /**
     * 首借自动处理
     *
     * @param req
     * @param resp
     */
    private void lendFirstAutoDeal(TryLendV2Req req, TryLendV2Resp resp) {
        if (StringUtils.isNotEmpty(req.getLendSituation()) && HEAVY_FIRST_TIME_TO_LEND.equals(req.getLendSituation())) {
            Integer unit = loanAmountService.buildAmountUnit(req.getLoanLifeToken(), req.getBizType());

            if (resp.getLendInfo().getMaxAmount() < unit) {
                return;
            }

            String autoTrialSchemeRatio = configs.getAutoTrialSchemeRatio();
            BigDecimal num1 = BigDecimal.valueOf(resp.getLendInfo().getMaxAmount());
            BigDecimal num2 = new BigDecimal(autoTrialSchemeRatio);
            BigDecimal autoAmount = num1.multiply(num2);

            BigDecimal unitBigDecimal = new BigDecimal(unit.toString());
            BigDecimal divide = autoAmount.divide(unitBigDecimal, 0, BigDecimal.ROUND_DOWN);
            BigDecimal multiply = divide.multiply(unitBigDecimal);

            resp.setNeedAutoTrialScheme(true);
            resp.setAutoTrialSchemeAmount(multiply.intValue());
            lendPrepositionRecordService.firstLendRecord(req, true, autoTrialSchemeRatio);
        }
    }

    public void recordChannel(String appChannel) {
        try {
            LendPrepositionRecord record = cacheService.queryCacheTryLendPreposition(ParameterThreadLocal.getRequestId());
            record.setAppChannel(appChannel);
            lendPrepositionRecordService.sendMetricsLogger(record);
        } catch (Exception e) {
            log.info("借款第一步记录app渠道异常:{}", appChannel);
        }
    }

    public H5RepaymentMethodInfo buildH5RepaymentInfoForTryLend(TryLendV2Info lendInfo) {
        if (0 == configs.getH5LendGraySwitchConfig()) {
            return null;
        }
        if (null != lendInfo && null != lendInfo.getRepaymentMethodInfo()) {
            List<RepaymentMethodInfo.RepaymentMethodDetail> repaymentMethodList = lendInfo.getRepaymentMethodInfo().getRepaymentMethodList();
            //获取配置
            H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
            H5LendPageConfig.H5Repayment h5Repayment = h5LendConfig.getH5Repayment();
            //构建H5还款方式
            H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
            methodInfo.setShowKey(h5Repayment.getTitleKey());
            methodInfo.setShowValue(h5Repayment.getTitleValue());
            //构建h5repayWayInfoList
            List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = Lists.newArrayList();

            for (RepaymentMethodInfo.RepaymentMethodDetail detail : repaymentMethodList) {
                if (RepaymentWay.isRepayAny(detail.getRepaymentWayType())
                        && BooleanUtils.isTrue(detail.isDefaultSelected())
                        && BooleanUtils.isFalse(detail.isDisabled())
                        && 1 == configs.getAnyRepayH5LendGraySwitch()) {
                    methodInfo.setTag(h5LendConfig.getH5Repayment().getTag());
                }
                H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = new H5RepaymentMethodInfo.RepayWayInfo();
                repayWayInfo.setSelected(detail.isDefaultSelected());
                repayWayInfo.setRePayWayTitle(detail.getTitle());
                repayWayInfo.setRePayWayCode(detail.getRepaymentWayType());
                repayWayInfo.setDisabled(detail.isDisabled());
                repayWayInfoList.add(repayWayInfo);
            }

            methodInfo.setRepayWayInfoList(repayWayInfoList);
            return methodInfo;
        }
        return null;
    }

    /**
     * 第一次试算传的还款方式以 tryLend 返回的还款方式列表里的默认还款方式为准
     * 后续试算的还款方式以用户选择的为准
     */
    public H5RepaymentMethodInfo buildH5RepaymentInfo(TryLendV2Info tryLendV2Info, LendSchemeTrailResp lendSchemeTrailResp, TrialSchemeV2Req trialSchemeV2Req) {
        Integer stage = trialSchemeV2Req.getStage();
        String loanLifeToken = trialSchemeV2Req.getLoanLifeToken();
        String repaymentWayType = trialSchemeV2Req.getRepaymentWayType();
        //获取配置
        H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
        H5LendPageConfig.H5Repayment h5Repayment = h5LendConfig.getH5Repayment();
        // 借款5.0样式替换
        lendV5SupportService.setShowDescForLendV5(h5Repayment, trialSchemeV2Req.getLendV5Flag());
        //构建H5还款方式
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        methodInfo.setShowKey(h5Repayment.getTitleKey());
        String firstRepayAmount = buildFirstRepayAmount(lendSchemeTrailResp);
        String firstRepayDate = DateUtil.convert2Str(lendSchemeTrailResp.getRepayPlans().get(0).getRepayDate(), DateUtil.MD);
        if (freeRepayGrayManage(tryLendV2Info) && 1 == configs.getLendFreeRepayV2Gray()) {
            methodInfo.setShowDesc(String.format(h5Repayment.getFreeRepayPlanRichText(), firstRepayDate, firstRepayAmount));
        } else {
            methodInfo.setShowDesc(String.format(h5Repayment.getRepayPlanRichText(), firstRepayDate, firstRepayAmount));
        }
        if (freeRepayGrayManage(tryLendV2Info)) {
            freeRepayWayInfoListManage(tryLendV2Info, methodInfo, h5Repayment, stage, loanLifeToken);
        } else {
            //根据用户选择的还款方式进行试算页面的展示
            if (RepaymentWay.isRepayAny(repaymentWayType)) {
                methodInfo.setShowValue(h5Repayment.getAnyRepayTitleValue());
            } else {
                methodInfo.setShowValue(h5Repayment.getTitleValue());
            }
            //获取已经封装好的客户端原生的RepaymentMethodInfo，用来填充h5repayWayInfoList
            buildRepayWayInfoList(tryLendV2Info, methodInfo, h5Repayment);
        }
        // 构建其他服务费在还款方式右上角tag
        buildMethodTag(lendSchemeTrailResp, methodInfo);

        return methodInfo;
    }

    /**
     * 构建其他服务费在还款方式右上角的角标标签
     * <p>
     * 根据还款计划中其他服务费的优惠情况，为还款方式设置不同的角标提示：
     * <ul>
     *   <li>无其他服务费：不设置角标</li>
     *   <li>无优惠或部分优惠：显示"服务费首期¥XX.XX"</li>
     *   <li>前N期全部优惠：显示"服务费首期¥0，已优惠N期数"</li>
     *   <li>后N期全部优惠：显示"服务费首期¥XX.XX，已优惠N期数"</li>
     *   <li>全部优惠：显示"服务费全部减免"</li>
     * </ul>
     *
     * @param resp       借款试算返回结果，包含还款计划信息
     * @param methodInfo 还款方式信息对象，将在其tag字段中设置角标文本
     */
    private void buildMethodTag(LendSchemeTrailResp resp, H5RepaymentMethodInfo methodInfo) {
        try {
            // 参数校验和配置检查
            if (!shouldBuildMethodTag(resp, methodInfo)) {
                return;
            }

            List<RepayPlanBo> repayPlans = resp.getRepayPlans();

            // 检查是否存在其他服务费
            if (!hasOtherFee(repayPlans)) {
                return;
            }

            // 根据优惠情况构建角标文本
            String tag = buildTagByDiscountType(repayPlans);

            methodInfo.setTag(tag);
        } catch (Exception e) {
            log.error("构建其他服务费还款方式右上角的角标标签异常", e);
        }
    }

    /**
     * 检查是否应该构建角标
     *
     * @param resp       试算响应
     * @param methodInfo 还款方式信息
     * @return true-需要构建角标，false-不需要
     */
    private boolean shouldBuildMethodTag(LendSchemeTrailResp resp, H5RepaymentMethodInfo methodInfo) {
        // 参数为空时不处理
        if (null == resp || null == methodInfo || CollectionUtils.isEmpty(resp.getRepayPlans())) {
            return false;
        }

        // 配置未开启其他费用展示时不处理
        return 1 == configs.getOtherFeeShowStyle();
    }

    /**
     * 检查还款计划中是否存在其他服务费
     *
     * @param repayPlans 还款计划列表
     * @return true-存在其他服务费，false-不存在
     */
    private boolean hasOtherFee(List<RepayPlanBo> repayPlans) {
        return repayPlans.stream()
                .anyMatch(plan -> Objects.nonNull(plan.getOriginalExtraFee()) && plan.getOriginalExtraFee() > 0);
    }

    /**
     * 判断单期还款计划是否完全优惠（优惠后费用为0）
     *
     * @param plan 单期还款计划
     * @return true-完全优惠，false-未完全优惠
     */
    private boolean isFullyDiscounted(RepayPlanBo plan) {
        int extraFee = Objects.isNull(plan.getExtraFee()) ? 0 : plan.getExtraFee();
        int couponExtraFee = Objects.isNull(plan.getCouponExtraFee()) ? 0 : plan.getCouponExtraFee();
        // 优惠后费用为0且优惠金额大于0，说明该期完全优惠
        return extraFee == 0 && couponExtraFee > 0;
    }

    /**
     * 根据优惠类型构建角标文本
     *
     * @param repayPlans 还款计划列表
     * @return 角标文本
     */
    private String buildTagByDiscountType(List<RepayPlanBo> repayPlans) {

        OtherFeeDetailsBo otherFeeDetailsBo = configs.getOtherFeeDetailsBo();
        // 获取首期其他服务费金额（元）
        String firstExtraFeeAmount = getFirstExtraFeeAmount(repayPlans.get(0));

        // 统计完全优惠的期数
        int fullDiscountCount = countFullDiscountStages(repayPlans);
        int totalStages = repayPlans.size();

        // 场景1：全部优惠
        if (fullDiscountCount == totalStages) {
            return otherFeeDetailsBo.getFullDiscountCount();
        }

        // 场景2：无优惠或部分优惠
        return String.format(otherFeeDetailsBo.getFirstExtraFeeAmount(), firstExtraFeeAmount);
    }

    /**
     * 统计完全优惠的总期数
     *
     * @param repayPlans 还款计划列表
     * @return 完全优惠的期数
     */
    private int countFullDiscountStages(List<RepayPlanBo> repayPlans) {
        return (int) repayPlans.stream()
                .filter(this::isFullyDiscounted)
                .count();
    }

    /**
     * 获取首期其他服务费金额（元）
     *
     * @param firstPlan 首期还款计划
     * @return 金额字符串，单位：元
     */
    private String getFirstExtraFeeAmount(RepayPlanBo firstPlan) {
        Integer firstExtraFee = Objects.isNull(firstPlan.getExtraFee()) ? 0 : firstPlan.getExtraFee();
        return MoneyUtil.fenInteger2YuanBigDecimal(firstExtraFee).toString();
    }

    /**
     * 基于36->24灰度，获取首期应还金额
     *
     * @param lendSchemeTrailResp 算费结果
     * @return 首期应还金额
     */
    public String buildFirstRepayAmount(LendSchemeTrailResp lendSchemeTrailResp) {
        // 获取首期应还金额
        RepayPlanBo firstRepayPlan = lendSchemeTrailResp.getRepayPlans().get(0);
        boolean twentyFourTrialGray = BooleanUtils.isTrue(lendSchemeTrailResp.getTwentyFourTrialGray());
        int repayAmountFirstStage = getRepayAmountToShow(firstRepayPlan, twentyFourTrialGray);
        // 返回金额(转成元单位的小数字符串)
        return MoneyUtil.fenInteger2YuanBigDecimal(repayAmountFirstStage).toString();
    }

    /**
     * 获取前端展示的还款金额
     *
     * @param repayPlanBo 还款分期
     * @return 24利率试算灰度外，返回还款金额；24利率试算灰度内，返回还款金额减去额外费用
     */
    public int getRepayAmountToShow(RepayPlanBo repayPlanBo, boolean twentyFourTrialGray) {
        if (twentyFourTrialGray) {
            int extraFee;
            if (repayPlanBo.getExtraFee() != null && repayPlanBo.getExtraFee() > 0) {
                // 使用额外费用
                extraFee = repayPlanBo.getExtraFee();
            } else {
                // 兼容额外费用为空 AMC费用不为空的情况（理论走上面分支）
                int schdTotalGuarFeeOut = repayPlanBo.getSchdTotalGuarFeeOut() == null ? 0 : repayPlanBo.getSchdTotalGuarFeeOut();
                int amcFee = repayPlanBo.getAmcFee() == null ? 0 : repayPlanBo.getAmcFee();
                extraFee = schdTotalGuarFeeOut + amcFee;
                if (extraFee > 0) {
                    // 24灰度内额外费用为空，切点外担保和amc费用不为空，打印warn日志
                    log.warn("24利率灰度内，额外费用为空，AMC和切点外担保费不为空");
                }
            }
            // 灰度内返回的 展示还款金额 = 还款金额 - 额外费用
            int repayAmount = repayPlanBo.getRepayAmount() == null ? 0 : repayPlanBo.getRepayAmount();
            return repayAmount - extraFee;
        } else {
            // 灰度外返回的 展示还款金额 = 还款金额
            return repayPlanBo.getRepayAmount();
        }
    }

    public H5StageInfo buildH5StageInfo(TryLendV2Info lendInfo) {
        H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
        if (null != lendInfo && null != lendInfo.getStageInfo()) {
            StageInfo stageInfo = lendInfo.getStageInfo();
            List<H5StageInfo.StageDetail> stageDetails = Lists.newArrayList();
            for (StageInfo.StageDetail stageDetail : stageInfo.getStageList()) {
                H5StageInfo.StageDetail stageDetail1 = modelMapper.map(stageDetail, H5StageInfo.StageDetail.class);
                stageDetails.add(stageDetail1);
            }
            H5LendPageConfig.H5Stage h5Stage = h5LendConfig.getH5Stage();
            H5StageInfo h5StageInfo = new H5StageInfo();
            h5StageInfo.setStageKey(h5Stage.getKey());
            //借多久下面的文案
            h5StageInfo.setRateDesc(h5Stage.getSubtitle());
            h5StageInfo.setStageList(stageDetails);
            h5StageInfo.setDisclaimers(h5Stage.getDisclaimers());
            h5StageInfo.setStageNotice(stageInfo.getStageNotice());
            // 借款竞品计划
            h5StageInfo.setDropDownBoxTag(1 == schemeConfigs.getLendAlignmentCompetingStageGray());
            return h5StageInfo;
        }
        return null;
    }


    /**
     * 极速借款场景需要强行帮用户改还款方式为 分期还款
     */
    public H5RepaymentMethodInfo setDefaultRepayment(H5RepaymentMethodInfo h5RepaymentMethodInfo) {
        if (null == h5RepaymentMethodInfo) {
            return h5RepaymentMethodInfo;
        }
        List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = h5RepaymentMethodInfo.getRepayWayInfoList();
        if (CollectionUtils.isEmpty(repayWayInfoList)) {
            return h5RepaymentMethodInfo;
        }

        //包含可用的随借随还
        boolean isAnyRepay = repayWayInfoList.stream().anyMatch(x -> (RepaymentWay.isRepayAny(x.getRePayWayCode()) && BooleanUtils.isFalse(x.isDisabled())));

        if (!isAnyRepay) {
            //安卓兼容
            String os = ParameterThreadLocal.getOs();
            for (H5RepaymentMethodInfo.RepayWayInfo repayWayInfo : repayWayInfoList) {
                if (repayWayInfo.isSelected() && "a".equals(os)) {
                    H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
                    repayWayInfo.setRePayWayTitle(h5LendConfig.getH5Repayment().getTitleValue());
                }
            }
            return h5RepaymentMethodInfo;
        }

        for (H5RepaymentMethodInfo.RepayWayInfo repayWayInfo : repayWayInfoList) {
            if (RepaymentWay.isRepayAny(repayWayInfo.getRePayWayCode())) {
                if (repayWayInfo.isSelected()) {
                    repayWayInfo.setSelected(false);
                }
            } else {
                repayWayInfo.setSelected(true);
            }

            //安卓兼容
            String os = ParameterThreadLocal.getOs();
            if (repayWayInfo.isSelected() && "a".equals(os)) {
                H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
                repayWayInfo.setRePayWayTitle(h5LendConfig.getH5Repayment().getTitleValue());
            }
        }
        h5RepaymentMethodInfo.setRepayWayInfoList(repayWayInfoList);
        return h5RepaymentMethodInfo;
    }

    /**
     * 轻资产借款第一步支持H5 - 分期
     */
    public H5StageInfo buildLightH5StageInfo(TryLendV2Info lendInfo, BankLightBorrowInfo.BankInfo bankInfo) {
        lendInfo.setStageInfo(bankInfo.getStageInfo());
        return buildH5StageInfo(lendInfo);
    }

    /**
     * 轻资产借款第一步支持H5 - 还款方式
     */
    public H5RepaymentMethodInfo buildLightH5Repayment(BankLightBorrowInfo.BankInfo bankInfo) {
        RepayPlanLightInfo repayPlanLightInfo = bankInfo.getRepayPlanLightInfo();
        //获取还款方式列表
        List<RepayPlanLightInfo.RepaymentMethodLightInfo> repaymentMethodLightList = repayPlanLightInfo.getRepaymentMethodLightList();
        //获取配置
        H5LendPageConfig h5LendConfig = configs.getH5LendConfig();
        H5LendPageConfig.H5Repayment h5Repayment = h5LendConfig.getH5Repayment();
        //构建H5还款方式
        H5RepaymentMethodInfo methodInfo = new H5RepaymentMethodInfo();
        methodInfo.setShowKey(h5Repayment.getTitleKey());
        methodInfo.setShowValue(h5Repayment.getTitleValue());
        //构建h5repayWayInfoList
        List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = Lists.newArrayList();
        for (RepayPlanLightInfo.RepaymentMethodLightInfo repaymentMethodLightInfo : repaymentMethodLightList) {
            H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = new H5RepaymentMethodInfo.RepayWayInfo();
            repayWayInfo.setRePayWayTitle(repaymentMethodLightInfo.getTitle());
            repayWayInfo.setSelected(repaymentMethodLightInfo.isDefaultSelected());
            repayWayInfo.setRePayWayCode(repaymentMethodLightInfo.getRepaymentWayType());
            repayWayInfo.setDisabled(false);
            repayWayInfoList.add(repayWayInfo);
        }
        methodInfo.setRepayWayInfoList(repayWayInfoList);
        return methodInfo;
    }

    /**
     * 灵活还款一期灰度管理
     */
    public boolean freeRepayGrayManage(TryLendV2Info tryLendV2Info) {
        try {
            if (null == tryLendV2Info) {
                return false;
            }
            if (null == tryLendV2Info.getRepaymentMethodInfo()) {
                return false;
            }
            List<RepaymentMethodInfo.RepaymentMethodDetail> repaymentMethodList = tryLendV2Info.getRepaymentMethodInfo().getRepaymentMethodList();
            if (CollectionUtils.isEmpty(repaymentMethodList)) {
                return false;
            }
            //有两个还款方式
            if (1 == schemeConfigs.getLendAlignmentCompetingProductsGray()) {
                Boolean hitSize = repaymentMethodList.size() == 2;
                Boolean hitGray = configs.getLendFreeRepayGray() == 1;
                return hitSize && hitGray;
            }
            Boolean hitSize = repaymentMethodList.size() == 2;
            Boolean isFreeRepay = repaymentMethodList.stream().anyMatch(x -> RepaymentWay.isFreeRepay(x.getRepaymentWayType()));
            Boolean hitGray = configs.getLendFreeRepayGray() == 1;
            return hitSize && isFreeRepay && hitGray;
        } catch (Exception e) {
            log.info("灵活还款一期灰度管理异常");
        }
        return false;
    }

    public void buildRepayWayInfoList(TryLendV2Info tryLendV2Info, H5RepaymentMethodInfo methodInfo, H5LendPageConfig.H5Repayment h5Repayment) {
        List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = Lists.newArrayList();
        Optional<List<RepaymentMethodInfo.RepaymentMethodDetail>> methodDetails = Optional.ofNullable(tryLendV2Info).map(TryLendV2Info::getRepaymentMethodInfo).map(RepaymentMethodInfo::getRepaymentMethodList);
        methodDetails.ifPresent(repaymentMethodDetails ->
                repaymentMethodDetails.forEach(each -> {
                    H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = new H5RepaymentMethodInfo.RepayWayInfo();
                    repayWayInfo.setSelected(each.isDefaultSelected());
                    repayWayInfo.setRePayWayTitle(each.getTitle());
                    repayWayInfo.setRePayWayCode(each.getRepaymentWayType());
                    repayWayInfo.setDisabled(each.isDisabled());
                    repayWayInfo.setRePayWayDesc(each.getTips());
                    repayWayInfoList.add(repayWayInfo);
                    methodInfo.setRepayWayInfoList(repayWayInfoList);
                    //确定支持随借随还,赋值tag
                    if (RepaymentWay.isRepayAny(each.getRepaymentWayType()) && 1 == configs.getAnyRepayH5LendGraySwitch()) {
                        methodInfo.setTag(h5Repayment.getTag());
                    }
                }));
    }

    //灵活还款一期
    private void buildFreeRepayWayInfoList(TryLendV2Info tryLendV2Info, H5RepaymentMethodInfo methodInfo, H5LendPageConfig.H5Repayment h5Repayment) {
        Map<String, FreeRepayConfigInfo> lendFreeRepayConfigInfo = configs.getLendFreeRepayConfigInfo();
        List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = Lists.newArrayList();
        List<RepaymentMethodInfo.RepaymentMethodDetail> repaymentMethodDetails = tryLendV2Info.getRepaymentMethodInfo().getRepaymentMethodList();
        repaymentMethodDetails.forEach(x -> {
            H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = new H5RepaymentMethodInfo.RepayWayInfo();
            repayWayInfo.setSelected(x.isDefaultSelected());
            //分期还款单独映射成"每月等额"，其他取le返回
            repayWayInfo.setRePayWayTitle(RepaymentMethodEnum.isPlanRepay(x.getRepaymentWayType()) ? h5Repayment.getTitleValue() : x.getTitle());
            repayWayInfo.setRePayWayCode(x.getRepaymentWayType());
            repayWayInfo.setDisabled(x.isDisabled());
            repayWayInfo.setRePayWayDesc(x.getTips());
            //灵活还款相关新增字段
            FreeRepayConfigInfo freeRepayConfigInfo = lendFreeRepayConfigInfo.get(x.getRepaymentWayType());
            String subTitle = BooleanUtils.isTrue(x.isDisabled()) ? freeRepayConfigInfo.getNotAvailableSubTitle() : freeRepayConfigInfo.getRepayWaySubTitle();
            repayWayInfo.setRePayWaySubTitle(subTitle);
            repayWayInfoList.add(repayWayInfo);
            //针对默认还款方式
            if (BooleanUtils.isTrue(x.isDefaultSelected())) {
                //设置角标
                methodInfo.setTag(freeRepayConfigInfo.getRepayWayTag());
                //设置试算页标题（怎么还对应的值）
                if (RepaymentMethodEnum.isRepayAny(x.getRepaymentWayType())) {
                    methodInfo.setShowValue(h5Repayment.getAnyRepayTitleValue());
                } else if (RepaymentMethodEnum.isRepayFree(x.getRepaymentWayType())) {
                    methodInfo.setShowValue(RepaymentWay.FREE_REPAY.getCaption());
                } else {
                    methodInfo.setShowValue(h5Repayment.getTitleValue());
                }
            }
        });
        methodInfo.setRepayWayInfoList(repayWayInfoList);
        methodInfo.setFreeRepayVersion(1);
    }

    //灵活还款二期
    private void buildFreeRepayWayInfoListV2(TryLendV2Info tryLendV2Info, H5RepaymentMethodInfo methodInfo, H5LendPageConfig.H5Repayment h5Repayment, Integer stage, String loanLifeToken) {
        //获取用户所有的定价
        List<UserLevelPricingBo> userLevelPricingBos = null;
        try {
            userLevelPricingBos = pricingFeignClient.queryUserLevelPricing(UserPricingGetReq.builder().uid(ParameterThreadLocal.getUid()).build());
        } catch (Exception e) {
            log.info("灵活还款二期-借款流程获取定价异常");
        }
        Map<String, FreeRepayConfigV2Info> lendFreeRepayConfigInfo = configs.getLendFreeRepayConfigV2Info();
        List<H5RepaymentMethodInfo.RepayWayInfo> repayWayInfoList = Lists.newArrayList();
        List<RepaymentMethodInfo.RepaymentMethodDetail> repaymentMethodDetails = tryLendV2Info.getRepaymentMethodInfo().getRepaymentMethodList();
        for (RepaymentMethodInfo.RepaymentMethodDetail detail : repaymentMethodDetails) {
            H5RepaymentMethodInfo.RepayWayInfo repayWayInfo = new H5RepaymentMethodInfo.RepayWayInfo();
            repayWayInfo.setSelected(detail.isDefaultSelected());
            //分期还款单独映射成"每月等额"，其他取le返回
            repayWayInfo.setRePayWayTitle(RepaymentMethodEnum.isPlanRepay(detail.getRepaymentWayType()) ? h5Repayment.getTitleValue() : detail.getTitle());
            repayWayInfo.setRePayWayCode(detail.getRepaymentWayType());
            repayWayInfo.setDisabled(detail.isDisabled());
            repayWayInfo.setRePayWayDesc(detail.getTips());
            //灵活还款需求新增字段，现支持三种还款方式
            FreeRepayConfigV2Info freeRepayConfigV2Info = lendFreeRepayConfigInfo.get(detail.getRepaymentWayType());
            //构建利率字段
            if (BooleanUtils.isTrue(detail.isDisabled())) {
                repayWayInfo.setRateDesc(freeRepayConfigV2Info.getDisabledSubTitle());
            } else {
                repayWayInfo.setRateDesc(buildRepayWayRateDesc(stage, detail.getRepaymentWayType(), loanLifeToken, freeRepayConfigV2Info.getRateDesc(), userLevelPricingBos));
            }
            //构建角标
            if (BooleanUtils.isFalse(detail.isDisabled())) {
                repayWayInfo.setTag(freeRepayConfigV2Info.getRepayWayTag());
            }
            repayWayInfoList.add(repayWayInfo);
        }
        methodInfo.setRepayWayInfoList(repayWayInfoList);
        methodInfo.setFreeRepayVersion(2);
    }

    //by还款方式获取对应的productCd进而获取对应的定价
    public String buildRepayWayRateDesc(Integer stage, String repayWayCode, String loanLifeToken, String rateDescConfig, List<UserLevelPricingBo> userLevelPricingBos) {
        try {
            if (CollectionUtils.isEmpty(userLevelPricingBos)) {
                return null;
            }
            //缓存中获取productList
            Map<String, String> productCdMap = lendRouteManage.queryRouteProductCdList(loanLifeToken);
            if (MapUtils.isEmpty(productCdMap)) {
                return null;
            }
            String productCd = productCdMap.get(repayWayCode);
            if (StringUtils.isEmpty(productCd)) {
                return null;
            }
            List<UserLevelPricingBo> resultUserLevelPricingBoList = userLevelPricingBos.stream().filter(x -> productCd.equals(x.getProductCd())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(resultUserLevelPricingBoList)) {
                return null;
            }
            List<StagePricingBo> stagePricingBos = resultUserLevelPricingBoList.get(0).getStagePricingBoList();
            if (CollectionUtils.isNotEmpty(stagePricingBos)) {
                for (StagePricingBo stagePricingBo : stagePricingBos) {
                    if ("annualFeeRate".equals(stagePricingBo.getFeeType()) && String.valueOf(stage).equals(stagePricingBo.getStageNo())) {
                        return rateDescConfig.replace("#rate", ANNUAL_DF.format(stagePricingBo.getFeeValue()));
                    }
                }
            }
        } catch (Exception e) {
            log.info("获取对应的productCd进而获取对应的定价异常");
        }
        return null;
    }

    //灵活还款构建还款方式管理
    private void freeRepayWayInfoListManage(TryLendV2Info tryLendV2Info, H5RepaymentMethodInfo methodInfo, H5LendPageConfig.H5Repayment h5Repayment, Integer stage, String loanLifeToken) {
        if (1 == configs.getLendFreeRepayV2Gray()) {
            buildFreeRepayWayInfoListV2(tryLendV2Info, methodInfo, h5Repayment, stage, loanLifeToken);
        } else {
            buildFreeRepayWayInfoList(tryLendV2Info, methodInfo, h5Repayment);
        }
    }

    /**
     * 灵活还款二期-le路由返回的默认还款方式是否为灵活还款
     */
    public boolean freeRepayV2DefaultGray(TryLendV2Info tryLendV2Info) {
        try {
            if (null == tryLendV2Info) {
                return false;
            }
            if (null == tryLendV2Info.getRepaymentMethodInfo()) {
                return false;
            }
            List<RepaymentMethodInfo.RepaymentMethodDetail> repaymentMethodList = tryLendV2Info.getRepaymentMethodInfo().getRepaymentMethodList();
            if (CollectionUtils.isEmpty(repaymentMethodList)) {
                return false;
            }
            //有两个还款方式，且默认还款方式为灵活还款
            Boolean hitSize = repaymentMethodList.size() == 2;
            Boolean isFreeRepay = repaymentMethodList.stream().anyMatch(x -> x.isDefaultSelected() && RepaymentWay.isFreeRepay(x.getRepaymentWayType()));
            Boolean hitGray = configs.getLendFreeRepayV2Gray() == 1;
            return hitSize && isFreeRepay && hitGray;
        } catch (Exception e) {
            log.info("灵活还款二期le路由返回的默认还款方式是否为灵活还款异常");
        }
        return false;
    }
}
