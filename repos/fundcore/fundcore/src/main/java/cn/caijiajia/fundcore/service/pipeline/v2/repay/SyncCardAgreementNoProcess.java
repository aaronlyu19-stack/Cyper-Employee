package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncReq;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncResponse;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 协议支付同步
 */
@Slf4j
@Service
public class SyncCardAgreementNoProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private ContractNoSyncService contractNoSyncService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();
            if (repayTransBo.getDataJson() == null) {
                repayTransBo.setDataJson(new JSONObject());
            }
            repayTransBo.getDataJson().put("repayApplyNo", repayTransBo.getRepayApplyNo());

            //获取签约信息
            List<CreditContractInfo> contractInfoList = contractNoSyncService.queryCreditContractInfos(bank, repayTransBo.getRepayReq().getCardNo());

            ContractNoSyncReq req = ContractNoSyncReq.builder()
                    .bank(bank)
                    .creditContractInfo(contractInfoList.get(0))
                    .dataJson(repayTransBo.getDataJson())
                    .build();

            ContractNoSyncResponse response = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_NO_SYNC,
                    JSONObject.toJSONString(req),
                    ContractNoSyncResponse.class);
            if (response.getStatus() != StatusEnum.SUCCESS) {
                throw new CjjClientException(ErrorResponse.CONTRACT_NO_SYNC_FAIL_CODE, ErrorResponse.CONTRACT_NO_SYNC_FAIL_MSG);
            }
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

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}

