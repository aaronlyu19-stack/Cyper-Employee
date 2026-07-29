package cn.caijiajia.channelcore.difference.tckj.conver.credit;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.tckj.constants.credit.CreditAuditStatus;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditLimitResponse;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjQueryCreditRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjQueryCreditResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.bo.common.BusinessTypeLimitConfig;
import cn.caijiajia.channelcore.service.bo.common.BusinessTypeLimitConfig.LendLimitConfig;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IAssetAccountService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


/**
 * <pre>
 * 查询授信额度请求参数转换
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "queryCredit")
public class TckjQueryCreditConvertor extends TckjGroovyHttpConvertor {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private IAssetAccountService assetAccountService;
    @Autowired
    private ICreditQueryService creditQueryService;
    @Autowired
    private Configs configs;

    @Override
    public Request convertorToRequest(Object obj) {
        String requestBody = obj.toString();
        logger.info("tckj查询授信额度请求参数:{}", requestBody);
        TckjQueryCreditRequest tckjQueryCreditRequest = JSON.parseObject(requestBody, TckjQueryCreditRequest.class);
        ValidateUtil.validate(tckjQueryCreditRequest);
        String channel = SystemConstant.TCKJ_ROUTENAME;
        String creditRefNo = String.valueOf(tckjQueryCreditRequest.getOrderId());
        List<UserApply> userApplyList = creditQueryService.queryUserApplyByCuid(SystemConstant.TCKJ_ROUTENAME, tckjQueryCreditRequest.getOpenId());
        if (CollectionUtils.isNotEmpty(userApplyList)) {
            creditRefNo = userApplyList.stream()
                    .filter(userApply -> CreditStatusEnum.ACCEPTED.name().equals(userApply.getStatus()))
                    .findFirst()
                    .map(UserApply::getSerial)
                    .orElse(String.valueOf(tckjQueryCreditRequest.getOrderId()));
        }
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(creditRefNo, channel);
        if (null == ua) {
            UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(creditRefNo, channel);
            if (null == userApplyLog) {
                logger.warn("TCKJ授信查询id:{}不存在..", creditRefNo);
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST);
            }
            HttpReqContextLocal.getArgs().put("userApplyLog", userApplyLog);
            logger.warn("进件处理中的授信 id:{}..", creditRefNo);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE);
        }

        QueryCreditRequest qcr = new QueryCreditRequest();
        qcr.setUserId(tckjQueryCreditRequest.getOpenId());
        qcr.setApplyNo(creditRefNo);
        return qcr;
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        QueryCreditResponse queryCreditResponse = (QueryCreditResponse) obj;
        final String result = queryCreditResponse.getResult();
        // 授信处理中
        if (RespChannelCoreCode.STATUS_P.getCode().equals(result)) {
            return TckjQueryCreditResponse.builder().auditResult(CreditAuditStatus.PROCESSING.getCode()).auditTime(System.currentTimeMillis()).build();
        }
        // 授信失败
        if (RespChannelCoreCode.STATUS_F.getCode().equals(result)) {
            return TckjQueryCreditResponse.builder().auditResult(CreditAuditStatus.REJECT.getCode()).auditTime(System.currentTimeMillis()).build();
        }
        // 授信成功
        if (RespChannelCoreCode.STATUS_S.getCode().equals(result)) {
            TckjQueryCreditResponse tckjQueryCreditResponse = new TckjQueryCreditResponse();
            tckjQueryCreditResponse.setAuditResult(CreditAuditStatus.ALLOW.getCode());
            tckjQueryCreditResponse.setAuditTime(queryCreditResponse.getApprovalTime());
            tckjQueryCreditResponse.setMinAmount(queryCreditResponse.getMinAmount());
            tckjQueryCreditResponse.setMaxAmount(queryCreditResponse.getLimit());
            tckjQueryCreditResponse.setTerm(queryCreditResponse.getLoanTerm());
            Long validTime = Optional.ofNullable(queryCreditResponse.getExpiryTime()).map(Date::getTime).orElse(DateUtil.defaultValidTime());
            tckjQueryCreditResponse.setValidTime(validTime);
            Object account = HttpReqContextLocal.getArgs().get("account");
            if (account instanceof AccountsResp) {
                AccountsResp accountResp = (AccountsResp) account;
                // 可用额度小于最小可借额度时关单
                final Integer availableLimit = Optional.ofNullable(accountResp.getAvailableLimit()).orElse(0);
                final Integer minAmount = Optional.ofNullable(queryCreditResponse.getMinAmount()).orElse(0);
                if (availableLimit <= 0 || availableLimit.compareTo(minAmount) < 0) {
                    return TckjQueryCreditResponse.builder().auditResult(CreditAuditStatus.CLOSE.getCode()).auditTime(System.currentTimeMillis()).build();
                }
                tckjQueryCreditResponse.setMaxAmount(availableLimit);
                tckjQueryCreditResponse.setAmountTerm(this.convertAmountTerm(tckjQueryCreditResponse.getTerm(), accountResp.getBusinessType(), accountResp.getLastNodeBusinessType()));
            }
            tckjQueryCreditResponse.setStep(10000);
            return tckjQueryCreditResponse;
        }
        return queryCreditResponse;
    }

    /**
     * 转换金额期限匹配
     *
     * @param term
     * @param businessType
     * @param lastNodeBusinessType
     * @return
     */
    private List<TckjQueryCreditResponse.AmountTerm> convertAmountTerm(List<Integer> term, String businessType, String lastNodeBusinessType) {
        List<PFProductSubItem> pfProductSubItems = assetAccountService.queryProductSub(businessType);
        List<TckjQueryCreditResponse.AmountTerm> amountTerms = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(term) && CollectionUtils.isNotEmpty(pfProductSubItems)) {
            Map<String, List<PFProductSubItem>> productSubItemGroup = pfProductSubItems.stream()
                    .filter(pfProductSubItem -> term.contains(pfProductSubItem.getCycleCnt()))
                    .filter(pfProductSubItem -> pfProductSubItem.getMaxAmt() != null && pfProductSubItem.getMinAmt() != null)
                    .collect(Collectors.groupingBy(p -> p.getMaxAmt() + "_" + p.getMinAmt()));
            if (!productSubItemGroup.isEmpty()) {
                productSubItemGroup.forEach((k, v) -> {
                    amountTerms.add(TckjQueryCreditResponse.AmountTerm.builder()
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
                                amountTerms.add(TckjQueryCreditResponse.AmountTerm.builder()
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

    @Override
    public Response exceptionConvert(Throwable throwable) {
        // 授信处理中
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_SUBMIT_HANDLE.getCode().equals(se.getErrorCode())) {
                return TckjQueryCreditResponse.builder().auditResult(CreditAuditStatus.PROCESSING.getCode()).auditTime(System.currentTimeMillis()).build();
            }
        }
        return super.exceptionConvert(throwable);
    }
}
