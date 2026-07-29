package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.service.deduct.DeductCommonService;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 执行扣款
 * @author: wuqingwu
 * @create: 2024/09/23 11:19
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170021)
public class RepayApplyBizFlowPN170021ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillService deductBillService;
    @Autowired
    private DeductCommonService deductCommonService;
    @Autowired
    private GrayApiConfigs grayApiConfigs;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170021;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        RepayApply repayApply = repayContext.getRepayApply();
        //查询扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApply.getBizSerial());
        if(CollectionUtils.isEmpty(deductBillList) || deductBillList.stream().noneMatch(item -> item.getDeductStatus().isInit())){
            return createSuccessProcessResult();
        }
        List<DeductBill> initDeductBills = deductBillList.stream().filter(item -> item.getDeductStatus().isInit()).collect(Collectors.toList());
        //新流程灰度内。
        if(grayApiConfigs.getXdGrayDeductUidList().stream().anyMatch(repayApply.getUid()::startsWith)){
            //执行扣款
            initDeductBills.forEach(deductBill -> {
                deductCommonService.doDeducting(deductBill);
            });
            repayContext.setDeductGrayTag(Boolean.TRUE);
            repayContext.setDeductBillList(null);
            return createSuccessProcessResult();
        }
        //无需扣款，直接更新为扣款成功
        deductBillList.forEach(deductBill -> {
            deductBillService.updateDeductSuccess(deductBill.getDeductBillNo(),deductBill.getDeductAmount());
        });
        repayContext.setDeductBillList(null);
        return createSuccessProcessResult();
    }


}
