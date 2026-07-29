package cn.caijiajia.accountingoperation.service.offlinerepay;

import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.constant.Constants;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * date 2019/5/27
 * time 下午2:08
 *
 * @author lilongsheng
 */

@Slf4j
@Service
public class ChannelService {
    @Autowired
    private Configs configs;

    private static final String NAME = "NAME";
    private static final String CODE = "CODE";
    private static final String BIZ_NAME = "BIZ_NAME";

    /**
     * 获取渠道NAME
     *
     * @param param
     * @return
     */
    public String getChannelName(String param) {
        JSONObject collectionAccount = getJsonObjectByEnterprise();

        // 当入参是正规key时
        String bizNameWithKey = getNameWithKey(param, collectionAccount);
        if (bizNameWithKey != null) {
            return bizNameWithKey;
        }

        // 当入参是code时
        return getNameWithCode(param, collectionAccount);
    }

    /**
     * 判断登录用户zhihe还是shuhe
     * 获取对应角色的渠道配置
     *
     * @return
     */
    private JSONObject getJsonObjectByEnterprise() {
        String enterprise = getEnterprise();
        JSONObject chargeConfigs = getJsonObject();
        log.info("角色名:{},角色机构:{}", ParameterThreadLocal.getUid(), enterprise);
        String key = chargeConfigs.getJSONObject(enterprise).getString(Constants.BIZ_NAME);
        return chargeConfigs.getJSONObject(key);
    }

    /**
     * 获取当前登录用户的对应公司的渠道
     *
     * @return 对应角色的还款渠道
     */
    public List<String> getChannelBizName() {
        String enterprise = getEnterprise();
        List<String> channelBizNames = Lists.newArrayList();
        JSONObject chargeConfigs = getJsonObject();

        if (enterprise.equals(Constants.SHUHE_ZHIHE)) {
            String key1 = chargeConfigs.getJSONObject(Constants.SHUHE).getString(BIZ_NAME);
            JSONObject jsonObject1 = chargeConfigs.getJSONObject(key1);
            String key2 = chargeConfigs.getJSONObject(Constants.ZHIHE).getString(BIZ_NAME);
            JSONObject jsonObject2 = chargeConfigs.getJSONObject(key2);
            channelBizNames.addAll(jsonObject1.keySet());
            channelBizNames.addAll(jsonObject2.keySet());
        } else {
            String key = chargeConfigs.getJSONObject(enterprise).getString(BIZ_NAME);
            JSONObject jsonObject = chargeConfigs.getJSONObject(key);
            Set<String> keySet = jsonObject.keySet();
            channelBizNames.addAll(keySet);
        }
        return channelBizNames;
    }

    public JSONObject getJsonObject() {
        return JSONObject.parseObject(configs.getChargeConfigsV2().toString());
    }


    private static String getNameWithCode(String param, JSONObject collectionAccount) {
        for (String tempKey : collectionAccount.keySet()) {
            JSONObject jsonObject = collectionAccount.getJSONObject(tempKey);
            String code = Optional.ofNullable(collectionAccount.getJSONObject(tempKey)).map(jsonObject1 -> jsonObject1.getString(CODE)).orElse(StringUtils.EMPTY);

            if (StringUtils.equals(param, code)) {
                return jsonObject.getString(NAME);
            }
        }
        return null;
    }

    private static String getNameWithKey(String param, JSONObject collectionAccount) {
        String name = Optional.ofNullable(collectionAccount.getJSONObject(param))
                .map(jsonObject -> jsonObject.getString(NAME))
                .orElse(StringUtils.EMPTY);
        if (!StringUtils.equals(name, StringUtils.EMPTY)) {
            return name;
        }
        return null;
    }

    /**
     * 获取code
     *
     * @param bizName
     * @return
     */
    public String getCodeByBizName(String bizName) {
        JSONObject jsonObject = getJsonObjectByEnterprise();
        String code = Optional.ofNullable(jsonObject.getJSONObject(bizName)).map(jsonObject1 -> jsonObject1.getString(CODE)).orElse(StringUtils.EMPTY);
        if (StringUtils.isBlank(code)) {
            code = getJsonObjectWithOld(bizName);
        }
        return code;
    }

    /**
     * 原来挂账流水的code获取
     *
     * @param bizName
     * @return
     */
    private String getJsonObjectWithOld(String bizName) {
        JSONObject chargeConfigs = getJsonObject();
        JSONObject jsonObject = chargeConfigs.getJSONObject(Constants.COLLECTION_ACCOUNT).getJSONObject(bizName);
        return jsonObject.getString(CODE);
    }

    /**
     * 新工单使用
     *
     * @param bizName bizName
     * @return code
     */
    public String getChannelCode(String bizName) {
        JSONObject jsonObject = getJsonObjectByEnterprise();
        String channel = Optional.ofNullable(jsonObject.getJSONObject(bizName)).map(jsonObject1 -> jsonObject1.getString(CODE)).orElse(StringUtils.EMPTY);
        if (StringUtils.isBlank(channel)) {
            log.warn("该{}用户找不到对应的渠道{}", ParameterThreadLocal.getEnterprise(), bizName);
            throw new CjjClientException(12001, "该用户找不到对应的渠道，请核对用户角色");
        }

        return channel;
    }

    public String getEnterprise() {
        JSONObject chargeConfigs = getJsonObject();
        String enterprise;
        if (StringUtils.isNotBlank(chargeConfigs.getString(Constants.MOCK_ENTERPRISE))) {
            enterprise = chargeConfigs.getString(Constants.MOCK_ENTERPRISE);
        } else {
            enterprise = ParameterThreadLocal.getEnterprise();
        }
        if (StringUtils.isBlank(enterprise)) {
            log.warn("{}用户没有p_e,请核对", ParameterThreadLocal.getUid());
            throw new CjjClientException(12001, "用户没有p_e，请核对");
        }
        log.info("登录用户:{}，角色:{}", ParameterThreadLocal.getName(), enterprise);
        return enterprise;
    }

    /**
     * 获取账户类型为PUBLIC的账户渠道
     * @return 账户渠道列表
     */
    public Map<String,String> getPublicChannelBizName() {
        JSONObject chargeConfigs = getJsonObject();

        Map<String,String> respMap = Maps.newHashMap();
        Map<String,Map<String,String>> allChannelMap = chargeConfigs.getJSONObject(Constants.SHUHE_UPPER_CASE).toJavaObject(Map.class);
        allChannelMap.forEach((channelBizName,channelMap) -> {
            String acctType = channelMap.get(Constants.ACCT_TYPE);
            if(Constants.ACCOUNT_PUBLIC.equals(acctType)){
                respMap.put(channelBizName,channelMap.get(NAME));
            }
        });
        return respMap;
    }
}
