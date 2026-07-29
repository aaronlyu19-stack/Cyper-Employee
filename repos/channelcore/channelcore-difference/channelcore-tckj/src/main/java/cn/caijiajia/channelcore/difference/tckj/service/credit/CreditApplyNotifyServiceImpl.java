package cn.caijiajia.channelcore.difference.tckj.service.credit;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.tckj.constants.credit.CreditAuditStatus;
import cn.caijiajia.channelcore.difference.tckj.entity.notify.AuditNotifyReq;
import cn.caijiajia.channelcore.difference.tckj.entity.notify.AuditNotifyReq.AmountTerm;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.integration.http.feign.riskbizcore.RiskBizCoreDelegator;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.common.BusinessTypeLimitConfig;
import cn.caijiajia.channelcore.service.bo.common.BusinessTypeLimitConfig.LendLimitConfig;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IAssetAccountService;
import cn.caijiajia.channelcore.service.difference.credit.ICreditApplyNotifyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 授信回调服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Service
public class CreditApplyNotifyServiceImpl implements ICreditApplyNotifyService {

    @Autowired
    private IAssetAccountService assetAccountService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Resource
    private CommonService commonService;
    @Autowired
    private RiskBizCoreDelegator riskBizCoreDelegator;
    @Autowired
    private Configs configs;
    @Autowired
    private ICreditQueryService creditQueryService;

    @Override
    public String channel() {
        return SystemChannel.TCKJ.getChannel();
    }

    @Override
    public void notify(String result, UserApiAccountOutBo userApiAccount, UserApply userApply, UserApplyLog userApplylog) {
        PreconditionUtil.checkArgument(StringUtils.isNotBlank(result), () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApply != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        PreconditionUtil.checkArgument(userApplylog != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        //通知第三方
        AuditNotifyReq auditNotifyReq = AuditNotifyReq.builder()
                .orderId(Long.valueOf(userApplylog.getSerial()))
                .auditResult(CreditStatusEnum.ACCEPTED.name().equals(result) ? CreditAuditStatus.ALLOW.getCode() : CreditAuditStatus.REJECT.getCode())
                .auditTime(userApply.getUpdatedAt().getTime())
                .build();
        if (CreditAuditStatus.ALLOW.getCode().equals(auditNotifyReq.getAuditResult())) {
            QueryCreditResponse queryCreditResponse = creditQueryService.creditQuery(userApply.getUid(), userApply.getChannel());
            auditNotifyReq.setRemark(CreditAuditStatus.ALLOW.getMsg());
            PreconditionUtil.checkArgument(userApiAccount != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
            auditNotifyReq.setMinAmount(50000);
            auditNotifyReq.setMaxAmount(userApiAccount.getAclLimit());
            auditNotifyReq.setValidTime(Optional.ofNullable(queryCreditResponse.getExpiryTime()).map(Date::getTime).orElse(DateUtil.defaultValidTime()));
            auditNotifyReq.setTerm(this.getTerm(userApply.getUid(), userApply.getLawid(), SystemChannel.TCKJ.getChannel()));
            auditNotifyReq.setAmountTerm(this.convertAmountTerm(auditNotifyReq.getTerm(), userApiAccount.getBusinessType(), userApiAccount.getLastNodeBusinessType()));
            auditNotifyReq.setStep(10000);
        } else {
            auditNotifyReq.setRemark(CreditAuditStatus.REJECT.getMsg());
        }
        commonService.egressPostForm(SystemChannel.TCKJ.getChannel(), "creditResultNotify", auditNotifyReq, null, null);
    }

    /**
     * 通过渠道配置和风控接口聚合取数
     *
     * @param channel
     * @return
     */
    private List<Integer> getTerm(String uid, String lawId, String channel) {
        JSONObject channelParam = configsUtil.getChannelParam(channel);
        JSONArray jsonArray = channelParam.getJSONArray("stageList");
        if (!CollectionUtils.isEmpty(jsonArray)) {
            List<Integer> stageList = jsonArray.toJavaList(Integer.class);
            // 查风险期数
            final List<Integer> riskAvailablePeriod = riskBizCoreDelegator.riskAvailablePeriod(uid, lawId, channel);
            return stageList.stream()
                    .filter(stage -> CollectionUtils.isEmpty(riskAvailablePeriod) || riskAvailablePeriod.contains(stage))
                    .collect(Collectors.toList());
        }

        return Lists.newArrayList();
    }

    /**
     * 转换金额期限匹配
     *
     * @param term
     * @param businessType
     * @param lastNodeBusinessType
     * @return
     */
    private List<AmountTerm> convertAmountTerm(List<Integer> term, String businessType, String lastNodeBusinessType) {
        List<PFProductSubItem> pfProductSubItems = assetAccountService.queryProductSub(businessType);
        List<AmountTerm> amountTerms = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(term) && CollectionUtils.isNotEmpty(pfProductSubItems)) {
            Map<String, List<PFProductSubItem>> productSubItemGroup = pfProductSubItems.stream()
                    .filter(pfProductSubItem -> term.contains(pfProductSubItem.getCycleCnt()))
                    .filter(pfProductSubItem -> pfProductSubItem.getMaxAmt() != null && pfProductSubItem.getMinAmt() != null)
                    .collect(Collectors.groupingBy(p -> p.getMaxAmt() + "_" + p.getMinAmt()));
            if (!productSubItemGroup.isEmpty()) {
                productSubItemGroup.forEach((k, v) -> {
                    amountTerms.add(AmountTerm.builder()
                            .min(v.get(0).getMinAmt())
                            .max(v.get(0).getMaxAmt())
                            .limit(v.stream().map(PFProductSubItem::getCycleCnt).distinct().collect(Collectors.toList()))
                            .build());
                });
            }
        }
        // 兼容产品工厂没有配置兜底
        if (CollectionUtils.isEmpty(amountTerms)) {
            final List<BusinessTypeLimitConfig> businessTypeLimitConfigs = configs.getBusinessTypeLimitConfigs();
            businessTypeLimitConfigs.stream()
                    .filter(config -> config.getBusinessType().equals(businessType) && config.getLastNodeBusinessType().equals(lastNodeBusinessType))
                    .findFirst()
                    .ifPresent(config -> {
                        List<LendLimitConfig> lendLimitConfigs = config.getLendLimitConfigs();
                        Map<String, List<LendLimitConfig>> LendLimitConfigGroup = lendLimitConfigs.stream()
                                .filter(lendLimitConfig -> term.contains(lendLimitConfig.getTerm()))
                                .filter(lendLimitConfig -> lendLimitConfig.getMaxAmt() != null && lendLimitConfig.getMinAmt() != null)
                                .collect(Collectors.groupingBy(p -> p.getMaxAmt() + "_" + p.getMinAmt()));
                        if (!LendLimitConfigGroup.isEmpty()) {
                            LendLimitConfigGroup.forEach((k, v) -> {
                                amountTerms.add(AmountTerm.builder()
                                        .min(v.get(0).getMinAmt())
                                        .max(v.get(0).getMaxAmt())
                                        .limit(v.stream().map(LendLimitConfig::getTerm).distinct().collect(Collectors.toList()))
                                        .build());
                            });
                        }
                    });
        }
        return amountTerms;
    }
}
