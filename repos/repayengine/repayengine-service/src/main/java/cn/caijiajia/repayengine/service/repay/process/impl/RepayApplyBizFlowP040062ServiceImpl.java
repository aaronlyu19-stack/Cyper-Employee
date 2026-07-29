package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.enums.ProductEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 重资产3.0.0流程处理payment限额拆单节点--银行卡号问题
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040062ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040062;
    }

    @Override
    public void destroy() {

    }

    /**
     * 扣款单 payment扣款 按照拆分规则拆分成多个扣款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);

        repaymentBillList.forEach(repaymentBill -> {
            List<BaseDeductBill> deductBillList = Lists.newArrayList();
            List<StagePlanItem> stagePlanItemList = repaymentBill.getStageOrderItemMap().values().stream().flatMap(Collection::stream).collect(Collectors.toList());
            //如果是随借随还则不进行限额拆单
            if(CollectionUtils.isNotEmpty(stagePlanItemList) && ProductEnum.ANY_REPAY.equals(stagePlanItemList.get(0).getProduct())){
                return;
            }
            repaymentBill.getDeductBillList().forEach(deductBill -> {
                        if (!PayType.DEBIT_CARD.equals(deductBill.getPayType()) || DeductStatus.ABORTED == deductBill.getDeductStatus()) {
                            return;
                        }

                        // payment扣
                        if (PayChannel.PAYMENT == deductBill.getPayChannel() && BooleanUtils.isTrue(deductBill.fetchExtInfo().getCanSplit())) {

                            for(PayToolItem payToolItem : reservedPayToolList){
                                List<Integer> amountList = repaymentBillSplitter.splitByAmount(deductBill.getUid(), deductBill.getAssetBank(), deductBill.getDeductAmount(), payToolItem.getPayToolNo(), deductBill.fetchExtInfo());
                                if(CollectionUtils.isEmpty(amountList)){
                                    throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL,  ", deductBill:" + JSON.toJSONString(deductBill));

                                }
                                for (Integer amount : amountList) {
                                    BaseDeductBill deductBillNew = createNewDeductBillForPayment(amount,deductBill);
                                    deductBillList.add(deductBillNew);
                                }
                            }

                            // 新的扣款单生成之后，原始扣款单作废
                            deductBill.setDeductStatus(DeductStatus.ABORTED);
                        }
                    }
            );
            if(CollectionUtils.isNotEmpty(deductBillList)){
                repaymentBill.getDeductBillList().addAll(deductBillList);
            }
        });

        return createSuccessProcessResult();
    }

    private DeductBill createNewDeductBillForPayment(int deductAmount, BaseDeductBill deductBill) {
        DeductBill deductBillNew = new DeductBill();
        modelMapper.map(deductBill, deductBillNew);
        DeductBillExtInfo extInfo = DeductBillExtInfo.deepClone(deductBill.fetchExtInfo());
        deductBillNew.setExtInfo(extInfo);
        extInfo.setSplitFinishedByAmountLimit(Boolean.TRUE);
        deductBillNew.setDeductAmount(deductAmount);
        return deductBillNew;
    }

}
