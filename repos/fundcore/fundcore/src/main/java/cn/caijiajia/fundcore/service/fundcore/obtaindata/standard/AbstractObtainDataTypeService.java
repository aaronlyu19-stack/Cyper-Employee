package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard;

import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SpringHelper;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.exception.MissingRequiredParamException;
import cn.caijiajia.fundcore.service.gateway.obtaindata.base.FeatureQueryApiAdaptor;
import cn.caijiajia.fundcore.util.JsonUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.util.List;

/**
 * 取数类型抽象服务
 * 提供取数服务的通用能力和模板方法
 *
 * @author 黄士民
 * @date 2025/11/21 17:28
 */
@Slf4j
public abstract class AbstractObtainDataTypeService {

    @Autowired
    protected Configs configs;

//    @Autowired
//    protected DynamicObtainDataInvoker dynamicObtainDataInvoker;

    @Autowired
    protected FeatureQueryApiAdaptor featureQueryApiAdaptor;

    @Autowired
    protected StageOrderService stageOrderService;

    @Autowired
    protected SpringHelper springHelper;

    /**
     * 获取支持的取数类型
     *
     * @return 取数类型：RPC、FEATURE、MYSQL、SPEL
     */
    public abstract String supportType();

    /**
     * 执行取数逻辑（模板方法）
     * 提供统一的执行流程：参数校验 -> 执行取数 -> 异常处理
     *
     * @param dynamicObtainDataBo 取数配置
     * @param obtainParamBo 取数参数
     * @param uid 用户uid
     * @param bank 资方
     * @return 取数结果
     */
    public final Object obtainData(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo, String uid, String bank) {
        Object result = null;
        try {
            // 1. 参数校验
            validateParams(dynamicObtainDataBo, obtainParamBo, uid, bank);

            // 2. 必需参数校验（如果配置了必需参数且参数缺失，直接跳过取数）
            checkRequiredParams(dynamicObtainDataBo, obtainParamBo, uid, bank);

            log.info("开始{}类型取数, uid={}, bank={}", supportType(), uid, bank);
            boolean isRetryEnabled = dynamicObtainDataBo.isRetryEnabled();

            // 第一次尝试取数
            result = doObtainDataWithRetry(dynamicObtainDataBo, obtainParamBo, uid, bank, isRetryEnabled);

            if (result == null) {
                log.warn("{}使用默认值", supportType());
                result = dynamicObtainDataBo.getDefaultValue();
            }

        } catch (MissingRequiredParamException e) {
            // 必需参数缺失，直接返回默认值，不重试
            log.warn("{}类型取数因必需参数缺失跳过, uid={}, bank={}, 缺失参数={}",
                    supportType(), uid, bank, e.getParamName());
            // 返回默认值并设置忽略失败标志
            dynamicObtainDataBo.setIgnoreFail(true);
            return dynamicObtainDataBo.getDefaultValue();
        } catch (Exception e) {
            log.warn("{}类型取数失败, uid={}, bank={}, config={}",
                    supportType(), uid, bank, JSONObject.toJSONString(dynamicObtainDataBo), e);
            return handleException(e, dynamicObtainDataBo);
        }

        // 3. 结果处理
        Object handleResult = handleResult(result, dynamicObtainDataBo);

        // 4. 根据outPutParams提取需要的数据
        return JsonUtils.extractDataByParamKeys(handleResult, dynamicObtainDataBo.getOutPutParams());
    }

    /**
     * 带重试机制的取数方法
     * 当第一次调用失败（抛出异常）或返回null时，根据retryEnabled决定是否重试
     *
     * @param dynamicObtainDataBo 取数配置
     * @param obtainParamBo 取数参数
     * @param uid 用户uid
     * @param bank 资方
     * @param retryEnabled 是否在失败或返回null时重试
     * @return 取数结果
     */
    private Object doObtainDataWithRetry(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo,
                                         String uid, String bank, boolean retryEnabled) throws Exception {
        Object result = null;
        Exception firstException = null;

        // 第一次尝试
        try {
            result = doObtainData(dynamicObtainDataBo, obtainParamBo, uid, bank);
        } catch (Exception e) {
            firstException = e;
            log.warn("{}类型取数第一次尝试失败, uid={}, bank={}, retryEnabled={}, config={}",
                    supportType(), uid, bank, retryEnabled, JSONObject.toJSONString(dynamicObtainDataBo), e);
        }

        // 判断是否需要重试：启用重试 && (发生异常 || 返回null)
        if (retryEnabled && (firstException != null || result == null)) {
            if (result == null) {
                log.warn("{}类型取数第一次尝试返回null, uid={}, bank={}, 准备重试", supportType(), uid, bank);
            }
            log.info("{}类型取数开始重试, uid={}, bank={}", supportType(), uid, bank);

            try {
                result = doObtainData(dynamicObtainDataBo, obtainParamBo, uid, bank);
            } catch (Exception e) {
                log.warn("{}类型取数重试失败, uid={}, bank={}, config={}",
                        supportType(), uid, bank, JSONObject.toJSONString(dynamicObtainDataBo), e);
                throw e;
            }
        } else if (firstException != null) {
            // 不需要重试但发生了异常，直接抛出
            throw firstException;
        }

        return result;
    }

    /**
     * 具体的取数逻辑（由子类实现）
     *
     * @param dynamicObtainDataBo 取数配置
     * @param obtainParamBo 取数参数
     * @param uid 用户uid
     * @param bank 资方
     * @return 取数结果
     */
    protected abstract Object doObtainData(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo, String uid, String bank);

    /**
     * 参数校验（提供默认实现，子类可重写）
     */
    protected void validateParams(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo, String uid, String bank) {
        if (dynamicObtainDataBo == null) {
            throw new IllegalArgumentException("DynamicObtainDataBo不能为空");
        }
        if (StringUtils.isBlank(uid) && StringUtils.isBlank(bank)) {
            log.warn("uid和bank都为空，可能影响取数");
        }
    }

    /**
     * 结果处理（提供默认实现，子类可重写）
     */
    protected Object handleResult(Object result, DynamicObtainDataBo dynamicObtainDataBo) {
        return result;
    }

    /**
     * 异常处理（提供默认实现，子类可重写）
     */
    protected Object handleException(Exception e, DynamicObtainDataBo dynamicObtainDataBo) {
        Object defaultValue = dynamicObtainDataBo.getDefaultValue();
        if (defaultValue != null) {
            log.info("使用默认值: {}", defaultValue);
            return defaultValue;
        }
        throw new RuntimeException("取数失败: " + e.getMessage(), e);
    }

    /**
     * 校验必需参数
     * 如果配置了必需参数，且 ObtainParamBo 中对应参数为空，则抛出 MissingRequiredParamException
     *
     * @param dynamicObtainDataBo 取数配置
     * @param obtainParamBo 取数参数
     * @param uid 用户uid
     * @param bank 资方
     * @throws MissingRequiredParamException 当必需参数缺失时抛出
     */
    protected void checkRequiredParams(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo,
                                       String uid, String bank) throws MissingRequiredParamException {
        List<String> requiredParams = dynamicObtainDataBo.getRequiredParams();
        if (requiredParams == null || requiredParams.isEmpty()) {
            return;
        }

        for (String paramName : requiredParams) {
            String paramValue = getParamValue(obtainParamBo, paramName);
            if (StringUtils.isBlank(paramValue)) {
                log.warn("{}类型取数检测到必需参数[{}]缺失, uid={}, bank={}, obtainParamBo={}",
                        supportType(), paramName, uid, bank, JSONObject.toJSONString(obtainParamBo));
                throw new MissingRequiredParamException(paramName);
            }
        }

        log.debug("{}类型取数必需参数校验通过, uid={}, bank={}, requiredParams={}",
                supportType(), uid, bank, requiredParams);
    }

    /**
     * 从 ObtainParamBo 中获取指定参数的值
     * 使用反射获取字段值，支持所有字段名称
     *
     * @param obtainParamBo 取数参数对象
     * @param paramName 参数名称（如：cardNo、uid、orderNo等）
     * @return 参数值，如果获取失败返回null
     */
    private String getParamValue(ObtainParamBo obtainParamBo, String paramName) {
        if (obtainParamBo == null || StringUtils.isBlank(paramName)) {
            return null;
        }

        try {
            Field field = ObtainParamBo.class.getDeclaredField(paramName);
            field.setAccessible(true);
            Object value = field.get(obtainParamBo);
            return value == null ? null : String.valueOf(value);
        } catch (NoSuchFieldException e) {
            log.warn("ObtainParamBo中不存在字段: {}", paramName);
            return null;
        } catch (IllegalAccessException e) {
            log.warn("无法访问ObtainParamBo字段: {}", paramName, e);
            return null;
        }
    }
}
