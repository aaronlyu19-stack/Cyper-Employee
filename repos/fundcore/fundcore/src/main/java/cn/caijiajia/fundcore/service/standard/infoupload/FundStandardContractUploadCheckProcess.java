package cn.caijiajia.fundcore.service.standard.infoupload;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.contract.transit.ContractTransitService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import static cn.caijiajia.fundcore.enums.BizSupportEnum.CREDIT;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.BEFORE;

/**
 * 判断（授信前、放款前）文件是否上传完成
 *
 * @author chenghong
 * @date 2023/12/08/10:30
 */
@Slf4j
@Service
public class FundStandardContractUploadCheckProcess extends AutoNameProcess<LendTransBo> {

    private static final String CONTRACT_TRANSFER = "fundcore:contract:migrate:%s:%s:%s:%s";

    private static final String CONTRACT_FILE_TRANSFER_QUERY = "fundcore:contract:migrateTransfer:%s:%s:%s:%s";

    @Autowired
    private ContractTransitService contractTransitService;

    @Autowired
    protected RedisSerivce redisSerivce;

    @Autowired
    protected Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        if (contractTransitService.contractMigrateFundSwitch(lendTransBo.getBank())) {
            if (processContext.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY).equals(BEFORE)
                    && processContext.getFacts().get(DecisionInputConstant.FACT_STANDARD_UPLOAD_INFO_FLAG).equals(YesNoEnum.YES.name())) {

                String contractMigrateSerial = String.format(CONTRACT_TRANSFER, processContext.getFacts().get(BizFlowFactsConstants.ACTION_PHASE_KEY),
                        processContext.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY), lendTransBo.getStageOrderNo(), lendTransBo.getBank());

                String contractFileTransferQuery = String.format(CONTRACT_FILE_TRANSFER_QUERY, processContext.getFacts().get(BizFlowFactsConstants.ACTION_PHASE_KEY),
                        processContext.getFacts().get(BizFlowFactsConstants.TIME_PHASE_KEY),lendTransBo.getStageOrderNo(),lendTransBo.getBank());
                if(StringUtils.isNotBlank(redisSerivce.get(contractMigrateSerial))){
                    if(lendTransBo.getBank().equals(BankEnum.CITICCFC.name())
                            && StringUtils.isNotBlank(redisSerivce.get(contractFileTransferQuery))){
                        //中信消金协议需要文件传输通知查询状态为"SUCCESS"
                        redisSerivce.delete(new String[]{contractMigrateSerial,contractFileTransferQuery});
                        return createSuccessProcessResult();
                    }else if(!lendTransBo.getBank().equals(BankEnum.CITICCFC.name())){
                        if(redisSerivce.get(contractMigrateSerial).equals(YesNoEnum.YES.name())){
                            processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.SUCCESS);
                        }else{
                            processContext.addFact(DecisionInputConstant.FACT_CHECK_UPLOAD_DATA_RESULT, StatusEnum.FAIL);
                            setFailResultIfNecessary(lendTransBo, processContext.getFacts());}
                            redisSerivce.delete(new String[]{contractMigrateSerial});
                            return createSuccessProcessResult();
                    }
                }
            }
        }
        return createPausedProcessResult("FundStandardContractUploadCheckProcess文件未上传完成", true);
    }

    private void setFailResultIfNecessary(LendTransBo lendTransBo, Map<String, Object> facts) {
        try {
            if (noNeedFailResult(lendTransBo.getBank())) {
                // 不需要失败结果，立即返回（默认需要，不需要需单独配置）
                return;
            }

            if (Objects.equals(facts.get(BizFlowFactsConstants.ACTION_PHASE_KEY), CREDIT.name())
                    && Objects.equals(facts.get(BizFlowFactsConstants.TIME_PHASE_KEY), BEFORE)
                    && lendTransBo.getLendProcess().getCreditResult() == null) {
                // 授信前失败，若授信结果缺失，则补充失败原因
                lendTransBo.getLendProcess().setCreditResult(CreditApplyResult.builder()
                        .uid(lendTransBo.getUid()).bank(lendTransBo.getBank())
                        .status(StatusEnum.FAIL)
                        .retMsg("协议上传失败")
                        .build());
            }
            if (Objects.equals(facts.get(BizFlowFactsConstants.ACTION_PHASE_KEY), LEND.name())
                    && Objects.equals(facts.get(BizFlowFactsConstants.TIME_PHASE_KEY), BEFORE)
                    && lendTransBo.getLendProcess().getLendResult() == null) {
                // 放款前失败，若放款结果缺失，则补充失败原因
                lendTransBo.getLendProcess().setLendResult(QuotaHandleResult.builder()
                        .status(StatusEnum.FAIL)
                        .retMsg("协议上传失败")
                        .build());
            }
        } catch (Exception e) {
            log.warn("FundStandardContractUploadCheckProcess setFailResultIfNecessary error, bizSerial:{}",
                    lendTransBo.getBizSerial(), e);
        }
    }

    private boolean noNeedFailResult(String bank) {
        List<String> bankList = configs.getBankAssetidList().get("esignMigrationFailResultNoNeed");
        return CollectionUtils.isNotEmpty(bankList) && bankList.contains(bank);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}