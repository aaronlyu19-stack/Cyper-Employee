package cn.caijiajia.hbloandeal.service.lend.trialscheme;

import cn.caijiajia.hbloandeal.lend.v3.LendV5SchemePageConfigInfo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.DecryptedRequest;
import cn.caijiajia.hbloandeal.bo.configs.WeChatPayDarkPeriodConfig;
import cn.caijiajia.hbloandeal.bo.preloan.LendPlanDataSource;
import cn.caijiajia.hbloandeal.common.bo.*;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.RepayLevel;
import cn.caijiajia.hbloandeal.common.enums.RepayMethodEnum;
import cn.caijiajia.hbloandeal.common.req.PackRepaymentReq;
import cn.caijiajia.hbloandeal.common.req.RepayCheckReq;
import cn.caijiajia.hbloandeal.common.resp.RepayCheckResp;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.delegator.SecurityserviceFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.common.RepaymentInfoDto;
import cn.caijiajia.hbloandeal.service.CommonService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.repay.LendRepayService;
import cn.caijiajia.hbloandeal.service.repay.RepayConfirmService;
import cn.caijiajia.hbloandeal.service.repay.RepaymentCheckService;
import cn.caijiajia.hbloandeal.service.repay.ThirdPayService;
import cn.caijiajia.hbloandeal.util.*;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.req.repay.RepayTrialReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrderInfoResp;
import cn.caijiajia.loan.common.resp.repay.RepayTrialResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanproduct.common.constant.RepayChannelEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.RepaymentTypeEnum;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @ClassName RepaymentService
 * @Description 借款试算-还款明细
 * @Author wangzhenbin
 * @Date 2019/3/18 5:04 PM
 * @Version 1.0
 **/
@Service
@Slf4j
public class RepaymentService {

    public static final String PACK = "PACK";

    @Autowired
    private Configs configs;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private LendRepayService lendRepayService;

    @Autowired
    private RepayConfirmService repayConfirmService;

    @Autowired
    private RepaymentCheckService repaymentCheckService;

    @Autowired
    private SecurityserviceFeignClient securityserviceFeignClient;

    @Autowired
    private LoanFeignClientProxy loanRepayFeignClient;

    @Autowired
    private CommonService commonService;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private ThirdPayService thirdPayService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private LendUpgradeConfigs lendUpgradeConfigs;


    /**
     * 根据借贷V5标识和借贷计划数据源，构建还款计划信息管理。
     * 如果使用新的借贷V5逻辑，则根据低息和高息方案分别构建还款计划信息列表；
     * 否则，回退到老的还款计划构建逻辑。
     *
     * @param lendV5Flag         借贷V5标识，决定是否使用新的逻辑。
     * @param repaymentInfoDto   还款信息数据传输对象，用于存储构建的还款计划信息。
     * @param lendPlanDataSource 借贷计划数据源，提供低息和高息方案的数据。
     * @throws Exception 如果构建还款计划过程中发生异常。
     */
    public void buildRepayPlanInfoManage(Boolean lendV5Flag, RepaymentInfoDto repaymentInfoDto, LendPlanDataSource lendPlanDataSource) {
        try {
            // 从借贷升级配置中获取还款文本配置
            Map<String, String> itemDetailConfig = lendUpgradeConfigs.getPreLoanRepayTextConfig();

            // 使用新的逻辑，根据低息和高息方案分别构建还款计划信息列表
            List<RepayDetailBo.RepayPlanInfo> lowRepayPlanInfoList = buildRepayPlanInfos(lendV5Flag, lendPlanDataSource.getLowLendSchemeTrailResp().getRepayPlans(), itemDetailConfig);
            List<RepayDetailBo.RepayPlanInfo> upRepayPlanInfoList = buildRepayPlanInfos(lendV5Flag, lendPlanDataSource.getUpLendSchemeTrailResp().getRepayPlans(), itemDetailConfig);

            // 将构建的还款计划信息分别设置到还款信息数据传输对象中
            repaymentInfoDto.setPlans(lowRepayPlanInfoList);
            repaymentInfoDto.setHighestPlans(upRepayPlanInfoList);

            // 从还款文本配置中获取并设置最低和最高标题以及连接文本
            repaymentInfoDto.setLowestTitle(itemDetailConfig.get("lowestTitle"));
            repaymentInfoDto.setHighestTitle(itemDetailConfig.get("highestTitle"));
            repaymentInfoDto.setConnectorText(itemDetailConfig.get("connectorText"));
        } catch (Exception e) {
            // 如果构建还款计划过程中发生异常，记录日志并回退到老的还款计划构建逻辑
            log.warn("预借款利率优化-构建还款计划异常，走老流程");
            buildRepayPlanInfo(lendPlanDataSource.getUpLendSchemeTrailResp().getRepayPlans(), true);
        }
    }


    /**
     * 根据还款计划构建还款详情信息列表。
     *
     * @param lendV5Flag 标志位，表示是否为借款系统5.0版本的标志。
     * @param repayPlans 还款计划列表。
     * @param itemDetailConfig 项详情配置映射，包含特定项的展示细节配置。
     * @return 还款详情信息列表。
     */
    private List<RepayDetailBo.RepayPlanInfo> buildRepayPlanInfos(Boolean lendV5Flag, List<RepayPlanBo> repayPlans,Map<String, String> itemDetailConfig){
        SimpleDateFormat format = new SimpleDateFormat("yyyy.MM.dd");
        // 初始化还款详情信息列表
        List<RepayDetailBo.RepayPlanInfo> repayPlanInfoList = Lists.newArrayList();
        // 遍历还款计划列表，构建每个还款计划的详情信息
        for (RepayPlanBo repayPlanBo : repayPlans) {
            // 创建一个新的还款详情信息对象
            RepayDetailBo.RepayPlanInfo repayPlanInfo = new RepayDetailBo.RepayPlanInfo();
            //金额，本金，利息
            String amount = MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getRepayAmount()).toString();
            String principal = MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getLendAmount()).toString();
            String fee = MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getFee()).toString();
            List<String> itemDetails = Lists.newArrayList();
            String repayDetail = itemDetailConfig.get("repayDetail");
            String repayDetailAll = itemDetailConfig.get("repayDetailAll");
            String itemDetail;
            // 借款5.0改造
            if (BooleanUtils.isTrue(lendV5Flag)){
                itemDetail = itemDetailV5(principal, fee, repayDetail, repayPlanBo, repayPlanInfo, repayDetailAll);
            }else {
                itemDetail = itemDetailV4(principal, fee, repayDetail, repayPlanBo, repayPlanInfo, repayDetailAll);
            }
            // 将构建的项详情添加到项详情列表中
            itemDetails.add(itemDetail);
            // 设置还款详情信息的各项属性
            repayPlanInfo.setAmount("¥" + amount);
            repayPlanInfo.setRepaymentDate(format.format(repayPlanBo.getRepayDate()));
            repayPlanInfo.setPrincipal("¥" + principal);
            repayPlanInfo.setFee("¥" + fee);
            repayPlanInfo.setItemDetails(itemDetails);
            // 将还款详情信息对象添加到还款详情信息列表中
            repayPlanInfoList.add(repayPlanInfo);
        }
        // 返回构建完成的还款详情信息列表
        return repayPlanInfoList;
    }



    /**
     * 设置还款计划信息
     *
     * @param repayPlanBoList
     * @return
     */
    public List<RepayDetailBo.RepayPlanInfo> buildRepayPlanInfo(List<RepayPlanBo> repayPlanBoList, boolean isHeavyPreLoan) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy.MM.dd");

        return repayPlanBoList.stream().map(input -> {
            RepayDetailBo.RepayPlanInfo repayPlanInfo = RepayDetailBo.RepayPlanInfo.builder()
                    .amount("￥" + MoneyUtil.fenInteger2YuanBigDecimal(input.getRepayAmount()).toString())
                    .principal(MoneyUtil.fenInteger2YuanBigDecimal(input.getLendAmount()).toString())
                    .fee(MoneyUtil.fenInteger2YuanBigDecimal(input.getFee()).toString())
                    .repaymentDate(format.format(input.getRepayDate()))
                    .build();

            List<String> itemDetails = Lists.newArrayList();
            StringBuilder itemDetailSb = new StringBuilder();
            itemDetailSb.append("本金￥")
                    .append(repayPlanInfo.getPrincipal())
                    .append("+ 利息￥")
                    .append(repayPlanInfo.getFee());
            if (input.getWarrantyFee() != null && input.getWarrantyFee() > 0) {
                repayPlanInfo.setWarrantyFee(MoneyUtil.fenInteger2YuanBigDecimal(input.getWarrantyFee()).toString());
                itemDetailSb.append("+ 担保费￥")
                        .append(repayPlanInfo.getWarrantyFee());
            }

            itemDetails.add(itemDetailSb.toString());

            // 优惠金额初始为0，针对没有优惠券的用户
            repayPlanInfo.setPreferentialInt(0);
            if (input.getPreferential() != null && input.getPreferential() > 0 && !isHeavyPreLoan) {
                if (AppVersionConfig.supported(AppVersionEnum.RICH_TEXT, configs)) {
                    itemDetails.add(colorfulTextBuild("优惠券已减 ¥" + MoneyUtil.fenInteger2YuanBigDecimal(input.getPreferential()).toString(), "12", "FF322C", false));
                } else {
                    itemDetails.add("优惠券已减 ¥" + MoneyUtil.fenInteger2YuanBigDecimal(input.getPreferential()).toString());
                }

                repayPlanInfo.setPreferentialInt(input.getPreferential());
            }

            repayPlanInfo.setItemDetails(itemDetails);
            return repayPlanInfo;

        }).collect(Collectors.toList());
    }



    /**
     * 富文本构造
     *
     * @param content  文本内容
     * @param fontSize 字号
     * @param color    色号
     * @param newLine  true 将在末尾增加换行符
     * @return
     */
    private String colorfulTextBuild(String content, String fontSize, String color, boolean newLine) {
        return String.format("<font size='%1$s' color='%2$s' >%3$s</font>", fontSize, color, content) + (newLine ? "<br />" : "");
    }

    /**
     * 检查当前时间是否处于微信支付的灰度时间段内。
     * 如果当前时间在灰度时间段内或在昨天的灰度时间段内，则抛出异常。
     * 灰度时间段由开始时间和持续时间定义。
     *
     * @throws CjjClientException 如果当前时间在灰度时间段内，则抛出此异常。
     */
    public void checkWeChatPayDarkPeriod() {
        // 获取微信支付灰度时间段配
        WeChatPayDarkPeriodConfig weChatPayDarkPeriodConfig = configs.getWeChatPayDarkPeriodConfig();
        if (null != weChatPayDarkPeriodConfig) {
            // 分割开始时间的小时、分钟和秒
            String[] startTime = weChatPayDarkPeriodConfig.getStartTime().split(":");
            // 分割持续时间的小时、分钟和秒
            String[] duration = weChatPayDarkPeriodConfig.getDuration().split(":");
            // 将开始时间的各部分转换为整型
            Integer startHour = Integer.valueOf(startTime[0]);
            Integer startMinute = Integer.valueOf(startTime[1]);
            Integer startSecond = Integer.valueOf(startTime[2]);
            // 将持续时间的各部分转换为整型
            Integer durationHour = Integer.valueOf(duration[0]);
            Integer durationMinute = Integer.valueOf(duration[1]);
            Integer durationSecond = Integer.valueOf(duration[2]);

            // 获取当前时间
            Date now = new Date();
            DateTime startTimeOfToday = DateUtil.getStartDateTimeOfDay(now);

            DateTime darkPeriodStart = startTimeOfToday.plusHours(startHour).plusMinutes(startMinute).plusSeconds(startSecond);
            DateTime darkPeriodEnd = darkPeriodStart.plusHours(durationHour).plusMinutes(durationMinute).plusSeconds(durationSecond);

            DateTime previousDarkPeriodStart = darkPeriodStart.minusDays(1);
            DateTime previousDarkPeriodEnd = darkPeriodEnd.minusDays(1);

            // 如果当前时间在今天的灰度时间段内或在昨天的灰度时间段内，则抛出异常
            if ((now.after(darkPeriodStart.toDate()) && now.before(darkPeriodEnd.toDate())) ||
                    (now.after(previousDarkPeriodStart.toDate()) && now.before(previousDarkPeriodEnd.toDate()))) {
                throw new CjjClientException(ErrorResponseConstants.DARK_PERIOD_CODE, weChatPayDarkPeriodConfig.getMsg());
            }
        }
    }


    /**
     * 获取还款列表（分期或订单）
     *
     * @param token
     * @return
     */
    public List<String> getRepayList(String token) {
        List<String> repayList = com.google.common.collect.Lists.newArrayList();

        JSONObject tokenInfo;

        //新流程分期信息放到了缓存中
        tokenInfo = JSON.parseObject(cacheService.get(token));
        log.info("新流程分期信息放到了缓存中,token:{},tokenInfo:{}", token, tokenInfo);

        List<String> bankOrders = (List<String>) tokenInfo.get(RepayChannelEnum.BANK.toString());
        List<String> weixinOrders = (List<String>) tokenInfo.get(RepayChannelEnum.WECHAT.toString());

        if (CollectionUtils.isNotEmpty(bankOrders)) {
            repayList.addAll(bankOrders);
        }
        if (CollectionUtils.isNotEmpty(weixinOrders)) {
            repayList.addAll(weixinOrders);
        }
        return repayList;
    }

    /**
     * 校验资方是否支持微信还款
     *
     * @param repayList
     * @param repaymentType
     * @return
     */
    public boolean isSupportThirdPay(List<String> repayList, String repaymentType) {
        List<String> orderList = repayList;
        if (!PendingRepaymentTypeEnum.TOTAL.toString().equals(repaymentType)) {
            orderList = getOrderList(repayList);
        }
        String uid = ParameterThreadLocal.getUid();
        for (String orderNo : orderList) {
            StageOrderInfoResp order = loanOrderFeignClient.getStageOrder(orderNo, uid);
            boolean support;
            if (thirdPayService.graySupportWeChatPay(order.getBank())) {
                List<RepayToolCheckWrapper> thirdPayList = thirdPayService.getThirdPayList(uid, com.google.common.collect.Lists.newArrayList(orderNo));
                support = thirdPayService.supportWeChatPay(thirdPayList);
            } else {
                support = lendRepayService.isSupportedBankOfThirdPay(order.getBank());
            }
            if (!support) {
                return false;
            }
        }

        return true;
    }

    /**
     * 根据分期信息查询订单列表
     *
     * @param stagePlanList
     * @return
     */
    private List<String> getOrderList(List<String> stagePlanList) {
        List<String> orderList = com.google.common.collect.Lists.newArrayList();
        List<StagePlanResp> stagePlanDtoList = loanOrderFeignClient.getPlanInfo(QueryPlanListReq.builder()
                .uid(ParameterThreadLocal.getUid())
                .planNoList(stagePlanList)
                .build());

        for (StagePlanResp stagePlanDto : stagePlanDtoList) {
            if (!orderList.contains(stagePlanDto.getOrderNo())) {
                orderList.add(stagePlanDto.getOrderNo());
            }
        }
        return orderList;
    }

    public RepaymentResult submitPackRepaymentByLoandeal(PackRepaymentReq packRepaymentReq) {
        RepaymentConfirmReq repaymentConfirmReq = RepaymentConfirmReq.builder()
                .uid(ParameterThreadLocal.getUid())
                .seqNo(packRepaymentReq.getSeqNo())
                .vCode(packRepaymentReq.getVcode())
                .bank(packRepaymentReq.getBank())
                .assetId(packRepaymentReq.getAssetId())
                .debitCardId(packRepaymentReq.getDebitCardId())
                .repaymentType(packRepaymentReq.getRepaymentType())
                .repayAmount(packRepaymentReq.getRepaymentAmount())
                .repayLevel(StringUtils.equals(PendingRepaymentTypeEnum.TOTAL.name(), packRepaymentReq.getRepaymentType()) ? RepayLevel.BY_ORDER_NO : RepayLevel.BY_STAGE_NO)
                .repayToken(packRepaymentReq.getToken())
                .productType(packRepaymentReq.getProductType())
                .overpaymentAmount(packRepaymentReq.getOverpaymentAmount())
                .overpaymentSelected(packRepaymentReq.isOverpaymentSelected())
                .scene(packRepaymentReq.getScene())
                .discountAmount(packRepaymentReq.getDiscountAmount())
                .repayMethod(packRepaymentReq.getPackRepayMethodEnum().name())
                .clientIp(packRepaymentReq.getClientIp())
                .packRepayment(true)
                .clientIp(ParameterThreadLocal.getRemoteAddr())
                .couponValue(packRepaymentReq.getCouponValue())
                .couponId(packRepaymentReq.getCouponId())
                .couponType(packRepaymentReq.getCouponType())
                .billCycleList(packRepaymentReq.getBillCycleList())
                .event(packRepaymentReq.getEvent())
                .correlationId(packRepaymentReq.getCorrelationId())
                .behaviorId(packRepaymentReq.getBehaviorId())
                .build();
        return repayConfirmService.confirmRepayment(repaymentConfirmReq, PACK);
    }

    public RepayCheckResp checkDetailRepaySubmitByLoandeal(String uid, List<String> stagePlanNoList) {
        RepayCheckReq repayCheckReq = RepayCheckReq.builder().uid(uid).stagePlanNoList(stagePlanNoList).build();
        return repaymentCheckService.checkRepayment(repayCheckReq);
    }

    /**
     * 借还详情入口
     * 1。 如果有随借随还去调用loancore获取试算结果，重新计算金额
     * 2。
     *
     *
     * @param c
     * @param token
     * @param event
     * @param correlationId
     * @param behaviorId
     * @return
     */
    public RepaymentConfirmReq buildRepaymentConfirmReq(String c, String token, String event, String correlationId, String behaviorId) {
        CipherTextForm cipherTextForm = new CipherTextForm();
        cipherTextForm.setC(c);
        cipherTextForm.setToken(token);
        DecryptedRequest decrypted = securityserviceFeignClient.decrypt(cipherTextForm);
        JSONObject reqInJson = JSON.parseObject(decrypted.getPlainRequest());
        String uid = reqInJson.getString("uid");
        String seqNo = reqInJson.getString("seqNo");
        String vCode = reqInJson.getString("vcode");
        String bank = reqInJson.getString("bank");
        String assetId = reqInJson.getString("assetId");
        String[] stagePlanNoLists = reqInJson.getString("stagePlanNoList").split(",");
        String debitCardId = reqInJson.getString("debitCardId");
        String repayMethod = reqInJson.getString("repayMethodEnum");
        List<String> stagePlanNoList = new ArrayList<>();
        Collections.addAll(stagePlanNoList, stagePlanNoLists);
        if (CollectionUtils.isEmpty(stagePlanNoList)
                || StringUtils.isEmpty(stagePlanNoList.get(0))
                || "null".equals(stagePlanNoList.get(0))) {
            throw new CjjClientException(ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_CODE, ErrorResponseConstants.STAGE_ORDER_ID_LIST_NOT_NULL_MSG);
        }
        Integer repayAmount = getRepayAmount(stagePlanNoList, uid);
        String orderNo = getOrderNo(stagePlanNoList, uid);
        if (BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo))) {
            RepayTrialReq repayTrialReq = RepayTrialReq.builder()
                    .uid(ParameterThreadLocal.getUid())
                    .stagePlanNoList(stagePlanNoList)
                    .build();
            RepayTrialResp repayTrialResp = null;
            try {
                repayTrialResp = loanRepayFeignClient.repayInfoTrial(repayTrialReq);
            } catch (Exception e) {
                log.warn("获取还款试算接口异常");
            }
            repayAmount = repayTrialResp.getRepayAmount();
        }
        StageOrderInfoResp stageOrderDto = loanOrderFeignClient.getStageOrder(orderNo, uid);
        RepaymentConfirmReq repaymentConfirmReq = new RepaymentConfirmReq();
        repaymentConfirmReq.setAssetId(assetId);
        repaymentConfirmReq.setBank(bank);
        repaymentConfirmReq.setBusinessType(stageOrderDto.getBusinessType());
        repaymentConfirmReq.setDebitCardId(debitCardId);
        repaymentConfirmReq.setRepayAmount(repayAmount);
        repaymentConfirmReq.setRepayLevel(RepayLevel.BY_STAGE_NO);
        repaymentConfirmReq.setSeqNo(seqNo);
        repaymentConfirmReq.setEvent(event);
        repaymentConfirmReq.setCorrelationId(correlationId);
        repaymentConfirmReq.setBehaviorId(behaviorId);

        if (StringUtils.isNotEmpty(repayMethod)) {
            repaymentConfirmReq.setRepayMethod(repayMethod);
        } else {
            repaymentConfirmReq.setRepayMethod(RepayMethodEnum.DEBIT.name());
        }

        repaymentConfirmReq.setVCode(vCode);
        repaymentConfirmReq.setUid(uid);
        repaymentConfirmReq.setStagePlanNoList(stagePlanNoList);
        repaymentConfirmReq.setRepaymentType(RepaymentTypeEnum.MANUAL_REPAY.name());
        seamlessRepayParams(stageOrderDto, repaymentConfirmReq);
        return repaymentConfirmReq;
    }

    private String getOrderNo(List<String> stagePlanNoList, String uid) {
        String orderNo = null;
        List<StagePlanResp> stagePlanDtoList = getStagePlan(stagePlanNoList, uid);
        if (!CollectionUtils.isEmpty(stagePlanDtoList)) {
            orderNo = stagePlanDtoList.get(0).getOrderNo();
        }
        return orderNo;
    }

    private Integer getRepayAmount(List<String> stagePlanNoList, String uid) {
        Integer repayAmount = 0;
        List<StagePlanResp> stagePlanDtoList = getStagePlan(stagePlanNoList, uid);
        for (StagePlanResp stagePlanDto : stagePlanDtoList) {
            repayAmount += stagePlanDto.getLeftAmount();
        }
        return repayAmount;
    }

    private List<StagePlanResp> getStagePlan(List<String> stagePlanNoList, String uid) {
        QueryPlanListReq queryPlanListDto = new QueryPlanListReq();
        queryPlanListDto.setPlanNoList(stagePlanNoList);
        queryPlanListDto.setUid(uid);
        return loanOrderFeignClient.getPlanInfo(queryPlanListDto);
    }

    private void seamlessRepayParams(StageOrderInfoResp stageOrderDto, RepaymentConfirmReq repaymentConfirmReq) {
        Integer amount = 0;
        String bank = stageOrderDto.getBank();
        String orderNo = stageOrderDto.getOrderNo();
        if (commonService.isSeamless(bank)) {
            BankStageOrderBo bankStageOrderBo = pendingRepaymentService.getStageOrderFromBankGateway(bank, orderNo);
            for (String planNo : repaymentConfirmReq.getStagePlanNoList()) {
                StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(planNo);
                BankStagePlanBo stagePlan = pendingRepaymentService.getSamePlanByStageNo(stagePlanResp.getStageNo(), bankStageOrderBo.getStagePlans());
                amount = amount + stagePlan.getTotalAmount();
                if (bankStageOrderBo.getTotalStage().equals(stagePlan.getStageNo())) {
                    amount = bankStageOrderBo.getAmount();
                    break;
                }
            }
            repaymentConfirmReq.setRepayAmount(amount);
        }
    }

    /**
     * 根据还款详情模板和还款信息，生成具体的还款详情字符串。
     * 此函数主要用于处理还款详情中涉及的本金、利息及其他费用的格式化展示。
     *
     * @param principal      本金字符串
     * @param fee            利息字符串
     * @param repayDetail    还款详情模板字符串，包含#principal和#fee占位符
     * @param repayPlanBo    还款计划对象，包含担保费等信息
     * @param repayPlanInfo  还款计划信息对象，用于存储和更新还款计划的详细信息
     * @param repayDetailAll 包含所有费用的还款详情模板字符串，包含#principal、#fee和#warranty占位符
     * @return 格式化后的还款详情字符串
     */
    private String itemDetailV4(String principal, String fee, String repayDetail, RepayPlanBo repayPlanBo,
                                RepayDetailBo.RepayPlanInfo repayPlanInfo, String repayDetailAll) {
        // 根据本金和利息替换还款详情模板中的占位符
        String itemDetail = repayDetail.replace("#principal", principal).replace("#fee", fee);
        // 如果存在担保费且大于0，则更新还款计划信息中的担保费，并在还款详情中加入担保费信息
        // 存在担保费
        if (repayPlanBo.getWarrantyFee() != null && repayPlanBo.getWarrantyFee() > 0) {
            // 将担保费转换为人民币大写格式
            String warranty = MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getWarrantyFee()).toString();
            // 更新还款计划信息中的担保费
            repayPlanInfo.setWarrantyFee("¥" + warranty);
            // 根据本金、利息和担保费替换包含所有费用的还款详情模板中的占位符
            itemDetail = repayDetailAll.replace("#principal", principal).replace("#fee", fee).replace("#warranty", warranty);
        }
        return itemDetail;
    }


    /**
     * 根据输入参数生成并返回详情信息，主要用于展示借款方案的详细信息。
     *
     * @param principal      借款本金，用于替换详情信息中的占位符￥#principal。
     * @param fee            借款费用，用于替换详情信息中的占位符￥#fee。
     * @param repayDetail    偿还详情的字符串，包含占位符￥#principal和￥#fee，用于生成最终的偿还详情信息。
     * @param repayPlanBo    偿还计划的业务对象，包含与偿还相关的详细信息。
     * @param repayPlanInfo  偿还计划的信息，用于存储和展示与偿还计划相关的详细信息。
     * @param repayDetailAll 包含所有费用的偿还详情字符串，用于在存在担保费的情况下替换对应的占位符。
     * @return 生成的物品详情信息字符串，包含替换后的借款本金和费用信息。
     */
    private String itemDetailV5(String principal, String fee, String repayDetail, RepayPlanBo repayPlanBo,
                                RepayDetailBo.RepayPlanInfo repayPlanInfo, String repayDetailAll) {
        // 从升级配置中获取V5版本的页面配置信息
        LendV5SchemePageConfigInfo v5SchemePageConfig = lendUpgradeConfigs.getLendV5SchemePageConfig();
        // 获取配置中关于本金和费用的展示文本格式
        String principalText = v5SchemePageConfig.getPrincipalText();
        // 根据配置的文本格式，格式化本金和费用信息
        principal = String.format(principalText, principal);
        fee = String.format(principalText, fee);
        // 替换偿还详情中的占位符￥#principal和￥#fee为对应的本金和费用信息
        String itemDetail = repayDetail.replace("￥#principal", principal).replace("￥#fee", fee);
        // 如果存在担保费
        // 存在担保费
        if (repayPlanBo.getWarrantyFee() != null && repayPlanBo.getWarrantyFee() > 0) {
            // 将担保费转换为人民币大写格式
            String warranty = MoneyUtil.fenInteger2YuanBigDecimal(repayPlanBo.getWarrantyFee()).toString();
            // 设置偿还计划信息中的担保费
            repayPlanInfo.setWarrantyFee("¥" + warranty);
            // 替换偿还详情全貌中的占位符￥#principal、￥#fee和￥#warranty为对应的本金、费用和担保费信息
            itemDetail = repayDetailAll.replace("￥#principal", principal).replace("￥#fee", fee).replace("￥#warranty", String.format(principalText, warranty));
        }
        // 返回最终生成的物品详情信息
        return itemDetail;
    }
}
