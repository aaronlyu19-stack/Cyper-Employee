package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.IContractNoSyncService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 还款协议号同步
 *
 * @Author wangjingyuan
 * @Date 2020/11/25 6:03 下午
 * @Version 1.0
 **/
@Slf4j
public class RepayContractNoSyncProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private IContractNoSyncService contractNoSyncService;

    /**
     * 同步签约协议号
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            contractNoSyncService.syncContractNo(repayTransBo.getBank(), repayTransBo.getRepayReq().getCardNo(), repayTransBo.getUid(), LendTransBo.builder().build());
            processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("扣款协议号同步失败", e);
            repayTransBo.setRepayResult(RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retCode(String.valueOf(ErrorResponse.CONTRACT_NO_SYNC_FAIL_CODE))
                    .retMsg(ErrorResponse.CONTRACT_NO_SYNC_FAIL_MSG)
                    .build());
            processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }
    }
}
