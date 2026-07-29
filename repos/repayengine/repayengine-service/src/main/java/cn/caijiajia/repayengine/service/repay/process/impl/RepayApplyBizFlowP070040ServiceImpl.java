package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feignclient.LoanRepayFeignClient;
import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.feignclient.bo.ProductGroupMapping;
import cn.caijiajia.productconfig.feignclient.service.ProductMappingService;
import cn.caijiajia.repayengine.client.feign.LoanClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.constant.FunSwitchCode;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.StagePlanBO;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.dto.TRepaymentPayItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.event.IEventService;
import cn.caijiajia.repayengine.service.impl.event.handler.IncomeNotifyHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.impl.repaymentbill.RepaymentBillServiceImpl;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @desc：TODO
 * @date：2019-08-02 15:35
 * @author：lujie
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP070040ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);
    private static final String KEY_NTHREAD = "nThread";
    private static final int MAX_WAIT_TASK_COUNT = 500;
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private LoanRepayFeignClient loanRepayFeignClient;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private LoanClient loanClient;
    @Autowired(required = false)
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;
    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private RepaymentBillServiceImpl repaymentBillService;
    @Autowired
    private RepayEngineFunctions functions;
    @Autowired
    private IEventService eventService;
    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private ProductMappingService productMappingService;

    @Autowired
    private LoanCoreQueryService loanCoreQueryService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P070040;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            notifyFund(repayContext.getBo().getStagePlanItemList(), repayContext.getBo().getRepayApplyNo(), repayContext.getSubBizSerial());
        } catch (Exception e) {
            RE_LOG.warn(e, "入账结果推送资方「P070040」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    /**
     * 通知资方 需要关注微信支付、多订单打包还款时assetBank是SELF的场景
     */
    private void notifyFund(List<StagePlanItem> stagePlanItemList, String repayApplyNo, String repaymentBillNo) {
        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyNo, false);
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyNo);
        DeductBill deductBill = null;
        if (ObjectUtils.isNotEmpty(repaymentBillNo)) {
            //只选择本次还款单对应的扣款单进行处理
            deductBillList = deductBillList.stream().filter(deductBillItem -> deductBillItem.getRepaymentBillNo().equals(repaymentBillNo)).collect(Collectors.toList());
            deductBill = deductBillList.stream().findAny().get();
        } else {
            deductBill = deductBillList.get(0);
        }

        //通知福琪华夏资方
        if (repayApply.getRepayStatus().isFinished() && BankEnum.FUQIHXB.equals(deductBill.getAssetBank())) {
            // 这个地方用所有的扣款单，按照老逻辑
            sendThreePartySplitAccountDate(deductBillList, repayApply);
        }

        //通知粤财信托
        if (repayApply.getRepayStatus().isFinished() && configFunctions.isSwitchOn(FunSwitchCode.YUECAI_INCOME_NOTIFY)) {
            if (BankEnum.YUECAI.equals(deductBill.getAssetBank()) || includeYueCai(stagePlanItemList)) {
                incomeNotifyForYueCai(deductBillList, repayApply);
            }
        }
        //通知其他资方
        incomeNotifyCommon(stagePlanItemList, repayApply, deductBillList);
    }

    /**
     * 通知资方的通用逻辑
     *
     * @param stagePlanItemList
     * @param repayApply
     * @param deductBillList
     */
    private void incomeNotifyCommon(List<StagePlanItem> stagePlanItemList, RepayApply repayApply, List<DeductBill> deductBillList) {
        //判断所有资方的通知开关是否打开
        if (stagePlanItemList.stream().noneMatch(component -> configFunctions.incomeNotify(component.getAssetBank(), component.getAssetId()))) {
            return;
        }
        //判断全部扣款单是否都是终态
        if (deductBillList.stream().noneMatch(component -> component.getDeductStatus().isReconFinished())) {
            return;
        }
        //根据uid、资方、余额成分、业务类型等条件查询订单合同详情
        List<StageOrderWrapper> stageOrderWrapperList = fetchStageOrderWrapperList(repayApply.getUid(), stagePlanItemList);
        //对合同的期供按分期号分组
        Map<String, StageOrderWrapper.StagePlan> stagePlanMap = stageOrderWrapperList.stream().map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        //对订单的还款入账明细按分期号分组
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap = classifyByStagePlanNo(deductBillList);
        //合计期供每期的扣款单，作为通知资方的分期相关信息
        List<IncomeNotify.NotifyPlan> notifyPlanList = buildNotifyPlans(repayPlanMap, stagePlanMap);
        //对通知资方的分期相关信息按还款订单号分组
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = classifyNotifyPlanListByStageOrderNo(notifyPlanList);

        //找到还款单号对应的所有还款订单号，并按还款订单号组装入账通知对象、发送给资方
        LongAdder counter = new LongAdder();
        //准备入账通知模板对象
        IncomeNotify incomeNotifyTemplate = buildIncomeNotifyCommon(deductBillList, repayApply);
        for (StageOrderWrapper orderWrapper : stageOrderWrapperList) {
            //当前资方的通知开关没打开则跳过
            if (!configFunctions.incomeNotify(orderWrapper.getBank(), orderWrapper.getAssetId())) {
                continue;
            }
            IncomeNotify incomeNotifyItem = JSON.parseObject(JSON.toJSONString(incomeNotifyTemplate), IncomeNotify.class);
            refreshBizSerial(incomeNotifyItem, stageOrderWrapperList.size(), counter);
            incomeNotifyItem.setStageOrderNo(orderWrapper.getStageOrderNo());
            incomeNotifyItem.setBank(orderWrapper.getBank().name());
            incomeNotifyItem.setNotifyPlans(notifyPlanListByOrderNoMap.get(orderWrapper.getStageOrderNo()));
            //厦门国际资方必要参数
            //改为通用入参，因西安、秦农新增通知改造此处。
            String repaymentBillNo = getRepaymentBill(deductBillList, repayApply.getRepayApplyNo());
            if (PayType.DEBIT_CARD.name().equals(deductBillList.get(0).getPayType().name())) {
                safetySetIncomeNotifyCardInfo(incomeNotifyItem, repaymentBillNo);
            }
            setIncomeNotifyExt(incomeNotifyItem, filterDeductBill(deductBillList), StageOrderStatus.PAY_OFF.name().equals(orderWrapper.getOrderStatus()));
            incomeNotify(incomeNotifyItem);
        }
    }

    private DeductBill filterDeductBill(List<DeductBill> deductBillList) {
        if (deductBillList.size() == 1) {
            return deductBillList.get(0);
        }
        List<DeductBill> deductBills = deductBillList.stream().filter(item -> DeductStatus.RECORD_SUCCESS.equals(item.getDeductStatus())).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(deductBills)) {
            return deductBills.get(0);
        }
        return deductBillList.get(0);
    }

    private void setIncomeNotifyExt(IncomeNotify incomeNotify, DeductBill item, boolean settle) {
        incomeNotify.setDeductChannel(item.getExtInfo().getRepayChannel());
        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        jsonObject.put("settle", settle);//是否结清标志
        jsonObject.put("online", !PayType.AO_OFFLINE_PAY.name().equals(item.getPayType().name()));//是否线下还款
        //支付成功时间或者代付成功的时间，西安秦农迁移暴露问题，此处添加，和福琪、粤财逻辑一致。
        jsonObject.put("payFinishTime", DATE_TIME_FORMATTER.format(LocalDateTime.from(LocalDateTime.ofInstant(item.getUpdateAt().toInstant(), ZoneId.systemDefault()))));
        //是否三方分账，东营资方添加。三方分账时不会出现拆多扣款单，所以取任一扣款单取值即可。
        jsonObject.put("multiShare", BooleanUtils.isTrue(item.fetchExtInfo().getMultiShare()));
        incomeNotify.setExt(JSON.toJSONString(jsonObject));
    }

    private List<StageOrderWrapper> fetchStageOrderWrapperList(String uid, List<StagePlanItem> stagePlanItemList) {

        //todo:产品映射配置需要新增配置
        List<String> stageOrderNoList = stagePlanItemList.stream().map(StagePlanItem::getStageOrderNo).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        List<String> stagePlanNoList = stagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).filter(Objects::nonNull).distinct().collect(Collectors.toList());

        List<String> productGroupCdList = stagePlanItemList.stream().map(o -> productMappingService.mapProductGroup(o.getBusinessType())).filter(Objects::nonNull).map(ProductGroupMapping::getProductGroup).collect(Collectors.toList());
        List<BusinessTypeEnum> businessTypeList = stagePlanItemList.stream().map(StagePlanItem::getBusinessType).filter(Objects::nonNull).collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listStageOrderWrapper(uid, stageOrderNoList,
                stagePlanNoList, ContractQueryRangeEnum.BNP.getRange(),
                productGroupCdList,
                businessTypeList,
                null);
        return stageOrderWrapperList;
    }

    private Map<String, List<IncomeNotify.NotifyPlan>> classifyNotifyPlanListByStageOrderNo(List<IncomeNotify.NotifyPlan> notifyPlanList) {
        Map<String, List<IncomeNotify.NotifyPlan>> notifyPlanListByOrderNoMap = Maps.newHashMap();
        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlanList) {
            notifyPlanListByOrderNoMap.putIfAbsent(notifyPlan.getStageOrderNo(), Lists.newArrayList());
            notifyPlanListByOrderNoMap.get(notifyPlan.getStageOrderNo()).add(notifyPlan);
        }
        return notifyPlanListByOrderNoMap;
    }

    private Map<String, List<RepayDetailBo.RepayDetailPlan>> classifyByStagePlanNo(List<DeductBill> deductBillList) {
        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = deductBillList.stream().map(item -> item.fetchExtInfo().getRepayDetailList()).filter(Objects::nonNull).flatMap(Collection::stream).collect(Collectors.toList());
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap = Maps.newHashMap();
        repayDetailPlanList.forEach(item -> {
            repayPlanMap.computeIfAbsent(item.getStagePlanNo(), stagePlanList -> Lists.newArrayList());
            repayPlanMap.get(item.getStagePlanNo()).add(item);
        });
        return repayPlanMap;
    }

    private List<IncomeNotify.NotifyPlan> buildNotifyPlans(Map<String, List<RepayDetailBo.RepayDetailPlan>> repayDetailBoByStagePlanNoMap, Map<String, StageOrderWrapper.StagePlan> stagePlanMap) {
        List<IncomeNotify.NotifyPlan> notifyPlanList = Lists.newArrayList();
        repayDetailBoByStagePlanNoMap.forEach((stagePlanNo, repayDetailPlanList) -> {
            StageOrderWrapper.StagePlan stagePlan = stagePlanMap.get(stagePlanNo);
            IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                    .stageOrderNo(stagePlan.getStageOrderNo())
                    .leftAmount(stagePlan.getLeftAmount())
                    .status(stagePlan.getLendStatus())
                    .stageNo(stagePlan.getStageNo())
                    .realRepayAmount(repayDetailPlanList.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRealRepayAmount).sum())
                    .totalAmount(repayDetailPlanList.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRepayAmount).sum())
                    .principle(repayDetailPlanList.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getPrinciple).sum())
                    .fee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getFee(), 0)).sum())
                    .interest(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getInterest(), 0)).sum())
                    .lateFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getLateFee(), 0)).sum())
                    .warrantyFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getWarrantyFee(), 0)).sum())
                    .merchantFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getMerchantFee(), 0)).sum())
                    .prepaymentFee(repayDetailPlanList.stream().mapToInt(obj -> ObjectUtils.defaultIfNull(obj.getPrepaymentFee(), 0)).sum())
                    .build();
            notifyPlanList.add(notifyPlan);
        });
        return notifyPlanList;
    }

    private boolean includeYueCai(List<StagePlanItem> stagePlanItemList) {
        return stagePlanItemList.stream().map(StagePlanItem::getAssetBank).anyMatch(BankEnum.YUECAI::equals);
    }

    private void sendThreePartySplitAccountDate(List<DeductBill> deductBillList, RepayApply repayApply) {
        if (!checkThreePartySplitAccount(deductBillList)) {
            return;
        }

        IncomeNotify incomeNotify = buildIncomeNotify(deductBillList, repayApply);

        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = Lists.newArrayList();
        deductBillList.forEach(item -> {
            setIncomeNotifyDate(incomeNotify, item);
            if (item.getExtInfo().getRepayDetailList() != null) {
                repayDetailPlanList.addAll(item.getExtInfo().getRepayDetailList());
            }
        });
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap = classesByStagePlanNo(repayDetailPlanList);
        incomeNotify.setNotifyPlans(buildNotifyPlans(repayPlanMap));

        String repaymentBillNo = getRepaymentBill(deductBillList, repayApply.getRepayApplyNo());

        safetySetIncomeNotifyCardInfo(incomeNotify, repaymentBillNo);

        setIncomeNotifyStageOrderNo(incomeNotify, repaymentBillNo);

        incomeNotify.getNotifyPlans().forEach(item -> item.setStageOrderNo(incomeNotify.getStageOrderNo()));

        bankGatewayProxyService.incomeNotify(incomeNotify);
    }

    /**
     * 原逻辑扩展性不强，为避免对原逻辑造成影响，故未直接修改原逻辑
     */
    public void incomeNotifyForYueCai(List<DeductBill> deductBillList, RepayApply repayApply) {
        IncomeNotify incomeNotify = buildIncomeNotifyForYueCai(repayApply);

        List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList = Lists.newArrayList();
        deductBillList.forEach(item -> {
            setIncomeNotifyDateForYuecai(incomeNotify, item);
            if (item.getExtInfo().getRepayDetailList() != null) {
                repayDetailPlanList.addAll(item.getExtInfo().getRepayDetailList());
            }
        });
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap = classesByStagePlanNo(repayDetailPlanList);
        List<IncomeNotify.NotifyPlan> notifyPlanList = buildNotifyPlansForYuecai(repayPlanMap);

        String repaymentBillNo = getRepaymentBill(deductBillList, repayApply.getRepayApplyNo());

        setIncomeNotifyCardInfoCommon(incomeNotify, repaymentBillNo);

        List<String> stageOrderList = getStageOrderList(repaymentBillNo);
        LongAdder adder = new LongAdder();
        for (String order : stageOrderList) {
            List<StageOrderWrapper> orderWrapperList = loanClient.getOrderDetailByConditions(repayApply.getUid(), null, Lists.newArrayList(order), null);
            if (orderWrapperList.get(0).getBank() != BankEnum.YUECAI) {
                continue;
            }
            IncomeNotify incomeNotifyItem = JSON.parseObject(JSON.toJSONString(incomeNotify), IncomeNotify.class);
            refreshBizSerial(incomeNotifyItem, stageOrderList.size(), adder);
            incomeNotifyItem.setStageOrderNo(order);
            incomeNotifyItem.setNotifyPlans(notifyPlanList.stream().filter(plan -> StringUtils.equals(plan.getStageOrderNo(), order)).collect(Collectors.toList()));
            incomeNotify(incomeNotifyItem);
        }
    }

    private void refreshBizSerial(IncomeNotify incomeNotifyItem, int size, LongAdder counter) {
        if (size > 1) {
            counter.increment();
            incomeNotifyItem.setBizSerial(incomeNotifyItem.getBizSerial() + "-" + counter.intValue());
        }
    }

    private void incomeNotify(IncomeNotify incomeNotify) {
        try {
            bankGatewayProxyService.incomeNotify(incomeNotify);
        } catch (Exception e) {
            RE_LOG.warn(e, LogPayLoad.of("向BG推送入账结果数据，推送发生异常", incomeNotify));
            saveEvent(incomeNotify);
        }
    }

    private void saveEvent(IncomeNotify incomeNotify) {
        try {
            eventService.saveEvent(IncomeNotifyHandler.buildEvent(incomeNotify), CommonConst.REPAY_ENGINE);
        } catch (RuntimeException e) {
            if (REUtils.isDuplicateKeyException(e)) {
                RE_LOG.warn(e, LogPayLoad.of("向BG推送入账结果数据，异步推送任务写入重复", incomeNotify));
                return;
            }
            throw e;
        }
    }

    private boolean checkThreePartySplitAccount(List<DeductBill> deductBillList) {
        for (DeductBill deductBill : deductBillList) {
            if (deductBill.getExtInfo() == null) {
                return false;
            }
            if (BooleanUtils.isNotTrue(deductBill.getExtInfo().getThreePartySplitAccount())) {
                return false;
            }
        }
        return true;
    }

    private IncomeNotify buildIncomeNotifyCommon(List<DeductBill> deductBillList, RepayApply repayApply) {
        return IncomeNotify.builder()
                .uid(repayApply.getUid())
                .bizSerial(Optional.ofNullable(deductBillList).map(deductBills -> deductBills.get(0).getIncomeSerialNo()).orElse(repayApply.getRepayApplyNo()))
                .repaymentDate(repayApply.getCreateAt())
                .ext("{}")
                .build();
    }


    private IncomeNotify buildIncomeNotify(List<DeductBill> deductBillList, RepayApply repayApply) {
        return IncomeNotify.builder()
                .bank(getAssetBank(deductBillList, repayApply.getRepayApplyNo()))
                .uid(repayApply.getUid())
                .repaymentDate(repayApply.getCreateAt())
                .ext("{}")
                .build();
    }

    private IncomeNotify buildIncomeNotifyForYueCai(RepayApply repayApply) {
        return IncomeNotify.builder()
                .bank(BankEnum.YUECAI.name())
                .uid(repayApply.getUid())
                .repaymentDate(repayApply.getCreateAt())
                .ext("{}")
                .build();
    }

    private String getAssetBank(List<DeductBill> deductBillList, String repayApplyNo) {
        List<String> bankList = deductBillList.stream().map(obj -> obj.getAssetBank().name()).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(bankList) || bankList.size() > 1) {
            throw REExceptionUtils.newClientException(ErrorCode.DEDUCT_BILL_BANK_ERROR, "repayApplyNo:" + repayApplyNo);
        }
        return bankList.get(0);
    }

    private void setIncomeNotifyDate(IncomeNotify incomeNotify, DeductBill item) {
        incomeNotify.setShuheAmount(item.getExtInfo().getShuheAmount());
        incomeNotify.setBankAmount(item.getExtInfo().getShareAmount());
        incomeNotify.setBizSerial(item.getIncomeSerialNo());
        incomeNotify.setThidPartSerial(item.getExtInfo().getThirdPartySerial());
        incomeNotify.setDeductChannel(item.getExtInfo().getRepayChannel());

        // 新增
        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        String bizCode = functions.getPaymentBizCode(item.getExtInfo(), item.getAssetBank());
        jsonObject.put("merchantSettleSign", bizCode);//商户结算标志，取值D0/D1,必须上送
        jsonObject.put("payFinishTime", DATE_TIME_FORMATTER.format(LocalDateTime.from(LocalDateTime.ofInstant(item.getUpdateAt().toInstant(), ZoneId.systemDefault()))));//支付成功时间或者代付成功的时间，必须上送
        incomeNotify.setExt(JSON.toJSONString(jsonObject));
    }

    private void setIncomeNotifyDateForYuecai(IncomeNotify incomeNotify, DeductBill item) {
        incomeNotify.setShuheAmount(item.getExtInfo().getShuheAmount());
        incomeNotify.setBankAmount(item.getExtInfo().getShareAmount());
        incomeNotify.setBizSerial(item.getIncomeSerialNo());
        incomeNotify.setThidPartSerial(item.getExtInfo().getThirdPartySerial());
        incomeNotify.setDeductChannel(item.getExtInfo().getRepayChannel());

        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        jsonObject.put("merchantSettleSign", BankEnum.YUECAI.name());//商户结算标志，取值D0/D1,必须上送
        jsonObject.put("payFinishTime", DATE_TIME_FORMATTER.format(LocalDateTime.from(LocalDateTime.ofInstant(item.getUpdateAt().toInstant(), ZoneId.systemDefault()))));//支付成功时间或者代付成功的时间，必须上送
        incomeNotify.setExt(JSON.toJSONString(jsonObject));
    }

    private Map<String, List<RepayDetailBo.RepayDetailPlan>> classesByStagePlanNo(List<RepayDetailBo.RepayDetailPlan> repayDetailPlanList) {
        Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap = Maps.newHashMap();
        repayDetailPlanList.forEach(item -> {
            repayPlanMap.computeIfAbsent(item.getStagePlanNo(), stagePlanList -> Lists.newArrayList());
            repayPlanMap.get(item.getStagePlanNo()).add(item);
        });
        return repayPlanMap;
    }

    private List<IncomeNotify.NotifyPlan> buildNotifyPlans(Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap) {
        List<IncomeNotify.NotifyPlan> notifyPlanList = Lists.newArrayList();
        repayPlanMap.forEach((k, v) -> {
            StagePlanBO stagePlanBO = loanClient.getStagePlanByStagePlanNo(k);
            IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                    .stageOrderNo(k)
                    .leftAmount(stagePlanBO.getLeftAmount())
                    .realRepayAmount(v.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRealRepayAmount).sum())
                    .totalAmount(v.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRepayAmount).sum())
                    .principle(v.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getPrinciple).sum())
                    .fee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getFee(), 0);
                    }).sum())
                    .interest(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getInterest(), 0);
                    }).sum())
                    .lateFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getLateFee(), 0);
                    }).sum())
                    .warrantyFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getWarrantyFee(), 0);
                    }).sum())
                    .merchantFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getMerchantFee(), 0);
                    }).sum())
                    .prepaymentFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getPrepaymentFee(), 0);
                    }).sum())
                    .status(stagePlanBO.getStatus())
                    .stageNo(stagePlanBO.getStageNo())
                    .build();
            notifyPlanList.add(notifyPlan);
        });
        return notifyPlanList;
    }

    private List<IncomeNotify.NotifyPlan> buildNotifyPlansForYuecai(Map<String, List<RepayDetailBo.RepayDetailPlan>> repayPlanMap) {
        List<IncomeNotify.NotifyPlan> notifyPlanList = Lists.newArrayList();
        repayPlanMap.forEach((k, v) -> {
            StagePlanBO stagePlanBO = loanClient.getStagePlanByStagePlanNo(k);
            if (!BankEnum.YUECAI.name().equals(stagePlanBO.getBank())) {
                return;
            }
            IncomeNotify.NotifyPlan notifyPlan = IncomeNotify.NotifyPlan.builder()
                    .stageOrderNo(stagePlanBO.getOrderNo())
                    .leftAmount(stagePlanBO.getLeftAmount())
                    .realRepayAmount(v.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRealRepayAmount).sum())
                    .totalAmount(v.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getRepayAmount).sum())
                    .principle(v.stream().mapToInt(RepayDetailBo.RepayDetailPlan::getPrinciple).sum())
                    .fee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getFee(), 0);
                    }).sum())
                    .interest(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getInterest(), 0);
                    }).sum())
                    .lateFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getLateFee(), 0);
                    }).sum())
                    .warrantyFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getWarrantyFee(), 0);
                    }).sum())
                    .merchantFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getMerchantFee(), 0);
                    }).sum())
                    .prepaymentFee(v.stream().mapToInt(obj -> {
                        return ObjectUtils.defaultIfNull(obj.getPrepaymentFee(), 0);
                    }).sum())
                    .status(stagePlanBO.getStatus())
                    .stageNo(stagePlanBO.getStageNo())
                    .build();
            notifyPlanList.add(notifyPlan);
        });
        return notifyPlanList;
    }

    private String getRepaymentBill(List<DeductBill> deductBillList, String repayApplyNo) {
        List<String> repaymentBillNo = deductBillList.stream().map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repaymentBillNo)) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR, "repayApplyNo:" + repayApplyNo);
        }
        return repaymentBillNo.get(0);
    }

    private void safetySetIncomeNotifyCardInfo(IncomeNotify incomeNotify, String repaymentBillNo) {
        TRepaymentPayItem tRepaymentPayItem = repaymentBillService.getTRepaymentPayItem(repaymentBillNo, PayType.DEBIT_CARD.toString());
        if (tRepaymentPayItem == null || StringUtils.isBlank(tRepaymentPayItem.getExtInfo())) {
            throw REExceptionUtils.newClientException(ErrorCode.THREE_PARTY_SPLIT_ACCOUNTS_NOT_CARD_ERROR, "repaymentbill:" + repaymentBillNo);
        }
        JSONObject extend = JSON.parseObject(tRepaymentPayItem.getExtInfo());
        incomeNotify.setCardNo(tRepaymentPayItem.getPayInstrumentNo());
        incomeNotify.setCardBank(extend.get(Constant.PAY_ITEM_EXINFO_BSNK_NAME).toString());
    }

    private void setIncomeNotifyCardInfoCommon(IncomeNotify incomeNotify, String repaymentBillNo) {
        TRepaymentPayItem tRepaymentPayItem = repaymentBillService.getTRepaymentPayItemOrNull(repaymentBillNo, PayType.DEBIT_CARD.toString());
        if (tRepaymentPayItem == null || StringUtils.isBlank(tRepaymentPayItem.getExtInfo())) {
            return;
        }
        JSONObject extend = JSON.parseObject(tRepaymentPayItem.getExtInfo());
        incomeNotify.setCardNo(tRepaymentPayItem.getPayInstrumentNo());
        incomeNotify.setCardBank(extend.get(Constant.PAY_ITEM_EXINFO_BSNK_NAME).toString());
    }

    private void setIncomeNotifyStageOrderNo(IncomeNotify incomeNotify, String repaymentBillNo) {
        List<String> orderNoList = getStageOrderList(repaymentBillNo);
        incomeNotify.setStageOrderNo(orderNoList.get(0));
    }

    private List<String> getStageOrderList(String repaymentBillNo) {
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        stagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);
        List<TRepaymentStagePlanItem> tRepaymentStagePlanItems = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        List<String> orderNoList = tRepaymentStagePlanItems.stream().map(TRepaymentStagePlanItem::getStageOrderNo).distinct().collect(Collectors.toList());
        return orderNoList;
    }
}
