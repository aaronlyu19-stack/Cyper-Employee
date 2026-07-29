package cn.caijiajia.lendengine.lendapply.bizflow.process.resume;

import cn.caijiajia.bankgateway.common.req.LoanCoreRepayPlan;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.lendengine.util.EnumUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_NOTIFY_DOCKING_ORDER_INFO)
public class BfLendApplyNotifyDockingOrderInfoModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LoanCoreService loanCoreService;

    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;

    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        TnqBillRespFeignV2 tnqBillRespFeignV2 = loanCoreService.queryTnqBillV2(input.getUid(), lendApplyBo.getStageOrderNo());
        LoanCoreRepayPlan loanCoreRepayPlan = buildLoanCoreRepayPlan(tnqBillRespFeignV2);
        Boolean success = bankGatewayProxyService.loanRepayPlanNotify(loanCoreRepayPlan);
        if (BooleanUtils.isTrue(success)) {
            return createSuccessProcessResult();
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.NOTIFY_DOCKING_ORDER_INFO_EXCEPTION);
    }

    private LoanCoreRepayPlan buildLoanCoreRepayPlan(TnqBillRespFeignV2 tnqBillRespFeignV2) {
        if (CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList())
                || CollectionUtils.isEmpty(tnqBillRespFeignV2.getLoanList().get(0).getTermList())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PARSE_ORDER_INFO_EXCEPTION);
        }

        LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = tnqBillRespFeignV2.getLoanList().get(0);
        LoanCoreRepayPlan loanCoreRepayPlan = new LoanCoreRepayPlan();
        loanCoreRepayPlan.setBank(loanInfoNewItemFeignV2.getBank());
        loanCoreRepayPlan.setAssetId(loanInfoNewItemFeignV2.getAssetId());
        loanCoreRepayPlan.setUid(loanInfoNewItemFeignV2.getUid());
        loanCoreRepayPlan.setStageOrderNo(loanInfoNewItemFeignV2.getBillNo());
        loanCoreRepayPlan.setTotalStage(loanInfoNewItemFeignV2.getLoanTerm());
        loanCoreRepayPlan.setLoanList(loanInfoNewItemFeignV2.getTermList().stream()
                .map(this::buildLoanCoreItem)
                .collect(Collectors.toList())
        );
        return loanCoreRepayPlan;
    }

    private LoanCoreRepayPlan.LoanCoreItem buildLoanCoreItem(LoanTermNewItemFeignV2 loanTermNewItemFeignV2) {
        LoanCoreRepayPlan.LoanCoreItem loanCoreItem = new LoanCoreRepayPlan.LoanCoreItem();
        loanCoreItem.setStageNo(Integer.parseInt(loanTermNewItemFeignV2.getTermNo()));
        loanCoreItem.setTotalAmount(loanTermNewItemFeignV2.getSchdAmt());
        loanCoreItem.setRepayDate(loanTermNewItemFeignV2.getPmtDueDate());
        loanCoreItem.setLoanCoreBnpItemList(buildLoanCoreBnpItemList(loanTermNewItemFeignV2));
        return loanCoreItem;
    }

    private Map<BnpTypeEnum, LoanCoreRepayPlan.LoanCoreBnpItem> buildLoanCoreBnpItemList(LoanTermNewItemFeignV2 loanTermNewItemFeignV2) {
        Map<BnpTypeEnum, LoanCoreRepayPlan.LoanCoreBnpItem> map = Maps.newHashMap();
        for (LoanBnpNewItemFeignV2 loanBnpNewItemFeignV2 : loanTermNewItemFeignV2.getBnpList()) {
            LoanCoreRepayPlan.LoanCoreBnpItem loanCoreBnpItem = map.computeIfAbsent(EnumUtils.safetyConvert(BnpTypeEnum.class, loanBnpNewItemFeignV2.getBnpType()),
                    val -> new LoanCoreRepayPlan.LoanCoreBnpItem());
            loanCoreBnpItem.setShdAmount(loanBnpNewItemFeignV2.getSchdTotAmt());
            loanCoreBnpItem.setRebateAmount(loanBnpNewItemFeignV2.getSchdTotRebateAmt());
        }

        LoanCoreRepayPlan.LoanCoreBnpItem bnpItemInterest = map.computeIfAbsent(BnpTypeEnum.INTEREST,
                val -> new LoanCoreRepayPlan.LoanCoreBnpItem());
        bnpItemInterest.setCoopAmount(loanTermNewItemFeignV2.getCoupInt());
        LoanCoreRepayPlan.LoanCoreBnpItem bnpItemInterestGuaranteeFee = map.computeIfAbsent(BnpTypeEnum.GUARANTEE_FEE,
                val -> new LoanCoreRepayPlan.LoanCoreBnpItem());
        bnpItemInterestGuaranteeFee.setCoopAmount(loanTermNewItemFeignV2.getCoupGuarFee());
        return map;
    }
}
