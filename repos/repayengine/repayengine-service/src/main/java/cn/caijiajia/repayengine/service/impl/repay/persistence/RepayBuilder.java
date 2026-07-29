package cn.caijiajia.repayengine.service.impl.repay.persistence;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayApplySubmitInput;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyPayItem;
import cn.caijiajia.repayengine.service.repayapply.RepayApplyStagePlanItem;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentPayItem;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.MapUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 * @date 2018/11/30
 */
@Service
public class RepayBuilder {

    RepayApply buildRepayApplyFromInput(RepayApplySubmitInput input) {
        RepayApply repayApply = RepayApply.builder()
                .uid(input.getUid())
                .bizSerial(input.getBizSerial())
                .repayAmount(input.getRepayAmount())
                .repayType(input.getRepayType())
                .repayWay(input.getRepayWay())
                .repayTag(input.getRepayTag())
                .repayStatus(RepayStatus.INIT)
                .extField(MapUtils.isEmpty(input.getExtInfoMap()) ? null : JSON.toJSONString(input.getExtInfoMap()))
                .requestSource(input.getRequestSource())
                .build();
        repayApply.setPayItemList(input.getPayItemList().stream().map(item -> RepayApplyPayItem.builder()
                .payType(item.getPayType())
                .payInstrumentNo(item.getPayInstrumentNo())
                .payAmount(item.getPayAmount())
                .build())
                .collect(Collectors.toList()));
        if (input.getStagePlanItemList() == null) {
            return repayApply;
        }
        repayApply.setStagePlanItemList(input.getStagePlanItemList().stream().map(item -> RepayApplyStagePlanItem.builder()
                .stageOrderNo(item.getStageOrderNo())
                .stagePlanNo(item.getStagePlanNo())
                .stageNo(item.getStageNo())
                .amount(item.getAmount())
                .build())
                .collect(Collectors.toList()));
        return repayApply;
    }

    /**
     * 构建支付方式列表
     */
    public List<RepaymentPayItem> buildRepaymentPayItems(List<BaseDeductBill> deductBillList) {
        List<PayToolItem> basePayItemList =
                deductBillList.stream().filter(item -> item.getDeductStatus() != DeductStatus.ABORTED).map(BaseDeductBill::getPayToolItem).collect(Collectors.toList());
        Map<PayType, RepaymentPayItem> map = Maps.newHashMap();
        for (PayToolItem basePayItem : basePayItemList) {
            if (map.containsKey(basePayItem.getPayType())) {
                RepaymentPayItem repaymentPayItem = map.get(basePayItem.getPayType());
                repaymentPayItem.setPayAmount(repaymentPayItem.getPayAmount() + basePayItem.getPayedAmount());
            } else {
                map.put(basePayItem.getPayType(), RepaymentPayItem.builder()
                        .payType(basePayItem.getPayType())
                        .payInstrumentNo(basePayItem.getPayInstrumentNo())
                        .payAmount(basePayItem.getPayedAmount())
                        .build());
            }
        }
        return Lists.newArrayList(map.values());
    }
}
