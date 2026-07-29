package cn.caijiajia.hbloandeal.service.lendv3.trialScheme;


import cn.caijiajia.hbloandeal.annotation.CostTimeAopSlice;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.lend.v2.trialscheme.TrialSchemeV2Req;
import cn.caijiajia.hbloandeal.lend.v3.UsersDiscountInfo;
import cn.caijiajia.hbloandeal.service.SwitchConfigService;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.lendengine.common.resp.LendSchemeTrailResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 *  借款3.0利率优惠服务类；
 *
 * @author: gyk
 * @date: 2021/05/31
 **/
@Slf4j
@Service
public class LendRateDiscountService {

    @Autowired
    private Configs configs;

    @Autowired
    private LendUpgradeConfigs upgradeConfigs;

    @Autowired
    private SwitchConfigService switchConfigService;

    @Autowired
    private LendV2CacheService cacheService;

    private static String VALUE_LOW_RATE = "lowRate";

    private static String VALUE_COUPON = "coupon";

    private static String FORMAT_KEY = "-%s元";

    private static String FORMAT_KEY_V5 = "-¥%s";


    /**
     * 代理：为记录耗时拿到借款试算参数
     *
     * @param req        借款试算参数
     * @param resp       借贷方案试用反馈响应对象，包含借贷方案的相关信息。
     * @param lendV5Flag 标志位，指示是否使用V5版本的借贷方案。
     * @return 返回用户的折扣信息对象，如果用户没有折扣资格或者出现异常，则返回null。
     */
    @CostTimeAopSlice
    public UsersDiscountInfo proxyCostLendDiscount(TrialSchemeV2Req req, LendSchemeTrailResp resp, Boolean lendV5Flag) {
        String assetBank = cacheService.getAssetBankWithoutException(req.getLoanLifeToken());
        return showLendLowerInterestRate(resp, lendV5Flag,assetBank);
    }


    /**
     * 根据借贷新方案展示更低的利率信息。
     *
     * @param resp       借贷方案试用反馈响应对象，包含借贷方案的相关信息。
     * @param lendV5Flag 标志位，指示是否使用V5版本的借贷方案。
     * @return 返回用户的折扣信息对象，如果用户没有折扣资格或者出现异常，则返回null。
     */
    public UsersDiscountInfo showLendLowerInterestRate(LendSchemeTrailResp resp, Boolean lendV5Flag,String assetBank) {
        //优质可以专项逻辑下线，预留方法 如后续需要增加逻辑，可直接改这个方法
        return null;
    }



    /**
     * 借款降息共优惠金额
     */
    public Integer exhibitionInPlan(LendSchemeTrailResp resp,String assetBank){

        if (BooleanUtils.isFalse(switchConfigService.userDiscountGraySwitch(assetBank))){
            return 0;
        }
        Integer totalAmount = resp.getTotalCutInterestAmount();
        if (null == totalAmount || totalAmount <= 0){
            return 0;
        }
        //借款降息共优惠金额
        return totalAmount;
    }

}
