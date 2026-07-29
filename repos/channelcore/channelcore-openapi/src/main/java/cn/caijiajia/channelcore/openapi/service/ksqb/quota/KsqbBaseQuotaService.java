package cn.caijiajia.channelcore.openapi.service.ksqb.quota;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditContractState;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbQuotaNotify;
import cn.caijiajia.channelcore.service.common.credit.ICreditLimitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 快手钱包用户额度
 */
@Service
public class KsqbBaseQuotaService {

    @Resource
    private ConfigNotifyService configNotifyService;
    @Resource
    private ConfigsUtil configsUtil;
    @Resource
    private ICreditLimitService creditLimitService;
    @Resource
    private BlockCodeFeignClient blockCodeFeignClient;

    protected void quotaNotify(UserApply userApply) {
        CreditLimitResponse creditLimitResponse = creditLimitService.creditLimitQuery(userApply.getUid(),userApply.getChannel());

        Float annualFeeRate = creditLimitResponse.getFeeRateInfoList().stream()
                .map(CreditLimitResponse.FeeRateResp::getAnnualFeeRate)
                .min(Comparator.comparing(Function.identity())).orElse(null);
        List<KsqbQuotaNotify.RateInfo> rateInfoList = Lists.newArrayList();
        KsqbQuotaNotify.RateInfo rateInfo = KsqbQuotaNotify.RateInfo.builder()
                .loanRate(String.valueOf(annualFeeRate)).build();
        rateInfoList.add(rateInfo);
        List<KsqbQuotaNotify.LoanApplyLimitInfo> loanApplyLimitInfoList = Lists.newArrayList();
        KsqbQuotaNotify.LoanApplyLimitInfo limitInfo = KsqbQuotaNotify.LoanApplyLimitInfo.builder()
                .maxLoanApplyFen(NumberUtil.yuan2Fen(creditLimitResponse.getAvailableAmount().doubleValue()))
                .minLoanApplyFen(NumberUtil.yuan2Fen(creditLimitResponse.getStartLoanAmount().doubleValue()))
                .loanPeriodLimit(creditLimitResponse.getSupportPeriods()).build();
        loanApplyLimitInfoList.add(limitInfo);
        KsqbQuotaNotify notify = KsqbQuotaNotify.builder()
                .institutionCreditApplyNo(creditLimitResponse.getLawId())
                .creditApplyNo(creditLimitResponse.getApplyNo())
                .creditContractState(getAccountStatus(userApply.getUid(),creditLimitResponse.getAccountStatus()))
                .creditLimitFen(NumberUtil.yuan2Fen(creditLimitResponse.getCreditAmount().doubleValue()))
                .remainLimitFen(NumberUtil.yuan2Fen(creditLimitResponse.getAvailableAmount().doubleValue()))
                .expireTime(creditLimitResponse.getExpireDate())
                .unfrozenTime(getUnfrozenTime(userApply.getUid()))
                .rateList(rateInfoList)
                .loanApplyLimit(loanApplyLimitInfoList)
                .build();


        // 获取渠道配置信息
        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(SystemConstant.KSQB_ROUTENAME);
        // 解析渠道配置中的调额通知和渠道别名
        String availableQuotaChangeNotify = channelConfig.getCreditConfig().getAvailableQuotaChangeNotify();
        String egressAlias = channelConfig.getChannelBaseConfig().getEgressAlias();

        // 构建并发送通知消息
        configNotifyService.egressPost(SystemConstant.KSQB_ROUTENAME, egressAlias, "availableQuotaChangeNotify", availableQuotaChangeNotify,
                JSON.toJSONString(notify), Maps.newHashMap(), null, true);
    }

    /**
     * ksqb转换额度状态
     * @param uid uid
     * @param accountStatus 账户状态
     * @return 额度状态
     */
    public String getAccountStatus(String uid,String accountStatus){
        if ("ACTIVE".equals(accountStatus)) {
            // 查询管制码列表以判断是否冻结
            List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(uid, null, null);
            // 如果存在管制码，表示账户被冻结
            if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
                return KsqbCreditContractState.FROZEN.name();
            }
            // 无管制码，账户为活跃状态
            return KsqbCreditContractState.ACTIVE.name();
        } else if ("INACTIVE".equals(accountStatus)) {
            // 账户状态为非活跃（过期）
            return KsqbCreditContractState.EXPIRED.name();
        } else if ("FROZEN".equals(accountStatus)) {
            // 账户状态为冻结
            return KsqbCreditContractState.FROZEN.name();
        }
        return null;
    }

    /**
     * 账户解冻时间
     * @param uid uid
     * @return 账户解冻时间
     */
    public Long getUnfrozenTime(String uid) {
        long blockExpireTime = 0L;
        // 获取管制码
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(uid, null, null);
        if (CollectionUtils.isNotEmpty(blockCodeQueryResps)) {
            List<BlockCodeQueryResp> noExpireDate = blockCodeQueryResps.stream().filter(blockCodeQueryResp -> Objects.isNull(blockCodeQueryResp.getExpireDate())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(noExpireDate)) {
                // 管制码没有有效期，长期冻结
                return DateUtil.defaultValidTime();
            }
            // 获取多大管制到期时间
            blockExpireTime = blockCodeQueryResps.stream()
                    .filter(blockCodeQueryResp -> Objects.nonNull(blockCodeQueryResp.getExpireDate()))
                    .mapToLong(blockCodeQueryResp -> blockCodeQueryResp.getExpireDate().getTime())
                    .max().orElse(0);

        }
        // 管制到期时间
        return blockExpireTime > 0 ? blockExpireTime : null;
    }
}
