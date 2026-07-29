package cn.caijiajia.repayengine.service.repay.impl;

import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.IRepayInfoTransctionalService;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @description: 还款保存
 * @author: wuqingwu
 * @create: 2021/07/30 18:55
 */
@Service
@Slf4j
public class IRepayInfoTransctionalServiceImpl implements IRepayInfoTransctionalService {

    @Autowired
    private IRepayApplyService repayApplyService;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepaymentBillService repaymentBillService;


    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    @Override
    public void batchUpdateRepayApplyAndBills(RepayApplyContext repayContext) {
        // 数据库状态校验
        if (!repayContext.getBo().getRepayStatus().isInit()) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_DATABASE_CONFUSION);
        }
        List<BaseRepaymentBill> repaymentBillList = repayContext.getBo().getRepaymentBillList();
        repaymentBillList.forEach(item ->{
            if(item.getLightAssetFinishedflag() == null || !item.getLightAssetFinishedflag()){
                item.setRepayStatus(RepayStatus.FAILURE);
                item.getDeductBillList().forEach(deductBill -> {
                    deductBill.setDeductStatus(DeductStatus.ABORTED);
                    deductBill.setPayChannel(PayChannel.SYSTEM);
                    deductBill.setRealDeductAmount(0);
                    deductBill.fetchExtInfo().setHandleFinished(true);
                });
            }
        });
        List<BaseDeductBill> deductBillList = Lists.newArrayList();
        repayContext.getBo().getRepaymentBillList()
                .forEach(repaymentBill -> deductBillList.addAll(repaymentBill.getDeductBillList()));
        // 数据库更新
        repayApplyService.updateForPreRepay(repayContext.getBo().getRepayApplyNo(), repayContext.getBo().getRepayAmount());
        repaymentBillService.batchSave(repayContext.getBo().getRepaymentBillList());
        deductBillService.batchSave(deductBillList);
    }
}
