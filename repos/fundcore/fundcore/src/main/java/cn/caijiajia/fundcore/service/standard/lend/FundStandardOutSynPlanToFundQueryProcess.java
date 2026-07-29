package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_NEED_SYN_PLAN_TO_FUND_QUERY;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_SYN_PLAN_TO_FUND_RESULT;
import static cn.caijiajia.fundcore.enums.StatusEnum.FAIL;
import static cn.caijiajia.fundcore.enums.StatusEnum.SUCCESS;

/**
 * 同步还款计划给资方，结果查询
 *
 * @author liuchenglong
 * @date 2023/07/28/14:54
 */
@Slf4j
@Service
public class FundStandardOutSynPlanToFundQueryProcess extends AbstractStandardBizFlowProcess<JSONObject> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<JSONObject> processContext, JSONObject context) {
        String bank = context.getString("bank");

        CommonResult commonResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.REPAY_PLAN_SYNC_QUERY,
                JSON.toJSONString(context), CommonResult.class);

        if (commonResult != null && Objects.equals(SUCCESS, commonResult.getStatus())) {
            processContext.addFact(FACT_SYN_PLAN_TO_FUND_RESULT, SUCCESS);
            return createSuccessProcessResult();
        }
        if (commonResult != null && Objects.equals(FAIL, commonResult.getStatus())) {
            // 查询失败后，可能需要重新发起同步申请，此处将需要查询fact移除
            processContext.addFact(FACT_NEED_SYN_PLAN_TO_FUND_QUERY, YesNoEnum.NO);
            processContext.addFact(FACT_SYN_PLAN_TO_FUND_RESULT, FAIL);
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("还款计划推送资方查询未成功，等待重试");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
