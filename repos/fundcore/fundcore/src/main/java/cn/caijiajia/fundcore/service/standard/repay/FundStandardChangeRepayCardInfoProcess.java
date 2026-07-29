package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.factory.CheckNeedChangeBindCardServiceFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.ChangeRepayCardResult;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 变更还款卡
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardChangeRepayCardInfoProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CheckNeedChangeBindCardServiceFactory factory;

    @Autowired
    private Configs configs;

    private static final List<String> ALL_REPAY_NEED_CHANGE_CARD_BANK = Lists.newArrayList(BankEnum.XYXJ.name());

    /**
     * 如果变更还款卡失败，则还款流程失败
     */
    private final String CHANGE_REPAY_CARD_FAIL_FLOW_FAIL = "changeRepayCardFailRepayFailed";

    /**
     * 如果变更，网关返回null，则流程继续的资方
     */
    private final String CHANGE_REPAY_CARD_FAIL_CONTINUE_FLOW = "changeRepayCardFailContinueFlow";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        try {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
            if (!stageOrder.getLendCardNo().equals(repayTransBo.getRepayReq().getCardNo()) || ALL_REPAY_NEED_CHANGE_CARD_BANK.contains(repayTransBo.getBank())) {
                ChangeRepayCardResult result = factory.changeRepayCard(repayTransBo);
                if (result != null) {
                    switch (result.getStatus()) {
                        case SUCCESS:
                            return createSuccessProcessResult();
                        case FAIL:
                            if (configs.getBankAssetidList().containsKey(CHANGE_REPAY_CARD_FAIL_FLOW_FAIL)
                                    && configs.getBankAssetidList().get(CHANGE_REPAY_CARD_FAIL_FLOW_FAIL).contains(repayTransBo.getBank())) {
                                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                                RepayResult repayResult = RepayResult.builder()
                                        .status(StatusEnum.FAIL)
                                        .retMsg("换绑卡异常")
                                        .build();
                                repayTransBo.setRepayResult(repayResult);
                            }

                            return createSuccessProcessResult();
                        default:
                            return createPausedProcessResult("变更默认卡未返回终态");
                    }
                } else {
                    // 如果网关返回为空，且资方是众邦则认为成功
                    if (configs.getBankAssetidList().containsKey(CHANGE_REPAY_CARD_FAIL_CONTINUE_FLOW)
                            && configs.getBankAssetidList().get(CHANGE_REPAY_CARD_FAIL_CONTINUE_FLOW).contains(repayTransBo.getBank())) {
                        return createSuccessProcessResult();
                    }
                }

            } else {
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("变更默认卡未返回终态");
        }
        return createPausedProcessResult("变更默认卡未返回终态");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
