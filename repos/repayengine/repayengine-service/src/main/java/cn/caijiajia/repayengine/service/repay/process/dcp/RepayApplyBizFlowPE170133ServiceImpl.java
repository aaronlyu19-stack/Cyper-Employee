package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.IncomeBillStatusEnum;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.repayment.IncomeBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.assetbank.FundInComeNotifyService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @description: 获取入账明细
 * @author: wuqingwu
 * @create: 2024/04/11 10:59
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170133)
public class RepayApplyBizFlowPE170133ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private FundInComeNotifyService fundInComeNotifyService;
    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170133;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext.getBo());
        } catch (Exception e) {
            RE_LOG.warn(e, "获取资方入账明细「PE170133」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyBo repayApplyBo) {

        RepaymentIncomeBill repaymentIncomeBill = repaymentIncomeBillService.getByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo());
        if(repaymentIncomeBill == null){
            throw REExceptionUtils.newClientException(ErrorCode.INCOME_BILL_STATUS_ERROR);
        }
         if(repaymentIncomeBill.getIncomeStatus().isFinished()){
             return;
        }
        if(!repaymentIncomeBill.getIncomeStatus().isIncoming()){
            throw REExceptionUtils.newClientException(ErrorCode.INCOME_BILL_STATUS_ERROR);
        }
        String incomeBillNo = repaymentIncomeBill.getIncomeBillNo();
        IncomeBillExtInfo incomeBillExtInfo = repaymentIncomeBill.fetchExtInfo();
        //资方扣款时，以扣款单流水号查询明细。
        if(incomeBillExtInfo != null && StringUtils.isNotBlank(incomeBillExtInfo.getDeductBillNo())){
            incomeBillNo = incomeBillExtInfo.getDeductBillNo();
        }

        List<StagePlanRepayComponent> stagePlanRepayComponentList = fundInComeNotifyService.queryIncomeDetail(repaymentIncomeBill.getAssetBank().name(), incomeBillNo);

        repaymentIncomeBillService.updateByIncomeBillNo(repayApplyBo.getCurrentIncomeBillNo(),
                RepaymentIncomeBill.builder().incomeStatus(IncomeBillStatusEnum.INCOME_SUCCESS)
                        .fundIncomeDetail(JSON.toJSONString(stagePlanRepayComponentList))
                        .build());
        List<StagePlanRepayComponent> repayComponentList = stagePlanRepayComponentList.stream()
                .filter(item -> !IncomeNotifyDetailResp.IncomeStatus.IGNORE.name().equals(item.getFundIncomeStatus()))
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(repayComponentList)){
            return;
        }
        repayComponentList.forEach(item -> {
            item.setRepayScene(repaymentIncomeBill.getRepayScene());
        });
        if(CollectionUtils.isEmpty(repayApplyBo.getStagePlanRepayComponentList())){
            repayApplyBo.setStagePlanRepayComponentList(repayComponentList);
            return;
        }
        repayApplyBo.getStagePlanRepayComponentList().addAll(repayComponentList);
    }

}

