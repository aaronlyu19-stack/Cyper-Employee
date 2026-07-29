package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import cn.caijiajia.repayengineapi.service.repo.RepayApplyService;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 请求幂等
 * @description: 请求幂等
 * @author: wuqingwu
 * @create: 2024/09/11 18:35
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN110010)
public class RepayApplyBizFlowPN110010ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private RepayApplyService repayApplyService;
    @Autowired
    private DeductBillService deductBillService;

    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN110010;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        //还款申请校验
        RepayApply repayApply = repayApplyService.getByBizSerial(repayContext.getBizSerial(), false);
        if (repayApply != null) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_APPLY_REDUNDANCY);
        }
        //扣款流水校验
        if(repayContext.getDeductInfoBo() != null && StringUtils.isNotBlank(repayContext.getDeductInfoBo().getDeductBizSerialNo())){
            DeductBill deductBill = deductBillService.getByDeductBillNo(repayContext.getDeductInfoBo().getDeductBizSerialNo());
            if (deductBill != null) {
                throw REExceptionUtil.newServerException(ErrorCode.REPAY_DEDUCT_BILL_SERIAL_REPEAT);
            }
        }

        return createSuccessProcessResult();
    }

}
