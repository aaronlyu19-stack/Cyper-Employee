package cn.caijiajia.paymentengine.util;


import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/08 15:21
 */
public class ConvertUtils {


    public static <S, T> List<T> convert(Collection<S> sources, Converter<S, T> converter) {
        if (sources == null) {
            return null;
        }

        if (sources.isEmpty()) {
            return Lists.newArrayList();
        }

        List<T> result = new ArrayList<>(sources.size());
        for (S s : sources) {
            result.add(converter.convert(s));
        }
        return result;
    }

    public static <S, T> List<T> convertByMapper(Collection<S> sources, Class<T> clazz, ModelMapper modelMapper) {
        if (sources == null) {
            return null;
        }

        if (sources.isEmpty()) {
            return Lists.newArrayList();
        }
        List<T> result = new ArrayList<>(sources.size());
        for (S s : sources) {
            result.add(modelMapper.map(s, clazz));
        }

        return result;
    }

    public static Map<String, Object> convertExtInfo(String extStr) {
        if (StringUtils.isBlank(extStr)) {
            return Maps.newHashMap();
        }
        Map<String, Object> map = Maps.newHashMap();
        JSONObject extend = JSON.parseObject(extStr);
        if (extend == null) {
            extend = new JSONObject();
        }
        extend.forEach(map::put);
        return map;
    }

    /**
     * cardType转换
     * @param cardType
     * @return
     */
    public static CardTypeEnum covertCardType(CardType cardType) {
        return covertCardType(cardType.name());
    }

    public static CardTypeEnum covertCardType(String cardType) {
        switch (cardType) {
            case "CREDIT":
                return CardTypeEnum.CREDIT;
            case "DEBIT":
                return CardTypeEnum.DEBIT;
            default:
                return null;
        }
    }

}
