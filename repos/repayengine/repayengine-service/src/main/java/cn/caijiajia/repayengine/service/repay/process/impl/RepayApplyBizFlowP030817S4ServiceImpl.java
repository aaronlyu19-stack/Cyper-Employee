package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import com.google.common.collect.Maps;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 重资产生成还款单
 */

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP030817S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Override
    public void init() {
        this.currentPid =
                BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P030817S4;
    }

    @Override
    public void destroy() {

    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try{
            List<BaseRepaymentBill> repaymentBillList = splitRepaymentBillsByOrder(repayContext);
            repayContext.getBo().setRepaymentBillList(repaymentBillList);
        }catch (Exception e){
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    /**
     * 根据订单归组stagePlan, 生成RepaymentBill
     */
    private List<BaseRepaymentBill> splitRepaymentBillsByOrder(RepayApplyContext repayContext) {
        //分期分组
        Map<String, List<StagePlanItem>> stagePlanItemMap = classifyStagePlanItem4RepaymentBill(repayContext);
        //拆分还款单并进行初始化
        return repaymentBillService.createRepaymentBill(repayContext.getUid(), repayContext.getBo().getRepayApplyNo(), stagePlanItemMap);
    }


    /**
     * 对于需要进行还款单拆分的分期信息进行分组归类
     * 支持扩展，如后续每个订单下需要根据逾期状态等进行二次拆分的话，需要进一步在此处扩展
     *
     * @param repayContext
     * @return Map<String, List < StagePlanItem>>
     */
    private Map<String, List<StagePlanItem>> classifyStagePlanItem4RepaymentBill(RepayApplyContext repayContext) {
        Map<String, List<StagePlanItem>> stagePlanItemMap = Maps.newHashMap();
        //微信、支付宝支付和线下还款，则所有的分期都归类在一起处理
        if (simpleWeChatPay(repayContext.getBo().getPayToolItemList())
                || simpleAoOfflinePay(repayContext.getBo().getPayToolItemList())
                || simpleAliPay(repayContext.getBo().getPayToolItemList())) {
            stagePlanItemMap.put("", repayContext.getBo().getStagePlanItemList());
            return stagePlanItemMap;
        }
        //按照订单号分组，每个订单均单独拆分还款单单独处理
        Map<String, List<StagePlanItem>> stagePlanItemByOrderMap = repayContext.getBo().getStagePlanItemList().stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        //TODO 此处留出扩展空间，对于 Map 中key不为空的分期支持按照其他拆分条件继续拆分
        return stagePlanItemByOrderMap;
    }


    private boolean simpleWeChatPay(List<PayToolItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            return payToolList.get(0).getPayType() == PayType.WECHAT_PAY;
        }
        return false;
    }

    private boolean simpleAoOfflinePay(List<PayToolItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            return payToolList.get(0).getPayType() == PayType.AO_OFFLINE_PAY || payToolList.get(0).getPayType() == PayType.FUND_OFFLINE_PAY;
        }
        return false;
    }

    private boolean simpleAliPay(List<PayToolItem> payToolList) {
        if (CollectionUtils.size(payToolList) == 1) {
            return payToolList.get(0).getPayType() == PayType.ALIPAY_SDK || payToolList.get(0).getPayType() == PayType.ALIPAY_API;
        }
        return false;
    }

}
