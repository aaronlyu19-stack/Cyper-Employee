package cn.caijiajia.repayengine.service.deduct.util;

import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 由于扣款单类型不同，故做此兼容
 * 原则上，此类需与 {@link DeductBillSplitter} 同时变更
 *
 * @author liMingLiang
 * @date 2020/12/15
 */
@Slf4j
@Service
public class DeductBillSplitterDeprecated {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;

    @Autowired
    private RepayEngineFunctions functions;

    public List<BaseDeductBill> splitAmountForPaymentLimit(BaseDeductBill deductBill, PayToolItem payToolItem) {
        List<Integer> amountList;
        if (BooleanUtils.isTrue(deductBill.fetchExtInfo().getCanSplit())) {
            String bizCode = deductBill.fetchExtInfo().getBizCode();
            if (bizCode == null) {
                bizCode = functions.getPaymentBizCode(deductBill.fetchExtInfo(), deductBill.getAssetBank());
            }
            amountList = repaymentBillSplitter.safetySplitByAmount(deductBill.getUid(), deductBill.getDeductAmount(), payToolItem.getPayNo(), bizCode);
            deductBill.fetchExtInfo().setMultiShare(Boolean.FALSE);
            deductBill.fetchExtInfo().setPaymentDeductForFailed(Boolean.FALSE);
        } else {
            amountList = Lists.newArrayList(deductBill.getDeductAmount());
        }
        if (amountList.stream().mapToInt(Integer::intValue).sum() != deductBill.getDeductAmount()) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL.getMsg() + " : " + deductBill.getDeductAmount(), amountList));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL, deductBill.getDeductAmount());
        }
        return doSplitByAmountList(deductBill, amountList);
    }

    private List<BaseDeductBill> doSplitByAmountList(BaseDeductBill deductBill, List<Integer> amountList) {
        if (CollectionUtils.size(amountList) > 1) {
            List<BaseDeductBill> splitDeductBillList = splitAmountForDeductBill(deductBill, amountList);
            splitDeductBillList.forEach(item -> refreshDeductBillForPostSplitAmount(deductBill, item));
            return splitDeductBillList;
        }
        refreshDeductBillForPostSplitAmount(deductBill);
        return Lists.newArrayList(deductBill);
    }

    /**
     * 有些内容在限额拆单场景后不应存在，需要移除
     *
     * @param sourceDeductBill 原待废弃的扣款单
     * @param targetDeductBill 新扣款单
     */
    private void refreshDeductBillForPostSplitAmount(BaseDeductBill sourceDeductBill, BaseDeductBill targetDeductBill) {
        refreshDeductBillForPostSplitAmount(targetDeductBill);
        // 限额拆单后，分期信息无法和DeductBill相关联
        targetDeductBill.fetchExtInfo().setRelationDeductBillNo(sourceDeductBill.getDeductBillNo());
        targetDeductBill.fetchExtInfo().setMessage("限额拆单重新生成扣款单");
    }

    private void refreshDeductBillForPostSplitAmount(BaseDeductBill targetDeductBill) {
        targetDeductBill.fetchExtInfo().setCanSplit(Boolean.FALSE);
        targetDeductBill.fetchExtInfo().setSplitFinishedByAmountLimit(Boolean.TRUE);
    }

    private List<BaseDeductBill> splitAmountForDeductBill(BaseDeductBill deductBill, List<Integer> amountList) {
        String deductBillStr = JSON.toJSONString(deductBill);
        List<BaseDeductBill> deductBillList = new ArrayList<>(amountList.size());
        for (Integer amount : amountList) {
            BaseDeductBill deductBillItem = JSON.parseObject(deductBillStr, BaseDeductBill.class);
            deductBillItem.setDeductBillNo(IDUtils.genUUID());
            deductBillItem.setIncomeSerialNo(deductBillItem.getDeductBillNo());
            deductBillItem.setRealDeductAmount(0);
            deductBillItem.setDeductAmount(amount);
            deductBillList.add(deductBillItem);
        }
        return deductBillList;
    }
}
