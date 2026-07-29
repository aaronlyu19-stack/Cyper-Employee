package cn.caijiajia.fundcore.service.configs;

import cn.caijiajia.fundcore.bo.PostpositionAssetBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @desc ：灰度 开关器
 * @auth ：majc
 * @date ：2024/4/12
 **/
@Slf4j
@Service
public class StandGraySwitcher {

    @Autowired
    private Configs configs;

    /**
     * 灰度 转 全量
     */
    private static final String GRAY_2_ALL = "ALL";

    private static final String COMMA = ",";

    /**
     * 接受一个Runnable类型的参数runnable，它的作用是在try块中执行runnable.run()方法，
     * 如果抛出了Exception异常，则捕获该异常，并通过日志记录器记录一条警告信息
     *
     * @param runnable
     */
    private void exceptionHandler(Runnable runnable) {
        try {
            runnable.run();
        } catch (Exception var2) {
            log.warn("灰度切换异常:{}", var2);
        }
    }

    /**
     * 该函数用于判断是否符合特定银行的还款策略灰度规则。
     * <p>
     * 首先从配置中获取还款策略灰度配置，然后根据业务类型和银行名称进行判断。
     * 如果配置中不存在该业务类型的灰度规则，则返回false。
     * 如果配置了该策略，且配置了全量，则返回 true。
     * 如果配置了指定银行的灰度规则，则获取该银行的灰度bizSerial前缀列表。
     * 如果bizSerial为空或其前缀匹配灰度列表中的任何一个值，则认为符合灰度规则，返回true。
     * 如果出现异常，则记录日志并返回false。
     *
     * @param bank
     * @param bizSerial
     * @return
     */

    public boolean repayStrategyGray(String bank, String bizSerial) {
        String businessType = StandardBusinessTypeEnum.REPAY_CHANNEL_STRATEGY.name();
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        try {
            if (!businessGrayBanks.containsKey(businessType)) {
                return false;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            if (jsonObject.containsKey(GRAY_2_ALL)) {
                return true;
            }
            // 是否包含bank
            if (jsonObject.containsKey(bank)) {
                // 取灰度 bizSerial 前缀
                List<String> bank2BizSerial = jsonObject.getJSONArray(bank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(bank2BizSerial) || bank2BizSerial.stream().anyMatch(v -> bizSerial.indexOf(v) == 0);
            }
        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", bank, bizSerial, e);
        }

        return false;
    }

    /**
     * 同步协议号列表灰度配置
     *
     * @Date: 2025/5/20 11:26:12
     * @Params: [bank, uid]
     * @Return: boolean
     */
    public boolean syncContractNoListGray(String bank, String uid) {
        String businessType = StandardBusinessTypeEnum.SYNC_CONTRACT_NO_LIST.name();
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        try {
            if (!businessGrayBanks.containsKey(businessType)) {
                return false;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            // 是否包含bank
            if (jsonObject.containsKey(bank)) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(bank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
            }
        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", bank, uid, e);
        }
        return false;
    }


    /**
     * AMC保费切割点落值策略
     *
     * @Return: boolean
     */
    public boolean saveAmcPoint(String assetId, String uid) {
        String businessType = StandardBusinessTypeEnum.SAVE_AMC_POINT.name();
        Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
        try {
            if (!businessGrayBanks.containsKey(businessType)) {
                return false;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            if (jsonObject.containsKey(GRAY_2_ALL)) {
                return true;
            }
            // 是否包含bank
            if (jsonObject.containsKey(assetId)) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(assetId).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
            }
        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", assetId, uid, e);
        }
        return false;
    }


    public String getRepayFlowKeyGray(String bank, String uid) {
        try {
            String businessType = StandardBusinessTypeEnum.REPAY_FLOW.name();
            Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
            if (!businessGrayBanks.containsKey(businessType)) {
                return null;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            String bizKey = jsonObject.getString("stand_flow_key");
            if (StringUtils.isBlank(bizKey)) {
                return null;
            }
            // 是否包含bank
            if (jsonObject.containsKey(bank)) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(bank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                boolean b = CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
                return b ? bizKey : null;
            }

        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", bank, uid, e);
        }
        return null;
    }

    /**
     * 根据资金包和uid判断当前用户是否是走动码验证后置流程
     *
     * @param asseBank 资金
     * @param uid      用户uid
     * @return true-匹配, false-不匹配
     */
    public boolean vcodePostpositionAsset(String asseBank, String uid) {

        List<PostpositionAssetBo> configList = configs.getPostpositionAssetBoList();
        if (CollectionUtils.isEmpty(configList) || StringUtils.isBlank(asseBank)) {
            return false;
        }
        return configList.stream()
                .filter(config -> asseBank.equals(config.getAssetBank()))
                .findFirst()
                .map(config -> isUidPrefixMatch(config, uid))
                .orElse(false);
    }

    /**
     * 根据资方获取验码后置资方配置
     *
     * @param asseBank 资方
     * @return 验码后置资方配置
     */
    public PostpositionAssetBo getPostpositionAssetConfig(String asseBank) {

        List<PostpositionAssetBo> configList = configs.getPostpositionAssetBoList();
        if (CollectionUtils.isEmpty(configList) || StringUtils.isBlank(asseBank)) {
            return null;
        }
        return configList.stream()
                .filter(config -> asseBank.equals(config.getAssetBank()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 根据单个配置项和uid判断当前uid前缀是否匹配
     * <p>
     * 匹配规则：
     * 1. uidPrefix为空或空白 → 不开启，返回false
     * 2. uidPrefix为"ALL" → 全量开启，返回true
     * 3. uidPrefix支持逗号分隔多个前缀，uid以其中任一前缀开头即匹配
     * </p>
     *
     * @param config 验码后置资方配置
     * @param uid    用户uid
     * @return true-匹配, false-不匹配
     */
    public boolean isUidPrefixMatch(PostpositionAssetBo config, String uid) {
        if (config == null || StringUtils.isBlank(uid)) {
            return false;
        }
        String uidPrefix = config.getUidPrefix();
        if (StringUtils.isBlank(uidPrefix)) {
            return false;
        }
        if (GRAY_2_ALL.equals(uidPrefix)) {
            return true;
        }
        return Arrays.stream(uidPrefix.split(COMMA))
                .map(String::trim)
                .filter(StringUtils::isNotBlank)
                .anyMatch(uid::startsWith);
    }

    /**
     * income入账业务流灰度
     *
     * @param bank 资方
     * @param uid  uid
     * @return {@link String }
     */
    public String getIncomeFlowKeyGray(String bank, String uid) {
        try {
            String businessType = StandardBusinessTypeEnum.INCOME_FLOW.name();
            Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
            if (!businessGrayBanks.containsKey(businessType)) {
                return null;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            String bizKey = jsonObject.getString("stand_flow_key");
            if (StringUtils.isBlank(bizKey)) {
                return null;
            }
            // 是否包含bank
            if (jsonObject.containsKey(bank)) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(bank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                boolean b = CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
                return b ? bizKey : null;
            }

        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", bank, uid, e);
        }
        return null;
    }


    public boolean standRepayLogGray(String bank, String uid) {
        try {
            String businessType = StandardBusinessTypeEnum.STAND_REPAY_LOG.name();
            Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
            if (!businessGrayBanks.containsKey(businessType)) {
                return false;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            // 是否包含bank
            if (jsonObject.containsKey(bank)) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(bank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
            }

        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", bank, uid, e);
        }
        return false;
    }

    public boolean pushRepayCheck(String bank, String uid) {
        try {
            String businessType = StandardBusinessTypeEnum.PUSH_REPAY_CHECK.name();
            Map<String, JSONObject> businessGrayBanks = configs.getBusinessGrayBanks();
            if (!businessGrayBanks.containsKey(businessType)) {
                return false;
            }
            // 如果配置了该策略，且配置了全量，则返回 true
            JSONObject jsonObject = businessGrayBanks.get(businessType);
            if (jsonObject.containsKey(GRAY_2_ALL)) {
                return true;
            }
            // 是否包含bank
            if (jsonObject.containsKey(bank)) {
                // 取灰度 uid 前缀
                List<String> uidPrefix = jsonObject.getJSONArray(bank).toJavaList(String.class);
                // uid为空，或者匹配上，在灰度内
                return CollectionUtils.isEmpty(uidPrefix) || uidPrefix.stream().anyMatch(v -> uid.indexOf(v) == 0);
            }

        } catch (Exception e) {
            log.warn("灰度校验失败,{},{}", bank, uid, e);
        }
        return false;
    }
}
