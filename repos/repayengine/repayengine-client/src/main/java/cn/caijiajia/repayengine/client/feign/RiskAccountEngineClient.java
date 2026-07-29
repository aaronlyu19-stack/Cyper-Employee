package cn.caijiajia.repayengine.client.feign;

import cn.caijiajia.loan.common.resp.AccountLimitResp;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.riskaccountengine.common.req.NotifySyncLightAssetsLimitsReq;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import cn.caijiajia.riskaccountengine.common.resp.BalanceResp;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc: riskaccountengine对接相关接口
 * @date: 2019-11-11 10:15
 * @author: lizhenjie
 */
@Service
@Slf4j
public class RiskAccountEngineClient {

    @Autowired
    private CreditAccountFeignClient creditAccountFeignClient;

    /**
     * 轻资产额度同步接口
     */
    public void syncLightAssetsLimits(String uid,String bank,String assetId) {
        NotifySyncLightAssetsLimitsReq syncLightAssetsLimitsReq = NotifySyncLightAssetsLimitsReq.builder()
                .uid(uid)
                .bank(bank)
                .assetId(assetId)
                .isSync(true)
                .build();
        try {
            creditAccountFeignClient.notifySyncLightAssetsLimits(syncLightAssetsLimitsReq);
        } catch (Exception e) {
            log.warn(String.format("[轻资产额度同步异常],原因:%s,详细信息:%s", e.getMessage(),
                JSON.toJSONString(syncLightAssetsLimitsReq)));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_LIGHT_ASSET_NOTIFY_LIMITS_ERROR, uid, bank);
        }

    }

    /**
     * 查询用户的账户和额度信息
     *
     * @param uid
     * @param businessTypes
     * @return
     */
    public List<AccountLimitResp> listAcctLimitsByUidAndBusinessTypes(String uid, List<String> businessTypes) {
        List<GetLimitResp> limitRespList = creditAccountFeignClient.listLimits(uid, businessTypes, false);
        return limitRespList.stream().map(limitResp -> {
            AccountLimitResp accountLimitResp = new AccountLimitResp();
            accountLimitResp.setUid(uid);
            accountLimitResp.setAccountNo(limitResp.getAccountNo());
            accountLimitResp.setBusinessType(limitResp.getBusinessType());
            accountLimitResp.setLimit(limitResp.getLimit());
            accountLimitResp.setAvailableLimit(limitResp.getAvailableLimit());
            accountLimitResp.setUsedLimit(limitResp.getUsedLimit());
            accountLimitResp.setRemainAvailableLimit(limitResp.getAvailableLimit());
            return accountLimitResp;
        }).collect(Collectors.toList());
    }

    /**
     * 查询用户的账户和额度信息
     *
     * @param uid
     * @param businessType
     * @return
     */
    public AccountLimitResp listAcctLimitsByUidAndBusinessType(String uid, String businessType) {
        List<AccountLimitResp> accountLimitRespList =
            this.listAcctLimitsByUidAndBusinessTypes(uid, Lists.newArrayList(businessType));
        return accountLimitRespList.get(0);
    }

    /**
     * 重资产调额接口 还款成功之后，需恢复用户额度，值为入账的本金值
     */
    public BalanceResp repay(UpdateAvailableLimitReq req) {
        return creditAccountFeignClient.repay(req);
    }
}
