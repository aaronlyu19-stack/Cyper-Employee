package cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.impl;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.fundcore.bo.obtaindata.DynamicObtainDataBo;
import cn.caijiajia.fundcore.bo.obtaindata.ObtainParamBo;
import cn.caijiajia.fundcore.enums.obtaindata.ObtainTypeEnum;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.standard.AbstractObtainDataTypeService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RPC类型取数服务实现
 *
 * @author 黄士民
 * @date 2025/11/22
 */
@Slf4j
@Service
public class RpcObtainDataTypeService extends AbstractObtainDataTypeService {

    @Resource
    private HttpClientServiceTemplate httpClient;

    /**
     * URL路径参数匹配模式，如：{uid}、{cardNo}
     */
    private static final Pattern URL_PARAM_PATTERN = Pattern.compile("\\{([^}]+)}");

    @Override
    public String supportType() {
        return ObtainTypeEnum.RPC.name();
    }

    @Override
    protected Object doObtainData(DynamicObtainDataBo dynamicObtainDataBo, ObtainParamBo obtainParamBo, String uid, String bank) {
        log.info("RPC取数服务执行中，serviceId={}, url={}, method={}",
                dynamicObtainDataBo.getServiceId(),
                dynamicObtainDataBo.getUrl(),
                dynamicObtainDataBo.getRequestMethod());

        try {
            // 1. 将obtainParamBo转换为上下文Map
            Map<String, Object> context = convertToContext(obtainParamBo);

            // 2. 获取参数配置
            DynamicObtainDataBo.RequestParamConfig paramConfig = dynamicObtainDataBo.getRequestParamConfig();

            // 3. 自动提取URL中的路径参数名称
            List<String> urlPathParams = extractUrlParamNames(dynamicObtainDataBo.getUrl());

            // 4. 处理URL路径参数替换（如：/getLastFacePhoto/{uid} -> /getLastFacePhoto/12345）
            String processedUrl = processUrlParams(dynamicObtainDataBo.getUrl(), context, urlPathParams);

            // 5. 构建请求参数（排除URL路径参数）
            Object requestParams = buildRequestParams(context, paramConfig, urlPathParams);

            // 6. 根据请求方法调用不同的HTTP接口
            String responseStr = invokeHttpService(
                    dynamicObtainDataBo.getRequestMethod(),
                    dynamicObtainDataBo.getServiceId(),
                    dynamicObtainDataBo.getServiceId() + processedUrl,
                    requestParams);

            log.info("RPC调用返回结果：{}", responseStr);

            // 7. 解析响应结果
            return parseResponse(responseStr);


        } catch (Exception e) {
            log.error("RPC取数服务执行异常", e);
            throw new RuntimeException("RPC取数失败：" + e.getMessage(), e);
        }
    }

    /**
     * 将ObtainParamBo转换为上下文Map
     */
    private Map<String, Object> convertToContext(ObtainParamBo obtainParamBo) {
        String jsonStr = JSONObject.toJSONString(obtainParamBo);
        return JSONObject.parseObject(jsonStr, new TypeReference<Map<String, Object>>() {
        });
    }

    /**
     * 自动提取URL中的路径参数名称
     * 例如：/getLastFacePhoto/{uid}/{id} -> ["uid", "id"]
     */
    private List<String> extractUrlParamNames(String url) {
        List<String> paramNames = new java.util.ArrayList<>();
        if (StringUtils.isBlank(url)) {
            return paramNames;
        }

        Matcher matcher = URL_PARAM_PATTERN.matcher(url);
        while (matcher.find()) {
            paramNames.add(matcher.group(1));
        }

        log.info("从URL中提取到的路径参数：{}", paramNames);
        return paramNames;
    }

    /**
     * 处理URL路径参数替换
     * 例如：/getLastFacePhoto/{uid} -> /getLastFacePhoto/12345
     */
    private String processUrlParams(String url, Map<String, Object> context, List<String> urlPathParams) {
        if (StringUtils.isBlank(url)) {
            return url;
        }

        Matcher matcher = URL_PARAM_PATTERN.matcher(url);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String paramName = matcher.group(1);
            Object paramValue = context.get(paramName);

            if (paramValue != null) {
                matcher.appendReplacement(result, String.valueOf(paramValue));
            } else {
                log.warn("URL路径参数{}未找到对应的值", paramName);
                matcher.appendReplacement(result, "");
            }
        }
        matcher.appendTail(result);

        String processedUrl = result.toString();
        log.info("URL参数替换：{} -> {}", url, processedUrl);
        return processedUrl;
    }

    /**
     * 构建请求参数
     * 根据配置决定传递哪些参数以及如何传递
     * @param context 所有上下文参数
     * @param paramConfig 参数配置
     * @param urlPathParams 从URL中自动提取的路径参数列表
     */
    private Object buildRequestParams(Map<String, Object> context,
                                      DynamicObtainDataBo.RequestParamConfig paramConfig,
                                      List<String> urlPathParams) {
        // 如果没有配置，默认不传递任何额外参数（只使用URL路径参数）
        if (paramConfig == null) {
            log.info("未配置requestParamConfig，不传递额外参数");
            return new HashMap<>();
        }

        // 确定要排除的路径参数列表（优先使用配置的，否则使用自动提取的）
        List<String> pathParams = paramConfig.getPathParams();
        if (pathParams == null || pathParams.isEmpty()) {
            pathParams = urlPathParams;
            log.info("未配置pathParams，使用从URL自动提取的路径参数：{}", pathParams);
        }

        // 获取需要传递的参数列表
        List<String> requestParams = paramConfig.getRequestParams();

        // 构建实际的请求参数Map
        Map<String, Object> actualParams = buildActualParams(context, requestParams, pathParams);

        // 合并固定参数（固定参数优先级更高）
        if (paramConfig.getFixedParams() != null && !paramConfig.getFixedParams().isEmpty()) {
            actualParams.putAll(paramConfig.getFixedParams());
            log.info("合并固定参数：{}，合并后的参数：{}", paramConfig.getFixedParams(), actualParams);
        }

        // 处理是否需要包装成对象
        return wrapParamsIfNeeded(actualParams, paramConfig);
    }

    /**
     * 构建实际的请求参数Map
     */
    private Map<String, Object> buildActualParams(Map<String, Object> context,
                                                  List<String> requestParams,
                                                  List<String> pathParams) {
        Map<String, Object> actualParams = new HashMap<>();

        if (requestParams != null) {
            // 明确配置了requestParams
            if (!requestParams.isEmpty()) {
                // 只传递指定的参数
                for (String paramKey : requestParams) {
                    if (context.containsKey(paramKey)) {
                        actualParams.put(paramKey, context.get(paramKey));
                    }
                }
                log.info("按requestParams配置传递参数：{}", actualParams);
            } else {
                // requestParams为空数组：不传递任何参数
                log.info("requestParams为空数组，不传递任何query/body参数");
            }
        } else {
            // requestParams为null：传递所有非pathParams的参数（兼容旧配置）
            for (Map.Entry<String, Object> entry : context.entrySet()) {
                String key = entry.getKey();
                // 排除null值和路径参数
                if (entry.getValue() != null && !pathParams.contains(key)) {
                    actualParams.put(key, entry.getValue());
                }
            }
            log.info("requestParams未配置，传递所有非pathParams的参数：{}", actualParams);
        }

        return actualParams;
    }

    /**
     * 根据配置包装参数
     */
    private Object wrapParamsIfNeeded(Map<String, Object> actualParams,
                                      DynamicObtainDataBo.RequestParamConfig paramConfig) {
        Boolean wrapAsObject = paramConfig.getWrapAsObject();
        if (wrapAsObject != null && wrapAsObject) {
            String wrapKey = paramConfig.getWrapKey();
            if (StringUtils.isNotBlank(wrapKey)) {
                // 如果指定了wrapKey，包装为 {wrapKey: {...}}
                Map<String, Object> wrapped = new HashMap<>();
                wrapped.put(wrapKey, actualParams);
                log.info("构建请求参数（包装为{}）：{}", wrapKey, wrapped);
                return wrapped;
            } else {
                // 没有指定wrapKey，直接返回Map作为请求体
                log.info("构建请求参数（对象形式）：{}", actualParams);
                return actualParams;
            }
        }

        log.info("构建请求参数（平铺形式）：{}", actualParams);
        return actualParams;
    }


    /**
     * 根据请求方法调用HTTP服务
     */
    private String invokeHttpService(String requestMethod, String serviceId, String url, Object params) {
        if ("POST".equalsIgnoreCase(requestMethod)) {
            return doPost(serviceId, url, params);
        } else if ("GET".equalsIgnoreCase(requestMethod)) {
            // GET请求需要Map<String, Object>类型的参数
            if (params instanceof Map) {
                return doGet(serviceId, url, (Map<String, Object>) params);
            } else {
                log.warn("GET请求参数类型不是Map，使用空参数");
                return doGet(serviceId, url, new HashMap<>());
            }
        } else {
            throw new IllegalArgumentException("不支持的请求方法：" + requestMethod);
        }
    }

    /**
     * 执行POST请求
     */
    private String doPost(String serviceId, String url, Object req) {
        return httpClient.doPostJson(
                serviceId,
                url,
                JSONObject.toJSONString(req),
                null,
                null);
    }

    /**
     * 执行GET请求
     */
    private String doGet(String serviceId, String url, Map<String, Object> params) {
        // 将Map<String, Object>转换为Map<String, String>
        Map<String, String> stringParams = new HashMap<>();
        if (params != null) {
            params.forEach((key, value) -> {
                if (value != null) {
                    stringParams.put(key, String.valueOf(value));
                }
            });
        }

        return httpClient.doGet(
                serviceId,
                url,
                stringParams,
                null,
                null);
    }

    /**
     * 解析响应结果
     */
    private Object parseResponse(String responseStr) {
        if (StringUtils.isBlank(responseStr)) {
            return null;
        }

        try {
            // 尝试解析为JSON对象
            return JSON.parse(responseStr);
        } catch (Exception e) {
            log.warn("响应结果解析为JSON失败，返回原始字符串", e);
            return responseStr;
        }
    }
}