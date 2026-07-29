package cn.caijiajia.lendengine.lendapply.service.threadlocalcache;

import cn.caijiajia.fundconfig.common.virtual.tables.FundsPartner;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.bo.*;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.constant.LendStepEnum;
import cn.caijiajia.lendengine.lendapply.service.loancore.loancore.dto.StageOrderBfAdaptInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.*;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.BxCallbackResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.DockingNotifyResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.LendAuditResultMsgResp;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp.ProductSubCdInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.ILendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyFactory;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.user.common.resp.UserVo;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 业务缓存代理
 *
 * @author liMingLiang
 */
@Service
public class LendBizCacheProxyService {

    @Autowired
    private LendBizCacheFetchStrategyFactory strategyFactory;

    /**
     * 安全获取指定业务对象
     *
     * @return 响应非空
     */
    @SuppressWarnings("java:S3553")
    public static <T> T safetyFetch(Optional<T> optional, ILendBizCacheEnum lendBizCacheEnum, String arg) {
        if (optional.isPresent()) {
            return optional.get();
        }
        throw ExceptionUtils.newClientException(ErrorRspCode.LEND_BIZ_INFO_CAN_NOT_FETCH, lendBizCacheEnum.cacheEnum().name() + " - " + lendBizCacheEnum.getCaption(), TradeUtils.nvl(arg, "无"));
    }

    public TnqBillInfo safetyTnqBillInfo(String bizSerial, TnqBillGatherReq tnqBillGatherReq, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(tnqBillInfo(bizSerial, tnqBillGatherReq, strategyEnum), LendBizCacheEnum.TNQ_BILL, tnqBillGatherReq.getStageOrderNo());
    }

    public UserInfo safetyUserInfoFromPersonas(String bizSerial, String uid, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.USER_INFO_FROM_PERSONAS, UserInfoFromPersonasGatherReq.builder()
                        .uid(uid)
                        .lendStepEnum(LendStepEnum.loan_step_end)
                        .build()),
                LendBizCacheEnum.USER_INFO_FROM_PERSONAS, uid);
    }

    public CustomerInfoRes safetyCustomerInfoFromPersonas(String bizSerial, String uid, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.CUSTOMER_INFO_FROM_PERSONAS, uid),
                LendBizCacheEnum.CUSTOMER_INFO_FROM_PERSONAS, uid);
    }

    public ProductSubCdInfo safetyProductSubCdInfo(String bizSerial, String productCd, int stage, LendBizCacheFetchStrategyEnum strategyEnum, Integer cycleInterval, String cycleType) {
        return safetyFetch(strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.PRODUCT_SUB_CD, ProductSubCdInfoGatherReq.builder()
                .productCd(productCd)
                .stage(stage)
                .cycleInterval(cycleInterval)
                .cycleType(cycleType)
                .build()), LendBizCacheEnum.PRODUCT_SUB_CD, productCd + " - " + stage);
    }

    public StageOrderBfAdaptInfo safetyStageOrderAdaptInfo(String bizSerial, StageOrderAdaptInfoGatherReq req, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.LOAN_STAGE_ORDER_ADAPT_INFO, req), LendBizCacheEnum.LOAN_STAGE_ORDER_ADAPT_INFO, req.getStageOrderNo());
    }

    public Account safetyAccountIntegration(String bizSerial, UserAccountIntegrationGatherReq req, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(accountIntegration(bizSerial, req, strategyEnum), LendBizCacheEnum.ACCOUNT_INTEGRATION, req.getBizSerial());
    }

    public CardBo safetyLendCard(String bizSerial, String lendCardId, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(lendCard(bizSerial, lendCardId, strategyEnum), LendBizCacheEnum.LEND_CARD, lendCardId);
    }

    public CardBo safetyRepayCard(String bizSerial, String repayCardId, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(repayCard(bizSerial, repayCardId, strategyEnum), LendBizCacheEnum.REPAY_CARD, repayCardId);
    }

    public UserLimitAccount safetyUserLimitAccount(String bizSerial, UserAccountGatherReq req, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(userLimitAccount(bizSerial, req, strategyEnum), LendBizCacheEnum.LIMIT_ACCOUNT, req.getAccountType());
    }

    public Coupon safetyCoupon(String bizSerial, String couponId, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(coupon(bizSerial, couponId, strategyEnum), LendBizCacheEnum.COUPON, couponId);
    }

    @Deprecated
    public Map<String, LendRule> safetyLendRuleFromFundConfig(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum) {
        return new HashMap<>(0);
    }

    @Deprecated
    public LendRule safetyLendRuleFromFundConfig(String bizSerial, String assetId, String bank, LendBizCacheFetchStrategyEnum strategyEnum) {
        return null;
    }

    public Optional<LendAuditResultMsgResp> lendAuditResultMsgResp(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum) {
        Optional<LendAuditResultMsgResp> optional = strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.LEND_AUDIT_RESULT, bizSerial);
        return optional.filter(item -> BooleanUtils.isNotTrue(item.getResolved()));
    }

    public Optional<LendAuditResultMsgResp> lendAuditResultMsgResp(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum, LendBizCacheEnum lendBizCacheEnum) {
        Optional<LendAuditResultMsgResp> optional = strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, lendBizCacheEnum, bizSerial);
        return optional.filter(item -> BooleanUtils.isNotTrue(item.getResolved()));
    }

    public Optional<DockingNotifyResultMsgResp> dockingNotifyResultMsgResp(String bizSerial, String lendRecordBizSerial, LendBizCacheFetchStrategyEnum strategyEnum) {
        Optional<DockingNotifyResultMsgResp> optional = strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.DOCKING_NOTIFY_RESULT, lendRecordBizSerial);
        return optional.filter(item -> BooleanUtils.isNotTrue(item.getResolved()));
    }

    public Optional<BxCallbackResultMsgResp> bxCallbackResultMsgResp(String bizSerial, String lendRecordBizSerial, LendBizCacheFetchStrategyEnum strategyEnum) {
        Optional<BxCallbackResultMsgResp> optional = strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.BX_CALLBACK_RESULT, lendRecordBizSerial);
        return optional.filter(item -> BooleanUtils.isNotTrue(item.getResolved()));
    }

    public Optional<TnqBillInfo> tnqBillInfo(String bizSerial, TnqBillGatherReq tnqBillGatherReq, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.TNQ_BILL, tnqBillGatherReq);
    }

    public Optional<CardBo> lendCard(String bizSerial, String lendCardId, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.LEND_CARD, lendCardId);
    }

    public Optional<CardBo> repayCard(String bizSerial, String repayCardId, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.REPAY_CARD, repayCardId);
    }

    public Optional<UserLimitAccount> userLimitAccount(String bizSerial, UserAccountGatherReq req, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.LIMIT_ACCOUNT, req);
    }

    public Optional<AuditStatusResp> userAuditStatus(String bizSerial, String uid, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.USER_AUDIT_STATUS, uid);
    }

    public Optional<UserVo> userInfoFromUser(String bizSerial, String uid, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.USER_INFO_FROM_USER, uid);
    }

    /**
     * 获取资金合作配置信息
     * @param bizSerial     业务流水号
     * @param strategyEnum  缓存获取策略枚举
     * @return  资金合作配置信息
     */
    public Map<String, FundsPartner> safetyFundsPartnerFromFundConfig(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum) {
        return safetyFetch(fundsPartnerFromFundConfig(bizSerial, strategyEnum), LendBizCacheEnum.FUNDS_PARTNER_FROM_FUND_CONFIG, bizSerial);
    }

    public Map<String, Object> safetyLendAuditExtendInfo(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum, String orderNo) {
        return safetyFetch(lendAuditExtendInfo(bizSerial, strategyEnum, orderNo), LendBizCacheEnum.LEND_AUDIT_EXTEND_INFO, bizSerial);
    }

    private Optional<Map<String, LendRule>> lendRuleFromFundConfig(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.LEND_RULE_FROM_FUND_CONFIG, bizSerial);
    }

    private Optional<Coupon> coupon(String bizSerial, String couponId, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.COUPON, couponId);
    }

    public Optional<List<RepayCardChannelBo>> repayCardChannels(String bizSerial, RepayCardChannelReq req, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.REPAY_CARD_NO_SUPPORTS_CHANNEL, req);
    }

    /**
     * 获取资金合作配置信息
     * @param bizSerial         业务流水号
     * @param strategyEnum      缓存获取策略枚举
     * @return  资金合作配置信息
     */
    private Optional<Map<String, FundsPartner>> fundsPartnerFromFundConfig(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.FUNDS_PARTNER_FROM_FUND_CONFIG, bizSerial);
    }

    private Optional<Map<String, Object>> lendAuditExtendInfo(String bizSerial, LendBizCacheFetchStrategyEnum strategyEnum, String orderNo) {
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.LEND_AUDIT_EXTEND_INFO, orderNo);
    }

    private Optional<Account> accountIntegration(String bizSerial, UserAccountIntegrationGatherReq req, LendBizCacheFetchStrategyEnum strategyEnum) {
        req.setBizSerial(bizSerial);
        req.setStrategyEnum(strategyEnum);
        return strategyFactory.getStrategy(strategyEnum).bizGet(bizSerial, LendBizCacheEnum.ACCOUNT_INTEGRATION, req);
    }
}
