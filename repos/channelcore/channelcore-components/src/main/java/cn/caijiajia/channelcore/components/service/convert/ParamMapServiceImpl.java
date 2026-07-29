package cn.caijiajia.channelcore.components.service.convert;


import cn.caijiajia.channelcore.components.common.ServiceFetchCommon;
import cn.caijiajia.channelcore.components.common.handle.service.IFieldHandleService;
import cn.caijiajia.channelcore.components.common.param.IFieldHandleDifferenceService;
import cn.caijiajia.channelcore.components.common.param.ParamCheckException;
import cn.caijiajia.channelcore.components.common.validate.item.service.ValidateHandleService;
import cn.caijiajia.channelcore.components.domain.ParamsMapConfigVo;
import cn.caijiajia.channelcore.components.domain.file.FileInfo;
import cn.caijiajia.channelcore.constants.channelfront.FieldTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;

/**
 * @author wuxiaoxing
 * @date 2023/4/25 16:50
 */
@Slf4j
@Service
public class ParamMapServiceImpl implements IParamMapService {
    @Autowired
    private ValidateHandleService validateHandleService;
    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    protected Map<String, IFieldHandleDifferenceService> fieldHandleServiceMap = new HashMap<>();
    @Override
    public void outer2Inner(String outer, Object inner, ParamsMapConfigVo paramsMapConfig) {
        if (0 != paramsMapConfig.getLevel()) {
            validateHandleService.checkParam(outer, paramsMapConfig);
        }

        if (Objects.nonNull(paramsMapConfig.getFieldHandleTypeVo())) {
            Object invokeMethod = paramHandle(outer, paramsMapConfig);
            if(StringUtils.isNotBlank(paramsMapConfig.getInnerFieldPath())){
                if (StringUtils.isNotBlank(paramsMapConfig.getFieldHandleValue())) {
                    JSONPath.set(inner, paramsMapConfig.getInnerFieldPath(), JSONPath.read(JSON.toJSONString(invokeMethod), paramsMapConfig.getFieldHandleValue()));
                } else {
                    JSONPath.set(inner, paramsMapConfig.getInnerFieldPath(), invokeMethod);
                }
            }
            return;
        }

        if (StringUtils.isNotBlank(paramsMapConfig.getConfigValue()) && StringUtils.isNotBlank(paramsMapConfig.getInnerFieldPath())) {
            JSONPath.set(inner, paramsMapConfig.getInnerFieldPath(), paramsMapConfig.getConfigValue());
            return;
        }

        convertOuter2Inner(outer, inner, paramsMapConfig);

    }

    private void convertOuter2Inner(String source, Object target, ParamsMapConfigVo paramsMapConfig) {
        if (FieldTypeEnum.LIST_OBJECT.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
            JSONArray sourceField = (JSONArray) JSONPath.read(source, paramsMapConfig.getOuterFieldPath());

            if(CollectionUtils.isNotEmpty(sourceField)){
                JSONArray targetField = new JSONArray();
                sourceField.forEach(e -> {
                    JSONObject targetObject = new JSONObject();
                    paramsMapConfig.getChildren().forEach(paramsMapConfigVo -> {
                        outer2Inner(e.toString(), targetObject, paramsMapConfigVo);
                    });
                    targetField.add(targetObject);
                });
                if (StringUtils.isNotBlank(paramsMapConfig.getInnerFieldPath())) {
                    JSONPath.set(target, paramsMapConfig.getInnerFieldPath(), targetField);
                }
            }
        } else if (FieldTypeEnum.OBJECT.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
            if (CollectionUtils.isNotEmpty(paramsMapConfig.getChildren())) {
                paramsMapConfig.getChildren()
                        .forEach(e -> outer2Inner(source, target, e));
            }
        } else {
            if (StringUtils.isNotBlank(paramsMapConfig.getInnerFieldPath()) && StringUtils.isNotBlank(paramsMapConfig.getOuterFieldPath())) {
                Object targetField = JSONPath.read(source, paramsMapConfig.getOuterFieldPath());
                JSONPath.set(target, paramsMapConfig.getInnerFieldPath(), targetField);
            }
        }
    }


    @Override
    public void inner2Outer(Object outer, String inner, ParamsMapConfigVo paramsMapConfig) {
        if (StringUtils.isNotBlank(paramsMapConfig.getConfigValue()) && StringUtils.isNotBlank(paramsMapConfig.getOuterFieldPath())) {
            jsonSetOutValue(outer, paramsMapConfig.getConfigValue(), paramsMapConfig);
            return;
        }

        if (Objects.nonNull(paramsMapConfig.getFieldHandleTypeVo()) && StringUtils.isNotBlank(paramsMapConfig.getOuterFieldPath())) {
            Object invokeMethod = paramHandle(inner, paramsMapConfig);
            if (StringUtils.isNotBlank(paramsMapConfig.getFieldHandleValue())) {
                jsonSetOutValue(outer, JSONPath.read(JSON.toJSONString(invokeMethod), paramsMapConfig.getFieldHandleValue()), paramsMapConfig);
            } else {
                jsonSetOutValue(outer, invokeMethod, paramsMapConfig);
            }
            return;
        }
        convertInner2Outer(inner, outer, paramsMapConfig);
    }

    private void convertInner2Outer(String source, Object target, ParamsMapConfigVo paramsMapConfig) {
        if (FieldTypeEnum.LIST_OBJECT.getDesc().equalsIgnoreCase(paramsMapConfig.getInnerFieldType())) {
            JSONArray sourceField = (JSONArray) JSONPath.read(source, paramsMapConfig.getInnerFieldPath());
            if(CollectionUtils.isNotEmpty(sourceField)){
                JSONArray targetField = new JSONArray();
                sourceField.forEach(e -> {
                    JSONObject targetObject = new JSONObject();
                    paramsMapConfig.getChildren().forEach(paramsMapConfigVo -> {
                        inner2Outer(targetObject, e.toString(), paramsMapConfigVo);
                    });
                    targetField.add(targetObject);
                });
                if (StringUtils.isNotBlank(paramsMapConfig.getOuterFieldPath())) {
                    jsonSetOutValue(target, targetField, paramsMapConfig);
                }
            }
        } else if (FieldTypeEnum.OBJECT.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
            if (CollectionUtils.isNotEmpty(paramsMapConfig.getChildren())) {
                paramsMapConfig.getChildren()
                        .forEach(e -> inner2Outer(target, source, e));
            }
        } else {
            if (StringUtils.isNotBlank(paramsMapConfig.getOuterFieldPath()) && StringUtils.isNotBlank(paramsMapConfig.getInnerFieldPath())) {
                Object innerField = JSONPath.read(source, paramsMapConfig.getInnerFieldPath());
                jsonSetOutValue(target, innerField, paramsMapConfig);
            }
        }
    }

    private Object paramHandle(String param, ParamsMapConfigVo paramsMapConfig) {
        try {
            // 获取字段映射服务
            final String handleType = paramsMapConfig.getFieldHandleTypeVo().getHandleType();
            Object service = null;
            JSONObject handleParam = null;
            // 渠道自定义映射服务
            IFieldHandleDifferenceService fieldHandleService = fieldHandleServiceMap.get(Joiner.on("_").join(paramsMapConfig.getChannel(), handleType));
            if (fieldHandleService != null) {
                service = fieldHandleService;
                handleParam = JSON.parseObject(paramsMapConfig.getFieldHandleTypeVo().getHandleParam());
            }
            // 通用映射服务
            IFieldHandleService paramHandleService = serviceFetchCommon.fetchParamHandleService(handleType);
            if (Objects.isNull(fieldHandleService) && Objects.nonNull(paramHandleService)) {
                service = paramHandleService;
                handleParam = JSON.parseObject(paramsMapConfig.getFieldHandleTypeVo().getHandleParam());
            }
            if (service == null || handleParam == null) {
                throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), "paramsMapConfig " + handleType + " error");
            }
            // methodParam解析
            JSONObject methodParam = new JSONObject();
            for (Map.Entry<String, Object> entry : handleParam.entrySet()) {
                final String key = entry.getKey();
                String handleParamString = handleParam.getString(key);
                if (handleParamString.contains("$")) {
                    methodParam.put(key, JSONPath.read(param, handleParam.getString(key)));
                } else {
                    methodParam.put(key, handleParam.get(key));
                }
            }
            // 获取method
            Class<?> aClass = Class.forName(paramsMapConfig.getFieldHandleTypeVo().getClassName());
            Method method = service.getClass().getMethod(paramsMapConfig.getFieldHandleTypeVo().getMethod(), aClass);
            // 反射执行method
            return method.invoke(service, JSON.parseObject(methodParam.toJSONString(), aClass));
        } catch (Exception e) {
            log.error("paramsMapConfig error {} {} {}", paramsMapConfig.getChannel(), paramsMapConfig.getInterfaceCode(),
                    paramsMapConfig.getFieldKey(), e);
            if (e instanceof InvocationTargetException) {
                final InvocationTargetException invocationTargetException = (InvocationTargetException) e;
                final Throwable targetException = invocationTargetException.getTargetException();
                if (targetException instanceof ParamCheckException) {
                    throw (ParamCheckException) targetException;
                }
            }
            throw new ServiceException(e);
        }
    }

    @Override
    public void default2Outer(Object outer, ParamsMapConfigVo paramsMapConfigVo) {
        if (StringUtils.isNotBlank(paramsMapConfigVo.getConfigValue()) && StringUtils.isNotBlank(paramsMapConfigVo.getOuterFieldPath())) {
            JSONPath.set(outer, paramsMapConfigVo.getOuterFieldPath(), paramsMapConfigVo.getConfigValue());
            return;
        }

        if (CollectionUtils.isNotEmpty(paramsMapConfigVo.getChildren()) && !FieldTypeEnum.LIST_OBJECT.getDesc().equals(paramsMapConfigVo.getOuterFieldType())) {
            paramsMapConfigVo.getChildren().forEach(e -> default2Outer(outer, e));
        }
    }

    @Override
    public List<String> inner2File(Integer level, List<FileInfo> fileInfos, List<ParamsMapConfigVo> paramsMapConfigVos) {
        List<String> stringList = Lists.newArrayList();
        paramsMapConfigVos.sort(Comparator.comparing(ParamsMapConfigVo::getId));
        if (0 == level) {
            StringBuilder sb = new StringBuilder();
            paramsMapConfigVos.forEach(e -> sb.append(e.getFieldName())
                    .append(StringUtils.isNotBlank(e.getFieldSplit()) ? e.getFieldSplit() : ""));
            stringList.add(sb.toString());
        } else {
            fileInfos.forEach(e -> {
                StringBuilder sb = new StringBuilder();
                paramsMapConfigVos.forEach(paramsMapConfig -> {
                    if (Objects.nonNull(paramsMapConfig.getFieldHandleTypeVo())) {
                        Object invokeMethod = paramHandle(JSON.toJSONString(e), paramsMapConfig);
                        sb.append(invokeMethod);
                    } else {
                        if (StringUtils.isNotBlank(paramsMapConfig.getInnerFieldPath())) {
                            Object read = JSONPath.read(JSON.toJSONString(e), paramsMapConfig.getInnerFieldPath());
                            if (Objects.nonNull(read)) {
                                sb.append(read);
                            } else {
                                sb.append(Objects.nonNull(paramsMapConfig.getConfigValue())?paramsMapConfig.getConfigValue():"");
                            }
                        } else {
                            sb.append(StringUtils.isNotBlank(paramsMapConfig.getConfigValue()) ? paramsMapConfig.getConfigValue() : "");
                        }
                    }
                    sb.append(StringUtils.isNotBlank(paramsMapConfig.getFieldSplit()) ? paramsMapConfig.getFieldSplit() : "");
                });
                stringList.add(sb.toString());
            });
        }
        return stringList;
    }

    public void jsonSetOutValue(Object json, Object value, ParamsMapConfigVo paramsMapConfig) {
        if (Objects.isNull(value)) {
            return;
        }
        try {
            if (FieldTypeEnum.STRING.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
                JSONPath.set(json, paramsMapConfig.getOuterFieldPath(), String.valueOf(value));
            } else if (FieldTypeEnum.INTEGER.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
                JSONPath.set(json, paramsMapConfig.getOuterFieldPath(), new BigDecimal(value.toString()).intValue());
            } else if (FieldTypeEnum.LONG.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
                JSONPath.set(json, paramsMapConfig.getOuterFieldPath(), new BigDecimal(value.toString()).longValue());
            } else if (FieldTypeEnum.DOUBLE.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
                JSONPath.set(json, paramsMapConfig.getOuterFieldPath(), new BigDecimal(value.toString()).doubleValue());
            } else if (FieldTypeEnum.BIG_DECIMAL.getDesc().equalsIgnoreCase(paramsMapConfig.getOuterFieldType())) {
                JSONPath.set(json, paramsMapConfig.getOuterFieldPath(), new BigDecimal(value.toString()));
            } else {
                JSONPath.set(json, paramsMapConfig.getOuterFieldPath(), value);
            }
        } catch (Exception e) {
            log.error("jsonSetOutValue error value:{},paramsMapConfig:{} ", value, JSON.toJSONString(paramsMapConfig));
            throw new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), e.getMessage());
        }

    }
}
