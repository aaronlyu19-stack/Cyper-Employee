package cn.caijiajia.accountingoperation.integration;

import cn.caijiajia.accountingoperation.common.constants.AmtTypeEnum;
import cn.caijiajia.accountingoperation.constant.BusinessTypeEnum;
import cn.caijiajia.accountingoperation.service.loancore.ContractQueryRangeEnum;
import cn.caijiajia.accountingoperation.util.AmountUtil;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.assemblingengine.common.bo.pf.PFProductGroupItem;
import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.TermStatus;
import cn.sunline.feignclient.*;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.constants.SubBnpTypeEnum;
import cn.sunline.feignclient.model.tfd.*;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static java.util.Comparator.comparing;

@Slf4j
@Service
public class TnqBillClientProxy {
    public static final List<TermStatus> UNPAID_STATUS = Lists.newArrayList(TermStatus.U, TermStatus.O);
    public static final String  QUERY_GUARANTEE_INFO = "Y";
    public static final Map<ComponentsEnum, BnpTypeEnum> COMPONENT_BNP_MAP = Maps.newHashMap();
    public static final Map<BnpTypeEnum, ComponentsEnum> BNP_COMPONENT_MAP = Maps.newHashMap();

    static {
        COMPONENT_BNP_MAP.put(ComponentsEnum.PRINCIPAL, BnpTypeEnum.PRINCIPAL);
        COMPONENT_BNP_MAP.put(ComponentsEnum.FEE, BnpTypeEnum.INTEREST);
        COMPONENT_BNP_MAP.put(ComponentsEnum.INTEREST, BnpTypeEnum.PENALTY);
        COMPONENT_BNP_MAP.put(ComponentsEnum.LATE_FEE, BnpTypeEnum.LATE_FEE);
        COMPONENT_BNP_MAP.put(ComponentsEnum.EARLY_SETTLE_FEE, BnpTypeEnum.ADV_SETTLE_FEE);
        COMPONENT_BNP_MAP.put(ComponentsEnum.WARRANTY_FEE, BnpTypeEnum.GUARANTEE_FEE);
        COMPONENT_BNP_MAP.put(ComponentsEnum.AMC_FEE, BnpTypeEnum.AMC_FEE);
        for (ComponentsEnum key : COMPONENT_BNP_MAP.keySet()) {
            BnpTypeEnum value = COMPONENT_BNP_MAP.get(key);
            BNP_COMPONENT_MAP.put(value, key);
        }

    }

    @Autowired
    @Setter
    private TnqBillClient tnqBillClient;

    @Autowired
    private TnqBillClientV2 billClientV2;
    @Autowired
    private ContractClient contractClient;
    @Autowired
    private StmtQueryClient stmtQueryClient;
    @Autowired
    private AssetAccountClient assetAccountClient;
    @Autowired
    private SetupWithdrawClient setupWithdrawClient;

    @Autowired
    private WithdrawClient withdrawClient;

    public TNQBillRespFeign findByUid(String uid, List<LoanStatusEnum> statuses, RangeType type) {
        Checker.checkArgument(StringUtils.isNotEmpty(uid), "uid不能为空");
        Checker.checkArgument(type != null, "type不能为空");

        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange(type.name());
        if (CollectionUtils.isNotEmpty(statuses)) {
            tnqBillReqFeign.setStatuses(statuses.stream().map(it -> it.name()).collect(Collectors.toList()));
        }
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeign) || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            log.warn("获取不到用户的订单信息，uid:{}", uid);
            Checker.throwClientException("获取不到用户的订单信息，请核对");
        }
        return tnqBillRespFeign;
    }

    public TNQBillRespFeign findByUidOrOrder(String uid, List<String> billNos, RangeType type) {
        Checker.checkArgument(type != null, "type不能为空");
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        if (CollectionUtils.isNotEmpty(billNos)) {
            tnqBillReqFeign.setBillNos(billNos);
        }
        if (StringUtils.isNotBlank(uid)) {
            tnqBillReqFeign.setUid(uid);
        }
        tnqBillReqFeign.setRange(type.name());
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeign) || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            log.warn("获取不到用户的订单信息，订单号:{}", billNos);
            Checker.throwClientException("获取不到用户的订单信息，请核对");
        }
        return tnqBillRespFeign;
    }

    public TNQBillRespFeign findByBills(List<String> billNos, RangeType type) {
        Checker.checkArgument(CollectionUtils.isNotEmpty(billNos), "billNos不能为空");
        Checker.checkArgument(type != null, "type不能为空");

        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(billNos);
        tnqBillReqFeign.setRange(type.name());
        TNQBillRespFeign tnqBillRespFeign = tnqBillClient.tnqBill(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeign) || CollectionUtils.isEmpty(tnqBillRespFeign.getLoanList())) {
            log.warn("获取不到用户的订单信息，订单号:{}", billNos);
            Checker.throwClientException("获取不到用户的订单信息，请核对");
        }
        return tnqBillRespFeign;
    }

    public TnqBillRespFeignV2 findByBillsV2(List<String> billNos, RangeType type) {
        Checker.checkArgument(CollectionUtils.isNotEmpty(billNos), "billNos不能为空");
        Checker.checkArgument(type != null, "type不能为空");

        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(billNos);
        tnqBillReqFeign.setRange(type.name());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = billClientV2.tnqBillV2(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeignV2) || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            log.warn("获取不到用户的订单信息，订单号:{}", billNos);
            Checker.throwClientException("获取不到用户的订单信息，请核对");
        }
        return tnqBillRespFeignV2;
    }


    public TnqBillRespFeignV2 findByUidBillsV2(String uid, List<String> billNos, RangeType type) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(billNos) && org.apache.commons.lang3.StringUtils.isBlank(uid),
                "uid或订单号2选1");
        Checker.checkArgument(type != null, "type不能为空");

        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(billNos);
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange(type.name());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = billClientV2.tnqBillV2(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeignV2) || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            log.warn("获取不到用户的订单信息，订单号:{}", billNos);
            Checker.throwClientException("获取不到用户的订单信息，请核对");
        }
        return tnqBillRespFeignV2;
    }

    public LoanInfoNewItemFeignV2 findByUidBill(String uid, String billNo, RangeType type) {
        ArrayList<String> billNos = Lists.newArrayList(billNo);
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(billNos);
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setRange(type.name());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = billClientV2.tnqBillV2(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeignV2) || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            log.warn("获取不到用户的订单信息，订单号:{}", billNos);
            Checker.throwClientException("获取不到用户的订单信息，请核对");
        }
        return tnqBillRespFeignV2.getLoanList().get(0);
    }

    /**
     * 根据billNo查询订单信息
     * @param billNo 订单号
     * @param type 类型
     * @return LoanInfoNewItemFeign
     */
    public LoanInfoNewItemFeignV2 findByBillNo(String billNo, RangeType type) {
        ArrayList<String> billNos = Lists.newArrayList(billNo);
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setBillNos(billNos);
        tnqBillReqFeign.setRange(type.name());
        TnqBillRespFeignV2 tnqBillRespFeignV2 = billClientV2.tnqBillV2(tnqBillReqFeign);
        if (Objects.isNull(tnqBillRespFeignV2) || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
            log.warn("获取不到用户的订单信息，订单号:{}", billNos);
            Checker.throwClientException("获取不到用户的订单信息，请核对");
        }
        return tnqBillRespFeignV2.getLoanList().get(0);
    }


    /**
     * 根据billNo查询订单信息
     * @param billNo 订单号
     * @param type 类型
     * @return LoanInfoNewItemFeign
     */
    public LoanInfoNewItemFeignV2 findByBillNoAndType(String billNo, RangeType type) {
        try {
            ArrayList<String> billNos = Lists.newArrayList(billNo);
            TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
            tnqBillReqFeign.setBillNos(billNos);
            tnqBillReqFeign.setRange(type.name());
            TnqBillRespFeignV2 tnqBillRespFeignV2 = billClientV2.tnqBillV2(tnqBillReqFeign);
            if (Objects.isNull(tnqBillRespFeignV2) || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())) {
                log.warn("获取不到用户的订单信息，订单号:{}", billNos);
                return null;
            }
            return tnqBillRespFeignV2.getLoanList().get(0);
        } catch (Exception e) {
            log.info("根据billNo查询订单信息异常:{}", billNo, e);
            return null;
        }
    }


    public LoanInfoNewItemFeign findByBill(String billNo, RangeType type) {
        TNQBillRespFeign byBills = findByBills(Lists.newArrayList(billNo), type);
        return byBills.getLoanList().get(0);
    }

    public List<LoanInfoNewItemFeign> findByBill(List<String> billNoList, RangeType type) {
        TNQBillRespFeign byBills = findByBills(billNoList, type);
        return byBills.getLoanList();
    }


    /**
     * 查询uid最大的逾期天数
     *
     * @param uid
     * @param type
     * @return
     */
    public int getMaxOverDueDays(String uid, RangeType type) {
        TNQBillRespFeign tnqBillRespFeign = findByUid(uid, Lists.newArrayList(LoanStatusEnum.N, LoanStatusEnum.O, LoanStatusEnum.T), type);
        return tnqBillRespFeign.getLoanList().stream().filter(r -> r.getOverDueDays() != null).max(Comparator.comparing(LoanInfoNewItemFeign::getOverDueDays))
                .map(LoanInfoNewItemFeign::getOverDueDays).orElse(0);
    }

    /**
     * 转换.
     *
     * @param itemFeign
     * @return
     */
    public Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap(LoanTermNewItemFeign itemFeign) {
        return itemFeign.getBnpList().stream().collect(Collectors.toMap(it -> BnpTypeEnum.valueOf(it.getBnpType()), Function.identity()));
    }

    /**
     * 转换v2
     *
     * @param itemFeign
     * @return
     */
    public Map<BnpTypeEnum, LoanBnpNewItemFeignV2> bnpMapV2(LoanTermNewItemFeignV2 itemFeign) {
        return itemFeign.getBnpList().stream().collect(Collectors.toMap(it -> BnpTypeEnum.valueOf(it.getBnpType()), Function.identity()));
    }


    /**
     * 子成分转换v2
     *
     * @param itemFeign
     * @return
     */
    public Map<SubBnpTypeEnum, LoanSubBnpNewItemFeign> subBnpMapV2(LoanTermNewItemFeignV2 itemFeign) {
        return itemFeign.getSubBnpList().stream().collect(Collectors.toMap(it -> SubBnpTypeEnum.valueOf(it.getBnpType()), Function.identity()));
    }

    /**
     * 成分的未还金额
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int unpaidAmt(Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap, BnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return bnpMap.get(bnpTypeEnum).getUnpaidAmt().intValue();
    }

    /**
     * 成分的未还金额v2
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int unpaidAmtV2(Map<BnpTypeEnum, LoanBnpNewItemFeignV2> bnpMap, BnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(bnpMap.get(bnpTypeEnum).getUnpaidAmt());
    }



    /**
     * 成分的调账金额
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int adjAmt(Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap, BnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return bnpMap.get(bnpTypeEnum).getAdjAmt().intValue();
    }
    /**
     * 成分的调账金额v2
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int adjAmtV2(Map<BnpTypeEnum, LoanBnpNewItemFeignV2> bnpMap, BnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(bnpMap.get(bnpTypeEnum).getAdjAmt());
    }


    /**
     * 成分的优惠金额
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int couponAmt(Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap, BnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return bnpMap.get(bnpTypeEnum).getCouponAmt().intValue();
    }


    /**
     * 成分的应还金额
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int schdTotAmt(Map<BnpTypeEnum, LoanBnpNewItemFeign> bnpMap, BnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return bnpMap.get(bnpTypeEnum).getSchdTotAmt().intValue();
    }

    public Map<String, LoanTermNewItemFeign> planNoMap(LoanInfoNewItemFeign itemFeign) {
        return itemFeign.getTermList().stream()
                .collect(Collectors.toMap(it -> it.getTermId(), Function.identity()));
    }

    /**
     * 订单分期总未还金额
     * @param itemFeign
     * @return
     */
    public int totalUnpaidAmt(LoanTermNewItemFeign itemFeign) {
        return itemFeign.getBnpList().stream().mapToInt(it -> it.getUnpaidAmt().intValue()).sum();
    }

    public boolean earlySettle(List<String> repayPlans,
                               List<LoanTermNewItemFeign> allTerms) {
        List<LoanTermNewItemFeign> terms = allTerms.stream()
                .filter(it -> UNPAID_STATUS.contains(it.getTermStatus()))
                .sorted(comparing(LoanTermNewItemFeign::getPmtDueDate))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(terms)) {
            return false;
        }
        boolean allRepay = terms.stream().allMatch(it -> repayPlans.contains(it.getTermId()));
        boolean overduePlan = terms.stream().anyMatch(it -> it.getTermStatus().isOverDue());
        int advSettleFee = 0;
        for (LoanTermNewItemFeign repayItem : allTerms) {
            advSettleFee += repayItem.getBnpList().stream().filter(c -> BnpTypeEnum.ADV_SETTLE_FEE.name()
                    .equals(c.getBnpType())).mapToInt(m -> Optional.ofNullable(m.getUnpaidAmt()).orElse(BigDecimal.ZERO).intValue()).sum();
        }
        Date pmtDueDate = terms.get(0).getPmtDueDate();
        // 当天到期算在未来期
        boolean isBeforeNow = new DateTime(pmtDueDate).withTimeAtStartOfDay().isBefore(new DateTime().withTimeAtStartOfDay());
        boolean isEarly = true;
        if (isBeforeNow) {
            isEarly = false;
        }
        log.info("allRepay = {}, overduePlan = {}, isEarly = {}, advSettleFee = {}",
                allRepay, !overduePlan, isEarly, advSettleFee <= 0);
        // 全部还完、全部未逾期、提前还款、提前还款手续费<=0
        return allRepay && !overduePlan && isEarly && advSettleFee <= 0;

    }


    /**
     * 查询用户合同信息
     *
     * @param uid
     * @param businessTypes
     * @param statuses
     * @param type
     * @param productGroupCd 产品组
     * @return
     */
    public TNQContractRespFeign tnqContract(String uid,
                                            List<String> businessTypes,
                                            List<LoanStatus> statuses,
                                            RangeType type,
                                            List<String> productGroupCd) {
        Checker.checkAndThrowException(CollectionUtils.isEmpty(productGroupCd), "产品组不能为空");
        TNQContractReqFeign tnqContractReqFeign = new TNQContractReqFeign();
        tnqContractReqFeign.setUid(uid);
        tnqContractReqFeign.setBusinessTypes(businessTypes);
        tnqContractReqFeign.setRange(type.name());
        tnqContractReqFeign.setStatuses(statuses);
        tnqContractReqFeign.setProductGroupCd(productGroupCd);
        TNQContractRespFeign tnqContractRespFeign = contractClient.tnqContract(tnqContractReqFeign);
        Checker.checkAndThrowException(Objects.isNull(tnqContractRespFeign), "未查询到合同信息");
        return tnqContractRespFeign;
    }

    /**
     * 根据uid获取合同列表
     *
     * @param uid
     * @param productGroupCd 产品组
     * @return
     */
    public List<ContractInfoFeign> selectContractList(String uid, List<String> productGroupCd) {
        TNQContractRespFeign tnqContractRespFeign = tnqContract(uid,
                Collections.singletonList(BusinessTypeEnum.ENJOY_PAY.name()),
                Lists.newArrayList(LoanStatus.N, LoanStatus.O, LoanStatus.T), RangeType.C, productGroupCd);
        return tnqContractRespFeign.getContrList();
    }

    /**
     * 查询账单
     *
     * @param contrNo     合同号
     * @param repayStatus 还款状态，U|未结清，S|已结清
     * @param stmtNoList  账单列表
     * @return
     */
    public TNTStmtQueryRespFeign tntStmtQueryGroup(String contrNo, String repayStatus, List<String> stmtNoList) {
        TNTStmtQueryReqFeign req = new TNTStmtQueryReqFeign();
        req.setContrNo(contrNo);
        req.setRepayStatus(repayStatus);
        req.setStmtNoList(stmtNoList);
        TNTStmtQueryRespFeign tntStmtQueryRespFeign = stmtQueryClient.tntStmtQueryGroup(req);
        Checker.checkAndThrowException(Objects.isNull(tntStmtQueryRespFeign), "未查询到账单信息");
        return tntStmtQueryRespFeign;
    }

    /**
     * 根据业务类型查询产品组
     *
     * @param businessTypeEnum
     * @return
     */
    public PFProductGroupItem queryProductGroupCd(BusinessTypeEnum businessTypeEnum) {
        Checker.checkAndThrowException(businessTypeEnum == null, "产品类型不能为空");
        log.info("queryProductGroupCd req = {}", businessTypeEnum.name());
        PFProductGroupItem pfProductGroupItem = assetAccountClient.queryProductGroupCd(businessTypeEnum.name());
        log.info("queryProductGroupCd resp = {}", JSON.toJSONString(pfProductGroupItem));
        Checker.checkAndThrowException(Objects.isNull(pfProductGroupItem), "未找到产品组");
        return pfProductGroupItem;
    }

    /**
     * 子成分的未还金额v2
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int subUnpaidAmtV2(Map<SubBnpTypeEnum, LoanSubBnpNewItemFeign> bnpMap, SubBnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(bnpMap.get(bnpTypeEnum).getUnpaidAmt());
    }

    /**
     * 子成分的调账金额v2
     * @param bnpMap
     * @param bnpTypeEnum
     * @return
     */
    public int subAdjAmtV2(Map<SubBnpTypeEnum, LoanSubBnpNewItemFeign> bnpMap, SubBnpTypeEnum bnpTypeEnum) {
        if (!bnpMap.containsKey(bnpTypeEnum)) {
            return 0;
        }
        return IntegerUtil.nullToZeroInt(bnpMap.get(bnpTypeEnum).getAdjAmt());
    }

    /**
     * 订单的各个成分的应还金额-客户维度
     * bnpTypeEnum 指定成分类型，amtTypeEnum指定金额类型
     *
     * @return
     */
    public Map<BnpTypeEnum, Integer> getAmtBnpTypeEnumIntegerMapByOrderV2(LoanInfoNewItemFeignV2 ordersInfo, AmtTypeEnum amtTypeEnum) {
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        Map<String, List<LoanBnpNewItemFeignV2>> collectMap = ordersInfo.getTermList().stream().map(LoanTermNewItemFeignV2::getBnpList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(LoanBnpNewItemFeignV2::getBnpType));
        collectMap.forEach((bnpType, loanBnpNewItemFeignV2List) ->{
            BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(bnpType);
            int amount = getBnpAmountByAmtTypeV2(amtTypeEnum, loanBnpNewItemFeignV2List);
            componentsMap.put(bnpTypeEnum, amount);
        });
        return componentsMap;
    }

    /**
     * 获取成分的指定类型金额
     * @param amtTypeEnum
     * @param loanBnpNewItemFeignV2List
     * @return
     */
    private int getBnpAmountByAmtTypeV2(AmtTypeEnum amtTypeEnum, List<LoanBnpNewItemFeignV2> loanBnpNewItemFeignV2List) {
        if (AmtTypeEnum.SCHD_AMT == amtTypeEnum)
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getSchdAmt())).sum();
        else if (AmtTypeEnum.SCHD_TOT_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getSchdTotAmt())).sum();
        } else if (AmtTypeEnum.ADJ_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getAdjAmt())).sum();
        } else if (AmtTypeEnum.PAID_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getPaidAmt())).sum();
        } else if (AmtTypeEnum.UNPAID_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getUnpaidAmt())).sum();
        } else if (AmtTypeEnum.SCHD_TOT_REBATE_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getSchdTotRebateAmt())).sum();
        } else if (AmtTypeEnum.REFUND_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getRefundAmt())).sum();
        } else if (AmtTypeEnum.COUPON_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getCouponAmt())).sum();
        } else if (AmtTypeEnum.WAV_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getWavAmt())).sum();
        } else if (AmtTypeEnum.LEFT_REBATE_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getLeftRebateAmt())).sum();
        } else if (AmtTypeEnum.REBATED_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getRebatedAmt())).sum();
        } else if (AmtTypeEnum.ORIG_REBATE_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getOrigRebateAmt())).sum();
        } else if (AmtTypeEnum.ORIG_SCHD_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> IntegerUtil.nullToZeroInt(e.getOrigSchdAmt())).sum();
        } else {
            Checker.throwClientException("金额类型匹配失败：" + amtTypeEnum);
        }
        return 0;
    }


    /**
     * 订单的各个成分的应还金额-客户维度
     * bnpTypeEnum 指定成分类型，amtTypeEnum指定金额类型
     * @return
     */
    public Map<BnpTypeEnum, Integer> getAmtBnpTypeEnumIntegerMapByOrder(LoanInfoNewItemFeign ordersInfo, AmtTypeEnum amtTypeEnum) {
        Map<BnpTypeEnum, Integer> componentsMap = new HashMap<>();
        Map<String, List<LoanBnpNewItemFeign>> collectMap = ordersInfo.getTermList().stream().map(LoanTermNewItemFeign::getBnpList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(LoanBnpNewItemFeign::getBnpType));
        collectMap.forEach((bnpType, loanBnpNewItemFeignList) ->{
            BnpTypeEnum bnpTypeEnum = BnpTypeEnum.valueOf(bnpType);
            int amount = getBnpAmountByAmtType(amtTypeEnum, loanBnpNewItemFeignList);
            componentsMap.put(bnpTypeEnum, amount);
        });
        return componentsMap;
    }

    /**
     * 获取成分的指定类型金额
     * @param amtTypeEnum
     * @param loanBnpNewItemFeignV2List
     * @return
     */
    private int getBnpAmountByAmtType(AmtTypeEnum amtTypeEnum, List<LoanBnpNewItemFeign> loanBnpNewItemFeignV2List) {
        if (AmtTypeEnum.SCHD_AMT == amtTypeEnum)
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getSchdAmt())).sum();
        else if (AmtTypeEnum.SCHD_TOT_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getSchdTotAmt())).sum();
        } else if (AmtTypeEnum.ADJ_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getAdjAmt())).sum();
        } else if (AmtTypeEnum.PAID_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getPaidAmt())).sum();
        } else if (AmtTypeEnum.UNPAID_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getUnpaidAmt())).sum();
        } else if (AmtTypeEnum.SCHD_TOT_REBATE_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getSchdTotRebateAmt())).sum();
        } else if (AmtTypeEnum.REFUND_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getRefundAmt())).sum();
        } else if (AmtTypeEnum.COUPON_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getCouponAmt())).sum();
        } else if (AmtTypeEnum.WAV_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getWavAmt())).sum();
        } else if (AmtTypeEnum.LEFT_REBATE_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getLeftRebateAmt())).sum();
        } else if (AmtTypeEnum.REBATED_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getRebatedAmt())).sum();
        } else if (AmtTypeEnum.ORIG_SCHD_AMT == amtTypeEnum) {
            return loanBnpNewItemFeignV2List.stream().mapToInt(e -> AmountUtil.bigDecimal2Int(e.getOrigSchdAmt())).sum();
        } else {
            Checker.throwClientException("金额类型匹配失败：" + amtTypeEnum);
        }
        return 0;
    }
    /**
     * 账单开户前合同查询
     *
     * @param uid uid
     * @param productGroupCd 产品组
     * @return TNQContractRespFeign
     */
    public TNQContractRespFeign queryTNQContractForBill(String uid, String productGroupCd) {
        TNQContractReqFeign tnqContractQueryReq = new TNQContractReqFeign();
        tnqContractQueryReq.setUid(uid);
        tnqContractQueryReq.setRange(ContractQueryRangeEnum.CONTRACT.getRange());
        tnqContractQueryReq.setProductGroupCd(Arrays.asList(productGroupCd));
        return contractClient.tnqContract(tnqContractQueryReq);
    }

    /**
     * 开户
     */
    public TFDSetupWithdrawRespFeign openAccount(String uid, String channel, String productGroupCd) {
        CustInfoFeign custInfo = new CustInfoFeign();
        custInfo.setUid(uid);
        TFDSetupWithdrawReqFeign tfdSetupWithdrawReq = new TFDSetupWithdrawReqFeign();
        tfdSetupWithdrawReq.setApplyNo(UUID.randomUUID().toString());
        tfdSetupWithdrawReq.setApplyDate(new Date());
        tfdSetupWithdrawReq.setProductGroupCd(productGroupCd);
        tfdSetupWithdrawReq.setCustInfo(custInfo);
        tfdSetupWithdrawReq.setDefaultTerm(1);
        tfdSetupWithdrawReq.setChannel(channel);

        return setupWithdrawClient.tfdSetupWithdraw(tfdSetupWithdrawReq);
    }

    /**
     * 账单制贷款
     *
     * @param req req
     * @return TFDWithdrawRespFeign
     */
    public TFDWithdrawRespFeign tryCreateBillOrder(TFDWithdrawReqFeign req) {
        return withdrawClient.tfdWithdraw(req);
    }


    /**
     * 账单放款
     *
     * @param req req
     * @return TFDWithdrawRespFeign
     */
    public TFDSetupWithdrawRespFeign tryCreateOrder(TFDSetupWithdrawReqFeign req) {
        return setupWithdrawClient.tfdSetupWithdraw(req);
    }
}
