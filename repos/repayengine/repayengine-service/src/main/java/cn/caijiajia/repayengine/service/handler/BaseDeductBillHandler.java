package cn.caijiajia.repayengine.service.handler;


import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductBillType;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author lujie
 * @date 2019-08-27 14:19:02
 */
@Service("baseDeductBillHandler")
public class BaseDeductBillHandler {

    //TODO 重点改造对象
    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;

    @Autowired
    private PayToolsHandler payToolsHandler;

    /**
     * 依据支付工具进行拆分扣款单
     *
     * @param repaymentBillList 还款单列表
     * @param payToolItemList   支付工具列表
     */
    public void createByPayTools(List<BaseRepaymentBill> repaymentBillList, BankEnum assetBank, List<PayToolItem> payToolItemList) {
        //TODO 此处有改进空间，只需要对所有的支付工具进行扣款优先级排序，其中兜底支付工具优先级配置较低即可实现
        for (BaseRepaymentBill repaymentBill : repaymentBillList) {
            //获取兜底支付工具，兜底支付工具默认银行卡支付
            List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);
            List<PayToolItem> unReservedPayToolList = (List<PayToolItem>) CollectionUtils.subtract(payToolItemList, reservedPayToolList);
            //使用非兜底支付工具进行拆分扣款单
            splitDeductBillByPayTools(repaymentBill, unReservedPayToolList);
            //使用兜底支付工具进行拆分扣款单
            splitDeductBillByReservedPayTools(repaymentBill, assetBank, reservedPayToolList);
        }
    }

    /**
     * 依据支付工具进行拆分扣款单
     *
     * @param repaymentBillList 还款单列表
     * @param payToolItemList   支付工具列表
     */
    public void createByPayToolsV2(List<BaseRepaymentBill> repaymentBillList, List<PayToolItem> payToolItemList) {
        for (BaseRepaymentBill repaymentBill : repaymentBillList) {
            // 获取兜底支付工具，兜底支付工具默认银行卡支付
            List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);
            List<PayToolItem> unReservedPayToolList = (List<PayToolItem>) CollectionUtils.subtract(payToolItemList, reservedPayToolList);
            // 使用非兜底支付工具进行拆分扣款单
            splitDeductBillByPayTools(repaymentBill, unReservedPayToolList);
            // 使用兜底支付工具进行拆分扣款单
            splitDeductBillByReservedPayToolsV2(repaymentBill, reservedPayToolList);
        }
    }

    private void splitDeductBillByReservedPayToolsV2(BaseRepaymentBill repaymentBill, List<PayToolItem> reservedPayToolList) {
        // 有剩余待扣除金额，且兜底支付工具不存在
        if (repaymentBill.getUnSplitAmount() > 0 && CollectionUtils.isEmpty(reservedPayToolList)) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_PAY_TOOL_AMOUNT_ERROR, "remainAmount：" + repaymentBill.getUnSplitAmount() + ", " + JSON.toJSONString(repaymentBill));
        }

        splitDeductBillByPayTools(repaymentBill, Lists.newArrayList(reservedPayToolList));
        if (repaymentBill.getUnSplitAmount() != 0) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_PAY_TOOL_AMOUNT_ERROR, "needSplitAmt:" + repaymentBill.getUnSplitAmount() + ", " + JSON.toJSONString(repaymentBill));
        }

    }

    /**
     * 使用兜底支付工具进行拆分扣款单
     */
    private void splitDeductBillByReservedPayTools(BaseRepaymentBill repaymentBill, BankEnum assetBank, List<PayToolItem> reservedPayToolList) {
        //有剩余待扣除金额，且兜底支付工具不存在
        if (repaymentBill.getUnSplitAmount() > 0 && CollectionUtils.isEmpty(reservedPayToolList)) {
            throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_PAY_TOOL_AMOUNT_ERROR, "remainAmount：" + repaymentBill.getUnSplitAmount() + ", " + JSON.toJSONString(repaymentBill));
        }

        //此处需要进行模板改造，兜底支付工具不一定只有银行卡，下述处理逻辑仅适用于银行卡
        for (PayToolItem reservedPayTool : reservedPayToolList) {
            // TODO 后续改造的重点 迁移到决策流，去除 DecisionRoute 相关逻辑和处理方法
            // 通过还款路由结合银行卡对剩余扣款金额进行拆分扣款
            List<Integer> unSplitAmountList = repaymentBillSplitter.splitByAmount(repaymentBill.getUid(), assetBank, repaymentBill.getUnSplitAmount(), reservedPayTool.getPayToolNo(), repaymentBill.fetchExtInfo());

            //通过还款路由依然无法彻底支付完成
            if (unSplitAmountList.stream().mapToInt(Integer::intValue).sum() != repaymentBill.getUnSplitAmount()) {
                throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL, "needSplitAmt:" + repaymentBill.getUnSplitAmount() + ", " + JSON.toJSONString(repaymentBill));
            }

            for (Integer splitAmount : unSplitAmountList) {
                repaymentBill.setUnSplitAmount(splitAmount);
                splitDeductBillByPayTools(repaymentBill, Lists.newArrayList(reservedPayToolList));
                if (repaymentBill.getUnSplitAmount() != 0) {
                    throw REExceptionUtils.newServerExceptionWithDevMsg(ErrorCode.REPAY_PAY_TOOL_AMOUNT_ERROR, "needSplitAmt:" + repaymentBill.getUnSplitAmount() + ", " + JSON.toJSONString(repaymentBill));
                }
            }
        }
    }


    /**
     * 通过非兜底支付工具拆分扣款单
     *
     * @param repaymentBill 还款单
     * @param payToolList   支持的支付工具列表
     * @return 当前还款单剩余应该扣款金额
     * @
     */
    private void splitDeductBillByPayTools(BaseRepaymentBill repaymentBill,
                                           List<PayToolItem> payToolList) {
        for (PayToolItem payToolItem : payToolList) {
            //当前支付工具可支付金额为 0，或者还款单剩余应扣款金额为 0
            if (payToolItem.getLimitedAmount() == 0 || repaymentBill.getUnSplitAmount() == 0) {
                continue;
            }
            //支付工具可支付金额充足,可一次性支付全部应支付金额
            if (payToolItem.getLimitedAmount() >= repaymentBill.getUnSplitAmount()) {
                repaymentBill.fetchExtInfos().add(buildByPayTool(payToolItem.buildPayTool(repaymentBill.getUnSplitAmount())));
                repaymentBill.setSplitAmount(repaymentBill.getSplitAmount() + repaymentBill.getUnSplitAmount());
                repaymentBill.setUnSplitAmount(0);
            } else {
                repaymentBill.fetchExtInfos().add(buildByPayTool(payToolItem.buildPayTool(payToolItem.getLimitedAmount())));
                repaymentBill.setSplitAmount(repaymentBill.getSplitAmount() + payToolItem.getLimitedAmount());
                repaymentBill.setUnSplitAmount(repaymentBill.getUnSplitAmount() - payToolItem.getLimitedAmount());
            }

        }
    }

    /**
     * 根据支付工具构造扣款单,涉及支付工具中payInstrumentNo的转换(如 cardId->cardNo,
     * accountId->accountNo,bizSerial->bizSerial)
     **/
    private BaseDeductBill buildByPayTool(PayToolItem payToolItem) {
        return BaseDeductBill.builder()
                .deductBillType(DeductBillType.NORMAL)
                .deductAmount(payToolItem.getLimitedAmount())
                .deductSeqNo(payToolsHandler.getPayToolPriority(payToolItem.getPayType()))
                .operator(CommonConst.REPAY_ENGINE)
                .payToolItem(PayToolItem.builder()
                        .payType(payToolItem.getPayType())
                        .payNo(payToolItem.getPayNo())
                        .payInstrumentNo(payToolItem.getPayToolNo())
                        .payedAmount(payToolItem.getPayedAmount())
                        .payableAmount(payToolItem.getPayableAmount())
                        .limitedAmount(payToolItem.getLimitedAmount())
                        .build())
                .build();
    }

}
