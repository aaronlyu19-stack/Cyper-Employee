package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.service.repaymentbill.dto.RepaymentBillSeqBo;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillSelector;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 筛选还款单
 * @author: wuqingwu
 * @create: 2024/04/18 14:11
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170010V1)
public class RepayApplyBizFlowPH170010V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170010V1;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyBo repayApplyBo = ((RepayApplyContext) processContext.getRequestParam()).getBo();


        //当前支付方式
        PayToolItem payToolItem = repayApplyBo.getPayToolItemList().stream().filter(item -> item.getPayType() == PayType.ALIPAY_SDK || item.getPayType() == PayType.WECHAT_PAY).findAny().orElse(repayApplyBo.getPayToolItemList().get(0));
        processContext.getFacts().put(RouteFactConstants.STRATEGY_PARAM_PAY_TYPE,payToolItem.getPayType().name());

        repayApplyBo.setInComeComponentList(null);
//        repayApplyBo.setStagePlanRepayComponentList(null);

        //筛选当前还款单
        List<BaseRepaymentBill> baseRepaymentBillList = RepaymentBillUtils.getRepaymentBillListByBaseNo(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillList());
        List<DeductBill> deductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo());
        if(CollectionUtils.isNotEmpty(deductBillList)){
            List<String> repaymentBillNoList = baseRepaymentBillList.stream().map(BaseRepaymentBill::getRepaymentBillNo).distinct().collect(Collectors.toList());
            deductBillList = deductBillList.stream().filter(deductBill -> repaymentBillNoList.contains(deductBill.getRepaymentBillNo())).collect(Collectors.toList());
        }
        RepaymentBillSeqBo repaymentBillSeqBo = RepaymentBillSelector.calRepaymentBillSeqBo(baseRepaymentBillList,deductBillList);
        if(repaymentBillSeqBo != null){
            processContext.getFacts().put(BizFlowConstants.REPAY_FINISHED, false);
            repayApplyBo.setCurrentRepaymentBillNo(repaymentBillSeqBo.getRepaymentBillNo());
            return;
        }

        //所有还款单处理完成
        processContext.getFacts().put(BizFlowConstants.REPAY_FINISHED, true);
        repayApplyBo.setCurrentRepaymentBillNo(null);

        //如果存在未处理的还款单。则置为废弃
        List<RepaymentBill> allRepaymentBillList = repaymentBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        List<String> repaymentBillNoList = baseRepaymentBillList.stream().map(BaseRepaymentBill::getRepaymentBillNo).distinct().collect(Collectors.toList());

        List<RepaymentBill> initRepaymentBillList = allRepaymentBillList.stream().filter(item -> item.getRepayStatus().isInit()
                                                    && repaymentBillNoList.contains(item.getRepaymentBillNo())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(initRepaymentBillList)){
            initRepaymentBillList.forEach(repaymentBill -> {
                repaymentBillService.updateStatus(repaymentBill.getRepaymentBillNo(), RepayStatus.INIT_ABORT,RepayStatus.INIT_ABORT.getCaption(), CommonConst.REPAY_ENGINE);
            });
        }
    }


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }

}
