package cn.caijiajia.channelcore.difference.tckj.conver.credit;

import cn.caijiajia.assemblingengine.common.bo.pf.PFProductSubItem;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.tckj.conver.TckjGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditLimitRequest;
import cn.caijiajia.channelcore.difference.tckj.entity.webvo.credit.TckjCreditLimitResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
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
import org.apache.commons.lang3.StringUtils;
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
@HttpHandlerConvertor(routeName = SystemConstant.TCKJ_ROUTENAME, routeKey = "creditLimit")
public class TckjCreditLimitConvertor extends TckjGroovyHttpConvertor {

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
        TckjCreditLimitRequest tckjAccessRequest = JSON.parseObject(requestBody, TckjCreditLimitRequest.class);
        ValidateUtil.validate(tckjAccessRequest);
        String applyNo = String.valueOf(tckjAccessRequest.getOrderId());
        List<UserApply> userApplyList = creditQueryService.queryUserApplyByCuid(SystemConstant.TCKJ_ROUTENAME, tckjAccessRequest.getOpenId());
        if (CollectionUtils.isNotEmpty(userApplyList)) {
            applyNo = userApplyList.stream()
                    .filter(userApply -> CreditStatusEnum.ACCEPTED.name().equals(userApply.getStatus()))
                    .findFirst()
                    .map(UserApply::getSerial)
                    .orElse(String.valueOf(tckjAccessRequest.getOrderId()));
        }
        // 构建撞库对象
        return CreditLimitRequest.builder()
                .applyNo(applyNo)
                .userId(tckjAccessRequest.getOpenId())
                .build();
    }

    @SneakyThrows
    @Override
    public Response convertToDto(Object obj) {
        CreditLimitResponse creditLimitResponse = (CreditLimitResponse) obj;
        TckjCreditLimitResponse tckjCreditLimitResponse = new TckjCreditLimitResponse();
        if (creditLimitResponse.getAvailableAmount() != null) {
            int creditAmount = creditLimitResponse.getAvailableAmount().intValue();
            tckjCreditLimitResponse.setMinAmount(50000);
            tckjCreditLimitResponse.setMaxAmount(creditAmount*100);
        }
        tckjCreditLimitResponse.setTerm(creditLimitResponse.getSupportPeriods());
        Long validTime = null;
        if (StringUtils.isNotBlank(creditLimitResponse.getExpireDate())) {
            Date date = DateUtil.parseDate(DateUtil.STANDARD_DATE_FORMAT, creditLimitResponse.getExpireDate());
            validTime = date.getTime();
        }
        tckjCreditLimitResponse.setValidTime(Optional.ofNullable(validTime).orElse(DateUtil.defaultValidTime()));
        Object businessType = HttpReqContextLocal.getArgs().get("businessType");
        Object lastNodeBusinessType = HttpReqContextLocal.getArgs().get("lastNodeBusinessType");
        if (businessType != null) {
            tckjCreditLimitResponse.setAmountTerm(this.convertAmountTerm(tckjCreditLimitResponse.getTerm(), businessType.toString(), lastNodeBusinessType.toString()));
        }
        tckjCreditLimitResponse.setStep(10000);
        return tckjCreditLimitResponse;
    }

    /**
     * 转换金额期限匹配
     *
     * @param term
     * @param businessType
     * @param s
     * @return
     */
    private List<TckjCreditLimitResponse.AmountTerm> convertAmountTerm(List<Integer> term, String businessType, String lastNodeBusinessType) {
        List<PFProductSubItem> pfProductSubItems = assetAccountService.queryProductSub(businessType);
        List<TckjCreditLimitResponse.AmountTerm> amountTerms = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(term) && CollectionUtils.isNotEmpty(pfProductSubItems)) {
            Map<String, List<PFProductSubItem>> productSubItemGroup = pfProductSubItems.stream()
                    .filter(pfProductSubItem -> term.contains(pfProductSubItem.getCycleCnt()))
                    .filter(pfProductSubItem -> pfProductSubItem.getMaxAmt() != null && pfProductSubItem.getMinAmt() != null)
                    .collect(Collectors.groupingBy(p -> p.getMaxAmt() + "_" + p.getMinAmt()));
            if (!productSubItemGroup.isEmpty()) {
                productSubItemGroup.forEach((k, v) -> {
                    amountTerms.add(TckjCreditLimitResponse.AmountTerm.builder()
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
                                amountTerms.add(TckjCreditLimitResponse.AmountTerm.builder()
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
