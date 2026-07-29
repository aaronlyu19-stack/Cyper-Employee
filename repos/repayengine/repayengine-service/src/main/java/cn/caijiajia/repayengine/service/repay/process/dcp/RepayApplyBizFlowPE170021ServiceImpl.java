package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.req.RepayApplyReq;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.DeductService;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 执行扣款
 * @author: wuqingwu
 * @create: 2024/04/09 15:46
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170021)
public class RepayApplyBizFlowPE170021ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductService deductService;
    @Autowired
    private ConfigFunctions configFunction;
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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170021;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        String currentDeductBillNo = repayApplyBo.getCurrentDeductBillNo();
        BaseDeductBill currentDeductBill = deductBillService.getDeductBillByDeductBillNo(currentDeductBillNo);
        currentDeductBill.fetchExtInfo().setStageOrderWrapperList(repayContext.getStageOrderWrapperList());
        if(PayChannel.PAYMENT == (currentDeductBill.getPayChannel()) && PayType.DEBIT_CARD == currentDeductBill.getPayType()){
            Optional<RepayApplyReq.PayTool> cardPayToolItem = repayContext.getReq().getPayToolList().stream().filter(payToolItem -> payToolItem.getPayType() == PayType.DEBIT_CARD).findFirst();
            if(cardPayToolItem.isPresent() && StringUtils.isNotBlank(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE))){
                currentDeductBill.fetchExtInfo().setAuthCode(cardPayToolItem.get().fetchExtInfoMap().get(CommonConst.AUTH_CODE));
            }
        }
        //资方扣款并且配置走资金多订单扣款接口
        if(PayChannel.DOCKING == currentDeductBill.getPayChannel() && configFunction.fundMultiOrderRepay(currentDeductBill.getAssetBank(),currentDeductBill.fetchExtInfo().getAssetId())){
            Map<String, RepaymentBillHandleForDcp> map = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
            currentDeductBill.fetchExtInfo().setDcpEarlyRepayCurrPlanFlag(Boolean.TRUE);
            deductService.doMutilOrderDeduct(currentDeductBill,map.get(currentDeductBill.getRepaymentBillNo()));
            return createSuccessProcessResult();
        }
        deductService.doDeducting(currentDeductBill);
        return createSuccessProcessResult();
    }
}
