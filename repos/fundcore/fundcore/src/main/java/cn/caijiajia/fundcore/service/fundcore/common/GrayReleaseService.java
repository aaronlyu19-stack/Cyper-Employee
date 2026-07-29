package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundcore.bo.common.GrayCompareMessageBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.API_REPLACE_FEATURE_GRAY_COMP;
import static cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum.API_REPLACE_FEATURE_GRAY_SWITCH;

/**
 * 灰度发布服务（支持影子流量验证 + 流量切换）
 *
 * 灰度策略
 * - 0：未开启灰度，使用旧API
 * - 1：影子流量阶段（使用旧API返回，异步比对新API）
 * - 2：流量切换阶段（使用新API返回，异常返回空）
 *
 * @author 黄士民
 * @date 2025/11/5
 */
@Slf4j
@Service
public class GrayReleaseService {

    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Resource(name = "grayCompareExecutor")
    private ThreadPoolTaskExecutor grayCompareExecutor;

    @Autowired
    private BankDockingProducer bankDockingProducer;

    @Autowired
    private Configs configs;

    /**
     * 灰度执行（带bizIdentifier参数）
     *
     * @param uid 用户UID
     * @param oldApiSupplier 旧API调用逻辑
     * @param newApiSupplier 新API调用逻辑
     * @param bizIdentifier 业务标识（用于日志）
     * @param <T> 返回结果类型
     * @return 业务数据
     */
    public <T> T executeGrayByBizIdentifier(String uid,
                                            Supplier<T> oldApiSupplier,
                                            Supplier<T> newApiSupplier,
                                            String bizIdentifier) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        String bizIdentifierCode = "";
        if (bizIdentifier.contains("-")) {
            bizIdentifierCode = bizIdentifier.split("-")[1];
        }
        int grayStage = 0;
        if (standardGrayChecker.support(bizIdentifierCode + "_2", bank, uid, null)) {
            grayStage = 2;
        } else if (standardGrayChecker.support(bizIdentifierCode + "_1", bank, uid, null)) {
            grayStage = 1;
        }
        return getResult(uid, null, oldApiSupplier, newApiSupplier, bizIdentifier, grayStage, bank);
    }

    /**
     * 灰度执行（最简化版本）
     *
     * @param uid 用户UID
     * @param oldApiSupplier 旧API调用逻辑
     * @param newApiSupplier 新API调用逻辑
     * @param bizIdentifier 业务标识（用于日志）
     * @param <T> 返回结果类型
     * @return 业务数据
     */
    public <T> T execute(String uid,
                         Supplier<T> oldApiSupplier,
                         Supplier<T> newApiSupplier,
                         String bizIdentifier) {
        return execute(uid, null, oldApiSupplier, newApiSupplier, bizIdentifier);
    }

    /**
     * 灰度执行（带bank参数）
     *
     * @param uid 用户UID
     * @param bank 银行/资金方标识（可为null，会从ThreadLocal获取）
     * @param oldApiSupplier 旧API调用逻辑
     * @param newApiSupplier 新API调用逻辑
     * @param bizIdentifier 业务标识（用于日志）
     * @param <T> 返回结果类型
     * @return 业务数据
     */
    public <T> T execute(String uid,
                         String bank,
                         Supplier<T> oldApiSupplier,
                         Supplier<T> newApiSupplier,
                         String bizIdentifier) {
        return execute(uid, bank, null, oldApiSupplier, newApiSupplier, bizIdentifier);
    }

    /**
     * 灰度执行（完整版本）
     *
     * @param uid 用户UID
     * @param bank 银行/资金方标识（可为null，会从ThreadLocal获取）
     * @param assetId 资产ID（可为null）
     * @param oldApiSupplier 旧API调用逻辑
     * @param newApiSupplier 新API调用逻辑
     * @param bizIdentifier 业务标识（用于日志）
     * @param <T> 返回结果类型
     * @return 业务数据
     */
    public <T> T execute(String uid,
                         String bank,
                         String assetId,
                         Supplier<T> oldApiSupplier,
                         Supplier<T> newApiSupplier,
                         String bizIdentifier) {
        // 如果bank为null，从ThreadLocal获取
        String effectiveBank = bank != null ? bank : DbKeyThreadlocalStore.getBankThreadLocal();

        int grayStage = getGrayStage(effectiveBank, uid, assetId);

        return getResult(uid, assetId, oldApiSupplier, newApiSupplier, bizIdentifier, grayStage, effectiveBank);
    }

    private <T> T getResult(String uid, String assetId, Supplier<T> oldApiSupplier, Supplier<T> newApiSupplier, String bizIdentifier, int grayStage, String effectiveBank) {
        // 阶段2：流量切换
        if (grayStage == 2) {
            return executeTrafficSwitch(newApiSupplier, bizIdentifier, uid, effectiveBank, assetId);
        }

        // 其他阶段都需要调用旧的API
        T oldResult = oldApiSupplier.get();

        // 阶段1：影子流量验证
        if (grayStage == 1) {
            return executeShadowTraffic(oldResult, newApiSupplier, bizIdentifier, uid, effectiveBank, assetId);
        }

        // 默认使用旧API，阶段0也是
        return oldResult;
    }

    /**
     * 获取灰度阶段
     * 优先流量阶段、流量切换阶段，否则使用旧API
     *
     * @return 0-未开启，1-影子流量，2-流量切换
     */
    private int getGrayStage(String bank, String uid, String assetId) {

        if (standardGrayChecker.support(StandardBusinessTypeEnum.STANDARD_OBTAIN_DATA_GRAY.name(), bank, uid, assetId)
                || standardGrayChecker.support(API_REPLACE_FEATURE_GRAY_SWITCH.name(), bank, uid, assetId)) {
            return 2; // 流量切换阶段
        }

        if (standardGrayChecker.support(API_REPLACE_FEATURE_GRAY_COMP.name(), bank, uid, assetId)) {
            return 1; // 影子流量阶段
        }

        // 默认：关闭
        return 0;
    }

    /**
     * 执行影子流量验证
     *
     * @param oldResult 旧API返回结果
     * @param newApiSupplier 新API调用逻辑
     * @param bizIdentifier 业务标识
     * @param uid 用户UID
     * @param bank 银行/资金方标识
     * @param assetId 资产ID
     * @param <T> 返回结果类型
     * @return 旧API返回结果
     */
    private <T> T executeShadowTraffic(T oldResult,
                                       Supplier<T> newApiSupplier,
                                       String bizIdentifier,
                                       String uid,
                                       String bank,
                                       String assetId) {
        log.info("[灰度-阶段1-影子流量] 使用旧API返回，异步验证新API, bizIdentifier={}, uid={}, bank={}, assetId={}",
                bizIdentifier, uid, bank, assetId);

        // 非生产环境直接返回旧API结果，当前项目对比结果
        if (!EnvUtil.isProd()) {
            sitCompare(oldResult, newApiSupplier, bizIdentifier, uid, bank, assetId);
            return oldResult;
        }

        // 异步调用新API并发送对比消息
        if (grayCompareExecutor != null && sendGrayCompareMsg()) {
            CompletableFuture.runAsync(() -> {
                try {
                    GrayCompareMessageBo grayCompareMessage = getGrayCompareMessageBo(oldResult, newApiSupplier, bizIdentifier, uid, bank, assetId);
                    bankDockingProducer.sendGrayCompareMsg(grayCompareMessage);
                } catch (Exception e) {
                    log.error("[灰度-阶段1-异步影子流量] 新API调用异常, bizIdentifier={}, uid={}, bank={}, assetId={}",
                            bizIdentifier, uid, bank, assetId, e);
                }
            }, grayCompareExecutor);
        } else {
            log.warn("[灰度-阶段1-影子流量] 未配置异步线程池，跳过比对, bizIdentifier={}, uid={}, bank={}, assetId={}",
                    bizIdentifier, uid, bank, assetId);
        }

        return oldResult;
    }

    /**
     * 测试环境 影子流量验证
     * @param oldResult 旧API返回结果
     * @param newApiSupplier 新API调用逻辑
     * @param bizIdentifier 业务标识
     * @param uid 用户UID
     * @param bank 银行/资金方标识
     * @param assetId 资产ID
     * @param <T> 返回结果类型
     */
    private <T> void sitCompare(T oldResult, Supplier<T> newApiSupplier, String bizIdentifier, String uid, String bank, String assetId) {
        try {
            GrayCompareMessageBo grayCompareMessage = getGrayCompareMessageBo(oldResult, newApiSupplier, bizIdentifier, uid, bank, assetId);
            // 构造日志参数
            String logParams = formatLogParams(
                    grayCompareMessage.getUid(),
                    grayCompareMessage.getBank(),
                    grayCompareMessage.getAssetId()
            );

            if (sendGrayCompareMsg()) {
                bankDockingProducer.sendGrayCompareMsg(grayCompareMessage);
            }

            // 执行对比
            compareResults(
                    grayCompareMessage.getOldResultJson(),
                    grayCompareMessage.getNewResultJson(),
                    grayCompareMessage.getBizIdentifier(),
                    logParams,
                    1  // 阶段1-影子流量
            );


        } catch (Exception e) {
            log.error("[灰度-阶段1-影子流量] 新API调用异常, bizIdentifier={}, uid={}, bank={}, assetId={}",
                    bizIdentifier, uid, bank, assetId, e);
        }
    }

    private boolean sendGrayCompareMsg() {
        JSONObject grayCompareMsg = configs.getBusinessGrayBanks().getOrDefault("grayCompareMsg", new JSONObject());
        return grayCompareMsg.getBooleanValue("enable");
    }

    private <T> GrayCompareMessageBo getGrayCompareMessageBo(T oldResult, Supplier<T> newApiSupplier, String bizIdentifier, String uid, String bank, String assetId) {
        T newResult = newApiSupplier.get();
        // 构造灰度对比消息并发送
        String oldResultJson = JSON.toJSONString(oldResult);
        String newResultJson = JSON.toJSONString(newResult);
        // 直接使用参数构造灰度对比消息BO对象
        GrayCompareMessageBo grayCompareMessage = GrayCompareMessageBo.builder()
                .oldResultJson(oldResultJson)
                .newResultJson(newResultJson)
                .bizIdentifier(bizIdentifier)
                .uid(uid)
                .bank(bank)
                .assetId(assetId)
                .build();
        return grayCompareMessage;
    }

    /**
     * 格式化日志参数
     */
    private String formatLogParams(String uid, String bank, String assetId) {
        StringBuilder sb = new StringBuilder();
        sb.append("uid=").append(uid);
        if (bank != null) {
            sb.append(", bank=").append(bank);
        }
        if (assetId != null) {
            sb.append(", assetId=").append(assetId);
        }
        return sb.toString();
    }

    /**
     * 比对新旧API结果
     * @param oldResultJson 旧API结果JSON
     * @param newResultJson 新API结果JSON
     * @param bizIdentifier 业务标识
     * @param logParams 日志参数
     * @param grayStage 灰度阶段（1-影子流量，2-流量切换）
     */
    public void compareResults(String oldResultJson, String newResultJson, String bizIdentifier, String logParams, int grayStage) {
        String stageDesc = grayStage == 1 ? "阶段1-影子流量" : "阶段2-流量切换";
        try {
            // 1. 空值比对
            if (isJsonNull(oldResultJson) && isJsonNull(newResultJson)) {
                log.info("[灰度-{}数据比对] 数据一致：新旧API均返回null, bizIdentifier={}, params={}",
                        stageDesc, bizIdentifier, logParams);
                return;
            }

            if (isJsonNull(oldResultJson)) {
                log.warn("[灰度-{}数据比对] 数据不一致：旧API返回null，新API有数据, bizIdentifier={}, params={}, newResult={}",
                        stageDesc, bizIdentifier, logParams, newResultJson);
                return;
            }

            if (isJsonNull(newResultJson)) {
                log.warn("[灰度-{}数据比对] 数据不一致：新API返回null，旧API有数据, bizIdentifier={}, params={}, oldResult={}",
                        stageDesc, bizIdentifier, logParams, oldResultJson);
                return;
            }

            // 2. JSON序列化比对
            if (Objects.equals(oldResultJson, newResultJson)) {
                log.info("[灰度-{}数据比对] 数据一致, bizIdentifier={}, params={}", stageDesc, bizIdentifier, logParams);
            } else {
                // 找出具体不同的字段及其值的差异
                List<FieldDiff> fieldDiffs = findDifferentFields(oldResultJson, newResultJson);
                log.warn("[灰度-{}数据比对] 数据不一致, bizIdentifier={}, params={}, 差异详情={}, oldResult={}, newResult={}",
                        stageDesc, bizIdentifier, logParams, formatFieldDiffs(fieldDiffs), oldResultJson, newResultJson);
            }
        } catch (Exception e) {
            log.error("[灰度-{}数据比对] 比对过程异常, bizIdentifier={}, params={}", stageDesc, bizIdentifier, logParams, e);
        }
    }

    /**
     * 判断JSON字符串是否为null或空
     */
    private boolean isJsonNull(String jsonString) {
        return jsonString == null || "null".equals(jsonString) || jsonString.trim().isEmpty();
    }

    /**
     * 找出两个JSON字符串中不同的字段（包含值的差异）
     *
     * @param oldJson 旧数据JSON
     * @param newJson 新数据JSON
     * @return 差异字段详情列表（包含字段路径、旧值、新值）
     */
    private List<FieldDiff> findDifferentFields(String oldJson, String newJson) {
        List<FieldDiff> fieldDiffs = new ArrayList<>();
        try {
            Object oldObj = JSON.parse(oldJson);
            Object newObj = JSON.parse(newJson);
            compareJsonObjects(oldObj, newObj, "", fieldDiffs);
        } catch (Exception e) {
            log.error("[灰度-数据比对] 解析JSON失败，无法比对字段差异", e);
            fieldDiffs.add(new FieldDiff("JSON解析异常", "解析失败", "解析失败", "ERROR"));
        }
        return fieldDiffs;
    }

    /**
     * 格式化字段差异列表为JSON字符串
     *
     * @param fieldDiffs 字段差异列表
     * @return 格式化后的JSON字符串
     */
    private String formatFieldDiffs(List<FieldDiff> fieldDiffs) {
        if (fieldDiffs.isEmpty()) {
            return "[]";
        }

        List<Map<String, String>> diffList = new ArrayList<>();
        for (FieldDiff diff : fieldDiffs) {
            Map<String, String> diffMap = new LinkedHashMap<>();
            diffMap.put("fieldPath", diff.fieldPath);
            diffMap.put("diffType", translateDiffType(diff.diffType));
            diffMap.put("oldValue", diff.oldValue);
            diffMap.put("newValue", diff.newValue);
            diffList.add(diffMap);
        }

        return JSON.toJSONString(diffList);
    }

    /**
     * 将差异类型翻译为中文
     *
     * @param diffType 差异类型
     * @return 中文描述
     */
    private String translateDiffType(String diffType) {
        if (diffType == null) {
            return "未知";
        }
        switch (diffType) {
            case "ADDED":
                return "新增";
            case "DELETED":
                return "删除";
            case "MODIFIED":
                return "修改";
            case "ERROR":
                return "错误";
            default:
                return diffType;
        }
    }


    /**
     * 字段差异信息
     */
    private static class FieldDiff {
        String fieldPath;   // 字段路径
        String oldValue;    // 旧值
        String newValue;    // 新值
        String diffType;    // 差异类型：ADDED(新增)、DELETED(删除)、MODIFIED(修改)

        FieldDiff(String fieldPath, String oldValue, String newValue, String diffType) {
            this.fieldPath = fieldPath;
            this.oldValue = oldValue;
            this.newValue = newValue;
            this.diffType = diffType;
        }

        FieldDiff(String fieldPath, String oldValue, String newValue) {
            this.fieldPath = fieldPath;
            this.oldValue = oldValue;
            this.newValue = newValue;
            this.diffType = "MODIFIED";
        }
    }

    /**
     * 递归比较两个JSON对象，找出差异字段（包含值的差异）
     *
     * @param oldObj 旧对象
     * @param newObj 新对象
     * @param currentPath 当前路径
     * @param fieldDiffs 字段差异列表（包含字段路径、旧值、新值）
     */
    private void compareJsonObjects(Object oldObj, Object newObj, String currentPath, List<FieldDiff> fieldDiffs) {
        // 类型不同
        if (oldObj == null && newObj == null) {
            return;
        }
        if (oldObj == null || newObj == null) {
            String path = currentPath.isEmpty() ? "root" : currentPath;
            String diffType = oldObj == null ? "ADDED" : "DELETED";
            fieldDiffs.add(new FieldDiff(path, String.valueOf(oldObj), String.valueOf(newObj), diffType));
            return;
        }
        if (!oldObj.getClass().equals(newObj.getClass())) {
            String path = currentPath.isEmpty() ? "root(类型不同)" : currentPath + "(类型不同)";
            fieldDiffs.add(new FieldDiff(path, oldObj.getClass().getSimpleName(), newObj.getClass().getSimpleName(), "MODIFIED"));
            return;
        }

        // JSONObject比对
        if (oldObj instanceof JSONObject) {
            JSONObject oldMap = (JSONObject) oldObj;
            JSONObject newMap = (JSONObject) newObj;

            // 收集所有key
            Set<String> allKeys = new HashSet<>();
            allKeys.addAll(oldMap.keySet());
            allKeys.addAll(newMap.keySet());

            for (String key : allKeys) {
                String newPath = currentPath.isEmpty() ? key : currentPath + "." + key;
                Object oldValue = oldMap.get(key);
                Object newValue = newMap.get(key);

                if (!oldMap.containsKey(key)) {
                    fieldDiffs.add(new FieldDiff(newPath, "null", formatValue(newValue), "ADDED"));
                } else if (!newMap.containsKey(key)) {
                    fieldDiffs.add(new FieldDiff(newPath, formatValue(oldValue), "null", "DELETED"));
                } else {
                    compareJsonObjects(oldValue, newValue, newPath, fieldDiffs);
                }
            }
        }
        // List比对
        else if (oldObj instanceof List) {
            List<?> oldList = (List<?>) oldObj;
            List<?> newList = (List<?>) newObj;

            if (oldList.size() != newList.size()) {
                fieldDiffs.add(new FieldDiff(
                        currentPath + "(数组长度)",
                        String.valueOf(oldList.size()),
                        String.valueOf(newList.size()),
                        "MODIFIED"
                ));
                // 继续比对公共部分
                int minSize = Math.min(oldList.size(), newList.size());
                for (int i = 0; i < minSize; i++) {
                    String newPath = currentPath + "[" + i + "]";
                    compareJsonObjects(oldList.get(i), newList.get(i), newPath, fieldDiffs);
                }
                return;
            }

            for (int i = 0; i < oldList.size(); i++) {
                String newPath = currentPath + "[" + i + "]";
                compareJsonObjects(oldList.get(i), newList.get(i), newPath, fieldDiffs);
            }
        }
        // 基础类型比对
        else {
            if (!Objects.equals(oldObj, newObj)) {
                fieldDiffs.add(new FieldDiff(currentPath, formatValue(oldObj), formatValue(newObj), "MODIFIED"));
            }
        }
    }

    /**
     * 格式化值为字符串（限制长度，避免日志过长）
     *
     * @param value 值对象
     * @return 格式化后的字符串
     */
    private String formatValue(Object value) {
        if (value == null) {
            return "null";
        }
        String str = String.valueOf(value);
        // 限制单个值的长度，避免日志过长
        int maxLength = 100;
        if (str.length() > maxLength) {
            return str.substring(0, maxLength) + "...(长度:" + str.length() + ")";
        }
        return str;
    }

    /**
     * 执行流量切换
     *
     * @param newApiSupplier 新API调用逻辑
     * @param bizIdentifier 业务标识
     * @param uid 用户UID
     * @param bank 银行/资金方标识
     * @param assetId 资产ID
     * @param <T> 返回结果类型
     * @return 新API返回结果，异常时返回null
     */
    private <T> T executeTrafficSwitch(Supplier<T> newApiSupplier,
                                       String bizIdentifier,
                                       String uid,
                                       String bank,
                                       String assetId) {
        log.info("[灰度-阶段2-流量切换] 使用新API, bizIdentifier={}, uid={}, bank={}, assetId={}",
                bizIdentifier, uid, bank, assetId);

        try {
            T newResult = newApiSupplier.get();
            log.info("[灰度-阶段2-流量切换] 新API返回结果, bizIdentifier={}, uid={}, bank={}, result={}",
                    bizIdentifier, uid, bank, JSONObject.toJSONString(newResult));
            return newResult;
        } catch (Exception e) {
            log.error("[灰度-阶段2-流量切换] 新API异常, bizIdentifier={}, uid={}, bank={}, assetId={}",
                    bizIdentifier, uid, bank, assetId, e);
            return null;
        }
    }


}