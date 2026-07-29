package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard;

import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.feature.FeatureKeyConstant;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.util.JsonUtils;
import cn.caijiajia.fundcore.util.ParallelTaskExecutor;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 资金标准取数服务
 *
 * <p>提供标准化、可配置的数据获取能力，支持四种取数类型：RPC、FEATURE、MYSQL、SPEL</p>
 * <p>支持按业务场景（COMMON/BANK/ASSET）分层配置取数项，并行执行取数任务</p>
 *
 * @author 黄士民
 * @date 2025/11/19 15:50
 */
@Slf4j
@Service
public class FundStandardObtainDataService {

    private static final String CONFIG_KEY_COMMON = "COMMON";
    private static final String CONFIG_KEY_BANK = "BANK";
    private static final String CONFIG_KEY_ASSET = "ASSET";

    @Autowired
    private Configs configs;

    @Autowired
    private ParallelTaskExecutor parallelTaskExecutor;

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Autowired
    @Qualifier("obtainDataTypeMap")
    private Map<String, AbstractObtainDataTypeService> obtainDataTypeMap;

    /**
     * 标准取数方法 - 新取数场景方式
     * <p>根据新的取数场景（REPAY、LEND、CREDIT等），从配置中获取取数项，并行执行取数任务</p>
     * @param obtainScene 取数场景，如COMMON/BANK/ASSET
     * @param obtainParamBo 取数参数，包含uid、cardNo、bank、assetId、lendAmount等
     * @return 完整的数据集合，包含原有数据+新获取的数据
     */
    public JSONObject standardObtainDataByScene(String obtainScene, ObtainParamBo obtainParamBo) {
        log.info("[标准取数-Step1-入口] scene={}, uid={}, bank={}, assetId={}",
                obtainScene, obtainParamBo.getUid(), obtainParamBo.getBank(), obtainParamBo.getAssetId());

        JSONObject obtainConfigRelate = configs.getObtainConfigRelate().get(obtainScene);

        // 2. 配置不存在时的容错处理
        if (obtainConfigRelate == null) {
            log.warn("[标准取数-Step1-入口] 未找到取数配置, scene={}, uid={}, bank={}",
                    obtainScene, obtainParamBo.getUid(), obtainParamBo.getBank());
            return null;
        }

        return standardObtainData(obtainConfigRelate, obtainParamBo);
    }


    /**
     * 标准取数方法 - 旧key列表方式
     * <p>根据旧的取数key列表，从配置中获取新的取数key，然后调用核心取数方法</p>
     * @param oldKeyList 旧的取数key列表，如["fundcore.obtaindata.common.cardInfo"]
     * @param obtainParamBo 取数参数，包含uid、cardNo、bank、assetId、lendAmount等
     * @return 完整的数据集合，包含原有数据+新获取的数据
     */
    public JSONObject standardObtainDataByOldKeyList(List<String> oldKeyList, ObtainParamBo obtainParamBo) {
        Map<String, String> dataKeyMapping = new HashMap<>();
        // oldKey : newKey
        Map<String, Map<String, String>> reverseMapping = configs.getObtainKeyMapping();

        Map<String, String> commonKeyMapping = reverseMapping.getOrDefault(CONFIG_KEY_COMMON, new HashMap<>());
        Map<String, String> bankKeyMapping = reverseMapping.get(obtainParamBo.getBank());

        for (String oldKey : oldKeyList) {
            // 先查找 BANK 配置（优先级更高），再查找 COMMON 配置
            String newKey = findKeyInMapping(oldKey, bankKeyMapping, commonKeyMapping, true);
            if (newKey != null) {
                dataKeyMapping.put(oldKey, newKey);
            }
        }

        keyMapperCompare(oldKeyList, dataKeyMapping, obtainParamBo.getBank(), obtainParamBo.getAssetId());

        return getStandardObtainData(obtainParamBo, dataKeyMapping);
    }

    /**
     * 标准取数方法 - 核心入口
     *
     * @param obtainConfigRelate 取数配置，包含COMMON/BANK/ASSET三层配置
     * @param obtainParamBo 取数参数，包含uid、cardNo、bank、assetId、lendAmount等
     * @return 完整的数据集合，包含原有数据+新获取的数据
     */
    public JSONObject standardObtainData(JSONObject obtainConfigRelate, ObtainParamBo obtainParamBo) {
        String bank = obtainParamBo.getBank();
        String uid = obtainParamBo.getUid();
        String assetId = obtainParamBo.getAssetId();

        List<String> newObtainKeys = getObtainKeys(obtainConfigRelate, bank, assetId);
        if (newObtainKeys.isEmpty()) {
            log.warn("未找到需要取数的key配置, uid={}, bank={}, assetId={}", uid, bank, assetId);
            return new JSONObject();
        }

        // oldKey : newKey
        Map<String, String> dataKeyMapping = getKeyMapping(obtainParamBo, newObtainKeys);
        return getStandardObtainData(obtainParamBo, dataKeyMapping);
    }

    /**
     * 获取标准取数数据
     * @param obtainParamBo 取数参数，包含uid、cardNo、bank、assetId、lendAmount等
     * @param dataKeyMapping 取数key映射，oldKey -> newKey
     * @return 完整的数据集合，包含原有数据+新获取的数据
     */
    private JSONObject getStandardObtainData(ObtainParamBo obtainParamBo, Map<String, String> dataKeyMapping) {
        JSONObject dataJson = new JSONObject();
        String bank = obtainParamBo.getBank();
        String uid = obtainParamBo.getUid();
        String assetId = obtainParamBo.getAssetId();
        long startTime = System.currentTimeMillis();

        Map<String, DynamicObtainDataBo> obtainDataBoMap = getObtainConfig(dataKeyMapping);
        log.info("开始标准取数, uid={}, bank={}, 取数项数量={}, 取数key列表={}", uid, bank, obtainDataBoMap.size(), JSONObject.toJSONString(obtainDataBoMap.keySet()));

        ParallelTaskExecutor.ParallelTaskBuilder<Object> taskBuilder = parallelTaskExecutor.newBuilder();

        // 使用Stream API构建任务
        obtainDataBoMap.forEach((oldKey, dynamicObtainDataBo) -> taskBuilder.addTask(oldKey,
                () -> executeObtainTask(oldKey, dynamicObtainDataBo, obtainParamBo, dataJson, uid, bank),
                "取数项[" + oldKey + "]"
        ));

        // 执行所有并行任务
        taskBuilder.description("标准取数[uid=" + uid + ", bank=" + bank + "]")
                .timeout(configs.getQueryTimeOutConfig().getOrDefault(CommonConstant.OBTAIN_TIME_OUT_KEY, 5000))
                .bank(bank)
                .execute();

        // 使用Stream API收集失败的key，并过滤掉忽略失败的key
        List<String> failedKeysList = obtainDataBoMap.keySet().stream()
                .filter(oldKey -> taskBuilder.getResult(oldKey) == null && !obtainDataBoMap.get(oldKey).isIgnoreFail())
                .collect(Collectors.toList());

        // 如果有失败，抛出异常
        if (!failedKeysList.isEmpty()) {
            String errorMsg = String.format("并行取数失败，失败的key: [%s], uid=%s, bank=%s",
                    String.join(", ", failedKeysList), uid, bank);
            log.error(errorMsg);
            throw new RuntimeException(errorMsg);
        }

        // 提前判断是否使用新key（避免循环中重复调用）
        boolean useNewKey = isUseNewKey(bank, uid, assetId);
        if (useNewKey) {
            log.info("[标准取数-使用新的key] uid={}, bank={}, assetId={}", uid, bank, assetId);
        }

        // 使用Stream API合并所有成功的结果
        obtainDataBoMap.entrySet().stream()
                .filter(entry -> taskBuilder.getResult(entry.getKey()) != null)
                .forEach(entry -> {
                    String oldKey = entry.getKey();
                    DynamicObtainDataBo dynamicObtainDataBo = entry.getValue();
                    Object result = taskBuilder.getResult(oldKey);

                    // 如果需要拍平且返回的是JSONObject，则进行拍平
                    if (dynamicObtainDataBo.isNeedFlatten() && result instanceof JSONObject) {
                        mergeAndFlattenData((JSONObject) result, dataJson);
                    } else {
                        // 判断是否在灰度内，使用新的key输出到网关层
                        String key;
                        if (useNewKey) {
                            // 灰度内使用新的key
                            key = dataKeyMapping.get(oldKey);
                        } else {
                            // 非灰度使用旧的key
                            key = oldKey;
                        }
                        dataJson.put(key, result);
                        afterObtainData(dynamicObtainDataBo, result, dataJson, key);
                    }
                });

        long totalCost = System.currentTimeMillis() - startTime;
        log.info("[标准取数-Step4-完成] uid={}, bank={}, 总耗时={}ms, 返回keys={}",
                uid, bank, totalCost, dataJson.keySet());

        return dataJson;
    }

    /**
     * 获取结果后处理，从结果中解析取数，将解析到的数据放入dataJson中
     * @param dynamicObtainDataBo 取数配置
     * @param result 取数结果
     * @param dataJson 数据集合
     * @param key 取数key
     */
    private void afterObtainData(DynamicObtainDataBo dynamicObtainDataBo, Object result, JSONObject dataJson, String key) {
        // 从结果中解析取数
        Map<String, String> resultParseKeyMap = dynamicObtainDataBo.getResultParseKeyMap();
        if (MapUtils.isEmpty(resultParseKeyMap)) {
            return;
        }
        try {
            JSONObject jsonObject = JsonUtils.extractDataByParamKeyMap(result, resultParseKeyMap);
            dataJson.putAll(jsonObject);
        } catch (Exception e) {
            log.warn("结果集取数逻辑异常, key={}", key, e);
        }

    }

    /**
     * 判断是否使用新的key
     * @param bank 资方
     * @param uid  用户id
     * @param assetId 资产id
     * @return 是否使用新的key
     */
    private boolean isUseNewKey(String bank, String uid, String assetId) {
        return standardGrayChecker.support(StandardBusinessTypeEnum.STANDARD_OBTAIN_DATA_GRAY.name(), bank, uid, assetId);
    }

    /**
     * 获取取数配置
     * @param dataKeyMapping 映射后的key（newKey -> oldKey）
     * @return 取数配置映射（oldKey -> DynamicObtainDataBo）
     */
    private Map<String, DynamicObtainDataBo> getObtainConfig(Map<String, String> dataKeyMapping) {
        Map<String, DynamicObtainDataBo> obtainDataSpelBoMap = new HashMap<>();
        dataKeyMapping.forEach((key, value) -> {
            // 通过输出的标准key获取spel取数配置
            DynamicObtainDataBo dynamicObtainDataBo = configs.getObtainTemplateConf().get(value);
            if (dynamicObtainDataBo != null) {
                obtainDataSpelBoMap.put(key, dynamicObtainDataBo);
            } else {
                log.warn("未找到标准取数模版配置, key={}, value:{}", key, value);
            }
        });
        return obtainDataSpelBoMap;
    }

    /**
     * 获取key映射（newKey -> oldKey）
     * @param newObtainKeys 取数项key列表（newKey）
     * @return 映射后的key（oldKey -> newKey）
     */
    private Map<String, String> getKeyMapping(ObtainParamBo obtainParamBo, List<String> newObtainKeys) {
        String bank = obtainParamBo.getBank();
        String uid = obtainParamBo.getUid();
        String assetId = obtainParamBo.getAssetId();

        Map<String, String> dataKeyMapping = new HashMap<>();
        // oldKey : newKey
        Map<String, Map<String, String>> reverseMapping = configs.getObtainKeyMapping();

        Map<String, String> commonKeyMapping = reverseMapping.getOrDefault(CONFIG_KEY_COMMON, new HashMap<>());
        Map<String, String> bankKeyMapping = reverseMapping.get(bank);

        // 提前判断是否使用新key（避免循环中重复调用）
        boolean useNewKey = isUseNewKey(bank, uid, assetId);

        for (String newKey : newObtainKeys) {
            if (useNewKey) {
                // 如果在新key灰度内，直接按照新的key处理
                dataKeyMapping.put(newKey, newKey);
            } else {
                // 先查找 BANK 配置（优先级更高），再查找 COMMON 配置
                String oldKey = findKeyInMapping(newKey, bankKeyMapping, commonKeyMapping, false);
                if (oldKey != null) {
                    dataKeyMapping.put(oldKey, newKey);
                } else {
                    // 兜底使用新key
                    log.warn("兜底使用新key，key={}", newKey);
                    dataKeyMapping.put(newKey, newKey);
                }
            }
        }

        keyMapperCompare(newObtainKeys, dataKeyMapping, bank, assetId);

        log.info("[标准取数-Step2-Key映射] uid={}, bank={}, useNewKey={}, 映射结果={}",
                uid, bank, useNewKey, JSONObject.toJSONString(dataKeyMapping));

        return dataKeyMapping;
    }

    /**
     * 从映射配置中查找key（支持BANK优先于COMMON的查找逻辑）
     * @param searchKey 要查找的key
     * @param bankKeyMapping BANK级别的映射配置
     * @param commonKeyMapping COMMON级别的映射配置
     * @param matchByKey true-按key匹配（用于oldKey查找），false-按value匹配（用于newKey查找）
     * @return 找到的映射值，未找到返回null
     */
    private String findKeyInMapping(String searchKey, Map<String, String> bankKeyMapping,
                                     Map<String, String> commonKeyMapping, boolean matchByKey) {
        // 先查找 BANK 配置（优先级更高）
        if (bankKeyMapping != null) {
            if (matchByKey) {
                // 按key查找（oldKey -> newKey）
                String value = bankKeyMapping.get(searchKey);
                if (value != null) {
                    return value;
                }
            } else {
                // 按value查找（newKey -> oldKey）
                for (Map.Entry<String, String> entry : bankKeyMapping.entrySet()) {
                    if (searchKey.equals(entry.getValue())) {
                        return entry.getKey();
                    }
                }
            }
        }

        // 如果 BANK 中没找到，再查找 COMMON 配置
        if (matchByKey) {
            // 按key查找（oldKey -> newKey）
            return commonKeyMapping.get(searchKey);
        } else {
            // 按value查找（newKey -> oldKey）
            for (Map.Entry<String, String> entry : commonKeyMapping.entrySet()) {
                if (searchKey.equals(entry.getValue())) {
                    return entry.getKey();
                }
            }
        }

        return null;
    }

    /**
     * key映射比较，判断newObtainKeys和dataKeyMapping数量是否一致
     * @param obtainKeys 取数项key列表（newKey）
     * @param dataKeyMapping 映射后的key（newKey -> oldKey）
     * @param bank 资方
     * @param assetId 资产id
     */
    private static void keyMapperCompare(List<String> obtainKeys, Map<String, String> dataKeyMapping, String bank, String assetId) {
        // 判断obtainKeys和dataKeyMapping数量是否一致
        if (obtainKeys.size() != dataKeyMapping.size()) {
            // 找出未映射的key
            List<String> unmappedKeys = obtainKeys.stream()
                    .filter(newKey -> !dataKeyMapping.containsValue(newKey))
                    .collect(Collectors.toList());
            log.warn("obtainKeys和dataKeyMapping数量不一致! newObtainKeys.size={}, dataKeyMapping.size={}, bank={}, assetId={}, 未映射的keys={}",
                    obtainKeys.size(), dataKeyMapping.size(), bank, assetId, unmappedKeys);
        }
    }

    /**
     * 获取取数项key列表（newKey）
     * @param obtainConfigRelate 取数配置关联关系（JSON格式）
     * @param bank 资方
     * @param assetId 资产id
     * @return 取数项key列表（newKey）
     */
    private List<String> getObtainKeys(JSONObject obtainConfigRelate, String bank, String assetId) {
        List<String> obtainKeys = new ArrayList<>();

        // 安全获取COMMON配置
        if (obtainConfigRelate.containsKey(CONFIG_KEY_COMMON)) {
            List<String> commonKeys = obtainConfigRelate.getJSONArray(CONFIG_KEY_COMMON).toJavaList(String.class);
            if (commonKeys != null) {
                obtainKeys.addAll(commonKeys);
            }
        }

        // 安全获取BANK配置
        JSONObject bankObtain = obtainConfigRelate.getJSONObject(CONFIG_KEY_BANK);
        if (bankObtain != null && bankObtain.containsKey(bank)) {
            List<String> bankObtainKeys = bankObtain.getJSONArray(bank).toJavaList(String.class);
            if (bankObtainKeys != null) {
                obtainKeys.addAll(bankObtainKeys);
            }
        }

        // 安全获取ASSET配置
        JSONObject assetObtain = obtainConfigRelate.getJSONObject(CONFIG_KEY_ASSET);
        if (assetObtain != null && assetObtain.containsKey(assetId)) {
            List<String> assetObtainKeys = assetObtain.getJSONArray(assetId).toJavaList(String.class);
            if (assetObtainKeys != null) {
                obtainKeys.addAll(assetObtainKeys);
            }
        }

        return obtainKeys;
    }

    /**
     * 根据obtainType调用对应的取数服务
     *
     * @param dynamicObtainDataBo 取数配置
     * @param obtainParamBo 取数参数
     * @param uid 用户uid
     * @param bank 资方
     * @return 取数结果
     */
    private Object invokeByObtainType(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo, String uid, String bank) {
        String obtainType = dynamicObtainDataBo.getObtainType();

        if (StringUtils.isBlank(obtainType)) {
            log.warn("obtainType为空，无法执行取数");
            return null;
        }

        // 通过路由器获取对应的取数服务
        AbstractObtainDataTypeService service = obtainDataTypeMap.get(obtainType);

        if (service == null) {
            log.error("未找到obtainType={}对应的取数服务实现", obtainType);
            return null;
        }

        log.info("开始执行取数: obtainType={}, service={}", obtainType, service.getClass().getSimpleName());

        // 调用对应的取数服务
        return service.obtainData(dynamicObtainDataBo, obtainParamBo, uid, bank);
    }

    /**
     * 执行单个取数任务
     *
     * @param oldKey 取数项的key
     * @param dynamicObtainDataBo 取数配置
     * @param obtainParamBo 取数参数
     * @param dataJson 数据容器（用于检查数据是否已存在）
     * @param uid 用户uid
     * @param bank 资方
     * @return 取数结果，如果数据已存在则返回null
     */
    private Object executeObtainTask(String oldKey, DynamicObtainDataBo dynamicObtainDataBo,
                                     ObtainParamBo obtainParamBo, JSONObject dataJson,
                                     String uid, String bank) {
        // 检查数据是否已存在，避免重复取数
        if (dataJson.containsKey(oldKey)) {
            log.info("{}已存在，无需重复取数", oldKey);
            return null;
        }

        // 根据obtainType调用对应的取数服务
        Object data = invokeByObtainType(dynamicObtainDataBo, obtainParamBo, uid, bank);

        // 判断数据是否需要拍平
        if (dynamicObtainDataBo.isNeedFlatten() && data != null) {
            // 将拍平逻辑延后到同步阶段，避免并发写入问题
            return JSONObject.parseObject(JSONObject.toJSONString(data));
        }
        return data;
    }

    /**
     * 合并并展平数据到结果集
     * @param source 源数据
     * @param target 目标结果
     */
    private void mergeAndFlattenData(JSONObject source, JSONObject target) {
        source.forEach((key, value) -> {
            if (value == null) {
                // 跳过 null
                return;
            }

            if (value instanceof Number || value instanceof Boolean || value instanceof String) {
                if (FeatureKeyConstant.EMPTY_VALUE.equals(value.toString().trim())) {
                    // 跳过特征返回的默认字段
                    return;
                }
                // 基本类型直接放入结果
                target.put(key, value);
            } else if (value instanceof JSONObject) {
                // 如果是 JSONObject，展平其子属性
                flattenJsonObject((JSONObject) value, target);
            } else if (value instanceof Map) {
                // 如果是 Map，转换为 JSONObject 后展平
                flattenJsonObject(new JSONObject((Map<String, Object>) value), target);
            } else if (value instanceof JSONArray) {
                target.put(key, value);
            } else {
                try {
                    JSONObject childJson = JSONObject.parseObject(JSONObject.toJSONString(value));
                    flattenJsonObject(childJson, target);
                } catch (Exception e) {
                    log.warn("无法解析复杂对象，直接存储原值. key={}, valueType={}", key, value.getClass().getName(), e);
                    target.put(key, value);
                }
            }
        });
    }

    /**
     * 将JSON对象展平到目标结果中
     * @param source 源JSON对象
     * @param target 目标结果对象
     */
    private void flattenJsonObject(JSONObject source, JSONObject target) {
        source.forEach((childKey, childValue) -> {
            if (childValue != null && !childValue.toString().trim().isEmpty()) {
                target.put(childKey, childValue);
            }
        });
    }


}
