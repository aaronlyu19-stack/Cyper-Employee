package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import com.google.common.collect.Lists;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040060ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040060;
    }

    @Override
    public void destroy() {

    }

    /**
     * 扣款单 本金手续费提前结清手续费docking扣 其余payment扣处理
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();
        repaymentBillList.forEach(repaymentBill -> {
            List<BaseDeductBill> deductBillList = Lists.newArrayList();
            repaymentBill.getDeductBillList().forEach(deductBill -> {
                        if (!PayType.DEBIT_CARD.equals(deductBill.getPayType())) {
                            return;
                        }

                        // docking payment都需要扣
                        if (PayChannel.DOCKING == deductBill.getPayChannel()
                                && !configFunctions.deductByDocking(deductBill.getAssetBank())) {

                            // docking 扣款金额 本金+手续费
                            Integer dockingDeductAmount = IntegerUtil.add(
                                    deductBill.fetchExtInfo().getPrincipalAmount(),
                                    deductBill.fetchExtInfo().getFeeAmount()
                            );

                            // haier 银行提前结清手续费docking扣，其余payment扣，佳琪大佬确认
                            if(configFunctions.earlySettleDockingDeduct(deductBill.getAssetBank())){
                                dockingDeductAmount = IntegerUtil.add(dockingDeductAmount, deductBill.fetchExtInfo().getEarlySettleFee());
                            }

                            BaseDeductBill dockingDeductDeductBill = createNewDeductBillByRepayChannel(dockingDeductAmount, deductBill, DeductBillType.PRINCIPAL_INTEREST, PayChannel.DOCKING);

                            // payment 扣款金额 担保费+罚息+滞纳金
                            int paymentDeductAmount = deductBill.getDeductAmount() - dockingDeductAmount;
                            BaseDeductBill paymentDeductDeductBill = createNewDeductBillByRepayChannel(paymentDeductAmount, deductBill, DeductBillType.NORMAL, PayChannel.PAYMENT);

                            deductBillList.add(dockingDeductDeductBill);
                            if(paymentDeductDeductBill != null){
                                deductBillList.add(paymentDeductDeductBill);
                            }

                            // 生成新的扣款单后 原始扣款单作废
                            deductBill.setDeductStatus(DeductStatus.ABORTED);
                        }
                    }

            );
            List<BaseDeductBill> deductBills = deductBillList.stream().filter(deductBill -> deductBill != null).collect(Collectors.toList());
            repaymentBill.getDeductBillList().addAll(deductBills);
        });

        return createSuccessProcessResult();
    }

    private DeductBill createNewDeductBillByRepayChannel(int deductAmount, BaseDeductBill deductBill, DeductBillType deductBillType, PayChannel payChannel) {
        if(deductAmount <= 0){
            return  null;
        }
        DeductBill deductBillNew = new DeductBill();
        modelMapper.map(deductBill, deductBillNew);
        DeductBillExtInfo extInfo = DeductBillExtInfo.deepClone(deductBill.fetchExtInfo());
        deductBillNew.setExtInfo(extInfo);
        deductBillNew.setPayChannel(payChannel);
        deductBillNew.setDeductAmount(deductAmount);
        deductBillNew.setDeductSeqNo((DeductBillType.PRINCIPAL_INTEREST == deductBillType) ? 1 : 5);
        deductBillNew.setDeductBillType(deductBillType);
        return deductBillNew;
    }

}
