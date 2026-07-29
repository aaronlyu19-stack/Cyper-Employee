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
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.repay.bill.creater.ByAmountBillCreatorImpl;
import cn.caijiajia.repayengine.service.impl.repay.bill.creater.ByStagePlanBillCreatorImpl;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.RepayTagUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030990ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private ByStagePlanBillCreatorImpl byStagePlanBillCreator;

    @Autowired
    private ByAmountBillCreatorImpl byAmountBillCreator;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030990;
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
        String repaymentBillNoPrefix = UUID.randomUUID().toString();
        String repaymentBillNo = repaymentBillNoPrefix;

        List<RepaymentBill> repaymentBills = Lists.newArrayList();

        for (BaseRepaymentBill repaymentBill : baseRepaymentBillList) {
            if (repaymentBill instanceof ByStagePlanRepaymentBill) {
                ByStagePlanRepaymentBill byStagePlanRepaymentBill = (ByStagePlanRepaymentBill) repaymentBill;

                List<StagePlanItem> stagePlanItemList = byStagePlanRepaymentBill.getStageOrderItemMap().values().stream().flatMap(Collection::stream).collect(Collectors.toList());
                String stagePlanNo =
                        stagePlanItemList.stream().min(Comparator.comparing(StagePlanItem::getStagePlanNo)).get().getStagePlanNo();
                repaymentBillNo =
                        new StringBuilder(repaymentBillNoPrefix).append("-").append(stagePlanNo.substring(stagePlanNo.length() - 2)).toString();
            }

            repaymentBill.setRepaymentBillNo(repaymentBillNo);
            repaymentBill.setRepayApplyNo(repayApplyBo.getRepayApplyNo());
            repaymentBill.setUid(repayApplyBo.getUid());

            Set<String> tagSet = Sets.newHashSet(tagList);
            tagSet.addAll(repaymentBill.fetchExtInfo().fetchTagList());
            repaymentBill.fetchExtInfo().setTagList(Lists.newArrayList(tagSet));

            // 此逻辑只能支持单订单，多订单不支持
            // 注：以下逻辑迁移而来，结构不合理，需要重构
            if (CollectionUtils.isNotEmpty(repayApplyBo.getStagePlanItemList()) && StringUtils.isBlank(repaymentBill.fetchExtInfo().getExceedStatus())) {
                String exceedStatus = repayApplyBo.getStagePlanItemList().stream()
                        .map(StagePlanItem::getExceedStatus)
                        .findFirst()
                        .orElse("");
                repaymentBill.fetchExtInfo().setExceedStatus(exceedStatus);
            }

            repaymentBills.add(getRepaymentBill(repaymentBill));
        }
        repaymentBillService.batchSaveNew(repaymentBills, CommonConst.REPAY_ENGINE);

        return createSuccessProcessResult();
    }

    private RepaymentBill getRepaymentBill(BaseRepaymentBill repaymentBill) {
        if (repaymentBill instanceof ByStagePlanRepaymentBill) {
            ByStagePlanRepaymentBill byStagePlanRepaymentBill = (ByStagePlanRepaymentBill) repaymentBill;
            return convertToStagePlanRepaymentBill(byStagePlanRepaymentBill);
        }
        if (repaymentBill instanceof ByAmountRepaymentBill) {
            ByAmountRepaymentBill byAmountRepaymentBill = (ByAmountRepaymentBill) repaymentBill;
            return convertTAmountRepaymentBill(byAmountRepaymentBill);
        }
        return null;
    }

    /**
     * 根据 ByAmountRepaymentBill 类型生成还款单
     */
    private RepaymentBill convertTAmountRepaymentBill(ByAmountRepaymentBill byAmountRepaymentBill) {
        return RepaymentBill.builder()
                .uid(byAmountRepaymentBill.getUid())
                .repayApplyNo(byAmountRepaymentBill.getRepayApplyNo())
                .repaymentBillNo(byAmountRepaymentBill.getRepaymentBillNo())
                .repayStatus(RepayStatus.INIT)
                .repayType(RepayType.BY_AMOUNT)
                .repayAmount(byAmountRepaymentBill.getRepayAmount())
                .leftDeductAmount(byAmountRepaymentBill.getRepayAmount())
                .repaymentBillType(RepaymentBillType.NORMAL)
                .build();
    }

    /**
     * 根据 ByStagePlanRepaymentBill 类型生成还款单
     */
    private RepaymentBill convertToStagePlanRepaymentBill(ByStagePlanRepaymentBill byStagePlanRepaymentBill) {

        // 分期列表
        List<RepaymentStagePlanItem> repaymentStagePlanItemList = byStagePlanRepaymentBill.getStageOrderItemMap().values().stream().flatMap(Collection::stream).map(item -> RepaymentStagePlanItem.builder()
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
                .leftDeductAmount(byStagePlanRepaymentBill.getUnDeductAmount())
                .stagePlanItemList(repaymentStagePlanItemList)
                .repaymentBillType(byStagePlanRepaymentBill.getRepaymentBillType())
                .build();
    }

}
