package cn.caijiajia.repayengine.service.loan.impl;

import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.ExceedStatus;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.feignclient.bo.BillDateBo;
import cn.caijiajia.loan.feignclient.constant.AssetTagEnum;
import cn.caijiajia.loan.feignclient.constant.BnpTypeEnum;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loan.feignclient.constant.StmtStatusEnum;
import cn.caijiajia.loan.feignclient.converter.EnumConverter;
import cn.caijiajia.loan.utils.CjjClientPreconditions;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductMapping;
import cn.caijiajia.productconfig.feignclient.bo.ProductSubMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.client.feign.LoanCoreClient;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.ProductGroupEnum;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepaySubComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderLendSnapshotWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.bo.wrapper.StagePlanLendSnapshotWrapper;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.util.LoanCoreBillStructMapping;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.sunline.cls.param.enums.LoanStatus;
import cn.sunline.cls.param.enums.NegotiateStatus;
import cn.caijiajia.repayengine.service.configuration.Configs;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import cn.sunline.feignclient.model.tnq.*;
import cn.sunline.feignclient.model.tfc.IncomeOrderTrialFeign;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryReqFeign;
import cn.sunline.feignclient.model.tnt.TNTStmtQueryRespFeign;
import cn.sunline.feignclient.model.tnt.stmt.StmtListFeign;
import cn.sunline.feignclient.model.tnt.stmt.TermListFeign;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 新核心 feignclient 封装类
 *
 * @author lujie
 * @date 2020/6/12
 */
@Slf4j
@Service
public class LoanCoreQueryServiceImpl implements LoanCoreQueryService {

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private LoanCoreClient loanCoreClient;
    @Autowired
    private ProductMappingService productMappingService;
    @Autowired
    private Configs configs;


    /**
     * 查询用户的返现成分信息，下沉到成分维度
     * 注意：返回对象并不是所有的字段都赋值，按需获取
     *
     * @param uid
     * @return
     */
    @Override
    public List<StageOrderWrapper> listStagePlanInfo(String uid, List<String> stageOrderNoList) {
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setBillNos(stageOrderNoList);
        tnqBillReqFeign.setRange(ContractQueryRangeEnum.TERM.getRange());
        TnqBillRespFeignV2 tnqContractResp = loanCoreClient.tnqBillV2(tnqBillReqFeign);
        if (tnqContractResp == null || !"S_000".equals(tnqContractResp.getRespCode()) || CollectionUtils.isEmpty(tnqContractResp.getLoanList())) {
            return null;
        }
        tnqContractResp.getLoanList().stream().forEach(loanItem -> {
                    StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder()
                            .uid(loanItem.getUid())
                            .stageOrderNo(loanItem.getBillNo())
                            .bank(BankEnum.valueOf(loanItem.getBank()))
                            .assetId(loanItem.getAssetId())
                            .schdLeftRefundAmt(loanItem.getRepayRefundableAmt())
                            .build();
                    List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
                    loanItem.getTermList().stream().forEach(loanTermItem -> {
                        StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder()
                                .stageOrderNo(loanItem.getBillNo())
                                .stagePlanNo(loanTermItem.getTermId())
                                .billCycle(loanTermItem.getStmtNo())
                                .stageNo(new Integer(ObjectUtils.defaultIfNull(loanTermItem.getTermNo(), "0")))
                                .repaymentDate(loanTermItem.getPmtDueDate()).repaidAt(loanTermItem.getPaidOutTime())
                                .lastCalInterestDate(loanTermItem.getPmtDueDate())
                                .lendStatus(EnumConverter.termStatus2StagePlanStatus(loanTermItem.getTermStatus().name()))
                                .firstInterestDate(loanItem.getWithdrawDate())
                                .exceedStatus(Optional.ofNullable(loanTermItem.getExceedStatus()).orElse(ExceedStatus.M0.name()))
                                .schdLeftRebateAmt(loanTermItem.getLeftRebateAmt()).build();
                        stagePlanList.add(stagePlan);
                    });
                    stageOrderWrapper.setStagePlanList(stagePlanList);
                    stageOrderWrapperList.add(stageOrderWrapper);
                }
        );

        return stageOrderWrapperList;
    }

    /**
     * 查询用户订单信息（V2版本），调用tnqBillV2接口，返回与listStageOrderWrapper一致的丰富StageOrderWrapper结构
     * 包含BNP维度的金额明细（应还、剩余、调减）、返现金额、planInfoList等
     *
     * @param uid              用户ID
     * @param stageOrderNoList 订单号列表
     * @return List<StageOrderWrapper>
     */
    public List<StageOrderWrapper> listStagePlanInfoV2(String uid, List<String> stageOrderNoList) {
        TNQBillReqFeign tnqBillReqFeign = new TNQBillReqFeign();
        tnqBillReqFeign.setUid(uid);
        tnqBillReqFeign.setBillNos(stageOrderNoList);
        tnqBillReqFeign.setRange(ContractQueryRangeEnum.TERM.getRange());
        TnqBillRespFeignV2 tnqBillResp = loanCoreClient.tnqBillV2(tnqBillReqFeign);
        if (tnqBillResp == null || !"S_000".equals(tnqBillResp.getRespCode()) || CollectionUtils.isEmpty(tnqBillResp.getLoanList())) {
            return null;
        }

        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        tnqBillResp.getLoanList().forEach(loanItem -> {
            // 使用 MapStruct 构建订单级别信息
            StageOrderWrapper stageOrderWrapper = LoanCoreBillStructMapping.INSTANCE.toStageOrderWrapper(loanItem, configs);

            // 使用MapStruct转换分期明细（包含BNP维度金额）
            List<StageOrderWrapper.StagePlan> stagePlanList = Lists.newArrayList();
            if (CollectionUtils.isNotEmpty(loanItem.getTermList())) {
                loanItem.getTermList().forEach(termItem -> {
                    StageOrderWrapper.StagePlan stagePlan = LoanCoreBillStructMapping.INSTANCE.toStagePlan(
                            termItem, loanItem.getBillNo(), loanItem.getWithdrawDate());

                    // 核销和出让状态根据标签映射
                    if (AssetTagEnum.SOLD_LOAN_CORE.getTagType().equals(termItem.getHandleTagType())) {
                        stagePlan.setLendStatus(StageOrderStatus.SOLD.name());
                    }
                    if (AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(termItem.getProcessTagType())) {
                        stagePlan.setLendStatus(StageOrderStatus.WRITE_OFF.name());
                    }

                    stagePlanList.add(stagePlan);
                });
            }

            stageOrderWrapper.setStagePlanList(stagePlanList);

            // 兼容老核心planInfoList
            List<OrdersInfo.PlanInfo> loanPlanList = ConvertUtils.convertByMapper(stagePlanList, OrdersInfo.PlanInfo.class, modelMapper);
            stageOrderWrapper.setPlanInfoList(loanPlanList);

            stageOrderWrapperList.add(stageOrderWrapper);
        });

        return stageOrderWrapperList;
    }


    /**
     * 查询用户的所有合同信息
     *
     * @param uid
     * @return
     */
    @Override
    public List<ContractInfoFeign> listContract(String uid, List<String> productGroupList) {
        TNQContractReqFeign tnqContractReq = new TNQContractReqFeign();
        tnqContractReq.setUid(uid);
        tnqContractReq.setRange(ContractQueryRangeEnum.CONTRACT.getRange());
        tnqContractReq.setProductGroupCd(productGroupList);
        TNQContractRespFeign tnqContractResp = loanCoreClient.getOrderDetail(tnqContractReq);
        if (tnqContractResp == null || CollectionUtils.isEmpty(tnqContractResp.getContrList())) {
            return null;
        }
        return tnqContractResp.getContrList();
    }

    /**
     * 查询账单制信息
     *
     * @param billQueryReq bill
     * @return BillQueryResp resp
     */
    @Override
    public BillQueryResp listBill(BillQueryReq billQueryReq) {
        BillQueryResp billQueryResp = new BillQueryResp();

        List<ContractInfoFeign> contractInfoList = listContract(billQueryReq.getUid(), Lists.newArrayList(ProductGroupEnum.DCP_GROUP.name()));
        List<TNTStmtQueryRespFeign> tntStmtQueryRespList = null;
        if (CollectionUtils.isNotEmpty(contractInfoList)) {
            BillQueryReq.QueryBillCycleRage billCycleRage = billQueryReq.getQueryBillCycleRage();
            List<String> billCycleList = null;
            if (billCycleRage != null) {
                billCycleList = Lists.newArrayList();
                Date startDate = BillDateBo.parseBillCycle(billCycleRage.getStartBillCycle());
                Date endingDate = BillDateBo.parseBillCycle(billCycleRage.getEndingBillCycle());
                CjjClientPreconditions.isTrue(startDate.compareTo(endingDate) <= 0, "开始日期不在结束日期前", billCycleRage);
                while (startDate.compareTo(endingDate) <= 0) {
                    billCycleList.add(BillDateBo.billCycleDateFormat(startDate));
                    startDate = DateUtils.addMonths(startDate, 1);
                }
            }
            tntStmtQueryRespList = convert2TntStmtQueryResp(
                    contractInfoList.stream().map(ContractInfoFeign::getContrNo).collect(Collectors.toList()),
                    billCycleList);

            if (BooleanUtils.isTrue(billQueryReq.getExcludePayOff())) {
                tntStmtQueryRespList.stream().forEach(tntStmtQueryResp -> {
                    tntStmtQueryResp.setStmtList(tntStmtQueryResp.getStmtList().stream()
                            //下述代码始终返回 false,相当于没有 filter
                            //.filter(stmt -> !StmtStatusEnum.S.toString().equals(stmt.getStmtStatus()))
                            .collect(Collectors.toList()));
                });
                tntStmtQueryRespList = tntStmtQueryRespList.stream()
                        .filter(tntStmtQueryResp -> org.apache.commons.collections4.CollectionUtils
                                .isNotEmpty(tntStmtQueryResp.getStmtList()))
                        .collect(Collectors.toList());
            }
        }
        billQueryResp.setBills(convert2BillDetailBo(tntStmtQueryRespList));
        Integer payingAmt = new Integer(0);
        if (CollectionUtils.isNotEmpty(tntStmtQueryRespList)) {
            payingAmt = tntStmtQueryRespList.stream().mapToInt(TNTStmtQueryRespFeign::getPayingAmt).sum();
        }
        billQueryResp.setPayingAmount(payingAmt);
        return billQueryResp;
    }

    /**
     * 组合条件查询用户订单及分期信息
     *
     * @param uid
     * @param stageOrderNoList
     * @param stagePlanNoList
     * @param range
     * @param productGroupCd
     * @param businessTypeList
     * @param stageStatusList
     * @return
     */
    @Override
    public List<StageOrderWrapper> listStageOrderWrapper(String uid, List<String> stageOrderNoList,
                                                         List<String> stagePlanNoList, String range, List<String> productGroupCd,
                                                         List<BusinessTypeEnum> businessTypeList, List<StageOrderStatus> stageStatusList) {
        TNQContractReqFeign tnqContractReq =
                convert2TnqContractReq(uid, range, productGroupCd, stageOrderNoList, businessTypeList, stageStatusList);
        TNQContractRespFeign tnqContractResp = loanCoreClient.getOrderDetail(tnqContractReq);
        if (ObjectUtils.isEmpty(tnqContractResp) || CollectionUtils.isEmpty(tnqContractResp.getContrList())) {
            log.warn("订单不存在,uid={} ,订单号={}}", uid, JSONObject.toJSONString(stageOrderNoList));
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY,
                    ObjectUtils.defaultIfNull(tnqContractResp, new TNQContractRespFeign()).getRespDesc());
        }
        // 通过新核心的合同、订单、借据生成老核心的订单和分期信息
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        tnqContractResp.getContrList().stream().forEach(contractInfo -> {
            stageOrderWrapperList.addAll(convert2StageOrderWrappers(contractInfo, stagePlanNoList));
        });
        return stageOrderWrapperList;
    }

    private TNQContractReqFeign convert2TnqContractReq(String uid, String range, List<String> productGroupCd,
                                                       List<String> stageOrderNoList, List<BusinessTypeEnum> businessTypeList,
                                                       List<StageOrderStatus> stageStatusList) {
        TNQContractReqFeign tnqContractReq = new TNQContractReqFeign();
        tnqContractReq.setUid(uid);
        tnqContractReq.setRange(range);
        // tnqContractReq.setCusOrderNos(stageOrderNoList);
        tnqContractReq.setBillNos(stageOrderNoList);
        tnqContractReq.setProductGroupCd(productGroupCd);
        tnqContractReq.setBusinessTypes(ObjectUtils.isNotEmpty(businessTypeList)
                ? businessTypeList.stream().map(BusinessTypeEnum::name).collect(Collectors.toList()) : null);
        tnqContractReq.setStatuses(convert2LoanStatus(stageStatusList));
        return tnqContractReq;
    }

    /**
     * 新核心的借据对象转换为老核心的订单对象
     *
     * @param contractInfo    合同对象
     * @param stagePlanNoList 需要查询的分期列表
     * @return StageOrderInfo
     */
    private List<StageOrderWrapper> convert2StageOrderWrappers(ContractInfoFeign contractInfo,
                                                               List<String> stagePlanNoList) {
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        contractInfo.getLoanList().stream().forEach(loanInfoItem -> {
            StageOrderWrapper stageOrderWrapper = buildStageOrderWrapper(contractInfo, loanInfoItem);
            List<StageOrderWrapper.StagePlan> stagePlanList =
                    convert2StagePlans(contractInfo, stagePlanNoList, loanInfoItem);
            List<OrdersInfo.PlanInfo> loanPlanList = convert2PlanInfos(stagePlanList);
            stageOrderWrapper.setStagePlanList(stagePlanList);
            stageOrderWrapper.setPlanInfoList(loanPlanList);
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 start********************************/
            stageOrderWrapper.setSettleConfigs(loanInfoItem.getSettleConfigs());
            stageOrderWrapper.setCalculatorVersion(loanInfoItem.getCalculatorVersion());
            /****************wqw  apr新增透传参数 2020年09月17日11:14:11 end********************************/

            // 所有分期应返现金额
            stageOrderWrapper.setSchdRebateAmt(buildSchdRebateAmt4StageOrder(stagePlanList));
            // 所有分期未返现金额
            stageOrderWrapper.setSchdLeftRebateAmt(buildSchdLeftRebateAmt4StageOrder(stagePlanList));
            // 所有分期已返现金额
            stageOrderWrapper.setRebatedAmt(buildRebatedAmt4StageOrder(stagePlanList));

            stageOrderWrapperList.add(stageOrderWrapper);
        });
        return stageOrderWrapperList;
    }

    /**
     * 所有分期应返现金额相加和
     */
    public Integer buildSchdRebateAmt4StageOrder(List<StageOrderWrapper.StagePlan> stagePlanList) {
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return 0;
        }
        return stagePlanList.stream().mapToInt(StageOrderWrapper.StagePlan::getSchdRebateAmt).sum();
    }

    /**
     * 所有分期未返现金额相加和
     */
    public Integer buildSchdLeftRebateAmt4StageOrder(List<StageOrderWrapper.StagePlan> stagePlanList) {
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return 0;
        }
        return stagePlanList.stream().mapToInt(StageOrderWrapper.StagePlan::getSchdLeftRebateAmt).sum();
    }

    /**
     * 所有分期已返现金额相加和
     */
    public Integer buildRebatedAmt4StageOrder(List<StageOrderWrapper.StagePlan> stagePlanList) {
        if (CollectionUtils.isEmpty(stagePlanList)) {
            return 0;
        }
        return stagePlanList.stream().mapToInt(StageOrderWrapper.StagePlan::getRebatedAmt).sum();
    }


    /**
     * 新核心的分期对象转换为老核心的分期对象
     *
     * @param stagePlanNoList 分期号列表
     * @param loanInfoItem    分期对象
     * @return StagePlanWrapper
     */
    public List<StageOrderWrapper.StagePlan> convert2StagePlans(ContractInfoFeign contractInfo,
                                                                List<String> stagePlanNoList, LoanInfoItemFeign loanInfoItem) {
        List<StageOrderWrapper.StagePlan> stagePlanList =
                loanInfoItem.getTermList().stream().map(termItem -> convert2StagePlan(contractInfo, loanInfoItem, termItem)).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(stagePlanNoList)) {
            return stagePlanList.stream().filter(stagePlan -> stagePlanNoList.contains(stagePlan.getStagePlanNo()))
                    .collect(Collectors.toList());
        }
        return stagePlanList;
    }

    /**
     * 兼容需要，构建老核心的分期信息
     *
     * @param stagePlanList
     * @return
     **/
    private List<OrdersInfo.PlanInfo> convert2PlanInfos(List<StageOrderWrapper.StagePlan> stagePlanList) {
        return ConvertUtils.convertByMapper(stagePlanList, OrdersInfo.PlanInfo.class, modelMapper);
    }

    /**
     * 构建订单封装类订单信息
     *
     * @param contractInfo
     * @param loanInfoItem
     * @return
     */
    private StageOrderWrapper buildStageOrderWrapper(ContractInfoFeign contractInfo, LoanInfoItemFeign loanInfoItem) {
        String productName = convert2Product(loanInfoItem.getBusinessType(), loanInfoItem.getProductCd());
        return StageOrderWrapper.builder().contractNo(contractInfo.getContrNo()).uid(contractInfo.getUid())
                .stageOrderNo(loanInfoItem.getBillNo()).totalStage(loanInfoItem.getLoanTerm())
                .orderNo(loanInfoItem.getBillNo()).assetId(loanInfoItem.getAssetId())
                .channel(contractInfo.getChannel())
                .loanSubject(loanInfoItem.getCollaborativeEntity())
                .bank(ObjectUtils.isEmpty(loanInfoItem.getBank()) ? null : BankEnum.valueOf(loanInfoItem.getBank()))
                .businessType(ObjectUtils.isEmpty(loanInfoItem.getBusinessType()) ? null
                        : BusinessTypeEnum.valueOf(loanInfoItem.getBusinessType()))
                .product(ObjectUtils.isEmpty(productName) ? null : ProductEnum.valueOf(productName))
                .productCd(loanInfoItem.getProductCd())
                .orderExceedStatus(Optional.ofNullable(loanInfoItem.getExceedStatus()).orElse(ExceedStatus.M0.name()))
                .fundTag(loanInfoItem.getFundTag())
                .capitalIRR(loanInfoItem.getFundCostIntRate())
                .annualFeeRate(NumberUtils.multiply100(loanInfoItem.getInterestRate()))
                .originalAnnualFeeRate(new BigDecimalBuilder(loanInfoItem.getRiskIntRate()).multiply(100).valueof())
                .firstInterestDate(loanInfoItem.getWithdrawDate()).totalStage(loanInfoItem.getLoanTerm())
                .orderStatus(EnumConverter.loanCoreLoanStatus2orderStatus(loanInfoItem.getLoanStatus().name()))
                .principal(loanInfoItem.getLoanPrin() != null ? loanInfoItem.getLoanPrin() : null)
                .payOffDate(loanInfoItem.getPaidOutDate())
                .leftOrderAmount(loanInfoItem.getUnpaidAmt() != null ? loanInfoItem.getUnpaidAmt() : null)
                .compensateRefundedAmount(loanInfoItem.getTotCompensateRefund())
                .bothWarrantyFeeOrder(CollectionUtils.isNotEmpty(loanInfoItem.getSubComponentType()))
                .negotiateOrder(NegotiateStatus.S.name().equals(loanInfoItem.getNegotiateStatus()))
                .amcCode(loanInfoItem.getAmcCompany())
                .build();
    }

    /**
     * 新核心的分期对象转换为老核心的分期对象
     *
     * @param loanTermItem 分期信息
     * @return StageOrderInfo
     */
    public StageOrderWrapper.StagePlan convert2StagePlan(ContractInfoFeign contractInfo, LoanInfoItemFeign loanInfoItem,
                                                         LoanTermItemFeign loanTermItem) {
        StageOrderWrapper.StagePlan stagePlan = StageOrderWrapper.StagePlan.builder()
                .stagePlanNo(loanTermItem.getTermId()).billCycle(loanTermItem.getStmtNo())
                .stageNo(new Integer(ObjectUtils.defaultIfNull(loanTermItem.getTermNo(), "0")))
                .stageOrderNo(loanInfoItem.getBillNo())
                .billCycle(loanTermItem.getStmtNo()).contractNo(contractInfo.getContrNo())
                .repaymentDate(loanTermItem.getPmtDueDate()).repaidAt(loanTermItem.getPaidOutDate())
                .lendStatus(EnumConverter.termStatus2StagePlanStatus(loanTermItem.getTermStatus().name()))
                .firstInterestDate(loanInfoItem.getWithdrawDate())
                .stageOrderNo(loanInfoItem.getBillNo())
                .exceedStatus(Optional.ofNullable(loanTermItem.getExceedStatus()).orElse(ExceedStatus.M0.name()))
                .lastCalInterestDate(loanTermItem.getPmtDueDate())

                .amount(getTermAmt(loanTermItem))
                .principal(getBnpSchdAmt(BnpTypeEnum.PRINCIPAL, loanTermItem))
                .fee(getBnpSchdAmt(BnpTypeEnum.INTEREST, loanTermItem))
                .interest(getBnpSchdAmt(BnpTypeEnum.PENALTY, loanTermItem))
                .lateFee(getBnpSchdAmt(BnpTypeEnum.LATE_FEE, loanTermItem))
                .warrantyFee(getBnpSchdAmt(BnpTypeEnum.GUARANTEE_FEE, loanTermItem))
                .compoundInterest(getBnpSchdAmt(BnpTypeEnum.COMPOUND, loanTermItem))
                .prepaymentFee(getBnpSchdAmt(BnpTypeEnum.ADV_SETTLE_FEE, loanTermItem))
                .amcFee(getBnpSchdAmt(BnpTypeEnum.AMC_FEE, loanTermItem))

                .leftAmount(getTermLeftAmt(loanTermItem)).leftPrincipal(getBnpLeftAmt(BnpTypeEnum.PRINCIPAL, loanTermItem))
                .leftFee(getBnpLeftAmt(BnpTypeEnum.INTEREST, loanTermItem))
                .leftInterest(getBnpLeftAmt(BnpTypeEnum.PENALTY, loanTermItem))
                .leftLateFee(getBnpLeftAmt(BnpTypeEnum.LATE_FEE, loanTermItem))
                .leftWarrantyFee(getBnpLeftAmt(BnpTypeEnum.GUARANTEE_FEE, loanTermItem))
                .leftCompoundInterest(getBnpLeftAmt(BnpTypeEnum.COMPOUND, loanTermItem))
                .leftPrepaymentFee(getBnpLeftAmt(BnpTypeEnum.ADV_SETTLE_FEE, loanTermItem))
                .leftAmcFee(getBnpLeftAmt(BnpTypeEnum.AMC_FEE, loanTermItem))

                .handleTagType(loanTermItem.getHandleTagType()).handleTagTime(loanTermItem.getHandleTagTime())
                .handleTagContent(loanTermItem.getHandleTagContent()).processTagType(loanTermItem.getProcessTagType())
                .processTagTime(loanTermItem.getProcessTagTime()).processTagContent(loanTermItem.getProcessTagContent())

                .workOrderPrincipalDownAmount(getBnpAdjAmt(BnpTypeEnum.PRINCIPAL, loanTermItem))
                .workOrderFeeDownAmount(getBnpAdjAmt(BnpTypeEnum.INTEREST, loanTermItem))
                .workOrderInterestDownAmount(getBnpAdjAmt(BnpTypeEnum.PENALTY, loanTermItem))
                .workOrderLateFeeDownAmount(getBnpAdjAmt(BnpTypeEnum.LATE_FEE, loanTermItem))
                .workOrderWarrantyFeeDownAmount(getBnpAdjAmt(BnpTypeEnum.GUARANTEE_FEE, loanTermItem))
                .workOrderEarlySettleFeeDownAmount(getBnpAdjAmt(BnpTypeEnum.ADV_SETTLE_FEE, loanTermItem))
                .workOrderAmcFeeDownAmount(getBnpAdjAmt(BnpTypeEnum.AMC_FEE, loanTermItem))
//                .aheadRepayDayFeeDownAmount(getBnpAdjAmt(BnpTypeEnum.INTEREST, loanTermItem))
//                .aheadRepayDayWarrantyFeeDownAmount(getBnpAdjAmt(BnpTypeEnum.GUARANTEE_FEE, loanTermItem))

                .schdRebateAmt(ObjectUtils.defaultIfNull(loanTermItem.getSchdTotRebateAmt(), 0))
                .schdLeftRebateAmt(ObjectUtils.defaultIfNull(loanTermItem.getLeftRebateAmt(), 0))
                .rebatedAmt(ObjectUtils.defaultIfNull(loanTermItem.getRebatedAmt(), 0))
                .build();

        // 核销和出让状态根据标签映射
        if (AssetTagEnum.SOLD_LOAN_CORE.getTagType().equals(loanTermItem.getHandleTagType())) {
            stagePlan.setLendStatus(StageOrderStatus.SOLD.name());
        }
        if (AssetTagEnum.PRE_SOLD_LOAN_CORE.getTagType().equals(loanTermItem.getProcessTagType())) {
            stagePlan.setLendStatus(StageOrderStatus.WRITE_OFF.name());
        }
        return stagePlan;
    }

    /**
     * loancore productCd转换loan product
     *
     * @param productCd
     * @param businessType
     * @return
     */
    public String convert2Product(String businessType, String productCd) {
        if (StringUtils.isEmpty(productCd)) {
            return null;
        }
        BusinessTypeEnum businessTypeEnum = Arrays.stream(BusinessTypeEnum.values())
                .filter(item -> item.name().equals(businessType)).findFirst().orElse(null);
        ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(businessTypeEnum);
        if (productGroupMapping != null && CollectionUtils.isNotEmpty(productGroupMapping.getProductMappings())) {
            ProductMapping mapping = productGroupMapping.getProductMappings().stream()
                    .filter(productMapping -> productMapping.getProductCd().equals(productCd)).findFirst().orElse(null);
            return mapping != null ? mapping.getProduct() : null;
        }
        return null;
    }

    /**
     * 新核心的订单状态转换为函数
     *
     * @param stageStatusList
     * @return
     */
    public List<LoanStatus> convert2LoanStatus(List<StageOrderStatus> stageStatusList) {
        if (ObjectUtils.isEmpty(stageStatusList)) {
            return null;
        }
        List<String> loanStatusList = EnumConverter.orderStatus2LoanCoreLoanStatus(
                stageStatusList.stream().map(StageOrderStatus::name).collect(Collectors.toList()));
        return loanStatusList.stream().map(item -> LoanStatus.valueOf(item)).collect(Collectors.toList());
    }

    /**
     * 处理客户风险定价和资金方靠档利率 当费率小于1时乘以100
     *
     * @param feeRate
     * @return
     */
    private BigDecimal handlerFeeRate(BigDecimal feeRate) {
        if (feeRate != null && feeRate.compareTo(new BigDecimal(1)) < 0) {
            return feeRate.multiply(new BigDecimal(100));
        }
        return feeRate;
    }


    /**
     * 获取分期应还金额：（原始）应还金额=已还金额+（当前）剩余应还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpSchdAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return getBnpPaidAmt(bnpType, loanTermItem) + getBnpLeftAmt(bnpType, loanTermItem);
    }

    /**
     * 获取分期已还金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpPaidAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getPaidAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期减免金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpWavAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getWavAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期剩余待还余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpLeftAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getUnpaidAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期退货余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpRefundAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getRefundAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期调整余额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpAdjAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getAdjAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期剩余余额
     *
     * @return Integer
     */
    private Integer getTermLeftAmt(LoanTermItemFeign loanTermItem) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpLeftAmt(bnpTypeEnum, loanTermItem)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0
                : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期总余额
     *
     * @return Integer
     */
    private Integer getTermAmt(LoanTermItemFeign loanTermItem) {
        List<Integer> leftAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdAmt(bnpTypeEnum, loanTermItem)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(leftAmt) ? 0
                : leftAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 分期所有余额成分应返现金额（各种 bnpType(余额成分) 对应的 schdTotRebateAmt(应返现金额) 相加和）
     *
     * @return Integer
     */
    private Integer getSumSchdTotRebateAmt(LoanTermItemFeign loanTermItem) {
        List<Integer> sumSchdTotRebateAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpSchdTotRebateAmt(bnpTypeEnum, loanTermItem)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(sumSchdTotRebateAmt) ? 0
                : sumSchdTotRebateAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 分期所有余额成分未返现金额（各种 bnpType 对应的 leftRebateAmt(未返现金额) 相加和）
     *
     * @return Integer
     */
    private Integer getSumLeftRebateAmt(LoanTermItemFeign loanTermItem) {
        List<Integer> sumLeftRebateAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpLeftRebateAmt(bnpTypeEnum, loanTermItem)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(sumLeftRebateAmt) ? 0
                : sumLeftRebateAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 分期所有余额成分已返现金额（各种 bnpType 对应的 rebatedAmt(已返现金额) 相加和）
     *
     * @return Integer
     */
    private Integer getSumRebatedAmt(LoanTermItemFeign loanTermItem) {
        List<Integer> sumRebatedAmt = Arrays.stream(BnpTypeEnum.values()).map(bnpTypeEnum -> getBnpRebatedAmt(bnpTypeEnum, loanTermItem)).collect(Collectors.toList());
        return CollectionUtils.isEmpty(sumRebatedAmt) ? 0
                : sumRebatedAmt.stream().mapToInt(amt -> Optional.ofNullable(amt).orElse(0)).sum();
    }

    /**
     * 获取分期应返现金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpSchdTotRebateAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getSchdTotRebateAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期未返现金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpLeftRebateAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getLeftRebateAmt)
                .orElse(new Integer(0));
    }

    /**
     * 获取分期未返现金额
     *
     * @param bnpType 余额成分类型
     * @return Integer
     */
    private Integer getBnpRebatedAmt(BnpTypeEnum bnpType, LoanTermItemFeign loanTermItem) {
        return Optional.ofNullable(getBnp(bnpType.toString(), loanTermItem)).map(LoanBnpItemFeign::getRebatedAmt)
                .orElse(new Integer(0));
    }


    /**
     * 根据余额成分类型获取成分对象
     *
     * @param bnpType 余额成分类型
     * @param term    期供
     * @return Bnp
     */
    private LoanBnpItemFeign getBnp(String bnpType, LoanTermItemFeign term) {
        List<LoanBnpItemFeign> bnpList = Optional.ofNullable(term).map(LoanTermItemFeign::getBnpList).orElse(null);
        return CollectionUtils.isEmpty(bnpList) ? null
                : bnpList.stream().filter(bnp -> bnp.getBnpType().equals(bnpType)).findFirst().orElse(null);
    }

    /**
     * loan product转换loancore productcd
     *
     * @param products
     * @return
     */
    private List<String> transferProductCd(List<String> products) {
        if (CollectionUtils.isNotEmpty(products)) {
            return products.stream().map(product -> {
                try {
                    return productMappingService.mapByProduct(product).getProductCd();
                } catch (CjjServerException e) {
                    log.warn("product {} cant find mapping", product);
                    return null;
                }
            }).distinct().collect(Collectors.toList());
        }
        return null;
    }

    /**
     * loancore productCd转换loan product
     *
     * @param productCd
     * @return
     */
    private String transferProduct(String businessType, String productCd) {
        try {
            if (StringUtils.isNotBlank(productCd)) {
                BusinessTypeEnum businessTypeEnum = EnumConverter.valueOfBusinessType(businessType);
                if (businessTypeEnum != null) {
                    ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(businessTypeEnum);
                    if (productGroupMapping != null
                            && CollectionUtils.isNotEmpty(productGroupMapping.getProductMappings())) {
                        ProductMapping mapping = productGroupMapping.getProductMappings().stream()
                                .filter(productMapping -> productMapping.getProductCd().equals(productCd)).findFirst()
                                .orElse(null);
                        return mapping != null ? mapping.getProduct() : null;
                    }
                }
            }
        } catch (CjjServerException e) {
            log.warn("productSubCd {} cant find mapping", productCd);
        }
        return null;
    }

    /**
     * loancore productCd转换loan productId
     *
     * @param productCd
     * @return
     */
    private String transferProductId(String businessType, String productCd) {
        try {
            if (StringUtils.isNotBlank(productCd)) {
                BusinessTypeEnum businessTypeEnum = EnumConverter.valueOfBusinessType(businessType);
                if (businessTypeEnum != null) {
                    ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(businessTypeEnum);
                    if (productGroupMapping != null
                            && CollectionUtils.isNotEmpty(productGroupMapping.getProductMappings())) {
                        ProductMapping mapping = productGroupMapping.getProductMappings().stream()
                                .filter(productMapping -> productMapping.getProductCd().equals(productCd)).findFirst()
                                .orElse(null);
                        return mapping != null ? mapping.getProductId() : null;
                    }
                }
            }
        } catch (CjjServerException e) {
            log.warn("productSubCd {} cant find mapping", productCd);
        }
        return null;
    }

    /**
     * 获取映射groupId
     *
     * @param productCd
     * @param loanTerm
     * @return
     */
    private Integer mapGroupId(String businessType, String productCd, String loanTerm) {
        try {
            BusinessTypeEnum businessTypeEnum = EnumConverter.valueOfBusinessType(businessType);
            if (businessTypeEnum != null) {
                ProductGroupMapping productGroupMapping = productMappingService.mapProductGroup(businessTypeEnum);
                if (productGroupMapping != null
                        && CollectionUtils.isNotEmpty(productGroupMapping.getProductMappings())) {
                    ProductMapping mapping = productGroupMapping.getProductMappings().stream()
                            .filter(productMapping -> productMapping.getProductCd().equals(productCd)).findFirst()
                            .orElse(null);
                    if (mapping != null) {
                        ProductSubMapping productSubMapping =
                                productMappingService.mapByStage(mapping, Integer.valueOf(loanTerm));
                        String groupId = productSubMapping.getGroupId();
                        return StringUtils.isNotBlank(groupId) ? Integer.valueOf(groupId) : null;
                    }
                }
            }
        } catch (CjjServerException e) {
            log.warn("productCd {} and stage {} cant find mapping", productCd, loanTerm);
        }
        return null;
    }

    private List<TNTStmtQueryRespFeign> convert2TntStmtQueryResp(List<String> contrNoList, List<String> stmtNoList) {
        List<TNTStmtQueryRespFeign> tntStmtQueryRespList = com.google.common.collect.Lists.newArrayList();
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(contrNoList)) {
            return null;
        }
        for (String contrNo : contrNoList) {
            TNTStmtQueryReqFeign tntStmtQueryReq = new TNTStmtQueryReqFeign();
            tntStmtQueryReq.setContrNo(contrNo);
            tntStmtQueryReq.setStmtNoList(stmtNoList);
            tntStmtQueryReq.setContrNo(contrNo);
            tntStmtQueryReq.setStmtNoList(stmtNoList);
            TNTStmtQueryRespFeign stmtQueryResp = loanCoreClient.getBills(tntStmtQueryReq);
            if (stmtQueryResp == null
                    || org.apache.commons.collections4.CollectionUtils.isEmpty(stmtQueryResp.getStmtList())) {
                continue;
            }
            // 兼容支付中订单金额
            List<String> orderNos = stmtQueryResp.getStmtList().stream().map(StmtListFeign::getTermList)
                    .flatMap(Collection::stream).map(TermListFeign::getBillNo).collect(Collectors.toList());
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(orderNos)) {
                TNQOrderReqFeign tnqOrderReq = new TNQOrderReqFeign();
                tnqOrderReq.setBillNoList(orderNos);
                tnqOrderReq.setOrderStatus(com.google.common.collect.Lists.newArrayList(OrderStatus.J));
                // tnqOrderReq.setOrderType(LoanCoreOrderTypeEnum.getAllThirdPayingType());
                TNQOrderRespFeign tnqOrderResp = loanCoreClient.getOrders(tnqOrderReq);
                if (tnqOrderResp != null
                        && org.apache.commons.collections4.CollectionUtils.isNotEmpty(tnqOrderResp.getOrderList())) {
                    List<LoanOrderItemFeign> orderList = tnqOrderResp.getOrderList();
                    List<LoanOrderItemFeign> orders = com.google.common.collect.Lists.newArrayList();
                    Map<String, List<LoanOrderItemFeign>> orderListGroup =
                            orderList.stream().filter(order -> StringUtils.isNotBlank(order.getOrigOrderId()))
                                    .collect(Collectors.groupingBy(LoanOrderItemFeign::getOrigOrderId));
                    orderListGroup.forEach((origOrderId, orderLists) -> {
                        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(orderLists)) {
                            orders.add(orderLists.get(0));
                        }
                    });
                    int payingAmt = orders.stream()
                            .mapToInt(order -> Optional.ofNullable(order.getOrderAmt()).map(Integer::intValue).orElse(0))
                            .sum();
                    stmtQueryResp.setPayingAmt(payingAmt);
                }
            }
            // 获取对应合同的账单详情
            tntStmtQueryRespList.add(stmtQueryResp);
        }
        return tntStmtQueryRespList;
    }

    private List<BillDetailBo> convert2BillDetailBo(List<TNTStmtQueryRespFeign> tntStmtQueryRespList) {
        if (org.apache.commons.collections4.CollectionUtils.isEmpty(tntStmtQueryRespList)) {
            return ImmutableList.of();
        }
        List<BillDetailBo> result = Lists.newArrayList();
        for (TNTStmtQueryRespFeign tntStmtQueryResp : tntStmtQueryRespList) {
            if (tntStmtQueryResp == null
                    || org.apache.commons.collections4.CollectionUtils.isEmpty(tntStmtQueryResp.getStmtList())) {
                continue;
            }
            result.addAll(tntStmtQueryResp.getStmtList().stream().map(stmt -> convert2BillDetailBo(stmt))
                    .collect(Collectors.toList()));
        }
        return result;
    }

    private static BillDetailBo convert2BillDetailBo(StmtListFeign stmt) {
        BillDetailBo billDetailBo = new BillDetailBo();
        billDetailBo.setRefundAmount(stmt.getStmtReturn() == null ? 0 : stmt.getStmtReturn().intValue());
        billDetailBo.setPrincipal(stmt.getStmtSchdPrin() == null ? 0 : stmt.getStmtSchdPrin().intValue());
        billDetailBo.setRepaidPrincipal(stmt.getStmtPaidPrin() == null ? 0 : stmt.getStmtPaidPrin().intValue());
        billDetailBo.setLeftPrincipal(stmt.getStmtLeftPrin() == null ? 0 : stmt.getStmtLeftPrin().intValue());
        billDetailBo.setFee(stmt.getStmtSchdInt() == null ? 0 : stmt.getStmtSchdInt().intValue());
        billDetailBo.setRepaidFee(stmt.getStmtPaidInt() == null ? 0 : stmt.getStmtPaidInt().intValue());
        billDetailBo.setLeftFee(stmt.getStmtLeftInt() == null ? 0 : stmt.getStmtLeftInt().intValue());
        billDetailBo.setInterest(stmt.getStmtSchdPen() == null ? 0 : stmt.getStmtSchdPen().intValue());
        billDetailBo.setRepaidInterest(stmt.getStmtPaidPen() == null ? 0 : stmt.getStmtPaidPen().intValue());
        billDetailBo.setLeftInterest(stmt.getStmtLeftPen() == null ? 0 : stmt.getStmtLeftPen().intValue());
        billDetailBo.setLateFee(stmt.getStmtSchdLateFee() == null ? 0 : stmt.getStmtSchdLateFee().intValue());
        billDetailBo.setRepaidLateFee(stmt.getStmtPaidLateFee() == null ? 0 : stmt.getStmtPaidLateFee().intValue());
        billDetailBo.setLeftLateFee(stmt.getStmtLeftLateFee() == null ? 0 : stmt.getStmtLeftLateFee().intValue());
        billDetailBo.setStatus(StmtStatusEnum.valueOf(stmt.getStmtStatus().name()).getBillStatus());
        billDetailBo.setPlanNos(stmt.getTermList().stream().map(TermListFeign::getTermId).collect(Collectors.toList()));
        billDetailBo.setBillCycleStartDate(DateUtil.addMonths(stmt.getStmtDate(), -1));
        billDetailBo.setOutAccountDate(stmt.getStmtDate());
        billDetailBo.setRepayDate(stmt.getPmtDueDate());
        billDetailBo.setBillCycle(stmt.getStmtNo());
        billDetailBo.setAmount(stmt.getStmtSchdAmt() == null ? 0 : stmt.getStmtSchdAmt().intValue());
        billDetailBo.setRepaidAmount(stmt.getStmtPaidAmt() == null ? 0 : stmt.getStmtPaidAmt().intValue());
        billDetailBo.setLeftAmount(stmt.getStmtLeftAmt() == null ? 0 : stmt.getStmtLeftAmt().intValue());
        return billDetailBo;
    }


    @Override
    public List<StagePlanRepayComponent> queryIncomeDetailsByRepayApplyNo(String repayApplyNo, AtomicInteger earlySettleAmtTotal) {
        TNQOrderReqFeign tnqOrderReq = new TNQOrderReqFeign();
        tnqOrderReq.setExTxnSeq(repayApplyNo);
        TNQOrderRespFeign tnqOrderResp = loanCoreClient.getOrders(tnqOrderReq);
        if (tnqOrderResp == null || CollectionUtils.isEmpty(tnqOrderResp.getOrderList())) {
            return null;
        }
        if (earlySettleAmtTotal != null) {
            earlySettleAmtTotal.addAndGet(ObjectUtils.defaultIfNull(tnqOrderResp.getEarlySettleAmt(), 0));
        }
        List<LoanOrderItemFeign> orderList = tnqOrderResp.getOrderList();
        List<StagePlanRepayComponent> stagePlanRepayComponentList = Lists.newArrayList();
        orderList.forEach(orderItem -> {
            if (StringUtils.isNotBlank(orderItem.getRepayInfo())) {
                IncomeOrderTrialFeign incomeOrderDetail = JSON.parseObject(orderItem.getRepayInfo(), IncomeOrderTrialFeign.class);
                if (incomeOrderDetail != null && CollectionUtils.isNotEmpty(incomeOrderDetail.getIncomePlanTrialList())) {
                    incomeOrderDetail.getIncomePlanTrialList().forEach(incomePlanDetail -> {
                        if (MapUtils.isNotEmpty(incomePlanDetail.getAdjustAmountInfoMap())) {
                            StagePlanRepayComponent stagePlanRepayComponent = new StagePlanRepayComponent();
                            stagePlanRepayComponent.setDeductBillNo(orderItem.getExBizOrderId());
                            stagePlanRepayComponent.setStageOrderNo(incomeOrderDetail.getBillNo());
                            stagePlanRepayComponent.setStagePlanNo(incomePlanDetail.getTermId());
                            stagePlanRepayComponent.setStageNo(StringUtils.isNotBlank(incomePlanDetail.getTermNo()) ? Integer.valueOf(incomePlanDetail.getTermNo()) : null);
                            stagePlanRepayComponent.setBillNo(incomePlanDetail.getStmtNo());
                            stagePlanRepayComponent.setRepayComponentInfoList(mergeRepayComponentInfo(incomePlanDetail.getAdjustAmountInfoMap()));
                            stagePlanRepayComponent.setRepaySubComponentInfoList(mergeRepaySubComponentInfo(incomePlanDetail.getSubAdjustAmountInfoMap()));
                            stagePlanRepayComponent.setAdjustAmountInfoMap(incomePlanDetail.getAdjustAmountInfoMap());

                            stagePlanRepayComponentList.add(stagePlanRepayComponent);
                        }
                    });
                }
            }
        });
        return stagePlanRepayComponentList;
    }

    private List<RepaySubComponentInfo> mergeRepaySubComponentInfo(Map<String, AdjustAmountInfoBoFeign> subAdjustAmountInfoMap) {
        if(MapUtils.isEmpty(subAdjustAmountInfoMap)){
            return Lists.newArrayList();
        }
        List<RepaySubComponentInfo> componentInfoList = Lists.newArrayList();
        subAdjustAmountInfoMap.forEach((kComponent, vAmountInfo) -> {
            componentInfoList.add(RepaySubComponentInfo.builder()
                    .componentsEnum(SubComponentsEnum.valueOf(kComponent))
                    .repayAmount(ObjectUtils.defaultIfNull(vAmountInfo.getRepayValue(), BigDecimal.ZERO).intValue())
                    .build());
        });
        return componentInfoList;
    }

    private List<RepayComponentInfo> mergeRepayComponentInfo(Map<String, AdjustAmountInfoBoFeign> adjustAmountInfoMap) {
        List<RepayComponentInfo> componentInfoList = Lists.newArrayList();
        adjustAmountInfoMap.forEach((kComponent, vAmountInfo) -> {
            RepayComponentInfo componentInfo = new RepayComponentInfo();
            componentInfo.setComponentsEnum(ComponentsEnum.valueOf(kComponent));
            componentInfo.setRepayAmount(ObjectUtils.defaultIfNull(vAmountInfo.getRepayValue(), BigDecimal.ZERO).intValue());
            componentInfo.setChangeAmount(ObjectUtils.defaultIfNull(vAmountInfo.getChangeValue(), BigDecimal.ZERO).intValue());
            componentInfoList.add(componentInfo);
        });
        return componentInfoList.stream().filter(item -> ComponentsEnum.AMOUNT != item.getComponentsEnum()).collect(Collectors.toList());
    }

    @Override
    public List<LoanOrderItemFeign> findRepayDetail(String repayApplyNo) {
        TNQOrderReqFeign tnqOrderReq = new TNQOrderReqFeign();
        tnqOrderReq.setExTxnSeq(repayApplyNo);
        TNQOrderRespFeign tnqOrderResp = loanCoreClient.getOrders(tnqOrderReq);
        if (tnqOrderResp == null || CollectionUtils.isEmpty(tnqOrderResp.getOrderList())) {
            return Lists.newArrayList();
        }
        List<LoanOrderItemFeign> orderItemFeignList = tnqOrderResp.getOrderList().stream().filter(item -> StringUtils.isNotBlank(item.getExBizOrderId())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(orderItemFeignList)) {
            return Lists.newArrayList();
        }
        return tnqOrderResp.getOrderList();
    }

    @Override
    public List<LoanOrderItemFeign> findRepayDetailByBillNoList(List<String> billNoList) {
        if (CollectionUtils.isEmpty(billNoList)) {
            return Lists.newArrayList();
        }
        TNQOrderReqFeign tnqOrderReq = new TNQOrderReqFeign();
        tnqOrderReq.setBillNoList(billNoList);
        tnqOrderReq.setOrderStatus(Lists.newArrayList(OrderStatus.S));
        List<OrderType> repayOrderTypes = Arrays.stream(OrderType.values())
                .filter(OrderType::isRepay)
                .collect(Collectors.toList());
        tnqOrderReq.setOrderType(repayOrderTypes);
        TNQOrderRespFeign tnqOrderResp = loanCoreClient.getOrders(tnqOrderReq);
        if (tnqOrderResp == null || CollectionUtils.isEmpty(tnqOrderResp.getOrderList())) {
            return Lists.newArrayList();
        }
        return tnqOrderResp.getOrderList().stream()
                .filter(item -> StringUtils.isNotBlank(item.getExBizOrderId()))
                .collect(Collectors.toList());
    }

    /**
     * 查询订单借款时快照数据
     * @param uid
     * @param stageOrderNoList
     * @param stagePlanNoList
     * @return
     */
    @Override
    public List<StageOrderLendSnapshotWrapper> listStageOrderLendSnapshotWrapper(String uid, List<String> stageOrderNoList,List<String> stagePlanNoList) {
        TnqLoanSnapshotReqFeign req = new TnqLoanSnapshotReqFeign();
        req.setUid(uid);
        req.setBillNos(stageOrderNoList);
        req.setSnapshotType("WITHDRAW");
        TnqLoanSnapshotRespFeign tnqLoanSnapshotRespFeign = loanCoreClient.queryLoanSnapshot(req);
        if (tnqLoanSnapshotRespFeign == null || !"TQLS_000".equals(tnqLoanSnapshotRespFeign.getRespCode()) || CollectionUtils.isEmpty(tnqLoanSnapshotRespFeign.getLoanSnapshotItems())) {
            log.warn("获取订单借款时信息异常,uid={},订单号={},返回:{}}", uid, JSONObject.toJSONString(stageOrderNoList),tnqLoanSnapshotRespFeign == null ? null : tnqLoanSnapshotRespFeign.getRespDesc());
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY,
                    ObjectUtils.defaultIfNull(tnqLoanSnapshotRespFeign, new TnqLoanSnapshotRespFeign()).getRespDesc());
        }
        // 通过新核心的合同、订单、借据生成老核心的订单和分期信息
        List<StageOrderLendSnapshotWrapper> stageOrderLendSnapshotWrapperList = Lists.newArrayList();
        tnqLoanSnapshotRespFeign.getLoanSnapshotItems().forEach(loanSnapshotItem -> {
            stageOrderLendSnapshotWrapperList.add(StageOrderLendSnapshotWrapper.builder()
                            .orderNo(loanSnapshotItem.getBillNo())
                            .stagePlanLendSnapshotWrapperList(buildStagePlanInfo(loanSnapshotItem.getTermSnapshots(),stagePlanNoList))
                            .build());
        });
        return stageOrderLendSnapshotWrapperList;
    }


    /**
     * 与listRepayStageOrderWrapper方法相比，只是多个是否可还款的参数，传"Y"时表示只查询可进行还款的订单信息
     * @param canRepay
     * @return
     */
    @Override
    public List<StageOrderWrapper> listRepayStageOrderWrapper(String uid, List<String> stageOrderNoList,
                                                              List<String> stagePlanNoList, String range, List<String> productGroupCd,
                                                              List<BusinessTypeEnum> businessTypeList, List<StageOrderStatus> stageStatusList,String canRepay) {
        TNQContractReqFeign tnqContractReq =
                convert2TnqContractReq(uid, range, productGroupCd, stageOrderNoList, businessTypeList, stageStatusList);
        tnqContractReq.setCanRepay(canRepay);
        TNQContractRespFeign tnqContractResp = loanCoreClient.getOrderDetail(tnqContractReq);
        if (ObjectUtils.isEmpty(tnqContractResp) || CollectionUtils.isEmpty(tnqContractResp.getContrList())) {
            log.warn("订单不存在,uid={} ,订单号={}}", uid, JSONObject.toJSONString(stageOrderNoList));
            throw REExceptionUtils.newClientException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY,
                    ObjectUtils.defaultIfNull(tnqContractResp, new TNQContractRespFeign()).getRespDesc());
        }
        // 通过新核心的合同、订单、借据生成老核心的订单和分期信息
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        tnqContractResp.getContrList().stream().forEach(contractInfo -> {
            stageOrderWrapperList.addAll(convert2StageOrderWrappers(contractInfo, stagePlanNoList));
        });
        return stageOrderWrapperList;
    }


    private List<StagePlanLendSnapshotWrapper> buildStagePlanInfo(List<LoanTermNewItemFeignV2> termSnapshotList, List<String> stagePlanNoList) {
        List<StagePlanLendSnapshotWrapper> stagePlanLendSnapshotWrapperList = Lists.newLinkedList();
        termSnapshotList.forEach(item -> {
            if(stagePlanNoList.contains(item.getTermId())){
                stagePlanLendSnapshotWrapperList.add(StagePlanLendSnapshotWrapper.builder()
                    .stagePlanNo(item.getTermId())
                    .stageNo(new Integer(ObjectUtils.defaultIfNull(item.getTermNo(), "0")))
                    .billCycle(item.getStmtNo())
                    .repaymentDate(item.getPmtDueDate())
                    .schdAmt(item.getSchdAmt())
                    .paidAmt(item.getPaidAmt())
                    .overDueAmt(item.getOverDueAmt())
                    .overDueDays(item.getOverDueDays())
                    .wavAmt(item.getWavAmt())
                    .coupInt(item.getCoupInt())
                    .coupGuarFee(item.getCoupGuarFee())
                    .ageCd(item.getAgeCd())
                    .processTagType(item.getProcessTagType())
                    .processSoldTo(item.getProcessSoldTo())
                    .processTagContent(item.getProcessTagContent())
                    .handleTagType(item.getHandleTagType())
                    .handleTagTime(item.getHandleTagTime())
                    .handleSoldTo(item.getHandleSoldTo())
                    .handleTagContent(item.getHandleTagContent())
                    .paidOutDate(item.getPaidOutDate())
                    .paidOutTime(item.getPaidOutTime())
                    .lendStatus(EnumConverter.termStatus2StagePlanStatus(item.getTermStatus().name()))
                    .exceedStatus(Optional.ofNullable(item.getExceedStatus()).orElse(ExceedStatus.M0.name()))
                    .overDueDays(item.getOverDueDays())
                    .schdTotRebateAmt(item.getSchdTotRebateAmt())
                    .leftRebateAmt(item.getLeftRebateAmt())
                    .rebatedAmt(item.getRebatedAmt())
                    .stagePlanComponentInfoList(buildComponentInfoList(item.getBnpList()))
                .build());
            }
        });
        return stagePlanLendSnapshotWrapperList;
    }

    private List<StagePlanLendSnapshotWrapper.StagePlanComponentInfo> buildComponentInfoList(List<LoanBnpNewItemFeignV2> bnpList) {
        List<StagePlanLendSnapshotWrapper.StagePlanComponentInfo> stagePlanComponentInfoList = Lists.newArrayList();
        bnpList.forEach(item -> {
            stagePlanComponentInfoList.add(StagePlanLendSnapshotWrapper.StagePlanComponentInfo.builder()
                    .bnpType(item.getBnpType())
                    .bnpName(item.getBnpName())
                    .overDueAmt(item.getOverDueAmt())
                    .schdAmt(item.getSchdAmt())
                    .schdTotAmt(item.getSchdTotAmt())
                    .refundAmt(item.getRefundAmt())
                    .paidAmt(item.getPaidAmt())
                    .unpaidAmt(item.getUnpaidAmt())
                    .adjAmt(item.getAdjAmt())
                    .couponAmt(item.getCouponAmt())
                    .wavAmt(item.getWavAmt())
                    .schdTotRebateAmt(item.getSchdTotRebateAmt())
                    .leftRebateAmt(item.getLeftRebateAmt())
                    .rebatedAmt(item.getRebatedAmt())
                    .origSchdAmt(item.getOrigSchdAmt())
            .build());
        });
        return stagePlanComponentInfoList;
    }
}
