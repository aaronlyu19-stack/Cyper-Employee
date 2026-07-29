package cn.caijiajia.channelcoreapi.service.riskaccount;

import cn.caijiajia.channelcoreapi.constants.ApiBusinessTypeEnum;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountStatus;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AssetType;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountLimitBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.riskaccount.IRiskAccountDelegator;
import cn.caijiajia.channelcoreapi.repository.CreditApplyRepository;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.user.UserLabelService;
import cn.caijiajia.channelcoreapi.util.DateUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <pre>
 * 额度账户相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/1/16
 */
@Service("apiRiskAccountService")
public class RiskAccountService {

    @Autowired
    private DelegatorFactory delegatorFactory;
    @Autowired
    private UserLabelService userLabelService;
    @Autowired
    private CreditApplyRepository creditApplyRepository;

    /**
     * 查询额度账户管制码列表
     *
     * @param uid          用户id
     * @return 管制码列表
     */
    public List<RiskAccountBlockCodeBO> queryRiskAccountBlockCodeList(String uid) {
        return delegatorFactory.getRiskAccountDelegator().queryBlockCodes(uid);
    }

    /**
     * 查询额度账户
     * 如果轻重都有账户,取授信额度最高的那个
     *
     * @param channel 渠道
     * @param uid     内部用户id
     * @return 额度账户
     */
    public RiskAccountLimitBO queryRiskAccountLimit(String channel, String uid) {
        // 判断用户轻重资产
        final ApiBusinessTypeEnum businessType = userLabelService.getUserLabel(uid, channel);
        // 查询额度账户
        final IRiskAccountDelegator riskAccountDelegator = delegatorFactory.getDelegator(IRiskAccountDelegator.class);
        final List<RiskAccountLimitBO> riskAccountLimitBOList = riskAccountDelegator.listLimitsV1(uid, channel);
        if (CollectionUtils.isNotEmpty(riskAccountLimitBOList)) {
            if (ApiBusinessTypeEnum.API_ASSET.equals(businessType)) {
                // 重资产账户,直接用channel过滤即可
                RiskAccountLimitBO accountLimitBO = riskAccountLimitBOList.stream()
                        .filter(riskAccountLimitBO -> AssetType.HEAVY.equals(riskAccountLimitBO.getAssetsType()) && channel.equals(riskAccountLimitBO.getChannel()))
                        .max(Comparator.comparing(RiskAccountLimitBO::getRiskCreditAcl))
                        .orElse(null);
                if (Objects.nonNull(accountLimitBO)) {
                    List<RiskAccountBlockCodeBO> riskAccountBlockCodeList = this.queryRiskAccountBlockCodeList(uid);
                    accountLimitBO.setBlockCodeList(riskAccountBlockCodeList);
                    if (accountLimitBO.getExpireDate() == null) {
                        accountLimitBO.setExpireDate(DateUtil.longTime());
                    }
                }
                return accountLimitBO;
            }
            if (ApiBusinessTypeEnum.API_LIGHT.equals(businessType)) {
                // 轻资产账户,需要匹配授信记录上资方
                final List<RiskAccountLimitBO> lightAccountLimitList = riskAccountLimitBOList.stream()
                        .filter(riskAccountLimitBO -> AssetType.LIGHT.equals(riskAccountLimitBO.getAssetsType()))
                        .collect(Collectors.toList());
                final List<CreditApplyRecord> creditApplyRecordList = creditApplyRepository.findAcceptedByChannelAndUid(channel, uid);
                if (CollectionUtils.isNotEmpty(creditApplyRecordList)) {
                    final List<String> lightAssetIdList = creditApplyRecordList.stream().map(CreditApplyRecord::getAssetId).filter(StringUtils::isNotBlank).collect(Collectors.toList());
                    return lightAccountLimitList.stream()
                            .filter(riskAccountLimitBO -> lightAssetIdList.stream().anyMatch(riskAccountLimitBO.getBusinessType()::contains))
                            .max(Comparator.comparing(RiskAccountLimitBO::getRiskCreditAcl))
                            .orElse(null);
                }
            }
        }
        return null;
    }

    /**
     * 检查是否存在有效的额度账户
     *
     * @param channel 渠道
     * @param uid     内部用户id
     * @return Indicator
     */
    public Indicator checkActiveLimit(String channel, String uid) {
        final RiskAccountLimitBO riskAccountLimitBO = this.queryRiskAccountLimit(channel, uid);
        return this.checkActiveLimit(riskAccountLimitBO);
    }

    /**
     * 检查是否存在有效的额度账户
     *
     * @param riskAccountLimitBO 额度账户
     * @return Indicator
     */
    public Indicator checkActiveLimit(RiskAccountLimitBO riskAccountLimitBO) {
        if (riskAccountLimitBO == null) {
            return Indicator.N;
        }
        return !AccountStatus.INACTIVE.equals(riskAccountLimitBO.getAccountStatus()) ? Indicator.Y : Indicator.N;
    }

}
