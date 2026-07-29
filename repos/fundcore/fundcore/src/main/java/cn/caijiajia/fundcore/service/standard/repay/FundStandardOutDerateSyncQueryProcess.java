package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_NEED_DERATE_SYNC_QUERY;
import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_DERATE_SYNC_RESULT;
import static cn.caijiajia.fundcore.enums.StatusEnum.FAIL;
import static cn.caijiajia.fundcore.enums.StatusEnum.SUCCESS;

/**
 * 减免信息同步结果查询
 *
 * @author liuchenglong
 * @date 2023/07/28/15:29
 */
@Slf4j
@Service
public class FundStandardOutDerateSyncQueryProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();
            CommonResult commonResult = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.DERATE_SYNC_QUERY,
                    JSON.toJSONString(repayTransBo), CommonResult.class);

            if (commonResult != null && Objects.equals(SUCCESS, commonResult.getStatus())) {
                // 减免调用成功
                repayTransBo.setDerateSuccess(true);
                processContext.addFact(FACT_DERATE_SYNC_RESULT, SUCCESS);
                return createSuccessProcessResult();
            }
            if (commonResult != null && Objects.equals(FAIL, commonResult.getStatus())) {
                // 失败后，需要重新调用减免申请，此处去除查询标识
                processContext.addFact(FACT_NEED_DERATE_SYNC_QUERY, YesNoEnum.NO);
                processContext.addFact(FACT_DERATE_SYNC_RESULT, FAIL);
                return createPausedProcessResult("减免信息同步查询失败");
            }
            return createPausedProcessResult("减免信息同步查询未成功，等待重试");
        } catch (Exception e) {
            log.warn("减免信息同步查询异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("减免信息同步查询异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
