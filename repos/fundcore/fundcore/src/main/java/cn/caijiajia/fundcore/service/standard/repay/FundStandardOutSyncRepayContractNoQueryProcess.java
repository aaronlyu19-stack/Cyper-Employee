package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncReq;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncResponse;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 还款同步协议号结果查询
 *
 * @author liuchenglong
 * @date 2023/07/28/15:14
 */
@Slf4j
@Service
public class FundStandardOutSyncRepayContractNoQueryProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayReq repayReq = repayTransBo.getRepayReq();
            String bank = repayReq.getBank();
            ContractNoSyncReq req = ContractNoSyncReq.builder()
                    .bank(bank)
                    .creditContractInfo(repayTransBo.getCreditContractInfo())
                    .dataJson(repayTransBo.getDataJson())
                    .syncContractNoApplyNo(repayTransBo.getSyncContractNoApplyNo())
                    .build();

            ContractNoSyncResponse response = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_NO_SYNC_QUERY,
                    JSONObject.toJSONString(req),
                    ContractNoSyncResponse.class);

            if (response == null || StatusEnum.PROCESS.equals(response.getStatus())) {
                return createPausedProcessResult("同步协议号查询未成功，等待重试");
            }

            if (!Objects.equals(response.getStatus(), StatusEnum.SUCCESS)) {
                repayTransBo.setRepayResult(RepayResult.builder()
                        .status(StatusEnum.FAIL)
                        .retCode(String.valueOf(ErrorResponse.CONTRACT_NO_SYNC_FAIL_CODE))
                        .retMsg(ErrorResponse.CONTRACT_NO_SYNC_FAIL_MSG)
                        .build());
                processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("同步协议号查询异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("同步协议号查询异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
