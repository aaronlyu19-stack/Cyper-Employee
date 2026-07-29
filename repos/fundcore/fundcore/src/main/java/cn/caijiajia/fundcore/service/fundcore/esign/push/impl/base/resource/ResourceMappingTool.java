package cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.feecalculator.common.util.FunctionTools;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.feign.loan.LoanClient;
import cn.caijiajia.fundcore.feign.obtiandata.resp.card.CardVo;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tnq.LoanSubBnpNewItemFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.PropertyAccessorFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 资源映射工具类
 *
 * @Author wangjingyuan
 * @Date 2019-09-25 14:58
 * @Version 1.0
 **/
@Slf4j
@Service
public class ResourceMappingTool {
    @Autowired
    private CommonConfigs commonConfigs;

    private static String LOAN_STAGE_ORDER_EXCEED = "EXCEED";//逾期状态

    private static String LOAN_STAGE_ORDER_SOLD= "SOLD";//转让状态

    private static final List<String> LEND_STATUS_LIST = Lists.newArrayList(StagePlanStatusEnum.LENDING.name(), StagePlanStatusEnum.PAY_OFF.name(), LOAN_STAGE_ORDER_EXCEED,LOAN_STAGE_ORDER_SOLD);

    private static final Map<String, ESignResourceEnum> PARAM_MAPPING = Maps.newHashMap();

    static {
        PARAM_MAPPING.put("userName", ESignResourceEnum.USER_NAME);
        PARAM_MAPPING.put("userIdNo", ESignResourceEnum.USER_ID_NO);
        PARAM_MAPPING.put("userMobile", ESignResourceEnum.USER_MOBILE);
        PARAM_MAPPING.put("contractNoNew", ESignResourceEnum.CONTRACT_NO_NEW);
        PARAM_MAPPING.put("principle", ESignResourceEnum.PRINCIPLE);
        PARAM_MAPPING.put("stage", ESignResourceEnum.STAGE);
        PARAM_MAPPING.put("shuhefuwufeiall", ESignResourceEnum.SHUHEFUWUFEIALL);
        PARAM_MAPPING.put("repayCardName", ESignResourceEnum.REPAY_CARD_NAME);
        PARAM_MAPPING.put("contactAddr", ESignResourceEnum.IDENT_ADDR);
        PARAM_MAPPING.put("userEmail", ESignResourceEnum.USER_EMAIL);
        PARAM_MAPPING.put("loanStartDate", ESignResourceEnum.LOAN_START_DATE);
        PARAM_MAPPING.put("loanEndDate", ESignResourceEnum.LOAN_END_DATE);
        PARAM_MAPPING.put("repayCardNo", ESignResourceEnum.REPAY_CARD_NO);
        PARAM_MAPPING.put("cardNo", ESignResourceEnum.CARD_NO);
        PARAM_MAPPING.put("lendCardNo", ESignResourceEnum.LEND_CARD_NO);
        PARAM_MAPPING.put("lendCardName", ESignResourceEnum.LEND_CARD_NAME);
        PARAM_MAPPING.put("bankName", ESignResourceEnum.REPAY_CARD_NAME);
        PARAM_MAPPING.put("bankPlanRepayDate1", ESignResourceEnum.BANK_PLAN_REPAY_DATE_1);
        PARAM_MAPPING.put("signDay", ESignResourceEnum.SIGN_DATE);
        PARAM_MAPPING.put("loanNo", ESignResourceEnum.LOAN_NO);
        PARAM_MAPPING.put("bankCreditNo", ESignResourceEnum.BANK_CREDIT_NO);
    }


    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ObtainUserInfoService obtainUserInfoService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private LoanClient loanOrdersInfoClient;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private CreditInfoService creditInfoService;

    public Map<String, Object> selectResource(LendTransBo lendTransBo, List<String> resourceNames) {
        return selectResource(lendTransBo.getLendForm().getUid(), lendTransBo.getLendForm().getStageOrderNo(),
                lendTransBo.getLendForm().getDebitCardNo()
                , resourceNames, lendTransBo.getLendProcess().getCreditApplyNo());
    }


    public Map<String, Object> selectResource(String uid, String orderNo, List<String> resourceNames) {
        return selectResource(uid, orderNo, null, resourceNames, null);
    }

    /**
     * 获取资源
     *
     * @param uid
     * @param orderNo
     * @param resourceNames
     * @param creditApplyNo 授信申请流水号
     * @return
     */
    public Map<String, Object> selectResource(String uid, String orderNo, String debitCardNo, List<String> resourceNames,
                                              String creditApplyNo) {
        if (CollectionUtils.isEmpty(resourceNames)) {
            return new HashMap<>();
        }
        // 获取字段来源
        List<ESignSourceEnum> sources = resourceNames.stream().map(resourceName -> PARAM_MAPPING.get(resourceName))
                .filter(eSignResourceEnum -> eSignResourceEnum != null)
                .map(eSignResourceEnum -> eSignResourceEnum.getType())
                .distinct().collect(Collectors.toList());
        // 订单信息
        StageOrder order = getStageOrder(orderNo, sources);
        // 用户申请信息
        UserApplyInfoResp userApplyInfo = getUserApplyInfo(uid, sources);
        // 还款卡信息
        CardVo repayCardInfo = getCardNo(!Strings.isNullOrEmpty(debitCardNo) ? debitCardNo
                : (order != null ? order.getLendCardNo() : null), sources);
        // 放款卡信息
        CardVo lendCardInfo = getCardNo(order != null ? order.getLendCardNo() : null, sources);
        // 保费
        BigDecimal warrantyFee = sources.contains(ESignSourceEnum.WARRANTY) ?
                new BigDecimal(getWarrantyFeeNew(uid, orderNo)).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP)
                : null;
//                getWarrantyFee(uid, orderNo, sources);
        // 还款计划
        List<StagePlan> stagePlans = getStagePlans(orderNo, sources);
        // 授信记录
        CreditInfo creditInfo = getCreditInfo(uid, sources, creditApplyNo);

        Map<ESignSourceEnum, Object> resources = new HashMap(10) {
            {
                put(ESignSourceEnum.STAGE, order);
                put(ESignSourceEnum.REPAY_CARD, repayCardInfo);
                put(ESignSourceEnum.USER_APPLY, userApplyInfo);
                put(ESignSourceEnum.LEND_CARD, lendCardInfo);
                put(ESignSourceEnum.WARRANTY, warrantyFee);
                put(ESignSourceEnum.STAGE_PLAN, stagePlans);
                put(ESignSourceEnum.CREDIT, creditInfo);
            }
        };

        // 分配参数资源
        Map<String, Object> results = resourceNames.stream()
                .map(resourceName -> new Tuple<>(resourceName, PARAM_MAPPING.get(resourceName)))
                .map(tuple -> {
                    String resourceName = tuple.getLeft();
                    // 获取对应值
                    Object value = getValue(tuple.getRight(), resources);
                    return new Tuple<>(resourceName, value);
                })
                .filter(tuple -> tuple.getRight() != null)
                .collect(Collectors.toMap(Tuple::getLeft, Tuple::getRight));
        if (results.size() != resourceNames.size() && checkEmailIsEmpty(results, resourceNames)) {
            log.warn("资方{}合同字段缺失：请求资源值{}，封装结果{}", DbKeyThreadlocalStore.getBankThreadLocal(), resourceNames, results);
            throw new CjjClientException(ErrorResponse.ESIGN_PARAM_ERR_CODE, ErrorResponse.ESIGN_PARAM_ERR_MSG);
        }
        return results;
    }


    /**
     * 邮箱校验，为空不传。由协议系统统一处理
     *
     * @param results
     * @param resourceNames
     * @return
     */
    private boolean checkEmailIsEmpty(Map<String, Object> results, List<String> resourceNames) {
        if (resourceNames.size() - results.size() == 1 && resourceNames.contains("userEmail") && !results.containsKey("userEmail")) {
            return false;
        }
        return true;
    }

    /**
     * 获取参数值
     *
     * @param esignResource
     * @param resources
     * @return
     */
    private Object getValue(ESignResourceEnum esignResource, Map<ESignSourceEnum, Object> resources) {
        ESignSourceEnum source = esignResource.getType();
        Object rawValue = null;
        switch (source) {
            case STAGE:
                StageOrder order = (StageOrder) resources.get(source);
                BeanWrapper orderWrapper = PropertyAccessorFactory.forBeanPropertyAccess(order);
                rawValue = orderWrapper.getPropertyValue(esignResource.getPath());
                break;
            case WARRANTY:
                rawValue = resources.get(source);
                break;
            case USER_APPLY:
                UserApplyInfoResp userApplyInfo = (UserApplyInfoResp) resources.get(source);
                BeanWrapper userApplyInfoWrapper = PropertyAccessorFactory.forBeanPropertyAccess(userApplyInfo);
                rawValue = userApplyInfoWrapper.getPropertyValue(esignResource.getPath());
                break;
            case REPAY_CARD:
            case LEND_CARD:
                CardVo cardVo = (CardVo) resources.get(source);
                BeanWrapper cardVoWrapper = PropertyAccessorFactory.forBeanPropertyAccess(cardVo);
                rawValue = cardVoWrapper.getPropertyValue(esignResource.getPath());
                break;
            case STAGE_PLAN:
                List<StagePlan> stagePlans = (List<StagePlan>) resources.get(source);
                if (esignResource == ESignResourceEnum.LOAN_START_DATE) {
                    if (resources.get(ESignSourceEnum.STAGE) != null) {
                        StageOrder stageOrder = (StageOrder) resources.get(ESignSourceEnum.STAGE);
                        rawValue = DateUtils.dateToString(stageOrder.getBizDate() != null ? stageOrder.getBizDate() : new Date(), DateStyle.YYYY_MM_DD_CN);
                    } else {
                        rawValue = DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN);
                    }
                } else if (ESignResourceEnum.LOAN_END_DATE == esignResource) {
                    rawValue = DateUtils.dateToString(stagePlans.get(stagePlans.size() - 1).getRepayDate(), DateStyle.YYYY_MM_DD_CN);
                } else if (ESignResourceEnum.BANK_PLAN_REPAY_DATE_1 == esignResource) {
                    rawValue = DateUtils.dateToString(stagePlans.get(0).getRepayDate(), DateStyle.YYYY_MM_DD_CN);
                } else {
                    // 待定
                    rawValue = null;
                }
                break;
            case CREDIT:
                CreditInfo creditInfo = (CreditInfo) resources.get(source);
                BeanWrapper creditInfoWrapper = PropertyAccessorFactory.forBeanPropertyAccess(creditInfo);
                rawValue = creditInfoWrapper.getPropertyValue(esignResource.getPath());
                break;
            case CUSTOM:
                if (esignResource == ESignResourceEnum.SIGN_DATE) {
                    if (resources.get(ESignSourceEnum.STAGE) != null) {
                        StageOrder stageOrder = (StageOrder) resources.get(ESignSourceEnum.STAGE);
                        rawValue = DateUtils.dateToString(stageOrder.getBizDate() != null ? stageOrder.getBizDate() : new Date(), DateStyle.YYYY_MM_DD_CN);
                    } else {
                        rawValue = DateUtils.dateToString(new Date(), DateStyle.YYYY_MM_DD_CN);
                    }
                }
                break;
            default:
                return null;
        }
        // 将分值转为元
        if (esignResource.getIsFen() && rawValue != null) {
            return MoneyUtil.fen2Yuan((Integer) rawValue);
        }
        return rawValue;
    }

    /**
     * 获取订单信息
     *
     * @param orderNo
     * @param sources
     * @return
     */
    private StageOrder getStageOrder(String orderNo, List<ESignSourceEnum> sources) {
        if (sources.contains(ESignSourceEnum.STAGE)) {
            return stageOrderService.getStageOrderByStageOrderNo(orderNo);
        }
        return null;
    }

    /**
     * 获取用户申请信息
     *
     * @param uid
     * @param sources
     * @return
     */
    private UserApplyInfoResp getUserApplyInfo(String uid, List<ESignSourceEnum> sources) {
        if (sources.contains(ESignSourceEnum.USER_APPLY)) {
            return obtainUserInfoService.getUserInfo(uid);
        }
        return null;
    }

    /**
     * 返回卡信息
     *
     * @param cardNo
     * @return
     */
    public CardVo getCardNo(String cardNo, List<ESignSourceEnum> sources) {
        if (Strings.isNullOrEmpty(cardNo)) {
            return null;
        }
        if (sources.contains(ESignSourceEnum.REPAY_CARD)
                || sources.contains(ESignSourceEnum.LEND_CARD)) {
            return obtainCardService.getCardInfo(cardNo);
        }
        return null;
    }

    /**
     * 获取授信信息
     *
     * @param uid
     * @param sources
     * @param creditApplyNo 参数传递的授信流水号
     * @return
     */
    private CreditInfo getCreditInfo(String uid, List<ESignSourceEnum> sources, String creditApplyNo) {
        if (sources.contains(ESignSourceEnum.CREDIT)) {
            CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(uid);
            // 兼容还未插入授信纪录，creditInfo 查询不到时，返回参数传递过来的授信流水号，如亿联放款流程会遇到此种情况
            if (Objects.isNull(creditInfo) && StringUtils.isNotBlank(creditApplyNo)) {
                creditInfo = new CreditInfo();
                creditInfo.setUid(uid);
                creditInfo.setRsv1(creditApplyNo);
            }
            return creditInfo;
        }
        return null;
    }

    /**
     * 获取Apr利率
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public String getAprRate(String uid, String orderNo) {
        // 获取APR利率
        Map<String, String> map = new HashMap<>();
        map.put("orderNo", orderNo);
        map.put("uid", uid);
        map.put("includePlan", "false");
        BigDecimal feeRate = new BigDecimal(0);
//        if(CollectionUtils.isNotEmpty(commonConfigs.getWarrantyFeeConfig())
//                && commonConfigs.getWarrantyFeeConfig().contains(DbKeyThreadlocalStore.getBankThreadLocal())) {
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanOrdersInfoClient.getLoanOrdersInfoV2(map);
//        log.info("getLoanStatus-tnqBillRespFeignV2-getAprRate=,{}", JSONObject.toJSONString(tnqBillRespFeignV2));
        if (null != tnqBillRespFeignV2
                && CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())
                && tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())) {
            feeRate = FunctionTools.calcMonthFeeRate(tnqBillRespFeignV2.getLoanList().get(0).getInterestRate().divide(BigDecimal.valueOf(1), 6, BigDecimal.ROUND_HALF_UP), tnqBillRespFeignV2.getLoanList().get(0).getLoanTerm(), tnqBillRespFeignV2.getLoanList().get(0).getLoanPrin()).multiply(new BigDecimal(12));
        } else {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "APR利率获取失败");
        }
//        log.info("getLoanStatus-tnqBillRespFeignV2-feeRate=,{}", feeRate);
        return feeRate.multiply(BigDecimal.valueOf(100)).setScale(2, BigDecimal.ROUND_HALF_UP).toString();
//        }
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        if (null != loanOrdersInfo && CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
//                && loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())) {
//            feeRate = FunctionTools.calcMonthFeeRate(loanOrdersInfo.getOrdersInfoList().get(0).getAnnualFeeRate().divide(BigDecimal.valueOf(100), 6, BigDecimal.ROUND_HALF_UP), loanOrdersInfo.getOrdersInfoList().get(0).getStage(), loanOrdersInfo.getOrdersInfoList().get(0).getPrincipal()).multiply(new BigDecimal(12));
//        } else {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "APR利率获取失败");
//        }
//      return  feeRate.multiply(BigDecimal.valueOf(100)).setScale(2, BigDecimal.ROUND_HALF_UP).toString();
    }

    /**
     * 返回订单状态
     *
     * @param orderNo
     * @return
     */
    public boolean getLoanStatus(String orderNo) {
        boolean loanIsSuccess = false;
        // 获取保单费用
        Map<String, String> map = new HashMap<>();
        map.put("orderNo", orderNo);
        //新担保费配置开关
//        if(CollectionUtils.isNotEmpty(commonConfigs.getWarrantyFeeConfig())
//                && commonConfigs.getWarrantyFeeConfig().contains(DbKeyThreadlocalStore.getBankThreadLocal())){
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanOrdersInfoClient.getLoanOrdersInfoV2(map);
//        log.info("getLoanStatus-tnqBillRespFeignV2-getLoanStatus=,{}", JSONObject.toJSONString(tnqBillRespFeignV2));
        if (tnqBillRespFeignV2 != null && org.apache.commons.collections4.CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())) {
            loanIsSuccess = Optional.ofNullable(tnqBillRespFeignV2).map(TnqBillRespFeignV2::getLoanList)
                    .map(ordersInfos -> ordersInfos.get(0)).map(ordersInfo -> LEND_STATUS_LIST.contains(ordersInfo.getLendStatus())).orElse(false);
        }
        return loanIsSuccess;
//        }
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        if (loanOrdersInfo != null && org.apache.commons.collections4.CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())) {
//            loanIsSuccess = Optional.ofNullable(loanOrdersInfo).map(StageOrdersResp::getOrdersInfoList)
//                    .map(ordersInfos -> ordersInfos.get(0)).map(ordersInfo -> LEND_STATUS_LIST.contains(ordersInfo.getLendStatus())).orElse(false);
//        }
//        return loanIsSuccess;
    }

    /**
     * 返回合同日期
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public Date getLoanEndDate(String uid, String orderNo) {
        // 获取保单费用
        Map<String, String> map = new HashMap<>();
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        map.put("includePlan", "true");
        //老担保费配置开关
//        if(CollectionUtils.isNotEmpty(commonConfigs.getWarrantyFeeConfig())
//                && commonConfigs.getWarrantyFeeConfig().contains(DbKeyThreadlocalStore.getBankThreadLocal())){
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanOrdersInfoClient.getLoanOrdersInfoV2(map);
//        log.info("getWarrantyFeeNew-tnqBillRespFeignV2-getLoanEndDate=,{}", JSONObject.toJSONString(tnqBillRespFeignV2));
        if (tnqBillRespFeignV2 == null || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
        }
        List<LoanTermNewItemFeignV2> loanTermList = tnqBillRespFeignV2.getLoanList().get(0).getTermList();
        loanTermList.sort(Comparator.comparing(LoanTermNewItemFeignV2::getTermId));
        return loanTermList.get(loanTermList.size() - 1).getPmtDueDate();
//        }
//        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
//        if (loanOrdersInfo == null || CollectionUtils.isEmpty(loanOrdersInfo.getOrdersInfoList())) {
//            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, ErrorResponse.CONTRACT_GEN_ERR_MSG);
//        }
//        List<OrdersInfo.PlanInfo> planInfoList = loanOrdersInfo.getOrdersInfoList().get(0).getPlanInfoList();
//        planInfoList.sort(Comparator.comparing(OrdersInfo.PlanInfo::getStagePlanNo));
//        return planInfoList.get(planInfoList.size() - 1).getRepaymentDate();

    }

    /**
     * 返回保费金额，单位元
     *
     * @param uid
     * @param orderNo
     * @param sources
     * @return
     */
    public BigDecimal getWarrantyFee(String uid, String orderNo, List<ESignSourceEnum> sources) {
        if (!sources.contains(ESignSourceEnum.WARRANTY)) {
            return null;
        }
        // 获取保单费用
        Map<String, String> map = new HashMap<>();
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        map.put("includePlan", "true");
        StageOrdersResp loanOrdersInfo = loanOrdersInfoClient.getLoanOrdersInfo(map);
        Integer warrantyFee = 0;
        if (null != loanOrdersInfo
                && org.apache.commons.collections.CollectionUtils.isNotEmpty(loanOrdersInfo.getOrdersInfoList())
                && (loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())
                || loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                || loanOrdersInfo.getOrdersInfoList().get(0).getLendStatus().equals(LOAN_STAGE_ORDER_EXCEED))
        ) {
            warrantyFee = Optional.ofNullable(loanOrdersInfo.getOrdersInfoList().get(0).getOrderWarrantyFee()).orElse(0);
//            log.info("getWarrantyFeeOld-getWarrantyFee-warrantyFee=,{}", warrantyFee);
            return new BigDecimal(warrantyFee).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP);
        } else {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "保费获取失败");
        }
    }

    /**
     * 返回保费金额
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public Integer getWarrantyFeeNew(String uid, String orderNo) {
        // 获取保单费用
        Map<String, String> map = new HashMap<>();
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        //老担保费配置开关
//        if(CollectionUtils.isNotEmpty(commonConfigs.getWarrantyFeeConfig())
//                && commonConfigs.getWarrantyFeeConfig().contains(DbKeyThreadlocalStore.getBankThreadLocal())){
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanOrdersInfoClient.getLoanOrdersInfoV2(map);
//        log.info("getWarrantyFeeNew-tnqBillRespFeignV2=,{}", JSONObject.toJSONString(tnqBillRespFeignV2));
        Integer warrantyFee = 0;
        if (null != tnqBillRespFeignV2
                && org.apache.commons.collections.CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())
                && (tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())
                || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(LOAN_STAGE_ORDER_EXCEED))
        ) {
            warrantyFee = Optional.ofNullable(tnqBillRespFeignV2.getLoanList().get(0).getTermList().stream().mapToInt(term -> getBnpOriSchAmt(BnpTypeEnum.GUARANTEE_FEE, term)).sum()).orElse(0);
//            log.info("getWarrantyFeeNew-tnqBillRespFeignV2-warrantyFee=,{}", warrantyFee);
            return warrantyFee;
        } else {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "保费获取失败");
        }
//        }
//        return getWarrantyFee(uid,orderNo, Lists.newArrayList(ESignSourceEnum.WARRANTY)).multiply(BigDecimal.valueOf(100)).setScale(0, BigDecimal.ROUND_HALF_EVEN).intValue();
    }

    /**
     * 返回保费金额
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public Integer getWarrantyFeeNew_D(String uid, String orderNo, String type) {
        // 获取保单费用
        Map<String, String> map = new HashMap<>();
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        Integer warrantyFee = 0;
        try {
            TnqBillRespFeignV2 tnqBillRespFeignV2 = loanOrdersInfoClient.getLoanOrdersInfoV2(map);
//            log.info("getWarrantyFeeNew_D-tnqBillRespFeignV2=,{}", JSONObject.toJSONString(tnqBillRespFeignV2));
            if (null != tnqBillRespFeignV2
                    && org.apache.commons.collections.CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())
                    && (tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())
                    || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                    || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(LOAN_STAGE_ORDER_EXCEED))
            ) {
                warrantyFee = Optional.ofNullable(tnqBillRespFeignV2.getLoanList().get(0).getTermList().stream().mapToInt(term -> getBnpOriSchAmt_D(SubBnpTypeEnum.valueOf(type), term)).sum()).orElse(0);
//                log.info("getWarrantyFeeNew_D-tnqBillRespFeignV2-warrantyFee=,{}", warrantyFee);
            }
        } catch (Exception e) {
            log.warn("getWarrantyFeeNew_D-tnqBillRespFeignV2-warrantyFee=,{}", e);
        }
        return warrantyFee;
    }

    /**
     * 返回保费明细
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public List<LoanTermNewItemFeignV2> getTermList(String uid, String orderNo) {
        // 获取保单费用
        Map<String, String> map = new HashMap<>();
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanOrdersInfoClient.getLoanOrdersInfoV2(map);
//        log.info("getWarrantyFeeNew-tnqBillRespFeignV2=,{}", JSONObject.toJSONString(tnqBillRespFeignV2));
        Integer warrantyFee = 0;
        if (null != tnqBillRespFeignV2
                && org.apache.commons.collections.CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())
                && (tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())
                || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(LOAN_STAGE_ORDER_EXCEED))
        ) {
            return tnqBillRespFeignV2.getLoanList().get(0).getTermList();
        } else {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "保费明细获取失败");
        }
    }


    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    public Integer getBnpOriSchAmt(BnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp(bnpType.toString(), term))
                .map(LoanBnpNewItemFeignV2::getOrigSchdAmt)
                .orElse(0);
    }

    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private LoanBnpNewItemFeignV2 getBnp(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }

    /**
     * 获取loancore 双保费原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    public Integer getBnpOriSchAmt_D(SubBnpTypeEnum bnpType, LoanTermNewItemFeignV2 term) {
        return Optional.ofNullable(getBnp_D(bnpType.toString(), term))
                .map(LoanSubBnpNewItemFeign::getOrigSchdAmt)
                .orElse(0);
    }

    /**
     * 获取loancore 原始担保费
     *
     * @param bnpType
     * @param term
     * @return
     */
    private LoanSubBnpNewItemFeign getBnp_D(String bnpType, LoanTermNewItemFeignV2 term) {
        if (term == null || CollectionUtils.isEmpty(term.getBnpList())) {
            return null;
        }
        return term.getSubBnpList().stream()
                .filter(bnp -> bnp.getBnpType().equals(bnpType))
                .findFirst()
                .orElse(null);

    }

    /**
     * 获取还款计划
     *
     * @param orderNo
     * @param sources
     * @return
     */
    private List<StagePlan> getStagePlans(String orderNo, List<ESignSourceEnum> sources) {
        if (sources.contains(ESignSourceEnum.STAGE_PLAN)) {
            return stagePlanService.getStagePlanByStageOrderNo(orderNo);
        }
        return null;
    }


    /**
     * 返回AMC 费用
     *
     * @param uid
     * @param orderNo
     * @return
     */
    public Integer getAmcFee(String uid, String orderNo) {
        // 获取保单费用
        Map<String, String> map = new HashMap<>();
        map.put("uid", uid);
        map.put("orderNo", orderNo);
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanOrdersInfoClient.getLoanOrdersInfoV2(map);
//        log.info("getWarrantyFeeNew-tnqBillRespFeignV2=,{}", JSONObject.toJSONString(tnqBillRespFeignV2));
        Integer warrantyFee = 0;
        if (null != tnqBillRespFeignV2
                && org.apache.commons.collections.CollectionUtils.isNotEmpty(tnqBillRespFeignV2.getLoanList())
                && (tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.LENDING.name())
                || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                || tnqBillRespFeignV2.getLoanList().get(0).getLendStatus().equals(LOAN_STAGE_ORDER_EXCEED))
        ) {
            warrantyFee = Optional.ofNullable(tnqBillRespFeignV2.getLoanList().get(0).getTermList().stream().mapToInt(term -> getBnpOriSchAmt(BnpTypeEnum.AMC_FEE, term)).sum()).orElse(0);
//            log.info("getWarrantyFeeNew-tnqBillRespFeignV2-warrantyFee=,{}", warrantyFee);
            return warrantyFee;
        } else {
            throw new CjjClientException(ErrorResponse.CONTRACT_GEN_ERR_CODE, "AmcFee获取失败");
        }
    }
}
