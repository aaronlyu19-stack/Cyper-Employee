package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.RepayTagUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 保存还款单
 * @author: wuqingwu
 * @create: 2022/06/02 15:16
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040030)
public class RepayApplyBizFlowPR040030ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    private static final RELog RE_LOG = RELog.of(log);
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040030;
    }

    /**
     * 持久化还款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
            //添加还款视图埋点
            repayFlowTraceProxy.applyRepaymentBill(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        } catch (Exception e) {
            repayContext.setMessage(e.getMessage());
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayApplyContext) {
        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        List<BaseRepaymentBill> baseRepaymentBillList = repayApplyBo.getRepaymentBillList();
        List<String> tagList = RepayTagUtils.parse(MapUtils.getString(repayApplyBo.getExtInfoMap(), CommonConst.REPAY_TAG));
        List<RepaymentBill> repaymentBills = Lists.newArrayList();
        for (BaseRepaymentBill repaymentBill : baseRepaymentBillList) {
            Set<String> tagSet = Sets.newHashSet(tagList);
            tagSet.addAll(repaymentBill.fetchExtInfo().fetchTagList());
            repaymentBill.fetchExtInfo().setTagList(Lists.newArrayList(tagSet));
            repaymentBill.fetchExtInfo().setRepayWay(repayApplyBo.getRepayWay());
            repaymentBill.fetchExtInfo().setRequestSource(repayApplyBo.getRequestSource());
            //获取资方入账时间，如果接口传入的参数存在，则以接口传入的时间为准
            repaymentBill.fetchExtInfo().setDockingIncomeDate(getDockingIncomeDate(repayApplyBo));
            repaymentBills.add(convertToStagePlanRepaymentBill((ByStagePlanRepaymentBill) repaymentBill));
        }
        checkRepaymentBillAmount(repaymentBills, repayApplyBo.getRepayAmount());
        repayDataService.batchSaveNew(repaymentBills);
    }

    private LocalDateTime getDockingIncomeDate(RepayApplyBo repayApplyBo) {
        String dockingIncomeDateStr = repayApplyBo.getExtInfoMap().get("dockingIncomeDate");
        LocalDateTime dockingIncomeDate = null;
        try {
            if (StringUtils.isNotEmpty(dockingIncomeDateStr)) {
                dockingIncomeDate = DateUtil.parseDateString(dockingIncomeDateStr);
            }
        } catch (Exception e) {
            RE_LOG.warn(e, String.format("还款申请 bizSerial=%s 传入的还款入账时间无法解析，忽略，参考格式:yyyy-MM-dd HH:mm:ss", repayApplyBo.getBizSerial()));
        }
        return dockingIncomeDate;
    }

    private void checkRepaymentBillAmount(List<RepaymentBill> repaymentBills, Integer repayAmount) {
        int repaymentBillListAmount = repaymentBills.stream().mapToInt(RepaymentBill::getRepayAmount).sum();
        if (repaymentBillListAmount != repayAmount) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_BILL_AMOUNT_ERROR, "repaymentBillListAmount:" + repaymentBillListAmount + ", repayAmount:" + repayAmount);
        }
    }

    /**
     * 根据 ByStagePlanRepaymentBill 类型生成还款单
     */
    private RepaymentBill convertToStagePlanRepaymentBill(ByStagePlanRepaymentBill byStagePlanRepaymentBill) {

        // 分期列表
        List<RepaymentStagePlanItem> repaymentStagePlanItemList = byStagePlanRepaymentBill.getStageOrderItemList().stream()
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .map(item -> RepaymentStagePlanItem.builder()
                        .stageOrderNo(item.getStageOrderNo())
                        .stagePlanNo(item.getStagePlanNo())
                        .amount(item.getAmount())
                        .stageNo(item.getStageNo())
                        .build())
                .collect(Collectors.toList());
        return RepaymentBill.builder()
                .uid(byStagePlanRepaymentBill.getUid())
                .repayApplyNo(byStagePlanRepaymentBill.getRepayApplyNo())
                .repaymentBillNo(byStagePlanRepaymentBill.getRepaymentBillNo())
                .repayStatus(RepayStatus.INIT)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayAmount(byStagePlanRepaymentBill.getRepayAmount())
                .leftDeductAmount(byStagePlanRepaymentBill.getRepayAmount())
                .stagePlanItemList(repaymentStagePlanItemList)
                .repaymentBillType(byStagePlanRepaymentBill.getRepaymentBillType())
                .build();
    }
}
