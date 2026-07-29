package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.deduct.dto.RepaymentBillSeqStorage;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillDeductibleSelector;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.util.DateUtil;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Date;
import java.util.List;

/**
 * @description: 选择扣款单执行扣款
 * @author: wuqingwu
 * @create: 2023/09/08 14:54
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170015)
public class RepayApplyBizFlowPH170015ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170015;
    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        List<DeductBill> deductBillList = deductBillService.getByRepaymentBillNo(repayContext.getBo().getCurrentRepaymentBillNo());
        RepaymentBillSeqStorage.DeductBillSeqStorage deductBillSeqStorage = DeductBillDeductibleSelector.calcDeductBillSeqStorageDeductible(deductBillList);

        //添加还款视图埋点
        repayFlowTraceProxy.dealRepayDeduct(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());
        repayFlowTraceProxy.deductSelect(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        if (deductBillSeqStorage != null) {
            String currentDeductBillNo = deductBillSeqStorage.getDeductBillNo();
            DeductBill currentDeductBill = deductBillList.stream()
                    .filter(deductBill -> StringUtils.equals(currentDeductBillNo, deductBill.getDeductBillNo()))
                    .findFirst()
                    .orElseThrow(() -> REExceptionUtils.newClientException(ErrorCode.REPAY_APPLY_NOT_DEDUCT_BILL));

            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, false);
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_FUND_ERALY_INCOME, calFundEarlyIncome(repayContext.getBo(),currentDeductBill));
            repayContext.getBo().setCurrentDeductBillNo(deductBillSeqStorage.getDeductBillNo());

            deductBillService.updateStatus(currentDeductBillNo, DeductStatus.PRE_DEDUCT, DeductStatus.PRE_DEDUCT.getCaption(), CommonConst.REPAY_ENGINE);

        } else {
            processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_DEDUCT_FINISHED, true);
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_FUND_ERALY_INCOME);
            repayContext.getBo().setCurrentDeductBillNo(null);
        }
    }

    /**
     * 校验是否需要资方先入账回灌客账
     * 条件
     * 1、配置内的资金包
     * 2、所还分期包含未逾期分期
     * 则需要回灌
     * @param repayApplyBo 数据对象
     * @param currentDeductBill 当前扣款单
     * @return 是否回灌
     */
    private boolean calFundEarlyIncome(RepayApplyBo repayApplyBo, DeductBill currentDeductBill) {
        if(!configFunctions.needFundIncomeEarly(currentDeductBill.getAssetBank(),currentDeductBill.fetchExtInfo().getAssetId())){
            return false;
        }

        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        //当前时间
        Date currentTime = DateUtil.getNowDate();
        //未逾期分期数
        long count = repaymentBill.getStageOrderItemList().stream()
                .map(StageOrderItem::getStagePlanItemList)
                .flatMap(Collection::stream)
                .filter(item -> item.getRepaymentDate() != null && DateUtil.compareDate(currentTime, item.getRepaymentDate()) <= 0)
                .count();
        //存在未逾期分期
        return count > 0;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
