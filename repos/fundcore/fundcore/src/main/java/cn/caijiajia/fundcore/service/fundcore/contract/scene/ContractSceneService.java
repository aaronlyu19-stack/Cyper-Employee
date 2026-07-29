package cn.caijiajia.fundcore.service.fundcore.contract.scene;

import cn.caijiajia.esign.common.bo.StaticMappingRuleResp;
import cn.caijiajia.esign.common.bo.TemplateByStaticMappingRuleForm;
import cn.caijiajia.esign.common.enums.EquityModelEnum;
import cn.caijiajia.esign.common.enums.JointModelEnum;
import cn.caijiajia.esign.feignclient.EsignFeignDelegator;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.equityorder.EquityOrderService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.contract.common.constant.ScenePeriodsEnum.*;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.CREDIT;
import static cn.caijiajia.fundcore.enums.BizSupportEnum.LEND;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.AFTER;
import static cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants.BEFORE;

/**
 * 协议场景
 *
 * @author liuchenglong
 * @date 2023/10/24/10:48
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContractSceneService {

    private final Configs configs;
    private final EsignFeignDelegator esignFeignDelegator;
    private final JointLoanService jointLoanService;
    private final EquityOrderService equityOrderService;

    private static final String SCENE_PERIOD = "scenePeriod";

    public List<String> queryContractSceneTime(LendTransBo lendTransBo, String guaranteeModel) {
        TemplateByStaticMappingRuleForm form = new TemplateByStaticMappingRuleForm();
        form.setBanks(Lists.newArrayList(lendTransBo.getBank()));
        form.setAssetIds(Lists.newArrayList(lendTransBo.getAssetId()));
        form.setSceneCode("LOAN_STEP");
        if (StringUtils.isNotBlank(guaranteeModel)) {
            form.setGuaranteeModels(Collections.singletonList(guaranteeModel));
        }
        // 联合贷模式
        form.setJointModel(jointLoanService.isJointLoan(lendTransBo.getLendProcess(), lendTransBo.getLendForm()) ? JointModelEnum.JOINT.name() : JointModelEnum.NOT_JOINT.name());

        form.setEquityModel(equityOrderService.ifUserEquity(lendTransBo) ? EquityModelEnum.HAS_EQUITY.toString() : EquityModelEnum.NO_EQUITY.toString());
        List<StaticMappingRuleResp> ruleRespList = esignFeignDelegator.queryStaticMappingRuleTemplates(form);
        if (CollectionUtils.isEmpty(ruleRespList)) {
            return new ArrayList<>();
        }
        return ruleRespList.stream()
                .filter(v -> MapUtils.isNotEmpty(v.getRule())
                        && StringUtils.isNotBlank(v.getRule().get(SCENE_PERIOD))
                        && Objects.equals(v.getFixed(), Boolean.FALSE))
                .map(v -> v.getRule().get(SCENE_PERIOD))
                .collect(Collectors.toList());
    }

    public List<SparklingStrategyOutBo.FileGenerateConfig> assembleContractScene(LendTransBo lendTransBo,
                                                                                 String guaranteeModel,
                                                                                 List<SparklingStrategyOutBo.FileGenerateConfig> fileGenerateConfigs) {
        // Esign获取开关未打开或影像件更新流程，则不做处理
        if (!contractSceneFromEsignSwitch(lendTransBo) || (lendTransBo.getBizSupport() == BizSupportEnum.ID_CARD_CHANGE_NOTIFY)) {
            return fileGenerateConfigs;
        }
        List<String> scenePeriodList = queryContractSceneTime(lendTransBo, guaranteeModel);
        if (CollectionUtils.isEmpty(scenePeriodList)) {
            return fileGenerateConfigs;
        }

        String contract = "contract";
        String transferType = "";
        if (CollectionUtils.isNotEmpty(fileGenerateConfigs)) {
            transferType = fileGenerateConfigs.stream()
                    .filter(v -> (Objects.equals(v.getFileType(), contract) && StringUtils.isNotBlank(v.getTransferType())))
                    .map(SparklingStrategyOutBo.FileGenerateConfig::getTransferType)
                    .findFirst()
                    .orElse("");
        }

        List<SparklingStrategyOutBo.FileGenerateConfig> contractConfigs = new ArrayList<>();
        if (scenePeriodList.contains(CREDIT_BANK_B.name())) {
            // 授信前
            contractConfigs.add(buildFileGenerateConfig(contract, CREDIT.name(), BEFORE, transferType));
        }
        if (scenePeriodList.contains(CREDIT_BANK_AS.name()) || scenePeriodList.contains(CREDIT_BANK_AF.name())) {
            // 授信后
            contractConfigs.add(buildFileGenerateConfig(contract, CREDIT.name(), AFTER, transferType));
        }
        if (scenePeriodList.contains(LEND_BANK_B.name())) {
            // 放款前
            contractConfigs.add(buildFileGenerateConfig(contract, LEND.name(), BEFORE, transferType));
        }
        if (scenePeriodList.contains(LEND_BANK_AS.name()) || scenePeriodList.contains(LEND_BANK_AF.name())) {
            // 放款后
            contractConfigs.add(buildFileGenerateConfig(contract, LEND.name(), AFTER, transferType));
        }
        if (CollectionUtils.isEmpty(contractConfigs)) {
            return fileGenerateConfigs;
        }

        // 拼装非协议配置，已经添加了场景的协议配置
        List<SparklingStrategyOutBo.FileGenerateConfig> finalFileGenerateConfigs = fileGenerateConfigs.stream()
                .filter(v -> !Objects.equals(v.getFileType(), contract))
                .collect(Collectors.toList());
        finalFileGenerateConfigs.addAll(contractConfigs);
        return finalFileGenerateConfigs;
    }

    private SparklingStrategyOutBo.FileGenerateConfig buildFileGenerateConfig(String fileType, String actionPhase,
                                                                              String timePhase, String transferType) {
        SparklingStrategyOutBo.FileGenerateConfig fileGenerateConfig = new SparklingStrategyOutBo.FileGenerateConfig();
        fileGenerateConfig.setFileType(fileType);
        fileGenerateConfig.setActionPhase(actionPhase);
        fileGenerateConfig.setTimePhase(timePhase);
        fileGenerateConfig.setTransferType(transferType);
        return fileGenerateConfig;
    }

    public boolean contractSceneFromEsignSwitch(LendTransBo lendTransBo) {
        List<String> configBankList = Optional.ofNullable(configs.getBankAssetidList())
                .map(v -> v.get("contractSceneFromEsign"))
                .orElse(null);
        if (CollectionUtils.isEmpty(configBankList)) {
            // 不存在任何指定资方，则默认从Esign获取
            return true;
        }
        String key = lendTransBo.getBank() + "." + lendTransBo.getAssetId();
        // 配置了指定资方，则指定资方从Esign获取；未配置的资方，从fundcore策略获取
        return configBankList.contains(key) || configBankList.contains(lendTransBo.getBank());
    }
}
