package cn.caijiajia.lendengine.service.coupon.check;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.lendengine.bo.CouponUnSupportConf;
import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.bo.UseConditionsBo;
import cn.caijiajia.lendengine.common.constant.CouponConstants;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.coupon.AccountService;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 资方银行是否支持
 *
 * @author hh～～
 * @date 2022/9/14 2:20 PM
 */
@Service
@Slf4j
public class AssetBankCouponSupportImpl implements CouponUseLimitCheck {

    @Autowired
    private AccountService accountService;

    @Autowired
    private Configs configs;

    @Autowired
    private FundConfigService fundConfigService;


    @Override
    public Boolean couponUseCheck(CouponFilterReq couponFilterReq, UseConditionsBo useConditionsInfo, CouponInfoBo couponInfoBo) {
        // 券不支持轻资产
        if (accountService.isLightAsset(couponFilterReq.getAssetBank())) {
            couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_MSG);
            couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_CODE);
            return false;
        }

        // 资方是否支持优惠券
        List<String> decouplingBankCouponList = configs.getDecouplingBankCouponList();
        Boolean allFlag = decouplingBankCouponList.stream().anyMatch("ALL"::equals);
        Boolean typeFlag = decouplingBankCouponList.contains(couponInfoBo.getType());
        if (allFlag || typeFlag) {
            return true;
        }

        // 资金配置判断过滤
        FundConfigLendConfig lendConfig = fundConfigService.getLendConfig(couponFilterReq.getAssetBank(), couponFilterReq.getAssetProductId());
        // 优先取资金配置中心规则
        boolean judgeLendRule;
        if (Objects.nonNull(lendConfig)) {
            judgeLendRule = lendRule(lendConfig, couponInfoBo, couponFilterReq);
        } else {
            judgeLendRule = localRule(couponInfoBo, couponFilterReq);
        }
        if (!judgeLendRule) {
            couponInfoBo.setDisableMsg(CouponConstants.COUPON_DISABLED_MSG);
            couponInfoBo.setDisableCode(CouponConstants.COUPON_DISABLED_CODE);
        }
        return judgeLendRule;
    }

    /**
     * 还呗系统配置的资方不支持的优惠券
     *
     * @param couponInfoBo
     * @param couponFilterReq
     * @return
     */
    private boolean localRule(CouponInfoBo couponInfoBo, CouponFilterReq couponFilterReq) {
        log.info("资金配置中心未配置该资方信息：" + couponFilterReq.getAssetBank());
        // 还呗系统配置的资方不支持的优惠券
        CouponUnSupportConf couponUnSupportConf = configs.getCouponUnSupportConfig();
        boolean isUnSupportBank = couponUnSupportConf.isUnSupportCoupon(couponFilterReq.getAssetBank());
        if (isUnSupportBank) {
            return false;
        }

        // 重资产的过滤
        return couponUnSupportConf.supportCoupon(couponFilterReq.getAssetBank(), couponInfoBo.getType());
    }

    /**
     * 资金配置中心判断
     *
     * @param lendConfig        资金借款配置
     * @param couponInfoBo      优惠券信息
     * @param couponFilterReq   优惠券过滤请求
     * @return      是否过滤
     */
    private boolean lendRule(FundConfigLendConfig lendConfig, CouponInfoBo couponInfoBo, CouponFilterReq couponFilterReq) {
        String ruleJson = JSON.toJSONString(lendConfig);
        log.info("放款规则配置信息LendRule-uid-{}:,lendConfig:{}", couponFilterReq.getUid(), ruleJson);
        String supportCouponTypes = lendConfig.getCouponConfigModule().getCouponType();
        if (StringUtils.isEmpty(supportCouponTypes)) {
            return false;
        }

        // 重资产的过滤
        List<String> couponTypes = Lists.newArrayList(supportCouponTypes.split(","));
        return couponTypes.stream().anyMatch(l -> l.equals(couponInfoBo.getType()));
    }
}
