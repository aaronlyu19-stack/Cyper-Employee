package cn.caijiajia.repayengineapi.bizflow.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.api.constant.BizFlowConst;
import cn.caijiajia.repayengine.common.api.enums.DeductWay;
import cn.caijiajia.repayengineapi.bizflow.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengineapi.bizflow.context.RepayFlowContext;
import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.service.deduct.DeductCommonService;
import cn.caijiajia.repayengineapi.service.repo.DeductBillService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 分账金额计算
 *
 * @author: wuqingwu
 * @create: 2025/05/30 10:37
 */
@Slf4j
@Component(BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170010)
public class RepayApplyBizFlowPN170010ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private DeductBillService deductBillService;
    @Autowired
    private DeductCommonService deductCommonService;


    @Override
    public String getName() {
        return BizFlowConst.REPAY_APPLY_PROCESS_NODE_PN170010;
    }


    @Override
    protected ProcessResult process(RepayFlowContext repayContext) {
        //查询扣款单
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayContext.getBizSerial());
        if(CollectionUtils.isEmpty(deductBillList) || deductBillList.stream().noneMatch(item -> DeductWay.XD_DEDUCT.equals(item.fetchExtInfo().getDeductWayEnum()))){
            return createSuccessProcessResult();
        }
        List<DeductBill> initDeductBills = deductBillList.stream().filter(item -> DeductWay.XD_DEDUCT.equals(item.fetchExtInfo().getDeductWayEnum())).collect(Collectors.toList());

        //执行分账计算，//此处存在隐藏含义，deductBillList只能是一个扣款单，后续如多扣款单，需要按照订单获取对应的试算结果。
        initDeductBills.forEach(deductBill -> {
            deductCommonService.splitAmount(deductBill,repayContext.getRepayTrialRespBoList());
        });
        return createSuccessProcessResult();
    }


}
