package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.accountbalance.common.constant.LimitTypeEnum;
import cn.caijiajia.hbapplycollector.feignclient.ApplyCollectorFeignClient;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
@Slf4j
@Service
public class AccountShiftService {

    @Autowired
    private AccountsRiskService accountsRiskService;

    @Autowired
    private FeeRateInfoService feeRateInfoService;

    @Autowired
    private ApplyCollectorFeignClient applyCollectorFeignClient;

    @Autowired
    private LoanAccountFeignClientProxy loanAccountFeignClient;

    public List<AccountResp> accountShift(String uid, List<String> businessTypeList, Integer productId, Integer groupId, boolean loadFeeRate) {
        List<AccountResp> accountRespList = Lists.newArrayList();
        Map<String, GetLimitResp> limitRespMap = accountsRiskService.calculation(AccountsRiskService.Req.builder()
                .uid(uid)
                .businessTypeList(businessTypeList)
                .requireMarketLimit(false)
                .build()).stream().collect(Collectors.toMap(GetLimitResp::getBusinessType, getLimitResp -> getLimitResp));
        final Map<String, AccountQueryResp> accountQueryRespMap = Maps.newHashMap();
        if (loadFeeRate) {
            accountQueryRespMap.putAll(feeRateInfoService.calculation(AccountQueryReq.builder()
                    .businessTypes(businessTypeList)
                    .uid(uid)
                    .productId(Optional.ofNullable(productId).orElse(null))
                    .groupId(Optional.ofNullable(groupId).orElse(null))
                    .build()).stream().collect(Collectors.toMap(AccountQueryResp::getBusinessType, accountQueryResp -> accountQueryResp)));
        }
        Map<String, Object> user = applyCollectorFeignClient.user(uid);
        limitRespMap.forEach((key, value) -> {
            AccountResp accountResp = AccountResp.builder()
                    .accountNo(value.getAccountNo())
                    .availableLimit(value.getRiskAvailableAcl())
                    .businessType(value.getBusinessType())
                    .limit(value.getRiskCreditAcl())
                    .uid(uid)
                    .channel(value.getChannel())
                    .createdAt(value.getCreatedDate())
                    .usedLimit(value.getUsedLimit())
                    .channel(value.getChannel())
                    .expiredAt(value.getExpireDate())
                    .build();

            if (user!=null) {
                accountResp.setName(getMapValue(user,"name"));
                accountResp.setIdentificationNo(getMapValue(user,"identificationNo"));
                accountResp.setMobile(getMapValue(user,"mobile"));
                accountResp.setAuditMobile(getMapValue(user,"auditMobile"));
                accountResp.setCustomerNo(getMapValue(user,"customerNo"));
            }

            if (accountResp.getCustomerNo() == null || accountResp.getMobile() == null || accountResp.getAuditMobile() == null) {
                List<AccountQueryResp> accountQueryResps = loanAccountFeignClient.queryAccounts(AccountQueryReq.builder()
                        .uid(uid)
                        .build());
                if (CollectionUtils.isNotEmpty(accountQueryResps)){
                    accountResp.setName(accountQueryResps.get(0).getName());
                    accountResp.setIdentificationNo(accountQueryResps.get(0).getIdentificationNo());
                    accountResp.setMobile(accountQueryResps.get(0).getMobile());
                    accountResp.setAuditMobile(accountQueryResps.get(0).getAuditMobile());
                    accountResp.setCustomerNo(accountQueryResps.get(0).getCustomerNo());
                }
            }

            if (StringUtils.isNotEmpty(value.getLimitType())) {
                accountResp.setLimitType(LimitTypeEnum.valueOf(value.getLimitType()));
            }
            if (loadFeeRate) {
                accountResp.setFeeRateInfoList(accountQueryRespMap.get(value.getBusinessType()).getFeeRateInfoList());
            }
            accountRespList.add(accountResp);
        });
        log.info("新额度体系返回accountRespList值{}"+ JSON.toJSONString(accountRespList));
        return accountRespList;
    }



    public List<AccountQueryResp> feeRateInfo(AccountQueryReq accountQueryReq) {
        return feeRateInfoService.calculation(accountQueryReq);
    }

    public List<GetLimitResp> limitInfo(String uid, List<String> businessTypeList) {
        return accountsRiskService.calculation(AccountsRiskService.Req.builder()
                .uid(uid)
                .businessTypeList(businessTypeList)
                .requireMarketLimit(false)
                .build());
    }

    private String getMapValue(Map<String,Object> user, String key) {
        if (user.get(key) != null){
            return user.get(key).toString();
        }
        return null;
    }
}
