package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.dataassemble.base;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendExtFieldEnum;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.service.fieldgetter.BizFlowFieldGetter;
import cn.caijiajia.lendengine.lendapply.service.entrance.BizTypeToProductCdConverter;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.loancore.loantrial.LoanCoreTrialBfService;
import cn.caijiajia.lendengine.lendapply.service.resolver.biztyperesolver.BfBizResolverFactory;
import cn.caijiajia.lendengine.lendapply.service.route.selectbizflow.constants.BfLendApplyFlowEntranceEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.rpcservice.pricing.LoanCorePricingProxyService;
import cn.caijiajia.lendengine.rpcservice.vipship.EquitySystemRpcService;
import cn.caijiajia.lendengine.service.availablelimit.AvailableLimitInput;
import cn.caijiajia.lendengine.service.impl.availabelimit.AvailableLimitServiceImpl;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.util.*;
import cn.caijiajia.loanutil.enums.ProductEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

import static cn.caijiajia.lendengine.common.constant.BizTypeTagCode.USED_EQUITY;
import static cn.caijiajia.lendengine.constant.LendExtFieldEnum.CAN_USE_EQUITY;

/**
 * @author liMingLiang
 */
@Slf4j
public abstract class BfLendApplyDataAssembleCommonModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    protected LendengineFunctions functions;
    @Autowired
    protected LoanCorePricingProxyService loanCorePricingProxyService;
    @Autowired
    protected LoanCoreTrialBfService loanCoreTrialBfService;
    @Autowired
    protected LoanMapService loanMapService;
    @Autowired
    protected Configs configs;
    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;
    @Autowired
    private AvailableLimitServiceImpl availableLimitService;
    @Autowired
    private BfBizResolverFactory bfBizResolverFactory;
    @Autowired
    private FundConfigService fundConfigService;


    protected void assembleTime(LendApplyBo.Time time) {
        if (time.getApplyTime() == null) {
            time.setApplyTime(Date.from(Instant.now()));
        }
    }


    protected void assembleAccount(LendApplyBo.Account account, LendApplyCommitInput input) {
        account.setProductCd(input.getProductCd());
        account.setBizType(input.getBizType());
    }

    protected void assembleLimit(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LendApplyBo.Account account = lendApplyBo.fetchAccount();
        UserLimitAccount userLimitAccount = lendBizCacheProxyService.safetyUserLimitAccount(input.getBizSerial(), UserAccountGatherReq.builder()
                .uid(input.getUid())
                .accountType(account.getAccountType())
                .userAccType(calcUserAccType(input.getBank(), lendApplyBo.fetchAccount()))
                .productCd(account.getProductCd())
                .lendSource(input.getLendSource())
                .build(), null);
        // 此处轻资产取 TRAFFIC_TRANSFER 或 TT_CASH 额度
        account.setPreAvailableLimit(Math.max(userLimitAccount.getAvailableLimit(), 0));
        account.setPreLimit(userLimitAccount.getLimit());
        account.setFrozen(userLimitAccount.getFrozen());
        // 对客额度
        account.setCustomerAvailableLimit(userLimitAccount.getCustomerAvailableLimit());
    }


    protected void assembleLendRecordDataBo(LendApplyBo lendApplyBo, LendApplyCommitInput input, String flowScene) {
        LendApplyBo.LendRecordDataBo lendRecordData = lendApplyBo.fetchLendRecordDataBo();
        lendRecordData.setBizSerial(input.getBizSerial());
        if (ObjectUtils.anyNotNull(input.getBank(), input.getAssetId())) {
            if (!ObjectUtils.allNotNull(input.getBank(), input.getAssetId())) {
                throw ExceptionUtils.newClientException(ErrorRspCode.ASSET_BANK_EMPTY);
            }
            lendRecordData.setBank(input.getBank());
            lendRecordData.setAssetId(input.getAssetId());
            lendRecordData.setUserAccType(facadeFundConfigClient.userAccTypeCode(lendRecordData.getBank()));
        }

        bfBizResolverFactory.resolve(lendApplyBo.fetchAccount().getBizType())
                .dataAssembleModuleForLendRecord(input, lendApplyBo, flowScene);
    }

    protected void assembleActiveRouteBank(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LendApplyBo.LendRecordDataBo lendRecordDataBo = lendApplyBo.fetchLendRecordDataBo();
        LendApplyBo.BankRoute.RouteBankInfo routeBankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        lendApplyBo.fetchBankRoute().setBankInfo(routeBankInfo);
        routeBankInfo.setBank(lendRecordDataBo.getBank());
        routeBankInfo.setAssetId(lendRecordDataBo.getAssetId());
        String fundLendMode = input.getFundLendMode();
        if (StringUtils.isBlank(fundLendMode)) {
            fundLendMode = fundConfigService.buildDefaultFundLendMode(lendRecordDataBo.getBank(), lendRecordDataBo.getAssetId());
            input.setFundLendMode(fundLendMode);
            lendApplyBo.setFundLendMode(fundLendMode);
        }
        routeBankInfo.setFundLendMode(fundLendMode);
    }

    protected void assembleLendApplyBo(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        lendApplyBo.setLendApplyNo(IDUtils.genId());
        lendApplyBo.setLendSource(input.getLendSource());
        lendApplyBo.getExtField().put(LendApplyExtFieldConstants.KEY_LEND_RECORD_BIZ_SERIAL, lendApplyBo.fetchLendRecordDataBo().getBizSerial());
        lendApplyBo.setStageOrderNo(functions.generateOrderNo(lendApplyBo.fetchAccount().getAccountType(), input.getUid()));
        String customerNo = lendBizCacheProxyService.safetyCustomerInfoFromPersonas(input.getBizSerial(), input.getUid(), null).getCustomerNo();
        lendApplyBo.setCusOrderNo(functions.generateCusOrderNoV2(input.getUid(), customerNo));
    }

    protected void assembleRequestParam(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        if (lendApplyBo.getRequestParam() != null) {
            return;
        }
        Map<String, Object> requestParam = ParameterThreadLocal.getAllParamsMap();
        lendApplyBo.setRequestParam(requestParam);
    }

    protected void lendCacheFailFast(LendApplyCommitInput input, LendApplyBo lendApplyBo) {
        if (lendApplyBo.fetchAccount().getProductCd() != null) {
            lendBizCacheProxyService.safetyProductSubCdInfo(input.getBizSerial(),
                    lendApplyBo.fetchAccount().getProductCd(), BizFlowFieldGetter.stage(input, lendApplyBo), null, input.getCycleInterval(), input.getCycleType());
        }
        bizFlowBizPojoGetter.coupon(input, lendApplyBo);
        lendBizCacheProxyService.safetyUserInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
        lendBizCacheProxyService.safetyCustomerInfoFromPersonas(input.getBizSerial(), input.getUid(), null);
    }

    protected void calcAccountTypeByProductCd(LendApplyBo.Account account) {
        account.setAccountType(productConfigProvider.safetyAccountType(account.getProductCd()));
    }

    protected void calcAccountTypeByBizTypeForLightAsset(LendApplyBo.Account account, LendApplyCommitInput input) {
        // 轻资产时赋值TRAFFIC_TRANSFER、TT_CASH
        String accountType = LightUtils.calAccountType(account.getBizType());
        Args.notNull(accountType, "accountType");
        account.setAccountType(accountType);
    }

    protected void assembleAvailableLimitLightAsset(LendApplyBo.Account account, LendApplyCommitInput input) {
        AvailableLimitInput availableLimitInput = buildAvailableLimitInput(account, input);
        int availableLimit = availableLimitService.calcSpecialAvailableLimitV2(availableLimitInput);
        account.setPreAvailableLimit(Math.max(availableLimit, 0));
    }

    private AvailableLimitInput buildAvailableLimitInput(LendApplyBo.Account account, LendApplyCommitInput input) {
        AvailableLimitInput availableLimitInput = new AvailableLimitInput();
        availableLimitInput.setUid(input.getUid());
        availableLimitInput.setBizSerial(input.getBizSerial());
        availableLimitInput.setBizType(account.getBizType());
        availableLimitInput.setAccountType(account.getAccountType());
        availableLimitInput.setAssetBank(input.getBank());
        availableLimitInput.setAssetProductId(input.getAssetId());
        availableLimitInput.setLendSource(input.getLendSource());
        availableLimitInput.setAvailableLimit(account.getPreAvailableLimit());
        return availableLimitInput;
    }

    /**
     * 构建权益信息
     *
     * @param lendApplyBo 借款信息
     * @param input       借款提交入参
     */
    protected void assembleEquityInfo(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        LendApplyBo.EquityInfo equityInfo = lendApplyBo.fetchEquityInfo();
        // 是否已使用权益 和 是否可使用权益 标识默认为 false
        equityInfo.setCanUseEquity(BooleanUtils.isTrue(input.getCanUseEquity()));
        boolean hasUsedEquity = BooleanUtils.isTrue(input.getHasUsedEquity());
        equityInfo.setHasUsedEquity(hasUsedEquity);
        equityInfo.setEquityProductCd(input.getEquityProductCd());
        equityInfo.setSceneType(input.getSceneType());
        equityInfo.setEquityToken(input.getEquityToken());
        // 设置曝光的权益类型：当使用了权益或可以使用权益时
        equityInfo.setExposeEquityProductClass(input.getExposeEquityProductClass());

        Map<String, Object> extField = lendApplyBo.getExtField();
        extField.put(CAN_USE_EQUITY.getKey(), BooleanUtils.isTrue(input.getCanUseEquity()));
        // 存储曝光的权益类型到扩展字段
        if (hasUsedEquity || equityInfo.isCanUseEquity()) {
            extField.put(LendExtFieldEnum.EXPOSE_EQUITY_PRODUCT_CLASS.getKey(), input.getExposeEquityProductClass());
            extField.put(LendExtFieldEnum.EXPOSE_EQUITY_TOKEN.getKey(), input.getEquityToken());
        }
        if (equityInfo.isHasUsedEquity() && EquitySystemRpcService.isFeePackageProduct(input.getExposeEquityProductClass())) {
            if (StringUtils.isBlank(input.getBizTypeTag())) {
                input.setBizTypeTag(USED_EQUITY.getTag());
            } else if (!StringUtils.contains(input.getBizTypeTag(), USED_EQUITY.getTag())) {
                input.setBizTypeTag(input.getBizTypeTag() + "," + USED_EQUITY.getTag());
            }
        }
        // 是否购买
        extField.put(LendExtFieldEnum.USED_EQUITY.getKey(), hasUsedEquity);
        LendApplyBo.Account account = lendApplyBo.getAccount();
        if (hasUsedEquity && lendApplyBo.fetchLendRecordDataBo().getUserAccType() == UserAccTypeCode.HEAVY_ASSET) {
            // 重资产写入风险定价
            extField.put(LendExtFieldEnum.RISK_PRICING.getKey(), loanCorePricingProxyService.safetyFetchRiskPricing(input.getUid(), account.getProductCd(),
                    BizFlowFieldGetter.stage(input, lendApplyBo), input.getLendSource()));
        }
    }

    /**
     * {@code http://wiki.caijj.net/pages/viewpage.action?pageId=130061816}
     */
    public ProductEnum calcProduct(LendApplyBo.Account account, LendApplyCommitInput input) {
        if (input.getBfLendApplyFlowEntranceEnum() == BfLendApplyFlowEntranceEnum.LIGHT_ASSET) {
            return null;
        }

        if (StringUtils.startsWith(input.getProductCd(), "DS_")) {
            return EnumUtils.safetyConvert(ProductEnum.class, input.getProductCd());
        }

        if (input.getBizType() == BizTypeCode.HB_IMPREST) {
            return ProductEnum.HB_IMPREST;
        }

        if (input.getBizType() == BizTypeCode.API_ASSET) {
            return ProductEnum.API_ASSET_SELF;
        }

        if (input.getProductCd() != null && BizTypeToProductCdConverter.PRODUCT_SUPER_LIST.contains(input.getProductCd())) {
            return EnumUtils.safetyConvert(ProductEnum.class, input.getProductCd());
        }

        return functions.revertMappingProduct(functions.mappingProduct(input.getBizTypeTag(), account.getBizType(), null));
    }

    public UserAccTypeCode calcUserAccType(String bank, LendApplyBo.Account account) {
        if (LeBizUtils.isDcp(account.getBizType())) {
            return UserAccTypeCode.HEAVY_ASSET;
        }
        return facadeFundConfigClient.userAccTypeCode(bank);
    }
}
