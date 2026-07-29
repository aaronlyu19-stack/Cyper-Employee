package cn.caijiajia.fundcore.service.gateway.obtaindata.riskaccountengine;

import cn.caijiajia.fundcore.bo.credit.CustomerLimitGroupLevelInfo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import cn.caijiajia.fundcore.feign.riskaccountengine.FundCorerRiskAccountengineService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.gateway.obtaindata.user.ObtainUserInfoService;
import cn.caijiajia.fundcore.util.MoreCollectionUtils;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.common.resp.RiskAccountResp;
import lombok.extern.slf4j.Slf4j;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 获取客户额度信息
 * 'BALANCE_TRANSFER', ----BT
 * <p>
 * 'CASH', ---- CASH
 * <p>
 * 'HB_MICROCREDIT_LV1' ---- 小额贷额度
 * <p>
 * 'HUGE_LOAN' ---- 大额贷额度
 * <p>
 * Created by huangshimin on 2020-10-14.
 */
@Slf4j
@Service
@Deprecated
public class ObtainLimitService {

    @Autowired
    private ObtainUserInfoService obtainUserInfoService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    private CommonConfigs commonConfigs;

    @Autowired
    private FundCorerRiskAccountengineService fundCorerRiskAccountengineService;

    /**
     * TODO 无用待删除
     *
     * 获取授信额度
     * @param uid 用户uid
     * @return 额度信息
     */
    public List<GetLimitResp> getCreditAccountLimits(String uid) {
        List<String> businessTypes = Lists.newArrayList("HB_MICROCREDIT_LV1", "HUGE_LOAN");
        return fundCorerRiskAccountengineService.getCustomCreditLimitsByBizType(uid, businessTypes);
    }

    /**
     * TODO 无用待删除
     *
     * 获取授信额度
     * @param uid 用户uid
     * @return 额度信息
     */
    public List<GetLimitResp> getCustomCreditLimits(String uid) {
        List<String> businessTypes = Lists.newArrayList("HB_LV0");
        return fundCorerRiskAccountengineService.getCustomCreditLimitsByBizType(uid, businessTypes);
    }

    /**
     * TODO 只用华通调额使用 后续通过获取额度系统最大额度来配置即可
     *
     * @Method 通过特定的key值查询当前用户的授信额度
     * @Author zhanghua
     * @Version 1.0
     * @Description 返回值：{"cashAmount":1630000,"btAmount":1630000}
     * @Return
     * @Exception
     * @Date 2020/12/29
     */
    public Map<String, Integer> getCreditLimit(String uid) {
        Map<String, Integer> result = new HashMap<>();
        Integer hbLv0CreditLimit = fundCorerRiskAccountengineService.getHbLv0CreditLimitWith(uid);
        UserApplyInfoResp userApplyInfoResp = obtainUserInfoService.getUserInfo(uid);
        if (userApplyInfoResp == null) {
            log.warn("{}当前用户无信息", uid);
            return null;
        }

        result.put(userApplyInfoResp.getIdentificationNo(), hbLv0CreditLimit == null ? 5000000 : hbLv0CreditLimit);

        return result;
    }


    /**
     * 根据资金配置中心的配置读取额度信息
     *
     * @param uid
     * @param bank
     * @param assetId
     * @param amount
     * @return
     */
    public Integer getCreditLimitByConf(String uid, String bank, String assetId, Integer amount) {
        return fundCorerRiskAccountengineService.getCreditLimitByConf(uid, bank, assetId, amount);
    }

    /**
     * 根据额度节点，获取客户额度信息
     *
     * @param uid
     * @param businessTypes
     * @return
     */
    public List<GetLimitResp> getCustomCreditLimitsByBizType(String uid, List<String> businessTypes) {
        return fundCorerRiskAccountengineService.getCustomCreditLimitsByBizType(uid, businessTypes);
    }

    /**
     * 获取用户额度等级、分组
     *
     * @param uid
     * @param businessTypes
     * @return
     */
    public List<RiskAccountResp> queryRiskAccountLevelAndGroup(String uid, List<String> businessTypes) {
        return fundCorerRiskAccountengineService.getRiskAccountLevelAndGroup(uid, businessTypes);
    }

    /**
     * 调额贷中授信 场景获取用户额度
     * 优先调用/limits/v1，根据LV1层的额度类型获取额度，取最大的风险额度一条就行
     * <p>
     * 调用riskAccountList，根据额度叶子子节点的额度类型获取用户分组和等级
     *
     * @param uid     用户uid
     * @param bizType 额度子节点类型
     * @return
     */
    public List<CustomerLimitGroupLevelInfo> queryCustomerLimit(String uid, String bizType) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        // 根据cash/bt获取上层的额度类型
        List<String> businessTypes = standardGrayChecker.covertBusinessType(bizType);

        List<CustomerLimitGroupLevelInfo> creditLimitList = new ArrayList<>();
        // 获取用户额度
        List<GetLimitResp> limitsByBizType = fundCorerRiskAccountengineService.getCustomCreditLimitsByBizType(uid, businessTypes);
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(limitsByBizType)) {
            // 获取最大的额度
            GetLimitResp getLimitResp = limitsByBizType.stream().max(Comparator.comparingInt(GetLimitResp::getRiskCreditAcl)).get();
            Integer riskCreditAcl = getLimitResp.getRiskCreditAcl();
            // 获取资方授信最大额度限制
            Integer maxCreditLimit = commonConfigs.getCreditLimitAdjustConfig().getOrDefault(bank, null);

            CustomerLimitGroupLevelInfo customerLimitGroupLevelInfo = CustomerLimitGroupLevelInfo.builder()
                    // 风险授信额度和最大授信额判断，不能超过最大授信额度
                    .limit(maxCreditLimit == null || riskCreditAcl <= maxCreditLimit ? riskCreditAcl : maxCreditLimit)
                    .availableLimit(getLimitResp.getRiskAvailableAcl())
                    .parentBusinessType(getLimitResp.getBusinessType())
                    .businessType(bizType)
                    .build();

            creditLimitList.add(customerLimitGroupLevelInfo);

        }

        return creditLimitList;
    }

    /**
     * 只获取一条额度信息
     *
     * @param uid     用户uid
     * @param bizType 额度子节点类型
     * @return
     */
    public CustomerLimitGroupLevelInfo queryCustomerLimitGroupLevelInfo(String uid, String bizType) {
        List<CustomerLimitGroupLevelInfo> customerLimitGroupLevelInfos = queryCustomerLimit(uid, bizType);
        return MoreCollectionUtils.getFirst(customerLimitGroupLevelInfos);
    }

}
