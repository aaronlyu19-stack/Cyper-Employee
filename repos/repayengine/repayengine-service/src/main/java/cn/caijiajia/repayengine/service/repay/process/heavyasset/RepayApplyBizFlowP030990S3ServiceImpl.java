package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.repay.bill.creater.ByAmountBillCreatorImpl;
import cn.caijiajia.repayengine.service.impl.repay.bill.creater.ByStagePlanBillCreatorImpl;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.RepayTagUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 持久化还款单
 *
 * @author limingliang
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030990S3ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private ByStagePlanBillCreatorImpl byStagePlanBillCreator;

    @Autowired
    private ByAmountBillCreatorImpl byAmountBillCreator;

    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030990S3;
    }

    @Override
    public void destroy() {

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
            repaymentBill.setStageOrderItemList(repaymentBill.getStageOrderItemMap().entrySet().stream()
                    .map(this::buildStageOrderItem)
                    .collect(Collectors.toList()));
            repaymentBill.setStageOrderItemMap(null);
        }
        checkRepaymentBillAmount(repaymentBills, repayApplyBo.getRepayAmount());
        repaymentBillService.batchSaveNew(repaymentBills, CommonConst.REPAY_ENGINE);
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

    private StageOrderItem buildStageOrderItem(Map.Entry<String, List<StagePlanItem>> stringListEntry) {
        return StageOrderItem.builder()
                .stageOrderNo(stringListEntry.getKey())
                .stagePlanItemList(stringListEntry.getValue())
                .build();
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
        List<RepaymentStagePlanItem> repaymentStagePlanItemList = byStagePlanRepaymentBill.getStageOrderItemMap().values().stream()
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
