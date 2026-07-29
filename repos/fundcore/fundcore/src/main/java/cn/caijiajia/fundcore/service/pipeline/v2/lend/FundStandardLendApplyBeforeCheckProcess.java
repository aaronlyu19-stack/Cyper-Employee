package cn.caijiajia.fundcore.service.pipeline.v2.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.credit.CreditContractInfo;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.sync.ContractNoSyncService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
public class FundStandardLendApplyBeforeCheckProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private ContractNoSyncService contractNoSyncService;
    @Autowired
    private CommonConfigs commonConfigs;
    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {

        //借款时，签署过还呗宝付的均同步给银行，如果取不到协议号，放款失败
        Map<String, CreditContractInfo> paySignInfos = contractNoSyncService.getContractNo(lendTransBo.getLendForm().getDebitCardNo());
        if(CollectionUtils.isEmpty(paySignInfos)){
            processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.FAIL);
            setFailLendResult(lendTransBo);
            return createSuccessProcessResult();
        }

        if(!CollectionUtils.isEmpty(commonConfigs.getPaySignInfosList().get(lendTransBo.getBank()))){
            if(paySignInfos.keySet().stream().filter(e ->
                    commonConfigs.getPaySignInfosList().get(lendTransBo.getBank()).get("paySignInfos").contains(e)).count() > 0){
                processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.SUCCESS);
            }else{
                processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.FAIL);
                setFailLendResult(lendTransBo);
            }
        }else{
            //兼容sparkling取数逻辑
            SparklingStrategyOutBo.FundConfiguration fundConfiguration = Optional.ofNullable(lendTransBo.getSparklingStrategyOutBo())
                    .map(SparklingStrategyOutBo::getFundConfiguration).orElse(null);

            if(fundConfiguration != null && !CollectionUtils.isEmpty(fundConfiguration.getCardNoContractChannel())){
                List<CreditContractInfo> creditContractInfoList = fundConfiguration.getCardNoContractChannel().stream().filter(paySignInfos::containsKey).map(paySignInfos::get).collect(Collectors.toList());
                if(CollectionUtils.isEmpty(creditContractInfoList)){
                    processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.FAIL);
                    setFailLendResult(lendTransBo);
                }else{
                    processContext.addFact(DecisionInputConstant.FACT_CONTRACT_NO_SYNC, StatusEnum.SUCCESS);
                }
            }
        }
        return createSuccessProcessResult();
    }

    private void setFailLendResult(LendTransBo lendTransBo){
        lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                .status(StatusEnum.FAIL)
                .retMsg("取不到协议号，放款失败")
                .orderNo(lendTransBo.getLendForm().getStageOrderNo())
                .build());
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
