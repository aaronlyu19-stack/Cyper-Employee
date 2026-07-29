package cn.caijiajia.lendengine.service.impl.availabelimit;

import cn.caijiajia.bankgateway.common.req.CreditAccountReq;
import cn.caijiajia.bankgateway.common.resp.CreditAccountResp;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.bo.UserLimitAccount;
import cn.caijiajia.lendengine.common.constant.LendSourceCode;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.configuration.MaxLendAmountConfig;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.UserAccTypeCode;
import cn.caijiajia.lendengine.lendapply.service.fund.FacadeFundConfigClient;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.req.UserAccountGatherReq;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.gather.impl.BizCacheGatherLimitAccountImpl;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.service.availablelimit.*;
import cn.caijiajia.lendengine.util.LightUtils;
import cn.caijiajia.loanutil.enums.PayBusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * 可用额度计算V2实现版
 */
@Service
public class AvailableLimitServiceV2Impl implements IAvailableLimitServiceV2 {


    @Autowired
    private BizCacheGatherLimitAccountImpl limitAccountQuery;
    @Autowired
    private FacadeFundConfigClient facadeFundConfigClient;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private IAvailableLimitService oldAvailableLimitService;
    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;
    @Autowired
    private Configs configs;


    @Override
    public AvailableLimitOutputV2 calcAvailableLimit(AvailableLimitInputV2 input) {
        input.validate();
        AvailableLimitOutputV2 output = new AvailableLimitOutputV2();

        //由于limitAccountQuery目前暂时还不支持H5额度的计算获取,此处先临时兼容
        if (LendSourceService.isH5(input.getLendSource())) {
            output.setAvailableLimit(getH5AvailableLimit(input));
            return output;
        }

        boolean isLightAsset = isLightAsset(input);
        if (isLightAsset) {
            //从资方获取
            CreditAccountResp creditAccountResp = bankGatewayProxyService.getCreditAccountInfo(CreditAccountReq.builder()
                    .assetId(input.getAssetProductId())
                    .bank(input.getAssetBank())
                    .uid(input.getUid())
                    .build());
            output.setAvailableLimit(creditAccountResp.getCanLendMaxAmount());
            output.setCustomerAvailableLimit(output.getAvailableLimit());
            if (input.isSubmitApply()) {
                oldAvailableLimitService.syncLightAssertBanks(input.getUid(), calcAccountType(input), input.getAssetBank(), input.getAssetProductId(), creditAccountResp, null);
                return output;
            }
        }
        //从数禾额度系统获取
        UserLimitAccount userLimitAccount = limitAccountQuery.fetch(UserAccountGatherReq.builder()
                .uid(input.getUid())
                .accountType(calcAccountType(input))
                .userAccType(calcUserAccType(input))
                .productCd(calcProductCd(input))
                .lendSource(input.getLendSource())
                .bizType(input.getBizType())
                .build());
        output.setAvailableLimit(isLightAsset ? Math.min(output.getAvailableLimit(), userLimitAccount.getAvailableLimit()) : userLimitAccount.getAvailableLimit());
        //对客额度
        output.setCustomerAvailableLimit(userLimitAccount.getCustomerAvailableLimit());
        return output;
    }

    //计算额度场景下,可以不用考虑随借随还，高定价，直销等场景
    private String calcProductCd(AvailableLimitInputV2 input) {
        if (input.getProductCd() != null) {
            return input.getProductCd();
        }
        if (isLightAsset(input) || LendSourceService.isH5(input.getLendSource())) { //轻资产和H5无productCd
            return null;
        }

        if (BizTypeCode.isApiAsset(input.getBizType())) {
            return "API_ASSET_SELF";
        }

        if (BizTypeCode.isEnjoyPay(input.getBizType())) {
            return "STORE_PAY";
        }
        if (BizTypeCode.isCreditTranaction(input.getBizType())) {
            return "CT_NET_EASE";//享换机业务已停止,不考虑
        }
        return input.getBizType().name();
    }

    private UserAccTypeCode calcUserAccType(AvailableLimitInputV2 input) {
        if (input.getAssetBank() == null) {
            return UserAccTypeCode.HEAVY_ASSET;
        }
        return facadeFundConfigClient.userAccTypeCode(input.getAssetBank());
    }

    private String calcAccountType(AvailableLimitInputV2 input) {
        if (LendSourceService.isH5(input.getLendSource())) {
            return cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum.H5_MICROCREDIT.name();
        }

        // 轻资产
        if (isLightAsset(input)) {
            return LightUtils.calAccountType(input.getBizType());
        }
        // 还享花
        if (LeBizUtils.isDcp(input.getBizType())) {
            return BizTypeCode.isEcomPay(input.getBizType()) ? PayBusinessTypeEnum.FUN_PAY.name() : PayBusinessTypeEnum.ENJOY_PAY.name();
        }
        // API_ASSET
        if (BizTypeCode.isApiAsset(input.getBizType())) {
            return PayBusinessTypeEnum.API_ASSET.name();
        }
        // 重资产
        if (BizTypeCode.isHugeLoanOffLine(input.getBizType())) {
            return PayBusinessTypeEnum.HUGE_LOAN.name();
        }
        return input.getBizType().name();
    }

    private boolean isLightAsset(AvailableLimitInputV2 input) {
        return calcUserAccType(input) == UserAccTypeCode.LIGHT_ASSET;
    }

    private int getH5AvailableLimit(AvailableLimitInputV2 input) {
        List<String> businessTypes = Arrays.asList(cn.caijiajia.accountbalance.common.constant.BusinessTypeEnum.H5_MICROCREDIT.name());
        List<GetLimitResp> limitResps = creditAccountFeignClient.listLimits(input.getUid(), businessTypes, false);
        if (CollectionUtils.isEmpty(limitResps)) {
            return 0;
        }

        Integer availableAcl = limitResps.get(0).getRiskAvailableAcl();
        MaxLendAmountConfig maxLendAmountConfig = configs.getMaxLendAmountConfig();
        if (maxLendAmountConfig != null) {
            return Math.min(maxLendAmountConfig.getMaxLendAmount(input.getBizType() == null ? null : input.getBizType().name()), availableAcl);
        }
        return availableAcl;
    }
}
