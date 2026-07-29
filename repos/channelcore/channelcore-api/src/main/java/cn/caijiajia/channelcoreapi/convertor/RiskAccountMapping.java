package cn.caijiajia.channelcoreapi.convertor;

import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.*;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteeCreditLimitAdjustmentMsg;
import cn.caijiajia.channelcoreapi.domain.mq.riskaccount.GuaranteePriceAdjustmentMsg;
import cn.caijiajia.channelcoreapi.domain.riskaccount.*;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableReq;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.common.resp.standard.GetLimitV2Resp;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * <pre>
 * 进件参数对象转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Mapper(builder = @Builder(disableBuilder = true),
        mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_ALL_FROM_CONFIG,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = CommonMapping.class)
public interface RiskAccountMapping {

    RiskAccountMapping INSTANCE = Mappers.getMapper(RiskAccountMapping.class);

    /**
     * 转换账户额度
     *
     * @param getLimitResp 账户额度
     * @return RiskAccountLimitBO
     */
    RiskAccountLimitBO convertAccountLimitBO(GetLimitResp getLimitResp);

    /**
     * 转换账户管制码
     *
     * @param blockCodeQueryResp 账户管制码
     * @return RiskAccountBlockCodeBO
     */
    RiskAccountBlockCodeBO convertBlockCodeBO(BlockCodeQueryResp blockCodeQueryResp);

    /**
     * 转换账户管制码变更
     *
     * @param riskAccountBlockCodeBO 管制码消息
     * @return RiskAccountBlockCodeChangeBO
     */
    RiskAccountBlockCodeChangeBO copy(RiskAccountBlockCodeChangeBO riskAccountBlockCodeBO);
    /**
     * 转换账户额度 ZHX
     *
     * @param getLimitV2Resp 账户额度
     * @return RiskAccountLimitBO
     */
    @Mappings({
            @Mapping(target = "availableLimit", source = "riskAvailableAcl"),
            @Mapping(target = "limit", source = "riskCreditAcl"),
            @Mapping(target = "usedLimit", source = "fixUsedLimit"),
            @Mapping(target = "expireDate", source = "fixExpiredAt"),
            @Mapping(target = "createdDate", source = "fixActivatedAt"),
            @Mapping(target = "businessType", source = "nodeCode"),
    })
    RiskAccountLimitBO convertZHXAccountLimitBO(GetLimitV2Resp getLimitV2Resp);

    /**
     * 转换额度恢复
     *
     * @param limitRecoverReq    额度恢复请求
     * @param limitRecoverDetail 额度恢复明细
     * @return 额度恢复
     */
    @Mappings({
            @Mapping(target = "channel", source = "limitRecoverReq.channel"),
            @Mapping(target = "bizSerial", source = "limitRecoverReq.bizSerial"),
            @Mapping(target = "eventType", source = "limitRecoverReq.transType"),
            @Mapping(target = "channelLendSerial", source = "limitRecoverDetail.channelLendSerial"),
            @Mapping(target = "channelRepaySerial", source = "limitRecoverDetail.channelRepaySerial"),
            @Mapping(target = "extraBizNo", source = "limitRecoverDetail.transSerial"),
            @Mapping(target = "amount", source = "limitRecoverDetail.amount"),
    })
    LimitRecoverBO convertLimitRecoverBo(LimitRecoverReq limitRecoverReq, LimitRecoverReq.LimitRecoverDetail limitRecoverDetail);

    /**
     * 转换额度恢复
     *
     * @param limitRecoverBO 额度恢复
     * @return 额度恢复
     */
    @Mappings({
            @Mapping(target = "code", source = "code"),
            @Mapping(target = "msg", source = "msg"),
    })
    LimitRecoverResp convertLimitRecoverResp(LimitRecoverBO limitRecoverBO);

    /**
     * 转换额度恢复
     *
     * @param limitRecoverBO 额度恢复
     * @return 额度恢复
     */
    @Mappings({
            @Mapping(target = "uid", source = "uid"),
            @Mapping(target = "nodeCode", source = "nodeCode"),
            @Mapping(target = "channel", source = "channel"),
            @Mapping(target = "amount", source = "amount"),
            @Mapping(target = "transSerial", source = "transSerial"),
            @Mapping(target = "extraBizNo", source = "extraBizNo"),
            @Mapping(target = "eventType", source = "eventType"),
    })
    UpdateAvailableReq convertLimitRecover(LimitRecoverBO limitRecoverBO);

    /****
     * 转换额度调整结果
     *
     * @param accountAdjustNotifyReq 额度调整结果
     * @return 额度调整结果
     */
    AccountAdjustBO convertCreditLimitChangeBO(AccountAdjustNotifyReq accountAdjustNotifyReq);

    /**
     * 融担调额变更消息转换账户调额业务对象
     *
     * @param creditLimitChangesDom 调额变更明细
     * @param guaranteeCreditLimitAdjustmentMsg 调额变更消息
     * @return AccountAdjustBO
     */
    @Mapping(target = "adjustSerial", expression = "java(cn.caijiajia.channelcoreapi.util.RandomUtil.uuid())")
    @Mapping(target = "operation", constant = "CREDIT_LIMIT_CHANGE")
    @Mapping(target = "bizSerial", source = "guaranteeCreditLimitAdjustmentMsg.bizSerial")
    @Mapping(target = "uid", source = "guaranteeCreditLimitAdjustmentMsg.uid")
    @Mapping(target = "businessType", source = "creditLimitChangesDom.businessType")
    @Mapping(target = "creditLimit", source = "creditLimitChangesDom.creditLimitAcl")
    @Mapping(target = "availableLimit", source = "creditLimitChangesDom.availableLimitAcl")
    @Mapping(target = "adjustLimit", source = "creditLimitChangesDom.adjustCreditLimit")
    @Mapping(target = "beforeCreditLimit", source = "creditLimitChangesDom.preCreditLimit")
    @Mapping(target = "beforeAvailableLimit", source = "creditLimitChangesDom.preAvailableLimit")
    @Mapping(target = "channel", source = "creditLimitChangesDom.channel")
    @BeanMapping(ignoreByDefault = true)
    AccountAdjustBO convertAccountAdjustBO(GuaranteeCreditLimitAdjustmentMsg.CreditLimitChangesDom creditLimitChangesDom, GuaranteeCreditLimitAdjustmentMsg guaranteeCreditLimitAdjustmentMsg);


    /**
     * 融担调价变更消息转换账户调额业务对象
     *
     * @param priceChangeInfo 调价变更消息
     * @param priceChangeDetail 调价变更明细
     * @return AccountAdjustBO
     */
    @Mapping(target = "adjustSerial", expression = "java(cn.caijiajia.channelcoreapi.util.RandomUtil.uuid())")
    @Mapping(target = "operation", constant = "PRICING_CHANGE")
    @Mapping(target = "bizSerial", source = "priceChangeInfo.batchNo")
    @Mapping(target = "uid", source = "priceChangeInfo.uid")
    @Mapping(target = "channel", source = "priceChangeInfo.channel")
    @Mapping(target = "annualFeeRate", source = "priceChangeDetail.feeValue")
    @Mapping(target = "beforeAnnualFeeRate", source = "priceChangeDetail.preFeeValue")
    @BeanMapping(ignoreByDefault = true)
    AccountAdjustBO convertAccountAdjustBO(GuaranteePriceAdjustmentMsg.PriceChangeInfo priceChangeInfo, GuaranteePriceAdjustmentMsg.PriceChangeDetail priceChangeDetail);


    /****
     * 转换额度调整申请
     *
     * @param accountAdjustApplyReq 额度调整结果
     * @return 额度调整结果
     */
    @Mapping(target = "adjustSerial", source = "adjustSerial")
    @Mapping(target = "bizSerial", source = "adjustSerial")
    @Mapping(target = "adjustType", source = "adjustType")
    @Mapping(target = "channel", source = "channel")
    @Mapping(target = "applyScene", source = "applyScene")
    @Mapping(target = "adjustReason", source = "adjustReason")
    @Mapping(target = "creditLimit", source = "creditLimit")
    @Mapping(target = "beforeCreditLimit", source = "beforeCreditLimit")
    @Mapping(target = "annualFeeRate", source = "annualFeeRate")
    @Mapping(target = "beforeAnnualFeeRate", source = "beforeAnnualFeeRate")
    @Mapping(target = "accountAdjustExtendFacts", source = "accountAdjustExtendFacts")
    @Mapping(target = "creditCoreData", source = "creditCoreData")
    @Mapping(target = "channelCreditSerial", source = "channelCreditSerial")
    @BeanMapping(ignoreByDefault = true)
    AccountAdjustBO convertCreditLimitChangeBO(AccountAdjustApplyReq accountAdjustApplyReq);

    /**
     * 转换账户调额业务对象
     * @param accountAdjustBO 账户调额业务对象
     * @return 账户调额业务对象
     */
    @Mapping(target = "code", source = "code")
    @Mapping(target = "msg", source = "msg")
    @Mapping(target = "channelCreditSerial", source = "channelCreditSerial")
    @Mapping(target = "adjustStatus", source = "adjustStatus")
    @Mapping(target = "creditLimit", source = "creditLimitBO.creditLimit")
    @Mapping(target = "feeRateInfoList", source = "creditLimitBO.feeRateInfoList")
    @BeanMapping(ignoreByDefault = true)
    AccountAdjustQueryResp.AccountAdjustDetail convertAccountAdjustDetail(AccountAdjustBO accountAdjustBO);
}
