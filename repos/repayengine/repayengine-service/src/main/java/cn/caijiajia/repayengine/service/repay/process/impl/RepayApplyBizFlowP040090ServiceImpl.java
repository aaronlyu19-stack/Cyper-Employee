package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentPayItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.repository.dto.TRepaymentPayItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentPayItemMapper;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.gray.IGrayRouteService;
import cn.caijiajia.repayengine.service.impl.repay.persistence.RepayBuilder;
import cn.caijiajia.repayengine.util.ConvertUtils;
import cn.caijiajia.repayengine.util.Converter;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 还款申请 P040090 业务流处理服务，负责扣款单和还款计划明细相关流程处理。
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040090ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepayBuilder repayBuilder;

    @Autowired(required = false)
    private TRepaymentPayItemMapper repaymentPayItemMapper;

    @Autowired
    private IDeductBillService deductBillService;

    @Autowired(required = false)
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IGrayRouteService grayRouteService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040090;
    }

    @Override
    public void destroy() {

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {

    }

    /**
     * 保存扣款单 支付工具 分期信息
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        List<BaseRepaymentBill> baseRepaymentBillList = repayApplyBo.getRepaymentBillList();
        List<DeductBill> deductBillList = Lists.newArrayList();

        Map<String, List<TRepaymentPayItem>> payMap = new HashMap<>(16);
        Map<String, List<TRepaymentStagePlanItem>> stageMap = new HashMap<>(16);
        Map<String, String> billNoUidMap = new HashMap<>(16);

        try {
            baseRepaymentBillList.forEach(repaymentBill -> {

                // 支付方式列表
                buildRepaymentPayItemMap(payToolItemList, payMap, repaymentBill, repayContext.getReq().getPayToolList());
                billNoUidMap.put(repaymentBill.getRepaymentBillNo(), repaymentBill.getUid());

                // 扣款单列表
                buildDeductBillList(deductBillList, repaymentBill);

            });

            saveRepayData(repayApplyBo, deductBillList, payMap, stageMap, billNoUidMap);

            //添加还款视图埋点
            repayFlowTraceProxy.applyDeductBill(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        } catch (Exception e) {
            return createPausedProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();

    }

    public void saveRepayData(RepayApplyBo repayApplyBo, List<DeductBill> deductBillList, Map<String, List<TRepaymentPayItem>> payMap, Map<String, List<TRepaymentStagePlanItem>> stageMap, Map<String, String> billNoUidMap) {
        List<TRepaymentPayItem> payItemList = getRepaymentPayItems(payMap, billNoUidMap);
        if (CollectionUtils.isNotEmpty(payItemList)) {
            repaymentPayItemMapper.insertBatch(payItemList);
        }

        if (CollectionUtils.isNotEmpty(deductBillList)) {
            List<DeductBill> deductBills = adjustDeductBillSeqNo(deductBillList);
            repayApplyBo.setDeductBillList(deductBills);
            deductBillService.batchSaveNew(deductBills, CommonConst.REPAY_ENGINE);
        }
    }


    private List<DeductBill> adjustDeductBillSeqNo(List<DeductBill> deductBillList) {
        long seqNoIsnull = deductBillList.stream().filter(deductBill -> deductBill.getDeductSeqNo() == null).count();
        if (seqNoIsnull > 0) {
            throw REExceptionUtils.newClientException(ErrorCode.DEDUCT_BILL_SQL_NO_NOT_NULL, deductBillList.get(0).getRepayApplyNo());
        }

        Map<String, List<DeductBill>> deductBillMap = deductBillList.stream().collect(Collectors.groupingBy(DeductBill::getRepaymentBillNo));
        List<DeductBill> resultDeductList = Lists.newArrayList();
        deductBillMap.forEach((repaymentBillNo, deductBillListItem) -> {
            AtomicInteger deductSeqNo = new AtomicInteger(1);
            List<DeductBill> sortedDeductBillList =
                    deductBillListItem.stream().sorted(Comparator.comparing(DeductBill::getDeductSeqNo)).collect(Collectors.toList());
            sortedDeductBillList.forEach(deductBill -> deductBill.setDeductSeqNo(deductSeqNo.getAndAdd(1)));
            resultDeductList.addAll(sortedDeductBillList);
        });

        return resultDeductList;
    }

    private List<TRepaymentPayItem> getRepaymentPayItems(Map<String, List<TRepaymentPayItem>> payMap, Map<String, String> billNoUidMap) {
        List<TRepaymentPayItem> payItemList = new ArrayList<>();
        for (Map.Entry<String, List<TRepaymentPayItem>> entry : payMap.entrySet()) {
            String repaymentBillNo = entry.getKey();
            List<TRepaymentPayItem> payItems = entry.getValue();
            TradeUtils.setValues(payItems, "repaymentBillNo", repaymentBillNo);
            TradeUtils.setValues(payItems, "uid", billNoUidMap.get(repaymentBillNo));
            TradeUtils.setValues(payItems, "createBy", CommonConst.REPAY_ENGINE);
            TradeUtils.setValues(payItems, "updateBy", CommonConst.REPAY_ENGINE);
            TradeUtils.safeAddAll(payItemList, payItems);
        }
        return payItemList;
    }

    private void buildDeductBillList(List<DeductBill> deductBillList, BaseRepaymentBill repaymentBill) {
        // 组装 DeductBill
        List<DeductBill> deductBills = repaymentBill.getDeductBillList().stream().filter(item -> item.getDeductStatus() != DeductStatus.ABORTED).map(item -> {
            PayToolItem basePayItem = item.getPayToolItem();
            DeductBill deductBill = DeductBill.builder()
                    .uid(item.getUid())
                    .deductBillType(item.getDeductBillType())
                    .assetBank(item.getAssetBank())
                    .repayApplyNo(item.getRepayApplyNo())
                    .repaymentBillNo(item.getRepaymentBillNo())
                    .deductStatus(DeductStatus.INIT)
                    .realDeductAmount(0)
                    .deductAmount(item.getDeductAmount())
                    .payInstrumentNo(basePayItem.getPayInstrumentNo())
                    .payType(basePayItem.getPayType())
                    .payChannel(item.getPayChannel())
                    .deductSeqNo(setSeqNo(item.getDeductSeqNo()))
                    .extInfo(item.fetchExtInfo())
                    .build();
            if (DeductBillType.SYSTEM_DEBTS.equals(deductBill.getDeductBillType())) {
                //对于系统兼容生成的扣款单，初始时即置为废弃
                deductBill.setDeductStatus(DeductStatus.ABORTED);
            }
            refreshIncomeSerial(deductBill);
            return deductBill;
        }).collect(Collectors.toList());

        deductBillList.addAll(deductBills);
    }


    private void refreshIncomeSerial(DeductBill deductBill) {
        if (deductBill.getPayType() == PayType.WECHAT_PAY || deductBill.getPayType() == PayType.AO_OFFLINE_PAY
                || deductBill.getPayType() == PayType.ALIPAY_SDK) {
            deductBill.setIncomeSerialNo(deductBill.getPayInstrumentNo());
            deductBill.setDeductBillNo(deductBill.getPayInstrumentNo());
        }
    }

    private void buildRepaymentPayItemMap(List<PayToolItem> payToolItemList, Map<String, List<TRepaymentPayItem>> payMap, BaseRepaymentBill repaymentBill, List<RepayApplyReq.PayTool> payToolList) {
        List<RepaymentPayItem> payItemList = repayBuilder.buildRepaymentPayItems(repaymentBill.getDeductBillList());
        Map<PayType, RepayApplyReq.PayTool> payToolMap = buildPayToolMap(payToolList);
        Map<PayType, PayToolItem> iPayToolMap = payToolItemList.stream().collect(Collectors.toMap(PayToolItem::getPayType, Function.identity()));
        payItemList.forEach(item -> {
            if (item.getPayType().equals(PayType.DEBIT_CARD)) {
                item.extendPut(Constant.PAY_ITEM_EXINFO_BSNK_NAME, iPayToolMap.get(PayType.DEBIT_CARD).getBankName());
            }
            refreshPayToolAmount(item, payToolMap);
        });

        payMap.put(repaymentBill.getRepaymentBillNo(), ConvertUtils.convert(payItemList, new RepaymentPayItemConverter()));
    }

    private Map<PayType, RepayApplyReq.PayTool> buildPayToolMap(List<RepayApplyReq.PayTool> payToolList) {
        if (CollectionUtils.isEmpty(payToolList)) {
            return Maps.newHashMap();
        }
        return payToolList.stream().collect(Collectors.toMap(RepayApplyReq.PayTool::getPayType, Function.identity()));
    }

    private void refreshPayToolAmount(RepaymentPayItem item, Map<PayType, RepayApplyReq.PayTool> payToolMap) {
        RepayApplyReq.PayTool payTool = payToolMap.get(item.getPayType());
        if (payTool == null) {
            item.setPayAmount(0);
            return;
        }
        item.setPayAmount(NumberUtils.intValue(payTool.getPayAmount()));
    }


    private int setSeqNo(Integer seqNo) {
        if (seqNo == null || seqNo <= 1) {
            return 1;
        }
        return seqNo;
    }

    private class RepaymentPayItemConverter implements Converter<RepaymentPayItem, TRepaymentPayItem> {

        @Override
        public TRepaymentPayItem convert(RepaymentPayItem source) {
            TRepaymentPayItem target = new TRepaymentPayItem();
            modelMapper.map(source, target);
            return target;
        }
    }


}
