package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.assemble.element.domainobj.channelcore.api.*;
import cn.caijiajia.assemble.element.domainobj.channelcore.api.field.ContactConfigInfo;
import cn.caijiajia.assemble.element.domainobj.channelcore.api.module.contract.ContractConfigModule;
import cn.caijiajia.channelcoreapi.config.*;
import cn.caijiajia.channelcoreapi.config.ChannelPartnerConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.contract.ContractScene;
import cn.caijiajia.channelcoreapi.domain.contract.ContractDefaultSelectBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractForcePopupBO;
import cn.caijiajia.channelcoreapi.domain.contract.ContractMergeBO;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 资产配置转换器
 *
 * @author liuchenglong
 * @date 2025-04-15 17:41
 */
@Mapper(builder = @Builder(disableBuilder = true),
        imports = {Optional.class, Objects.class},
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface ChannelConfigMapping {

    ChannelConfigMapping INSTANCE = Mappers.getMapper(ChannelConfigMapping.class);

    /**
     * 转换资产配置-渠道基础配置
     *
     * @param channelBasicInfo 基础环节配置
     * @return 渠道基础配置
     */
    @Mapping(target = "productCode", source = "basicConfigModule.productCd")
    @Mapping(target = "businessType", source = "basicConfigModule.businessType")
    ChannelBaseConfig convertToChannelBaseConfig(ChannelBasicInfo channelBasicInfo);


    /**
     * 转换资产配置-撞库配置
     *
     * @param accessPhase 撞库环节配置
     * @return 撞库配置
     */
    @Mapping(target = "accessType", source = "accessConfigModule.accessType")
    @Mapping(target = "accessLightList", source = "accessConfigModule.accessLightList")
    @Mapping(target = "accessStrategy", source = "accessConfigModule.accessStrategy")
    @Mapping(target = "accessTimeout", source = "accessConfigModule.accessTimeout")
    @Mapping(target = "nextAccessTimeAfterPass", source = "accessConfigModule.nextAccessTimeAfterPass")
    @Mapping(target = "nextAccessTimeAfterReject", source = "accessConfigModule.nextAccessTimeAfterReject")
    @Mapping(target = "accessFactor", source = "accessConfigModule.accessFactor")
    AccessConfig convertToAccessConfig(ChannelAccessPhase accessPhase);

    /**
     * 转换资产配置-授信配置
     *
     * @param creditPhase 授信环节配置
     * @param techConfig  技术配置
     * @return 授信配置
     */
    @Mapping(target = "supplier", source = "creditPhase.creditConfigModule.supplier")
    @Mapping(target = "nextApplyTimeAfterReject", source = "creditPhase.creditConfigModule.nextApplyTimeAfterReject")
    @Mapping(target = "creditResultSmsSend", source = "creditPhase.creditConfigModule.creditResultSmsSend")
    @Mapping(target = "creditResultNotifyUrl", source = "techConfig.creditTechConfigModule.creditResultNotify")
    @Mapping(target = "imageDownloadType", source = "techConfig.imageTechConfigModule.imageDownloadType")
    @Mapping(target = "imageDownloadUrl", source = "techConfig.imageTechConfigModule.imageDownloadUrl")
    @Mapping(target = "quotaAndFeeChangeNotify", source = "techConfig.quotaTechConfigModule.quotaAndFeeChangeNotify")
    @Mapping(target = "quotaExpiredNotify", source = "techConfig.quotaTechConfigModule.quotaExpiredNotify")
    @Mapping(target = "userBlockedNotify", source = "techConfig.userTechConfigModule.userBlockedNotify")
    @Mapping(target = "userClosedNotify", source = "techConfig.userTechConfigModule.userClosedNotify")
    @Mapping(target = "creditIdcardOcrSwitch", source = "creditPhase.creditConfigModule.creditIdcardOcrSwitch")
    CreditConfig convertToCreditConfig(ChannelCreditPhase creditPhase, ChannelTechConfig techConfig);

    /**
     * 转换资产配置-绑卡配置
     *
     * @param bindCardPhase 绑卡环节配置
     * @param techConfig    技术配置
     * @return 绑卡配置
     */
    @Mapping(target = "checkVcodeInterval", source = "bindCardPhase.bindCardConfigModule.checkVcodeInterval")
    @Mapping(target = "signedAndSendCode",
            expression = "java(Optional.ofNullable(bindCardPhase)" +
                    ".map(ChannelBindCardPhase::getBindCardConfigModule)" +
                    ".map(v->Objects.equals(v.getSignedAndSendCode(), \"Y\"))" +
                    ".orElse(false))")
    BindCardConfig convertToBindCardConfig(ChannelBindCardPhase bindCardPhase, ChannelTechConfig techConfig);

    /**
     * 转换资产配置-借款配置
     *
     * @param lendPhase       借款环节配置
     * @param techConfig      技术配置
     * @param operationConfig 业务配置
     * @return 借款配置
     */
    @Mapping(target = "lendStageList", source = "lendPhase.lendConfigModule.lendStageList")
    @Mapping(target = "defaultLendStage", source = "lendPhase.lendConfigModule.defaultLendStage")
    @Mapping(target = "productCode", source = "lendPhase.lendConfigModule.productCode")
    @Mapping(target = "lendRouteCacheSwitch", source = "lendPhase.lendConfigModule.lendRouteCacheSwitch")
    @Mapping(target = "lendRouteCacheInterval", source = "lendPhase.lendConfigModule.lendRouteCacheInterval")
    @Mapping(target = "minLoanAmount", expression = "java(lendPhase != null && lendPhase.getLendConfigModule() != null && lendPhase.getLendConfigModule().getMinLoanAmount() != null ? lendPhase.getLendConfigModule().getMinLoanAmount() * 100 : null)")
    @Mapping(target = "maxLoanAmount", expression = "java(lendPhase != null && lendPhase.getLendConfigModule() != null && lendPhase.getLendConfigModule().getMaxLoanAmount() != null ? lendPhase.getLendConfigModule().getMaxLoanAmount() * 100 : null)")
    @Mapping(target = "loanAmountStep", expression = "java(lendPhase != null && lendPhase.getLendConfigModule() != null && lendPhase.getLendConfigModule().getLoanAmountStep() != null ? lendPhase.getLendConfigModule().getLoanAmountStep() * 100 : null)")
    @Mapping(target = "supportCouponTypes", source = "lendPhase.lendConfigModule.supportCouponTypes")
    @Mapping(target = "notNeedLendBindAsset", source = "lendPhase.lendConfigModule.notNeedLendBindAsset")
    @Mapping(target = "lendBindCardImmediately", source = "lendPhase.lendConfigModule.lendBindCardImmediately")
    @Mapping(target = "imageOCRSwitch", source = "lendPhase.lendConfigModule.imageOCRSwitch")
    @Mapping(target = "lendSecondBindCardMode", source = "lendPhase.lendConfigModule.lendSecondBindCardMode")
    @Mapping(target = "lendResultSmsSend", source = "lendPhase.lendConfigModule.lendResultSmsSend")
    @Mapping(target = "lendResultNotify", source = "techConfig.lendTechConfigModule.lendResultNotify")
    @Mapping(target = "lendAuditResultNotify", source = "techConfig.lendTechConfigModule.lendAuditResultNotify")
    @Mapping(target = "repayPlanNotify", source = "techConfig.lendTechConfigModule.lendRepayPlanNotify")
    @Mapping(target = "loanBindAssignedPayChannel", source = "lendPhase.lendConfigModule.loanBindAssignedPayChannel")
    @Mapping(target = "loanAssignedPayChannelList", source = "lendPhase.lendConfigModule.loanAssignedPayChannelList")
    @Mapping(target = "loanBindCardTimes", source = "lendPhase.lendConfigModule.loanBindCardTimes")
    @Mapping(target = "imageDownloadType", source = "techConfig.imageTechConfigModule.imageDownloadType")
    @Mapping(target = "imageDownloadUrl", source = "techConfig.imageTechConfigModule.imageDownloadUrl")
    @Mapping(target = "loanIdcardOcrSwitch", source = "lendPhase.lendConfigModule.loanIdcardOcrSwitch")
    @Mapping(target = "equityGrayRatio", source = "operationConfig.equityManageModule.equityGrayRatio")
    @Mapping(target = "equityCoolTime", source = "operationConfig.equityManageModule.equityCoolTime")
    @Mapping(target = "equityOpenStatusNotify", source = "techConfig.equityTechConfigModule.equityOpenStatusNotify")
    @Mapping(target = "equityPayStatusNotify", source = "techConfig.equityTechConfigModule.equityPayStatusNotify")
    @Mapping(target = "equityRefundStatusNotify", source = "techConfig.equityTechConfigModule.equityRefundStatusNotify")
    @Mapping(target = "equityGrayType", source = "operationConfig.equityManageModule.equityGrayType")
    @Mapping(target = "equityGrayUidList", source = "operationConfig.equityManageModule.equityGrayUidList")
    @Mapping(target = "supportLendModelList", source = "lendPhase.lendConfigModule.supportLendModelList")
    @Mapping(target = "channelPricingUpper", source = "lendPhase.lendConfigModule.channelPricingUpper")
    LendConfig convertToLendConfig(ChannelLendPhase lendPhase, ChannelTechConfig techConfig, ChannelOperationManage operationConfig);


    /**
     * 转换资产配置-还款配置
     *
     * @param repayPhase 还款环节配置
     * @param techConfig 技术配置
     * @return 还款配置
     */
    @Mapping(target = "canPrepay", source = "repayPhase.repayConfigModule.canPrepay")
    @Mapping(target = "canModifyPrepaymentFlagByOrder", source = "repayPhase.repayConfigModule.canModifyPrepaymentFlagByOrder")
    @Mapping(target = "repayAmountVerificationEnabled", source = "repayPhase.repayConfigModule.repayAmountVerificationEnabled")
    @Mapping(target = "notNeedRepayBindAsset", source = "repayPhase.repayConfigModule.notNeedRepayBindAsset")
    @Mapping(target = "repayBindCardImmediately", source = "repayPhase.repayConfigModule.repayBindCardImmediately")
    @Mapping(target = "repaySmsSend", source = "repayPhase.repayConfigModule.repaySmsSend")
    @Mapping(target = "repayRemindSmsSend", source = "repayPhase.repayConfigModule.repayRemindSmsSend")
    @Mapping(target = "manualDeductOrderinfoShow", source = "repayPhase.repayConfigModule.manualDeductOrderinfoShow")
    @Mapping(target = "offlineDeductOrderinfoShow", source = "repayPhase.repayConfigModule.offlineDeductOrderinfoShow")
    @Mapping(target = "autoDeductOrderinfoShow", source = "repayPhase.repayConfigModule.autoDeductOrderinfoShow")
    @Mapping(target = "channelCheckMainSwitch", source = "repayPhase.repayConfigModule.channelCheckMainSwitch")
    @Mapping(target = "loanCheckMainSwitch", source = "repayPhase.repayConfigModule.loanCheckMainSwitch")
    @Mapping(target = "loanCheckTrialSwitch", source = "repayPhase.repayConfigModule.loanCheckTrialSwitch")
    @Mapping(target = "supportEarlySettleOnLendingDate", source = "repayPhase.earlySettleCheckModule.supportEarlySettleOnLendingDate")
    @Mapping(target = "supportEarlySettleOnRepayDate", source = "repayPhase.earlySettleCheckModule.supportEarlySettleOnRepayDate")
    @Mapping(target = "supportEarlySettleAfterRepayAdvance", source = "repayPhase.earlySettleCheckModule.supportEarlySettleAfterRepayAdvance")
    @Mapping(target = "supportEarlySettle", source = "repayPhase.earlySettleCheckModule.supportEarlySettle")
    @Mapping(target = "supportRepayAdvance", source = "repayPhase.repayAdvanceCheckModule.supportRepayAdvance")
    @Mapping(target = "supportEarlyPartRepay", source = "repayPhase.repayAdvanceCheckModule.supportEarlyPartRepay")
    @Mapping(target = "singlePeriodIntertemporalEarlyRepay", source = "repayPhase.repayAdvanceCheckModule.singlePeriodIntertemporalEarlyRepay")
    @Mapping(target = "supportOverdueRepay", source = "repayPhase.overdueRepayCheckModule.supportOverdueRepay")
    @Mapping(target = "supportRepayOnBillingDate", source = "repayPhase.normalRepayCheckModule.supportRepayOnBillingDate")
    @Mapping(target = "supportPartOverdueRepay", source = "repayPhase.overdueRepayCheckModule.supportPartOverdueRepay")
    @Mapping(target = "supportPartRepayOnBillingDate", source = "repayPhase.normalRepayCheckModule.supportPartRepayOnBillingDate")
    @Mapping(target = "supportEarlyRepayMultiPeriod", source = "repayPhase.repayAdvanceCheckModule.supportEarlyRepayMultiPeriod")
    @Mapping(target = "supportMultiOverdueRepayInOne", source = "repayPhase.overdueRepayCheckModule.supportMultiOverdueRepayInOne")
    @Mapping(target = "supportOverdueNormalRepayInOne", source = "repayPhase.overdueRepayCheckModule.supportOverdueNormalRepayInOne")
    @Mapping(target = "supportOverdueEarlySettleNotificationOne", source = "repayPhase.overdueRepayCheckModule.supportOverdueEarlySettleNotificationOne")
    @Mapping(target = "supportEarlySettleOnLastPlan", source = "repayPhase.earlySettleCheckModule.supportEarlySettleOnLastPlan")
    @Mapping(target = "supportOverdueEarlySettleRepayInOne", source = "repayPhase.overdueRepayCheckModule.supportOverdueEarlySettleRepayInOne")
    @Mapping(target = "repayResultNotifyUrl", source = "techConfig.repayTechConfigModule.repayResultNotify")
    @Mapping(target = "repayPlanNotify", source = "techConfig.repayTechConfigModule.repayPlanNotify")
    @Mapping(target = "repayBindAssignedPayChannel", source = "repayPhase.repayConfigModule.repayBindAssignedPayChannel")
    @Mapping(target = "repayAssignedPayChannelList", source = "repayPhase.repayConfigModule.repayAssignedPayChannelList")
    RepayConfig convertToRepayConfig(ChannelRepayPhase repayPhase, ChannelTechConfig techConfig);

    /**
     * 转换资产配置-协议配置
     *
     * @param techConfig 技术配置
     * @return 协议配置
     */
    @Mapping(target = "contractAuthSecret", source = "techConfig.contractTechConfigModule.contractAuthSecret")
    @Mapping(target = "contractAuthExpireInterval", source = "techConfig.contractTechConfigModule.contractAuthExpireInterval")
    @Mapping(target = "postLoanContractViewType", source = "techConfig.contractTechConfigModule.postLoanContractViewType")
    ContractConfig convertToContractConfig(ChannelTechConfig techConfig);

    /**
     * 更新资产配置-协议配置
     *
     * @param contractPhase  协议环节配置
     * @param contractConfig 协议配置
     */
    default void updateContractConfig(ChannelContractPhase contractPhase, ContractConfig contractConfig) {
        List<ContactConfigInfo> contactConfigInfoList = Optional.ofNullable(contractPhase)
                .map(ChannelContractPhase::getContractConfigModule)
                .map(ContractConfigModule::getContactConfigInfoList)
                .orElse(null);
        if (CollectionUtils.isEmpty(contactConfigInfoList)) {
            return;
        }
        Map<String, ContractMergeBO> creditContractMergeMap = Maps.newHashMap();
        Map<String, ContractMergeBO> lendContractMergeMap = Maps.newHashMap();
        Map<String, ContractMergeBO> cardContractMergeMap = Maps.newHashMap();

        Map<String, ContractDefaultSelectBO> contractSelectMap = Maps.newHashMap();
        Map<String, ContractForcePopupBO> contractForcePopupMap = Maps.newHashMap();
        for (ContactConfigInfo contactConfigInfo : contactConfigInfoList) {
            // 默认勾选
            contractSelectMap.put(contactConfigInfo.getContractCode(),
                    new ContractDefaultSelectBO()
                            .setDefaultSelect(Indicator.getByName(contactConfigInfo.getDefaultSelect()))
                            .setShowSelect(Indicator.getByName(contactConfigInfo.getShowSelect())));
            // 强弹
            contractForcePopupMap.put(contactConfigInfo.getContractCode(),
                    new ContractForcePopupBO()
                            .setForcePopup(Indicator.getByName(contactConfigInfo.getForcePopup()))
                            .setPopupTime(contactConfigInfo.getPopupTime()));
            ContractScene contractScene = ContractScene.getByDesc(contactConfigInfo.getContractScene());
            Indicator mergeContract = Indicator.getByName(contactConfigInfo.getMergeContract());
            // 未匹配到协议场景 or 未合并，不处理
            if (contractScene == null || !Indicator.isTrue(mergeContract)) {
                continue;
            }
            switch (contractScene) {
                case APPLY_STEP:
                    creditContractMergeMap.put(contactConfigInfo.getContractCode(), new ContractMergeBO()
                            .setTemplateCode(contactConfigInfo.getContractMergeCode())
                            .setTitle(contactConfigInfo.getDisplayNameAfterMerge()));
                    break;
                case LOAN_STEP:
                    lendContractMergeMap.put(contactConfigInfo.getContractCode(), new ContractMergeBO()
                            .setTemplateCode(contactConfigInfo.getContractMergeCode())
                            .setTitle(contactConfigInfo.getDisplayNameAfterMerge()));
                    break;
                case BINDCARD_STEP:
                    cardContractMergeMap.put(contactConfigInfo.getContractCode(), new ContractMergeBO()
                            .setTemplateCode(contactConfigInfo.getContractMergeCode())
                            .setTitle(contactConfigInfo.getDisplayNameAfterMerge()));
                    break;
                default:
            }
        }
        contractConfig = Optional.ofNullable(contractConfig).orElse(new ContractConfig());
        contractConfig.setContractSelectMap(contractSelectMap);
        contractConfig.setContractForcePopupMap(contractForcePopupMap);
        contractConfig.setCreditContractMergeMap(creditContractMergeMap);
        contractConfig.setCardContractMergeMap(cardContractMergeMap);
        contractConfig.setLendContractMergeMap(lendContractMergeMap);
    }


    /**
     * 渠道配置
     *
     * @param channelPartnerConfig 撞库环节配置
     * @return 撞库配置
     */
    @Mapping(target = "channelCode", source = "channelPartnerConfig.channelCode")
    @Mapping(target = "channelName", source = "channelPartnerConfig.channelName")
    @Mapping(target = "channelAttribute", source = "channelPartnerConfig.channelAttribute")
    @Mapping(target = "channelAssetId", source = "channelPartnerConfig.channelAssetId")
    @Mapping(target = "channelAssetName", source = "channelPartnerConfig.channelAssetName")
    ChannelPartnerConfig convertToChannelPartnerConfig(cn.caijiajia.assemble.element.domainobj.channelcore.api.ChannelPartnerConfig channelPartnerConfig);

}
