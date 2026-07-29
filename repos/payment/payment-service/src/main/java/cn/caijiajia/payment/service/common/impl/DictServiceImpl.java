package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.payment.common.constant.DictCodeEnum;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.service.common.IDictService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @version 1.0.0
 * @date 2021/11/4
 */
@Service
@Slf4j
public class DictServiceImpl implements IDictService {

    @Autowired
    private DictClient dictClient;

    private static final String UNDERSCORE_SEPARATOR = "_";
    private static final String DICT_ITEM_CODE_GET_ERROR = "getDictItemName from dict error,dictCode:{},code:{}";

    @Override
    public Integer getHbCode(String dictCode, String code) {
        DictItem dictItem;
        try {
            dictItem = dictClient.getDictItem(dictCode, code);
            if (dictItem != null && StringUtils.isNotBlank(dictItem.getDictCode())) {
                return NumberUtils.toInt(dictItem.getDictItemName());
            }
        } catch (Exception e) {
            log.warn(DICT_ITEM_CODE_GET_ERROR,dictCode,code,e);
        }

        return NumberUtils.toInt(BizResponseCodeEnum.UNKNOWN_RESULT.getCode());
    }

    @Override
    public Integer getHbCode(DictCodeEnum dictCodeEnum, String code) {
        if(dictCodeEnum == null){
            return NumberUtils.toInt(BizResponseCodeEnum.UNKNOWN_RESULT.getCode());
        }
        return getHbCode(dictCodeEnum.getDictKey(),String.join(UNDERSCORE_SEPARATOR,dictCodeEnum.getSubBizType(),code));
    }
}
