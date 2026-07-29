package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @description: 保存扣款单
 * @author: wuqingwu
 * @create: 2024/04/08 16:53
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160090)
public class RepayApplyBizFlowPE160090ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IDeductBillService deductBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE160090;
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "保存扣款单「PE160090」异常");
            throw e;
        }
        return createSuccessProcessResult();

    }

    private void dealProcess(RepayApplyContext repayContext) {
        List<DeductBill> currentDeductBillList = repayContext.getBo().getCurrentDeductBillList();
        currentDeductBillList.forEach(item ->{
            //策略输出异常时且没有使用兜底 paychannl为SYSTEM
            if(PayChannel.SYSTEM.equals(item.getPayChannel())){
                //非回灌场景直接置为失败
                if(!PayType.isSuccessRecharge(item.getPayType())){
                    item.setDeductStatus(DeductStatus.DEDUCT_FAILED);
                    item.setDeductDesc(DeductStatus.DEDUCT_FAILED.getCaption());
                    item.fetchExtInfo().setMessage(ErrorCode.REPAY_YIDUN_CONF_ERROR.getMsg());
                    item.fetchExtInfo().setStandardCode(CommonConst.DEFAULT_STANDART_CODE);
                } else {
                    //回灌场景更新paychannel为DOCKING
                    item.setPayChannel(PayChannel.DOCKING);
                }
            }
        });

        deductBillService.batchSaveDeductBill(currentDeductBillList, CommonConst.REPAY_ENGINE);

    }

    @Override
    public void postProcess(RepayContext repayContext) {
        try {
            if (repayContext instanceof RepayApplyContext) {
                RepayApplyContext repayApplyContext = (RepayApplyContext) repayContext;
                RepayApplyBo repayApplyBo = repayApplyContext.getBo();
                BaseRepaymentBill repaymentBill= RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());

                repaymentBill.setDeductChannelStrategyBoList(null);
                repayApplyBo.setCurrentDeductBillList(null);
            }
        } catch (Exception e) {
            log.warn("上下文bizflow流程清理异常,{}", e.getMessage());
        }

    }

}
