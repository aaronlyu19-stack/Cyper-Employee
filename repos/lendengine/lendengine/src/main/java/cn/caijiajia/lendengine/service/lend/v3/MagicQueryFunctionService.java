package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.MagicQueryConstants;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.magicquery.pojo.ComputeInsideValueBo;
import cn.caijiajia.magicquery.response.CommonResponseV2;
import cn.caijiajia.magicquery.service.MagicQueryApiService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

import static cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService.VERIFIED_SCENES;

@Component
@Slf4j
public class MagicQueryFunctionService {

    @Autowired
    private MagicQueryApiService magicQueryApiService;

    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Autowired
    private Configs configs;

    public ComputeInsideValueBo userDataByMagic(String uid, String key) {
        ComputeInsideValueBo result = null;
        try {
            Map<String, Object> params = Maps.newHashMap();
            params.put("uid", uid);
            CommonResponseV2 response = magicQueryApiService.getValuesV2(uid, Lists.newArrayList(key), params, configs.getWhiteListMagicTimeoutConfig());
            log.info("调用魔方获取输入项:uid-{},key-{},resp-{}", uid, key, JSON.toJSONString(response));
            if (response != null && response.getData() != null && response.getData().get(key) != null) {
                dealMagicResp(response);
                result = response.getData().get(key);
            }
        } catch (Exception e) {
            log.warn("调用魔方获取信息失败", e);
        }
        return result;
    }

    /**
     * 调用魔方接口，code返回非200，均按照异常处理
     *
     * @param response
     */
    public void dealMagicResp(CommonResponseV2 response) {
        if (null != response && null != response.getCode()) {
            if (response.getCode() != 200) {
                throw new CjjClientException();
            }
        }
    }

    /**
     * 检查用户是否在白名单中
     *
     * @param uid 用户ID
     * @return 如果用户在白名单中则返回true，否则返回false
     */
    public boolean whiteListCheck(String uid) {
        try {
            Map<String, Object> valueMap = featureQueryServiceDelegator.getFeatureValue(uid, MagicQueryConstants.MAGIC_QUERY_WHITE_LIST_KEY);
            String verifyScene = String.valueOf(valueMap.get(MagicQueryConstants.WHITE_LIST_VERIFY_SCENE_KEY));
            if (StringUtils.isNotBlank(verifyScene) && Arrays.asList(VERIFIED_SCENES).contains(verifyScene)) {
                return true;
            }
        } catch (Exception e) {
            log.warn("检查用户是否在白名单中失败", e);
        }
        return false;
    }

    /**
     * 根据卡ID查询资方列表
     * 该方法通过调用魔方查询API，传入卡ID和键，来获取特定魔法值。如果查询成功，返回包含魔法值的Optional对象；
     * 如果查询失败或无结果，则返回空的Optional对象。
     *
     * @param cardId 卡ID，用于查询魔方的标识。
     * @param key    需要查询的魔方值的键，用于从API响应中定位特定魔方值。
     * @return 包含查询到的魔方值的Optional对象，如果未查询到则为空。
     */
    public Optional<ComputeInsideValueBo> queryMagicByCardId(String cardId, String key) {
        // 初始化参数映射，用于存储查询所需的参数。
        Map<String, Object> params = Maps.newHashMap();
        params.put("cardId", cardId);
        CommonResponseV2 response = magicQueryApiService.getValuesV2(cardId, Lists.newArrayList(key), params, configs.getWhiteListMagicTimeoutConfig());
        if (Objects.nonNull(response) && Objects.nonNull(response.getData()) && response.getData().get(key) != null) {
            return Optional.ofNullable(response.getData().get(key));
        }
        return Optional.empty();
    }

    /**
     * 根据assetId查询魔方输入项
     * 该方法通过调用魔方查询API，传入卡ID和键，来获取特定魔法值。如果查询成功，返回key 和 数据的映射Map；
     * 如果查询失败或无结果，则返回空的Optional对象。
     *
     * @param assetId   卡ID，用于查询魔方的标识。
     * @param bizSerial 流水号
     * @param keys      需要查询的魔方值的键，用于从API响应中定位特定魔方值。
     * @return 包含查询到的魔方值的Optional对象，如果未查询到则为空。
     */
    public Map<String, Object> queryFeatureMagicByAssetId(String assetId, String bizSerial, List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return null;
        }
        // 初始化参数映射，用于存储查询所需的参数。
        Map<String, Object> params = Maps.newHashMap();
        params.put("assetProductId", assetId);
        params.put("bizSerial", bizSerial);
        CommonResponseV2 response = magicQueryApiService.getValuesV2(assetId, keys, params, configs.getWhiteListMagicTimeoutConfig());
        if (Objects.nonNull(response) && Objects.nonNull(response.getData())) {
            Map<String, Object> result = Maps.newHashMap();
            for (String key : keys) {
                ComputeInsideValueBo computeInsideValueBo = response.getData().get(key);
                if (computeInsideValueBo != null && computeInsideValueBo.getValue() != null) {
                    result.put(key, computeInsideValueBo.getValue());
                }
            }
            return result;
        }
        return null;
    }
}
