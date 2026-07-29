package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.repay.bill.creater.ByAmountBillCreatorImpl;
import cn.caijiajia.repayengine.service.impl.repay.bill.creater.ByStagePlanBillCreatorImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.RepayTagUtils;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030990S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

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
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030990S4;
    }

    @Override
    public void destroy() {

    }

    /**
     * 保存还款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        List<BaseRepaymentBill> baseRepaymentBillList = repayApplyBo.getRepaymentBillList();
        List<String> tagList = RepayTagUtils.parse(MapUtils.getString(repayApplyBo.getExtInfoMap(), CommonConst.REPAY_TAG));
        List<RepaymentBill> repaymentBills = Lists.newArrayList();

        for (BaseRepaymentBill repaymentBill : baseRepaymentBillList) {
            repaymentBill.setRepaymentBillNo(ObjectUtils.defaultIfNull(repaymentBill.getRepaymentBillNo(), IDUtils.genUUID()));
            repaymentBill.setRepayApplyNo(ObjectUtils.defaultIfNull(repaymentBill.getRepayApplyNo(), repayApplyBo.getRepayApplyNo()));
            repaymentBill.setUid(ObjectUtils.defaultIfNull(repaymentBill.getUid(), repayApplyBo.getUid()));
            repaymentBill.fetchExtInfo().setTagList(Lists.newArrayList(fetchRepayTags(tagList, repaymentBill)));
            repaymentBill.fetchExtInfo().setExceedStatus(ObjectUtils.defaultIfNull(repaymentBill.fetchExtInfo().getExceedStatus(), fetchExceedStatus(repaymentBill)));
            repaymentBills.add(getRepaymentBill(repaymentBill));
        }
        repaymentBillService.batchSaveNew(repaymentBills, CommonConst.REPAY_ENGINE);
        //添加还款视图埋点
        repayFlowTraceProxy.applyRepaymentBill(FlowTraceBo.builder().uid(repayApplyContext.getUid()).repayLifeToken(repayApplyContext.getBizSerial()).build());
        return createSuccessProcessResult();
    }

    private String fetchExceedStatus(BaseRepaymentBill repaymentBill) {
        if (CollectionUtils.isNotEmpty(repaymentBill.getStageOrderItemList())) {
            return repaymentBill.getStageOrderItemList()
                    .stream()
                    .map(StageOrderItem::getStagePlanItemList)
                    .flatMap(Collection::stream)
                    .map(StagePlanItem::getExceedStatus)
                    .findFirst()
                    .orElse("");
        }
        return null;
    }

    private Set<String> fetchRepayTags(List<String> tagList, BaseRepaymentBill repaymentBill) {
        Set<String> tagSet = Sets.newHashSet(tagList);
        tagSet.addAll(repaymentBill.fetchExtInfo().fetchTagList());
        return tagSet;
    }

    private RepaymentBill getRepaymentBill(BaseRepaymentBill repaymentBill) {
        return convertToStagePlanRepaymentBill(repaymentBill);
    }

    /**
     * 根据 ByStagePlanRepaymentBill 类型生成还款单
     */
    private RepaymentBill convertToStagePlanRepaymentBill(BaseRepaymentBill repaymentBill) {
        // 分期列表
        List<RepaymentStagePlanItem> repaymentStagePlanItemList = repaymentBill.getStageOrderItemMap().values().stream().flatMap(Collection::stream).map(item -> RepaymentStagePlanItem.builder()
                .stageOrderNo(item.getStageOrderNo())
                .stagePlanNo(item.getStagePlanNo())
                .amount(item.getAmount())
                .stageNo(item.getStageNo())
                .build())
                .collect(Collectors.toList());
        return RepaymentBill.builder()
                .uid(repaymentBill.getUid())
                .repayApplyNo(repaymentBill.getRepayApplyNo())
                .repaymentBillNo(repaymentBill.getRepaymentBillNo())
                .repayStatus(RepayStatus.INIT)
                .repayType(RepayType.BY_STAGE_PLAN)
                .repayAmount(repaymentBill.getRepayAmount())
                .leftDeductAmount(repaymentBill.getUnDeductAmount())
                .stagePlanItemList(repaymentStagePlanItemList)
                .repaymentBillType(repaymentBill.getRepaymentBillType())
                .build();
    }

}
