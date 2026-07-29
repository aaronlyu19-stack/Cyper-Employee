package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.applycenter.common.constant.ApplyEducationEnum;
import cn.caijiajia.applycenter.common.constant.ApplyMarriageEnum;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.*;
import cn.caijiajia.channelcoreapi.constants.card.BindCardScene;
import cn.caijiajia.channelcoreapi.constants.card.SecondBindCardMode;
import cn.caijiajia.channelcoreapi.constants.credit.Education;
import cn.caijiajia.channelcoreapi.constants.credit.Marriage;
import cn.caijiajia.channelcoreapi.constants.credit.MonthlyIncomeLever;
import cn.caijiajia.channelcoreapi.constants.credit.WorkType;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendCheckStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.card.BindCardBO;
import cn.caijiajia.channelcoreapi.domain.card.ContractBO;
import cn.caijiajia.channelcoreapi.domain.card.ReBindCardCheckBO;
import cn.caijiajia.channelcoreapi.domain.card.SyncCardDataBO;
import cn.caijiajia.channelcoreapi.domain.credit.CreditApplyBO;
import cn.caijiajia.channelcoreapi.domain.credit.UserBaseInfo;
import cn.caijiajia.channelcoreapi.domain.equity.LendTrialBO;
import cn.caijiajia.channelcoreapi.domain.lend.*;
import cn.caijiajia.channelcoreapi.domain.repay.RepayPlanNoticeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCheckResultBO;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.LendTrialRecord;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import cn.caijiajia.lendengine.common.bo.BankInfoBo;
import cn.caijiajia.lendengine.common.bo.RepayPlanBo;
import cn.caijiajia.lendengine.common.bo.StageBoV3;
import cn.caijiajia.lendengine.common.constant.LendStatusCode;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 借款参数对象转换
 *
 * @author liuchenglong
 * @date 2025-02-17 14:26
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        imports = {LendCheckStatus.class, UUID.class, Optional.class, LocalDateTime.class, LocalDate.class, Date.class,
                BindCardScene.class, HashMap.class, SecondBindCardMode.class, StringUtils.class, DateUtil.class, JSON.class, Education.class, Marriage.class, MonthlyIncomeLever.class, WorkType.class, UserBaseInfo.class, ApplyEducationEnum.class, ApplyMarriageEnum.class},
        uses = CommonMapping.class)
public interface LendMapping {

    LendMapping INSTANCE = Mappers.getMapper(LendMapping.class);

    /**
     * 借款试算参数转换为借款校验对象
     *
     * @param lendCheckReq 借款试算参数
     * @return 借款校验对象
     */
    LendCheckBO convertToLendCheckBO(LendCheckReq lendCheckReq);

    /**
     * 借款试算参数转换为借款前置校验参数
     *
     * @param lendTrialApplyBO 借款试算参数
     * @return 借款前置校验参数
     */
    LendCheckBO convertToLendCheckBO(LendTrialApplyBO lendTrialApplyBO);

    /**
     * 借款提交参数转换为借款校验对象
     *
     * @param lendSubmitBO 借款提交参数
     * @return 借款校验对象
     */
    LendCheckBO convertToLendCheckBO(LendSubmitBO lendSubmitBO);

    /**
     * 借款参数对象转换：借款提交参数转换为借款上下文对象
     *
     * @param lendSubmitReq 借款提交参数
     * @return 借款上下文对象
     */
    @Mapping(target = "lendSerial", expression = "java(UUID.randomUUID().toString())")
    @Mapping(target = "channel", source = "channel")
    @Mapping(target = "lendSubmitBO", source = "lendSubmitReq")
    LendSubmitContext convertToLendSubmitContext(LendSubmitReq lendSubmitReq);

    /**
     * 借款试算参数转换为借款路由对象
     *
     * @param lendTrialApplyBO 借款试算参数
     * @return 借款路由对象
     */
    // sampan TODO 2025/2/25: lendSource 赋值取值
    @Mapping(target = "lendSource", expression = "java(StringUtils.isNotBlank(lendTrialApplyBO.getChannel()) && !lendTrialApplyBO.getChannel().contains(\"API_\") ? \"API_\" + lendTrialApplyBO.getChannel() : lendTrialApplyBO.getChannel())")
    @Mapping(target = "bizSerial", source = "channelLendTrialSerial")
    LendRouteBO convertToLendRouteBO(LendTrialApplyBO lendTrialApplyBO);

    List<LendRouteInfoBO.AssetBankBo> convertToAssetBankBoList(List<BankInfoBo> bankInfoBoList);

    List<LendRouteInfoBO.StageBo> convertToStageBoList(List<StageBoV3> stages);

    /**
     * 借款校验结果对象装换为借款前置检查响应参数
     *
     * @param lendCheckResultBO 借款校验结果对象
     * @return 借款前置检查响应参数
     */
    @Mapping(target = "msg", source = "lendCheckResultBO.msg")
    @Mapping(target = "lendCheckStatus", expression = "java(lendCheckResultBO.isPass() ? LendCheckStatus.P : LendCheckStatus.R)")
    LendCheckResp convertToLendCheckResp(LendCheckResultBO lendCheckResultBO);

    /**
     * 借款试算参数转换为LE借款试算对象
     *
     * @param lendTrialApplyBO 借款试算参数
     * @return LE借款试算对象
     */
    // sampan TODO 2025/2/25: lendSource 赋值取值
    @Mapping(target = "lendSource", expression = "java(StringUtils.isNotBlank(lendTrialApplyBO.getChannel()) && !lendTrialApplyBO.getChannel().contains(\"API_\") ? \"API_\" + lendTrialApplyBO.getChannel() : lendTrialApplyBO.getChannel())")
    @Mapping(target = "lendAmount", source = "amount")
    @Mapping(target = "bizSerial", source = "channelLendTrialSerial")
    LendEngineLendTrialBO convertToLendTrialBO(LendTrialApplyBO lendTrialApplyBO);

    /**
     * LE借款试算响应转换为借款试算结果参数
     *
     * @param leLendSchemeTrailResultBO LE借款试算响应
     * @return 借款试算结果参数
     */
    @Mapping(target = "interestRate", source = "customerIRRPreposition")
    @Mapping(target = "amount", source = "totalRepayAmount")
    @Mapping(target = "principal", source = "totalLendAmount")
    @Mapping(target = "fee", source = "totalFee")
    @Mapping(target = "warrantyFee", source = "totalWarrantyFee")
    @Mapping(target = "repayPlanList", source = "repayPlans")
    LendTrialResultBO convertToLendTrialResultBO(LeLendSchemeTrailResultBO leLendSchemeTrailResultBO);

    /**
     * LE借款试算响应转换为借款试算结果参数
     *
     * @param leLendSchemeTrailResultBO LE借款试算响应
     * @return 借款试算结果参数
     */
    @Mapping(target = "interestRate", source = "customerIRRPreposition")
    @Mapping(target = "amount", source = "totalRepayAmount")
    @Mapping(target = "principal", source = "totalLendAmount")
    @Mapping(target = "fee", source = "totalFee")
    @Mapping(target = "warrantyFee", source = "totalWarrantyFee")
    @Mapping(target = "repayPlanList", source = "repayPlans")
    LendTrialRightResultBO convertToLendTrialRightResultBO(LeLendSchemeTrailResultBO leLendSchemeTrailResultBO);

    /**
     * 借款试算请求参数转换为借款试算申请业务对象
     *
     * @param lendTrialReq 借款试算请求参数
     * @return 借款试算申请业务对象
     */
    LendTrialApplyBO convertToLendTrialApplyBO(LendTrialReq lendTrialReq);

    /**
     * 预借款试算请求参数转换为借款试算申请业务对象
     *
     * @param preLendTrialReq 预借款试算请求参数
     * @return 预借款试算申请业务对象
     */
    PreLendTrialApplyBO convertToPreLendTrialApplyBO(PreLendTrialReq preLendTrialReq);

    /**
     * <strong>融担放款结果通知</strong>
     * 
     * @param lendGuaranteeLoanNotifyReq
     * @return
     */
    LendLoanedNotifyBO convertToLendLoanedNotify(LendGuaranteeLoanNotifyReq lendGuaranteeLoanNotifyReq);

    /**
     * 借款试算结果业务对象转换为借款试算响应参数
     *
     * @param lendTrialResultBO 借款试算结果业务对象
     * @return 借款试算响应参数
     */
    LendTrialResp convertToLendTrialResp(LendTrialResultBO lendTrialResultBO);

    /**
     * 借款提交结果转换为借款提交响应参数
     *
     * @param lendSubmitBO 借款提交结果
     * @return 借款提交响应参数
     */
    @Mapping(target = "code", source = "code.code")
    @Mapping(target = "msg", source = "msg")
    @Mapping(target = "lendStatus", expression = "java(lendSubmitBO.getLendStatus().getStatus())")
    LendSubmitResp convertToLendSubmitResp(LendSubmitBO lendSubmitBO);

    /**
     * repayPlanBo转换为LendTrialResp.RepayPlan
     *
     * @param repayPlanBo le RepayPlanBo
     * @return LendTrialResp.RepayPlan
     */
    @Mapping(target = "stageNo", source = "stageIdx")
    @Mapping(target = "amount", source = "repayAmount")
    @Mapping(target = "principal", source = "lendAmount")
    @Mapping(target = "dueDate", expression = "java(Optional.ofNullable(repayPlanBo.getRepayDate()).map(Date::getTime).orElse(null))")
    LendTrialResp.RepayPlan convertToLendTrialRespRepayPlan(RepayPlanBo repayPlanBo);

    /**
     * 试算对象转换试算记录
     *
     * @param lendTrialApplyBO  试算申请对象
     * @param lendTrialResultBO 试算结果对象
     * @return 试算记录
     */
    @Mapping(target = "channelLendTrialSerial", source = "lendTrialApplyBO.channelLendTrialSerial")
    @Mapping(target = "channel", source = "lendTrialApplyBO.channel")
    @Mapping(target = "cuid", source = "lendTrialApplyBO.cuid")
    @Mapping(target = "uid", source = "lendTrialApplyBO.uid")
    @Mapping(target = "lendAmount", source = "lendTrialApplyBO.amount")
    @Mapping(target = "stage", source = "lendTrialApplyBO.stage")
    @Mapping(target = "bank", source = "lendTrialResultBO.assetBank")
    @Mapping(target = "assetId", source = "lendTrialResultBO.assetProductId")
    @Mapping(target = "lendTrialStatus", source = "lendTrialResultBO.lendTrialStatus")
    @Mapping(target = "couponId", source = "lendTrialApplyBO.couponId")
    @Mapping(target = "code", source = "lendTrialResultBO.code")
    @Mapping(target = "message", source = "lendTrialResultBO.msg")
    @Mapping(target = "lendScene", source = "lendTrialResultBO.lendScene")
    @Mapping(target = "lendRouteInfo", expression = "java(mapLendRouteInfo(lendTrialResultBO.getLendRouteInfo()))")
    @Mapping(target = "equityCode", source = "lendTrialResultBO.equityLendTrialInfo.equityInfo.channelEquitySubItem.equityCode")
    @Mapping(target = "productCode", source = "lendTrialResultBO.equityLendTrialInfo.equityInfo.productCode")
    @Mapping(target = "equityToken", source = "lendTrialResultBO.equityLendTrialInfo.equityInfo.productCode")
    LendTrialRecord convertToLendTrailRecord(LendTrialApplyBO lendTrialApplyBO, LendTrialResultBO lendTrialResultBO);

    /**
     * lendRouteInfo 转换为 string
     *
     * @param lendRouteInfo lendRouteInfo
     * @return String
     */
    default String mapLendRouteInfo(LendRouteInfoBO lendRouteInfo) {
        if (lendRouteInfo != null) {
            return JSON.toJSONString(lendRouteInfo);
        }
        return null;
    }

    /**
     * LendSubmitBO 转换为 LendRecord
     *
     * @param lendSubmitBO LendSubmitBO
     * @return LendRecord
     */
    @Mapping(target = "loanStatus", source = "lendStatus")
    @Mapping(target = "lendTime", expression = "java(LocalDate.now())")
    @Mapping(target = "createdAt", expression = "java(LocalDateTime.now())")
    @Mapping(target = "updatedAt", expression = "java(LocalDateTime.now())")
    LendRecord convertToLendRecord(LendSubmitBO lendSubmitBO);

    /**
     * 借款提交参数转换为借款路由参数
     *
     * @param lendSubmitBO 借款提交参数
     * @return 借款路由参数
     */
    // sampan TODO 2025/2/25: lendSource 赋值取值
    @Mapping(target = "lendSource", expression = "java(StringUtils.isNotBlank(lendSubmitBO.getChannel()) && !lendSubmitBO.getChannel().contains(\"API_\") ? \"API_\" + lendSubmitBO.getChannel() : lendSubmitBO.getChannel())")
    @Mapping(target = "bizSerial", source = "lendSerial")
    LendRouteBO convertToLendRouteBO(LendSubmitBO lendSubmitBO);

    /**
     * 借款提交参数转换为绑定银行卡参数
     *
     * @param lendSubmitBO 借款提交参数
     * @return 绑定银行卡参数
     */
    @Mapping(target = "channelBindCardSerial", source = "channelBindCardSerial")
    @Mapping(target = "bindScene", expression = "java(BindCardScene.LEND)")
    @Mapping(target = "assetBank", source = "bank")
    BindCardBO convertToBindCardBO(LendSubmitBO lendSubmitBO);

    // sampan TODO 2025/2/21: 参数转换待确认
    @Mapping(target = "applySerial", source = "channelLendSerial")
    CreditApplyBO convertToCreditApplyBO(LendSubmitBO lendSubmitBO);

    /**
     * 借款提交参数转换为LE借款提交请求参数
     *
     * @param lendSubmitBO 借款提交参数
     * @return LE借款提交请求参数
     */
    // sampan TODO 2025/2/25: lendSource 赋值取值
    @Mapping(target = "lendSource", expression = "java(StringUtils.isNotBlank(lendSubmitBO.getChannel()) && !lendSubmitBO.getChannel().contains(\"API_\") ? \"API_\" + lendSubmitBO.getChannel() : lendSubmitBO.getChannel())")
    @Mapping(target = "bizType", source = "businessType")
    @Mapping(target = "bizSerial", source = "lendSerial")
    @Mapping(target = "lendCardId", source = "cardId")
    @Mapping(target = "repayCardId", source = "cardId")
    @Mapping(target = "assetBank", source = "bank")
    @Mapping(target = "assetProductId", source = "assetId")
    @Mapping(target = "lendAmount", source = "amount")
    @Mapping(target = "couponId", source = "usableCouponId")
    @Mapping(target = "productCd", source = "productCode")
    @Mapping(target = "lentTime", source = "lentTime")
    @Mapping(target = "extField", source = "extendInfo")
    @Mapping(target = "cuid", source = "cuid")
    LeLendSubmitBO convertToLeLendSubmitBO(LendSubmitBO lendSubmitBO);

    /**
     * 借款提交参数转换为LE借款确认请求参数
     *
     * @param lendSubmitBO 借款提交参数
     * @return LE借款确认请求参数
     */
    // sampan TODO 2025/2/25: lendSource 赋值取值
    @Mapping(target = "lendSource", expression = "java(StringUtils.isNotBlank(lendSubmitBO.getChannel()) && !lendSubmitBO.getChannel().contains(\"API_\") ? \"API_\" + lendSubmitBO.getChannel() : lendSubmitBO.getChannel())")
    @Mapping(target = "bizType", source = "businessType")
    @Mapping(target = "bizSerial", source = "lendSerial")
    @Mapping(target = "lendCardId", source = "cardId")
    @Mapping(target = "repayCardId", source = "cardId")
    @Mapping(target = "assetBank", source = "bank")
    @Mapping(target = "assetProductId", source = "assetId")
    @Mapping(target = "lendAmount", source = "amount")
    @Mapping(target = "skipVcode", constant = "true")
    @Mapping(target = "lendPurpose", source = "purpose")
    @Mapping(target = "couponId", source = "usableCouponId")
    @Mapping(target = "product", source = "productCode")
    @Mapping(target = "productCd", source = "productCode")
    @Mapping(target = "extField", source = "extendInfo")
    LeLendConfirmBO convertToLeLendConfirmBO(LendSubmitBO lendSubmitBO);

    /**
     * 风控账户检查结果转换为借款检查结果
     *
     * @param riskAccountCheckResultBO 风控账户检查结果
     * @return 借款检查结果
     */
    LendCheckResultBO convertToLendCheckResultBO(RiskAccountCheckResultBO riskAccountCheckResultBO);

    /**
     * 借款提交参数转换为二次绑定银行卡检查参数
     *
     * @param lendSubmitBO       借款提交参数
     * @param secondBindCardMode 二次绑卡模式
     * @return 二次绑定银行卡检查参数
     */
    @Mapping(target = "channel", source = "lendSubmitBO.channel")
    @Mapping(target = "uid", source = "lendSubmitBO.uid")
    @Mapping(target = "bank", source = "lendSubmitBO.bank")
    @Mapping(target = "assetId", source = "lendSubmitBO.assetId")
    @Mapping(target = "bankCardNo", source = "lendSubmitBO.bankCardNo")
    @Mapping(target = "secondBindCardMode", expression = "java(SecondBindCardMode.getByName(secondBindCardMode))")
    @Mapping(target = "bindScene", constant = "LEND")
    ReBindCardCheckBO convertToReBindCardCheckBO(LendSubmitBO lendSubmitBO, String secondBindCardMode);

    /**
     * 绑卡参数转换-协议号共享模式
     *
     * @param lendSubmitBO 借款申请对象
     * @return SyncCardDataBO
     */
    @Mapping(target = "cardNo", source = "bankCardNo")
    @Mapping(target = "bizSerial", source = "lendSerial")
    @Mapping(target = "contractBoList", expression = "java(convertToContractBOList(lendSubmitBO))")
    SyncCardDataBO convertToSyncCardDataBO(LendSubmitBO lendSubmitBO);

    /**
     * 转换协议号信息
     *
     * @param lendSubmitBO 借款提交参数
     * @return 协议号信息
     */
    default List<ContractBO> convertToContractBOList(LendSubmitBO lendSubmitBO) {
        if (StringUtils.isBlank(lendSubmitBO.getContractNo())) {
            return new ArrayList<>();
        }
        return Collections.singletonList(new ContractBO()
                .setContractNo(lendSubmitBO.getContractNo())
                .setMerchId(lendSubmitBO.getMerchId())
                .setThirdPartyChannel(lendSubmitBO.getPayChannel())
                .setShareFund(lendSubmitBO.getChannel())
        );
    }

    /**
     * LE借款结果转换为借款结果
     *
     * @param leLendResultBO le借款结果
     * @return LendResultBO
     */
    @Mapping(target = "lendSerial", source = "submitBizSerial")
    @Mapping(target = "lendStatus", expression = "java(leLendResultBO.getLendStatus() == null ? null : transferLendStatus(leLendResultBO.getLendStatus()))")
    @Mapping(target = "auditStatus", source = "realLendStatus", qualifiedByName = "transferAuditStatus")
    @Mapping(target = "respMsg", expression = "java(StringUtils.isBlank(leLendResultBO.getRespMsg()) ? leLendResultBO.getStatusDesc() : leLendResultBO.getRespMsg())")
    LendResultBO convertToLendResultBO(LeLendResultBO leLendResultBO);

    /**
     * 转换LE借款审核状态
     *
     * @param leLendStatus le 借款状态
     * @return 借款审核状态
     */
    @Named("transferAuditStatus")
    default AuditStatus transferAuditStatus(String leLendStatus) {
        if (StringUtils.isNotBlank(leLendStatus)) {
            if ("audited".equals(leLendStatus)
                    || "lent".equals(leLendStatus)
                    || "lending".equals(leLendStatus)
                    || "pushHold".equals(leLendStatus)
                    || "lendHold".equals(leLendStatus)
                    || "lendFailed".equals(leLendStatus)) {
                return AuditStatus.audited;
            }
            if ("canceled".equals(leLendStatus) || "rejected".equals(leLendStatus)) {
                return AuditStatus.rejected;
            }
            if ("auditing".equals(leLendStatus)) {
            	return AuditStatus.auditing;
            }
            
        }
        return null;
    }

    /**
     * 转换LE借款状态
     *
     * @param leLendStatus LE 借款状态
     * @return channelCore 借款状态
     */
    default LendStatus transferLendStatus(String leLendStatus) {
        if (LendStatusCode.isRejected(leLendStatus) || LendStatusCode.isLendFailed(leLendStatus)) {
            return LendStatus.FAILED;
        }
        if (LendStatusCode.isLent(leLendStatus)) {
            return LendStatus.SUCCESS;
        }
        if (Objects.equals(LendStatusCode.lending.name(), leLendStatus)) {
            return LendStatus.PROCESSING;
        }
        return null;
    }

    /**
     * 借款提交对象转换借款结果通知参数
     *
     * @param lendSubmitBO 借款提交对象
     * @return 借款结果通知参数（传输至channelgw）
     */
    @Mapping(target = "lendStatus", source = "lendStatus.status")
    @Mapping(target = "message", source = "msg")
    LendResultNoticeSendBO convertToLendResultNoticeSendBO(LendSubmitBO lendSubmitBO);

    RepayPlanNoticeBO convertToRepayPlanNoticeSendBO(LendSubmitBO lendSubmitBO);

    @Mapping(target = "code", source = "code.code")
    @Mapping(target = "msg", source = "message")
    @Mapping(target = "lendStatus", source = "loanStatus.status")
    LendSubmitResp convertToLendSubmitResp(LendRecord lendRecord);

    @Mapping(target = "province", expression = "java(lendSubmitBO.getLbsInfo() == null ? null : lendSubmitBO.getLbsInfo().getProvince())")
    @Mapping(target = "city", expression = "java(lendSubmitBO.getLbsInfo() == null ? null : lendSubmitBO.getLbsInfo().getCity())")
    @Mapping(target = "countryTown", expression = "java(lendSubmitBO.getLbsInfo() == null ? null : lendSubmitBO.getLbsInfo().getCountryTown())")
    @Mapping(target = "address", expression = "java(lendSubmitBO.getLbsInfo() == null ? null : lendSubmitBO.getLbsInfo().getDetailAddress())")
    @Mapping(target = "marriage", expression = "java(Optional.ofNullable(lendSubmitBO.getUserBaseInfo()).map(UserBaseInfo::getMarriage).map(Marriage::getApplyMarriageEnum).map(ApplyMarriageEnum::getDesc).orElse(null))")
    @Mapping(target = "academic", expression = "java(Optional.ofNullable(lendSubmitBO.getUserBaseInfo()).map(UserBaseInfo::getEducation).map(Education::getApplyEducationEnum).map(ApplyEducationEnum::getDesc).orElse(null))")
    @Mapping(target = "workType", expression = "java(Optional.ofNullable(lendSubmitBO.getUserBaseInfo()).map(UserBaseInfo::getWorkType).map(WorkType::getDesc).orElse(null))")
    @Mapping(target = "monthlyIncome", expression = "java(Optional.ofNullable(lendSubmitBO.getUserBaseInfo()).map(UserBaseInfo::getMonthlyIncome).map(MonthlyIncomeLever::getDesc).orElse(null))")
    @Mapping(target = "companyAddress", expression = "java(lendSubmitBO.getUserBaseInfo() == null ? null : lendSubmitBO.getUserBaseInfo().getCompanyAddress())")
    @Mapping(target = "closeMobile", expression = "java(lendSubmitBO.getContactInfo() == null ? null : lendSubmitBO.getContactInfo().getCloseMobile())")
    @Mapping(target = "closeName", expression = "java(lendSubmitBO.getContactInfo() == null ? null : lendSubmitBO.getContactInfo().getCloseName())")
    @Mapping(target = "commonMobile", expression = "java(lendSubmitBO.getContactInfo() == null ? null : lendSubmitBO.getContactInfo().getCommonMobile())")
    @Mapping(target = "commonName", expression = "java(lendSubmitBO.getContactInfo() == null ? null : lendSubmitBO.getContactInfo().getCommonName())")
    LendSupplymentBo covertToLendSupplymentBo(LendSubmitBO lendSubmitBO);

    /**
     * LE借款试算响应转换为借款试算结果参数
     *
     * @param leLendSchemeTrailResultBO LE借款试算响应
     * @return 借款试算结果参数
     */
    @Mapping(target = "interestRate", source = "customerIRR")
    @Mapping(target = "amount", source = "totalRepayAmount")
    @Mapping(target = "principal", source = "totalLendAmount")
    @Mapping(target = "fee", source = "totalFee")
    @Mapping(target = "warrantyFee", source = "totalWarrantyFee")
    @Mapping(target = "repayPlanList", source = "repayPlans")
    @Mapping(target = "totalStage", expression = "java(Optional.ofNullable(leLendSchemeTrailResultBO).map(LeLendSchemeTrailResultBO::getRepayPlans).map(List::size).orElse(null))")
    LendTrialBO convertToLendTrialBO(LeLendSchemeTrailResultBO leLendSchemeTrailResultBO);

    /**
     * repayPlanBo转换为LendTrialResp.RepayPlan
     *
     * @param repayPlanBo le RepayPlanBo
     * @return LendTrialResp.RepayPlan
     */
    @Mapping(target = "stageNo", source = "stageIdx")
    @Mapping(target = "amount", source = "repayAmount")
    @Mapping(target = "principal", source = "lendAmount")
    @Mapping(target = "dueDate", expression = "java(Optional.ofNullable(repayPlanBo.getRepayDate()).map(Date::getTime).orElse(null))")
    LendTrialBO.RepayPlan convertToLendTrialBORespRepayPlan(RepayPlanBo repayPlanBo);

    /**
     * 将渠道还款分期计划转换为放款通知分期计划
     *
     * @param sourcePlan 渠道还款分期计划(RepayQuerGuaranteePlansGwResponse.StagePlan)
     * @return 放款通知分期计划(LendLoanedNotifyBO.StagePlan)
     */
    @Mapping(target = "stageNo", source = "stageNo")
    @Mapping(target = "repaymentDate", source = "repaymentDate")
    @Mapping(target = "principal", source = "principal")
    @Mapping(target = "interest", source = "interest")
    @Mapping(target = "guaranteeFee", source = "guaranteeFee")
    @Mapping(target = "pen", source = "pen")
    @Mapping(target = "preFee", source = "preFee")
    LendLoanedNotifyBO.StagePlan convertToLendLoanedStagePlan(
            cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse.StagePlan sourcePlan);

    /**
     * 批量转换渠道还款分期计划列表
     *
     * @param stagePlanList 渠道还款分期计划列表
     * @return 放款通知分期计划列表
     */
    default List<LendLoanedNotifyBO.StagePlan> convertToLendLoanedStagePlanList(
            List<cn.caijiajia.channelcoreapi.domain.repay.RepayQuerGuaranteePlansGwResponse.StagePlan> stagePlanList) {
        if (stagePlanList == null) {
            return null;
        }
        return stagePlanList.stream()
                .map(this::convertToLendLoanedStagePlan)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 将放款通知分期计划转换为借款分期计划快照
     *
     * @param stagePlan          放款通知分期计划
     * @param lendLoanedNotifyBO 放款通知信息
     * @return 借款分期计划快照
     */
    @Mapping(target = "channel", source = "lendLoanedNotifyBO.channel")
    @Mapping(target = "channelOrderNo", source = "lendLoanedNotifyBO.channelLoanId")
    @Mapping(target = "orderNo", source = "lendLoanedNotifyBO.orderNo")
    @Mapping(target = "uid", source = "lendLoanedNotifyBO.uid")
    @Mapping(target = "cuid", source = "lendLoanedNotifyBO.cuid")
    @Mapping(target = "interestRate", source = "lendLoanedNotifyBO.interestRate")
    @Mapping(target = "termNo", source = "stagePlan.stageNo")
    @Mapping(target = "pmtDueDate", source = "stagePlan.repaymentDate")
    @Mapping(target = "schdTotalPrin", source = "stagePlan.principal")
    @Mapping(target = "schdTotalInt", source = "stagePlan.interest")
    @Mapping(target = "schdTotalGuarFee", source = "stagePlan.guaranteeFee")
    @Mapping(target = "schdTotalPen", source = "stagePlan.pen")
    @Mapping(target = "schdTotalPreFee", source = "stagePlan.preFee")
    cn.caijiajia.channelcoreapi.repository.po.LendTermSnapshot convertToLendTermSnapshot(
            LendLoanedNotifyBO.StagePlan stagePlan,
            LendLoanedNotifyBO lendLoanedNotifyBO);

}
