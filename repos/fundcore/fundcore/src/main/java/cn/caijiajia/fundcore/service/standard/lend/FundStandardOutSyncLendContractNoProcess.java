package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncReq;
import cn.caijiajia.fundcore.bo.credit.ContractNoSyncResponse;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BankTokenService;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static cn.caijiajia.fundcore.constant.CommonConstant.LEND_CONTRACT_NO_NOT_BLOCK;

/**
 * Created by huangshimin on 2022-05-24.
 */
@Slf4j
@Service
public class FundStandardOutSyncLendContractNoProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    private BankTokenService bankTokenService;

    @Autowired
    private ContractNoSyncService contractNoSyncService;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        try {
            LendForm lendForm = lendTransBo.getLendForm();
            ContractNoSyncReq req = ContractNoSyncReq.builder()
                    .bank(lendForm.getBank())
                    .creditContractInfo(lendTransBo.getCreditContractInfo())
                    .dataJson(lendTransBo.getDataJson())
                    .stageOrderNo(lendForm.getStageOrderNo())
                    .applyNo(lendTransBo.getLendProcess().getApplyNo())
                    .build();
            req.setToken(bankTokenService.getBankToken(lendForm.getBank()));

            if (BankEnum.ZJRCBANK.name().equals(lendTransBo.getBank())) {
                List<String> channelList = commonConfigs.getPaySignInfosList().get(lendTransBo.getBank()).get("paySignInfos");
                AtomicBoolean anyFailure = new AtomicBoolean(false);
                Map<String, CreditContractInfo> paySignInfos = contractNoSyncService.getContractNo(lendTransBo.getLendForm().getDebitCardNo());
                paySignInfos.forEach((key, value) -> {
                    if (channelList.contains(key)) {
                        req.setCreditContractInfo(value);
                        ContractNoSyncResponse response = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CONTRACT_NO_SYNC,
                                JSONObject.toJSONString(req),
                                ContractNoSyncResponse.class);
                        if (response == null || !StatusEnum.SUCCESS.equals(response.getStatus())) {
                            anyFailure.set(true);
                        }
                    }
                });
                if (anyFailure.get()) {
                    return createPausedProcessResult("同步协议号未成功，等待重试");
                }
                return createSuccessProcessResult();
            }

            ContractNoSyncResponse response = fundGatewayAdaptor.sendMsg(lendForm.getBank(), TransCodeEnum.CONTRACT_NO_SYNC,
                    JSONObject.toJSONString(req),
                    ContractNoSyncResponse.class);

            //非阻塞同步协议号资方直接业务流成功
            if (configs.getBankAssetidList().containsKey(LEND_CONTRACT_NO_NOT_BLOCK)
                    && configs.getBankAssetidList().get(LEND_CONTRACT_NO_NOT_BLOCK).contains(lendTransBo.getBank())) {
                return createSuccessProcessResult();
            }


            if (response == null || StatusEnum.PROCESS.equals(response.getStatus())) {
                return createPausedProcessResult("同步协议号未成功，等待重试");
            }

            if (response.getStatus() == StatusEnum.FAIL) {
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder().status(StatusEnum.FAIL).retMsg("协议号同步失败").build());
                processContext.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            }

            return createSuccessProcessResult();
        } catch (Exception e) {
            if (configs.getBankAssetidList().containsKey(LEND_CONTRACT_NO_NOT_BLOCK)
                    && configs.getBankAssetidList().get(LEND_CONTRACT_NO_NOT_BLOCK).contains(lendTransBo.getBank())) {
                return createSuccessProcessResult();
            }
            log.warn("同步协议号异常,bizSerial={}", lendTransBo.getLendForm().getBizSerial(), e);
            return createPausedProcessResult("同步协议号异常");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
