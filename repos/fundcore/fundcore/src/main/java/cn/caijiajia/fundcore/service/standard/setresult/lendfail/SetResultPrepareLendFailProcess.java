package cn.caijiajia.fundcore.service.standard.setresult.lendfail;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.CommonRespCode;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * 置结果：预处理失败数据
 *
 * @Author wangjingyuan
 * @Date 2019-04-12 20:09
 * @Version 1.0
 **/
@Slf4j
@Component
public class SetResultPrepareLendFailProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private BfFlowService bfFlowService;

    /**
     * 授信失败结果处理
     *
     * @param context
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcessAction(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {

        Map<String, Object> facts = context.getFacts();
        StringBuilder stringBuilder = new StringBuilder();
        List<BfProcessInfo> bfProcessInfos = bfFlowService.queryProcessList(lendTransBo.getBizSerial());
        if (!CollectionUtils.isEmpty(bfProcessInfos)) {
            BfProcessInfo bfProcessInfo = bfProcessInfos.get(0);
            String name = bfProcessInfo.getName();
            stringBuilder.append(name);
            stringBuilder.append(":");
        }
        stringBuilder.append("卡单置失败");
        if (facts.containsKey(DecisionInputConstant.FACT_FLOW_PHASE_COMMON) && BizSupportEnum.CREDIT.name().equals(facts.get(DecisionInputConstant.FACT_FLOW_PHASE_COMMON))) {
            CreditApplyResult creditApplyResult = CreditApplyResult.builder()
                    .status(StatusEnum.FAIL)
                    .reason(stringBuilder.toString())
                    .build();
            lendTransBo.getLendProcess().setCreditResult(creditApplyResult);

        } else {
            // 授信失败则处理放款结果为失败
            QuotaHandleResult quotaHandleResult = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL).orderNo(lendTransBo.getStageOrderNo())
                    .retCode(CommonRespCode.FLOW_ERROR.getMsg())
                    .retMsg(stringBuilder.toString())
                    .build();
            lendTransBo.getLendProcess().setLendResult(quotaHandleResult);
        }
        return createSuccessProcessResult();

    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}