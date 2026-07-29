package cn.caijiajia.repayengineapi.service.split;

import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepaymentBillType;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.bo.RepaymentBill;
import cn.caijiajia.repayengineapi.integration.bo.RepayOrderBo;
import cn.caijiajia.repayengineapi.utils.ConvertUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.google.common.collect.Lists;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款单拆分
 * @description: 还款单拆分
 * @author: wuqingwu
 * @create: 2024/09/06 14:27
 */
@Component
public class RepaymentBillSplitService {


    /**
     * 创建还款单
     * @param repayApply 还款申请
     * @param repayOrderBoList 订单明细
     * @return 还款单
     */
    public List<RepaymentBill> createRepaymentBill(RepayApply repayApply, List<RepayOrderBo> repayOrderBoList){
        RepaymentBill repaymentBill = RepaymentBill.builder()
                .assetBank(repayOrderBoList.get(0).getBank())
                .assetId(repayOrderBoList.get(0).getAssetId())
                .repayAmount(repayApply.getRepayAmount())
                .leftDeductAmount(repayApply.getRepayAmount())
                .repaymentBillType(RepaymentBillType.NORMAL)
                .repayApplyNo(repayApply.getRepayApplyNo())
                .uid(repayApply.getUid())
                .repayStatus(RepayStatus.INIT)
                .statusDesc(RepayStatus.INIT.getCaption())
                .repayType(RepayType.BY_STAGE_PLAN)
                .repaymentBillNo(IDUtils.genUUID())
                .repaymentBillSeqNo(0)
                .repayStagePlanList(buildStagePlan(repayOrderBoList))
                .build();
        return Lists.newArrayList(repaymentBill);
    }

    /**
     * 构建分期
     * @param repayOrderBoList 订单明细
     * @return 分期明细
     */
    private List<RepayApplyStagePlanItem> buildStagePlan(List<RepayOrderBo> repayOrderBoList) {
        List<RepayOrderBo.StagePlan> stagePlanList = repayOrderBoList.stream().map(RepayOrderBo::getStagePlanList).flatMap(Collection::stream)
                .collect(Collectors.toList());
        return ConvertUtil.convert(stagePlanList, source -> {
            return RepayApplyStagePlanItem.builder()
                    .amount(source.getAmount())
                    .stageNo(source.getStageNo())
                    .stageOrderNo(source.getStageOrderNo())
                    .stagePlanNo(source.getStagePlanNo())
                    .build();
        });
    }
}
