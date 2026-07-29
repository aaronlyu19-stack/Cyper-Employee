package cn.caijiajia.payment.service.obtaindata.impl;

import cn.caijiajia.payment.common.configuration.entity.ObtainDateExpressionBo;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.FetchEnum;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.obtaindata.IObtainDataService;
import cn.caijiajia.payment.service.obtaindata.SpringHelper;
import cn.caijiajia.payment.util.ObtaionNullDataException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableListMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimaps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.BeansException;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.beans.PropertyAccessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.spel.SpelEvaluationException;
import org.springframework.expression.spel.SpelMessage;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 体系取数Service
 **/
@Slf4j
@Service
public class ObtainDataFlowService implements IObtainDataService {
    private static final String AGGREGATE_PREFIX = "data";

    @Autowired
    private Configs configs;
    @Autowired
    private SpringHelper springHelper;

    /**
     * 体系化取数
     *
     * @param payChannel
     * @param bizTypeEnumV2
     * @param processObject
     * @return
     */
    @Override
    public JSONObject obtainDate(String payChannel, BizTypeEnumV2 bizTypeEnumV2, Object processObject) {
        List<ObtainDateExpressionBo> obtainDateExpressionBos = configs.getObtainDataBySelfConfig().get(payChannel + "/" + bizTypeEnumV2.getObtainDataTemp());
        if (CollectionUtils.isEmpty(obtainDateExpressionBos)) {
            return null;
        }
        ImmutableListMultimap<FetchEnum, ObtainDateExpressionBo> index = Multimaps.index(obtainDateExpressionBos, ObtainDateExpressionBo::getFetchEnum);
        JSONObject data = new JSONObject();
        BeanWrapperImpl beanWrapper = new BeanWrapperImpl();
        AggregateObject aggregate = getAggregate(processObject);
        String prefix = "";
        if (aggregate != null) {
            beanWrapper.setBeanInstance(aggregate);
            prefix = AGGREGATE_PREFIX;
        } else {
            beanWrapper.setBeanInstance(processObject);
        }
        String finalPrefix = prefix;
        index.keySet().forEach(fetchEnum -> {
            switch (fetchEnum) {
                case SELF:
                    obtainSelf(beanWrapper, index.get(fetchEnum), data, finalPrefix);
                    break;
                case SPEL:
                    obtainEl(index.get(fetchEnum), data, processObject);
                    break;
                case CONSTANT:
                    obtainConstant(index.get(fetchEnum), data);
                    break;
                default:
            }
        });
        return data;
    }

    private void obtainConstant(ImmutableList<ObtainDateExpressionBo> obtainDateExpressionBos, JSONObject data) {
        obtainDateExpressionBos.forEach(bo -> {
            data.put(bo.getOutputKey(), bo.getInputKey());
        });
    }


    private void obtainSelf(BeanWrapperImpl beanWrapper, List<ObtainDateExpressionBo> obtainDateExpressionBos, JSONObject data, String prefix) {
        obtainDateExpressionBos.forEach(source -> {
            try {
                data.put(source.getOutputKey(), beanWrapper.getPropertyValue(prefix + source.getInputKey()));
            } catch (BeansException e) {
                if (Boolean.TRUE.equals(source.getExist()) && e instanceof InvalidPropertyException || e instanceof PropertyAccessException) {
                    throw new ObtaionNullDataException("无法获取对应属性 可能某个参数为null 参数=" + source.getInputKey() + "实例对象的类型为=" + beanWrapper.getWrappedInstance().getClass().getSimpleName(), e, source.getInputKey());
                } else {
                    throw new IllegalStateException("无法获取对应属性 可能某个参数为null 参数=" + source.getInputKey() + "实例对象的类型为=" + beanWrapper.getWrappedInstance().getClass().getSimpleName(), e);
                }
            }
        });
    }

    private void obtainEl(List<ObtainDateExpressionBo> obtainDateExpressionBos, JSONObject data, Object processObject) {
        obtainDateExpressionBos.forEach(source -> {
            try {
                data.put(source.getOutputKey(), springHelper.request(source.getInputKey(), processObject));
            } catch (SpelEvaluationException e) {
                if (Boolean.TRUE.equals(source.getExist()) && SpelMessage.METHOD_CALL_ON_NULL_OBJECT_NOT_ALLOWED.equals(e.getMessageCode())) {
                    throw new ObtaionNullDataException("无法获取对应属性 可能某个参数为null 参数=" + source.getInputKey(), e, source.getOutputKey());
                }
            }

        });
    }

    private Map<String, Object> obtainParams(BeanWrapperImpl beanWrapper, List<ObtainDateExpressionBo> list, String prefix) {
        Map<String, Object> initParams = Maps.newHashMap();
        list.forEach(source -> {
            if (source.isEl()) {
                initParams.put(source.getOutputKey(), springHelper.request(source.getInputKey(), beanWrapper.getWrappedInstance()));
            } else {
                try {
                    initParams.put(source.getOutputKey(), beanWrapper.getPropertyValue(prefix + source.getInputKey()));
                } catch (InvalidPropertyException e) {
                    throw new IllegalArgumentException("参数错误 类=" + actualClass(beanWrapper).getSimpleName() + "非法参数=" + source.getInputKey(), e);
                }

            }
        });
        return initParams;
    }

    public AggregateObject getAggregate(Object processObject) {
        Class<?> resolvedType = processObject.getClass();
        if (Collection.class.isAssignableFrom(resolvedType) || resolvedType.isArray()) {
            return AggregateObject.builder().data(processObject).build();
        }
        return null;
    }

    private Class<?> actualClass(BeanWrapperImpl beanWrapper) {
        Object wrappedInstance = beanWrapper.getWrappedInstance();
        if (wrappedInstance instanceof AggregateObject) {
            return ((AggregateObject) wrappedInstance).getData().getClass();
        } else {
            return wrappedInstance.getClass();
        }
    }

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AggregateObject {
        private Object data;
    }
}
