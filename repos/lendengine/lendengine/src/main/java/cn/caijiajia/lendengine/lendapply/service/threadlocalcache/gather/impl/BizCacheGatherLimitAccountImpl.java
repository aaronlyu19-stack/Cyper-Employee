package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl;

import cn.caijiajia.assemblingengine.configclient.client.AssetAccountClient;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.BlockedSenceConstants;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFieldAdapter;
import cn.caijiajia.lendengine.lendapply.service.middleware.validator.LendPropertyValidator;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.constants.LendBizCacheEnum;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.IBizCacheService;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.availabelimit.AvailableLimitServiceImpl;
import cn.caijiajia.lendengine.util.LEUtils;
import cn.caijiajia.lendengine.util.MonitorV2ExceptionUtils;
import cn.caijiajia.riskaccountengine.common.req.GetLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 用于轻资产
 *
 * @author liMingLiang
 */
@Slf4j
@Service
public class BizCacheGatherLimitAccountImpl implements IBizCacheService<UserAccountGatherReq, UserLimitAccount> {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    @Autowired
    private AssetAccountClient assetAccountClient;

    @Autowired
    private AvailableLimitServiceImpl availableLimitService;

    @Autowired
    private LendPropertyValidator validator;

    @Autowired
    private BizFieldAdapter bizFieldAdapter;

    @Autowired
    private Configs configs;

    @Override
    public UserLimitAccount fetch(UserAccountGatherReq userAccountGatherReq) {
        bizFieldAdapter.fixField(userAccountGatherReq);
        validator.validate(userAccountGatherReq);
        String actualAccountType = calcActualAccountType(userAccountGatherReq);
        GetLimitReq req = GetLimitReq.builder()
                .uid(userAccountGatherReq.getUid())
                .businessTypes(Lists.newArrayList(actualAccountType))
                .requireMarketLimit(false)
                .build();
        List<GetLimitResp> getLimitRespList = creditAccountFeignClient.listLimitsV1(req);
        Optional<UserLimitAccount> userAccountOptional = getLimitRespList.stream().map(resp -> {
            UserLimitAccount userLimitAccount = new UserLimitAccount();
            userLimitAccount.setAccountNo(resp.getAccountNo());
            userLimitAccount.setBusinessType(resp.getBusinessType());
            userLimitAccount.setActualAccountType(actualAccountType);
            userLimitAccount.setLimit(resp.getRiskCreditAcl());
            userLimitAccount.setAvailableLimit(LEUtils.nvl(resp.getRiskAvailableAcl(), 0));
            userLimitAccount.setCreatedAt(resp.getCreatedDate());
            arrangeUserLimitAccount(userAccountGatherReq, userLimitAccount);
            userLimitAccount.setFrozen(resp.getFrozen());
            //REQ-22208对客额度
            dealCustomerLimit(resp, userAccountGatherReq, userLimitAccount);
            return userLimitAccount;
        }).findFirst();
        if (userAccountOptional.isPresent()) {
            return userAccountOptional.get();
        }
        LELog.warn(log, null, () -> LogPayLoad.of("根据账户类型无法找到指定的额度账户", userAccountGatherReq));
        MonitorV2ExceptionUtils.throwExceptionWithMsg(ErrorRspCode.ACCOUNT_NOT_EXISTS, BlockedSenceConstants.LOAN_STEP_END_LEND_DATA_ERR, "根据账户类型无法找到指定的额度账户");
        return null;
    }

    private void arrangeUserLimitAccount(UserAccountGatherReq userAccountGatherReq, UserLimitAccount userLimitAccount) {
        if (LendSourceService.isH5(userAccountGatherReq.getLendSource())) {
            userLimitAccount.setAvailableLimit(availableLimitService.calcAvailableLimitForH5ByConfig(
                    userAccountGatherReq.getProductCd(), userLimitAccount.getAvailableLimit())
            );
        }
    }

    private String calcActualAccountType(UserAccountGatherReq userAccountGatherReq) {
        if (LendSourceService.isH5(userAccountGatherReq.getLendSource())) {
            return cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum.H5_MICROCREDIT.name();
        }
        if (userAccountGatherReq.getUserAccType() == UserAccTypeCode.LIGHT_ASSET) {
            return userAccountGatherReq.getAccountType();
        }
        return assetAccountClient.queryAssetAccount(
                Preconditions.checkNotNull(userAccountGatherReq.getProductCd()),
                LendSourceService.getChannel(userAccountGatherReq.getLendSource())
        );
    }

    @Override
    public LendBizCacheEnum cacheEnum() {
        return LendBizCacheEnum.LIMIT_ACCOUNT;
    }


    /**
     * 加工对客额度
     *
     * @param resp                 额度系统返回
     * @param userAccountGatherReq 账户参数
     * @param userLimitAccount     账户返回
     */
    private void dealCustomerLimit(GetLimitResp resp, UserAccountGatherReq userAccountGatherReq, UserLimitAccount userLimitAccount) {
        List<String> supportCustomerLimitBizTypeList = configs.getSupportCustomerLimitBizTypeList();
        //不支持对客额度
        if (BooleanUtils.isNotTrue(userAccountGatherReq.getCustomerLimitSupport())) {
            userLimitAccount.setCustomerLimit(resp.getRiskCreditAcl());
            userLimitAccount.setCustomerAvailableLimit(LEUtils.nvl(resp.getRiskAvailableAcl(), 0));
            return;
        }
        //业务类型不支持
        String bizType = userAccountGatherReq.getBizType() == null ? null : userAccountGatherReq.getBizType().name();
        if (BooleanUtils.isNotTrue(supportCustomerLimitBizTypeList.contains(bizType))) {
            userLimitAccount.setCustomerLimit(resp.getRiskCreditAcl());
            userLimitAccount.setCustomerAvailableLimit(LEUtils.nvl(resp.getRiskAvailableAcl(), 0));
            return;
        }
        Integer visibleCreditAcl = resp.getVisibleCreditAcl();
        Integer visibleAvailableAcl = resp.getVisibleAvailableAcl();
        if (null == visibleCreditAcl || visibleCreditAcl < LEUtils.nvl(resp.getRiskCreditAcl(), 0)) {
            visibleCreditAcl = resp.getRiskCreditAcl();
        }
        if (null == visibleAvailableAcl || visibleAvailableAcl < LEUtils.nvl(resp.getRiskAvailableAcl(), 0)) {
            visibleAvailableAcl = LEUtils.nvl(resp.getRiskAvailableAcl(), 0);
        }
        userLimitAccount.setCustomerLimit(visibleCreditAcl);
        userLimitAccount.setCustomerAvailableLimit(visibleAvailableAcl);
        log.info("加工对客额度:额度系统返回-{},加工返回-{}", JSON.toJSONString(resp), JSON.toJSONString(userLimitAccount));
    }
}
