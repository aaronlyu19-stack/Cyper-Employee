package cn.caijiajia.channelcore.difference.yqg.service.credit;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.yqg.constants.credit.CreditStatus;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryCreditResponse;
import cn.caijiajia.channelcore.difference.yqg.entity.credit.YqgQueryLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.common.BusinessTypeLimitConfig;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.user.IUserService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IAssetAccountService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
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
 * 授信相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/23
 */
@Service
public class YqgCreditService {

    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private ICreditQueryService creditQueryService;
    @Autowired
    private IAssetAccountService assetAccountService;
    @Autowired
    private Configs configs;
    @Autowired
    private RiskAccountService riskAccountService;

    @Autowired
    private IUserService userService;

    /**
     * 查询授信结果
     *
     * @param applyNo
     * @param queryCreditResponse
     * @return
     */
    public YqgQueryCreditResponse queryCredit(String applyNo, QueryCreditResponse queryCreditResponse) {
        final String result = queryCreditResponse.getResult();
        // 授信处理中
        if (RespChannelCoreCode.STATUS_P.getCode().equals(result)) {
            return YqgQueryCreditResponse.builder()
                    .creditNo(applyNo)
                    .status(CreditStatus.PROCESSING.getCode())
                    .processTime(System.currentTimeMillis())
                    .expireTime(System.currentTimeMillis())
                    .remark(CreditStatus.PROCESSING.getMsg())
                    .build();
        }
        // 授信成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            Integer availableLimit = queryCreditResponse.getMaxAmount();
            Object account = HttpReqContextLocal.getArgs().get("account");
            if (account instanceof AccountsResp) {
                AccountsResp accountResp = (AccountsResp) account;
                availableLimit = accountResp.getAvailableLimit();
            }
            Long validTime = Optional.ofNullable(queryCreditResponse.getExpiryTime()).map(Date::getTime).orElse(DateUtil.defaultValidTime());
            return YqgQueryCreditResponse.builder()
                    .creditNo(applyNo)
                    .status(CreditStatus.ALLOW.getCode())
                    .creditLimit(queryCreditResponse.getLimit())
                    .availableCreditLimit(availableLimit)
                    .expireTime(validTime)
                    .processTime(System.currentTimeMillis())
                    .remark(CreditStatus.ALLOW.getMsg())
                    .limitType(3)
                    .build();
        }
        // 授信失败
        return YqgQueryCreditResponse.builder()
                .creditNo(applyNo)
                .status(CreditStatus.REJECT.getCode())
                .processTime(System.currentTimeMillis())
                .expireTime(DateUtil.plusDay(new Date(), 30).getTime())
                .remark(CreditStatus.REJECT.getMsg())
                .build();
    }

    /**
     * 查询账户额度
     *
     * @param queryCreditResponse 查询授信结果
     * @return YqgQueryLimitResponse
     */
    public YqgQueryLimitResponse queryLimit(String applyNo, QueryCreditResponse queryCreditResponse) {
        String channel = SystemConstant.YQG_ROUTENAME;
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(applyNo, channel);
        if (ua != null && CreditStatusEnum.isAccepted(ua.getStatus())) {
            if (queryCreditResponse == null) {
                queryCreditResponse = creditQueryService.creditQuery(ua.getUid(), channel);
            }
            // 账户状态判断
            if (AccountStatusEnum.CANCELLATION.name().equals(queryCreditResponse.getAccountStatus())
                    || AccountStatusEnum.BLOCKED.name().equals(queryCreditResponse.getAccountStatus())
                    || AccountStatusEnum.FROZEN.name().equals(queryCreditResponse.getAccountStatus())) {
                return YqgQueryLimitResponse.builder()
                        .creditNo(applyNo)
                        .status(2)
                        .reason("账户状态异常")
                        .build();
            }
            // 额度失效
            final Date expiryTime = queryCreditResponse.getExpiryTime();
            if (expiryTime != null && expiryTime.before(new Date())) {
                return YqgQueryLimitResponse.builder()
                        .creditNo(applyNo)
                        .status(2)
                        .reason("账户额度失效")
                        .build();
            }
            // 可用额度判断
            if (queryCreditResponse.getMaxAmount() < queryCreditResponse.getMinAmount()) {
                return YqgQueryLimitResponse.builder()
                        .creditNo(applyNo)
                        .status(2)
                        .reason("可用额度不足")
                        .build();
            }
            // 管制码判断
            List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(ua.getUid());
            if (CollectionUtils.isNotEmpty(blockCodeBOList)) {
                return YqgQueryLimitResponse.builder()
                        .creditNo(applyNo)
                        .status(2)
                        .reason("账户被冻结")
                        .build();
            }
            //用户注销状态判断
            boolean isClosed = userService.isClosed(ua.getUid());
            if(isClosed){
                return YqgQueryLimitResponse.builder()
                        .creditNo(applyNo)
                        .status(2)
                        .reason("用户已注销")
                        .build();
            }

            final List<Integer> loanTerm = queryCreditResponse.getLoanTerm();
            AccountsResp accountResp = (AccountsResp) HttpReqContextLocal.getArgs().get("account");
            final String businessType = accountResp.getBusinessType();
            final String lastNodeBusinessType = accountResp.getLastNodeBusinessType();
            return YqgQueryLimitResponse.builder()
                    .creditNo(applyNo)
                    .status(1)
                    .terms(this.convertAmountTerm(loanTerm, businessType, lastNodeBusinessType, queryCreditResponse.getMaxAmount()))
                    .build();
        }
        return YqgQueryLimitResponse.builder()
                .creditNo(applyNo)
                .status(2)
                .remark("无授信记录")
                .build();
    }

    /**
     * 查询账户额度
     *
     * @param creditLimitResponse
     * @return
     */
    public YqgQueryLimitResponse queryLimit(CreditLimitResponse creditLimitResponse) {
        final String applyNo = creditLimitResponse.getApplyNo();
        return this.queryLimit(applyNo, null);
    }

    /**
     * 转换金额期限匹配
     * 此方法旨在根据提供的期限、业务类型和最大金额，查询并转换出金额期限匹配的信息
     *
     * @param term 期限列表，表示可供选择的贷款期限
     * @param businessType 业务类型，表示贷款的业务分类
     * @param lastNodeBusinessType 兜底配置时，节点的业务类型
     * @param maxAmount 最大金额，用于限制匹配的最大贷款金额
     * @return 返回一个金额期限匹配的列表，包含根据条件查询到的贷款金额和期限选项
     */
    public List<YqgQueryLimitResponse.Term> convertAmountTerm(List<Integer> term, String businessType, String lastNodeBusinessType, Integer maxAmount) {
        List<YqgQueryLimitResponse.Term> amountTerms = Lists.newArrayList();
        if (StringUtils.isNotBlank(businessType)) {
            List<PFProductSubItem> pfProductSubItems = assetAccountService.queryProductSub(businessType);
            if (CollectionUtils.isNotEmpty(term) && CollectionUtils.isNotEmpty(pfProductSubItems)) {
                Map<String, List<PFProductSubItem>> productSubItemGroup = pfProductSubItems.stream()
                        .filter(pfProductSubItem -> term.contains(pfProductSubItem.getCycleCnt()))
                        .filter(pfProductSubItem -> pfProductSubItem.getMaxAmt() != null && pfProductSubItem.getMinAmt() != null)
                        .collect(Collectors.groupingBy(p -> p.getMaxAmt() + "_" + p.getMinAmt()));
                if (!productSubItemGroup.isEmpty()) {
                    productSubItemGroup.forEach((k, v) -> {
                        amountTerms.add(YqgQueryLimitResponse.Term.builder()
                                .minLoanAmount(v.get(0).getMinAmt())
                                .maxLoanAmount(Math.min(v.get(0).getMaxAmt(), maxAmount))
                                .loanTermOption(v.stream().map(PFProductSubItem::getCycleCnt).distinct().collect(Collectors.toList()))
                                .build());
                    });
                }
            }
        }
        // 兼容产品工厂没有配置兜底
        if (CollectionUtils.isEmpty(amountTerms)) {
            final List<BusinessTypeLimitConfig> businessTypeLimitConfigs = configs.getBusinessTypeLimitConfigs();
            businessTypeLimitConfigs.stream()
                    .filter(config -> config.getBusinessType().equals(businessType) && config.getLastNodeBusinessType().equals(lastNodeBusinessType))
                    .findFirst()
                    .ifPresent(config -> {
                        List<BusinessTypeLimitConfig.LendLimitConfig> lendLimitConfigs = config.getLendLimitConfigs();
                        Map<String, List<BusinessTypeLimitConfig.LendLimitConfig>> LendLimitConfigGroup = lendLimitConfigs.stream()
                                .filter(lendLimitConfig -> term.contains(lendLimitConfig.getTerm()))
                                .filter(lendLimitConfig -> lendLimitConfig.getMaxAmt() != null && lendLimitConfig.getMinAmt() != null)
                                .collect(Collectors.groupingBy(p -> p.getMaxAmt() + "_" + p.getMinAmt()));
                        if (!LendLimitConfigGroup.isEmpty()) {
                            LendLimitConfigGroup.forEach((k, v) -> {
                                amountTerms.add(YqgQueryLimitResponse.Term.builder()
                                        .minLoanAmount(v.get(0).getMinAmt())
                                        .maxLoanAmount(v.get(0).getMaxAmt())
                                        .loanTermOption(v.stream().map(BusinessTypeLimitConfig.LendLimitConfig::getTerm).distinct().collect(Collectors.toList()))
                                        .build());
                            });
                        }
                    });
        }
        return amountTerms;
    }
}
