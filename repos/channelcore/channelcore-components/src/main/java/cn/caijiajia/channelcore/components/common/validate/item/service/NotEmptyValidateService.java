package cn.caijiajia.channelcore.components.common.validate.item.service;

import cn.caijiajia.channelcore.components.common.param.ParamCheckException;
import cn.caijiajia.channelcore.components.common.validate.item.ValidateItem;
import cn.caijiajia.channelcore.constants.channelfront.ValidateTypeEnum;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 15:20
 */
@Service
public class NotEmptyValidateService implements IValidateService {

    @Override
    public String getValidateType() {
        return ValidateTypeEnum.NOT_EMPTY.name();
    }

    @Override
    public void validate(ValidateItem validateItem) {
        if (Objects.isNull(validateItem.getFieldValue())) {
            throw new ParamCheckException(validateItem.getFieldName() + "必填！");
        }
        if (StringUtils.isBlank(validateItem.getFieldValue().toString())) {
            throw new ParamCheckException(validateItem.getFieldName() + "必填！");
        }
    }

    @Override
    public ValidateItem convertToValidateItem(String checkValue) {
        if(StringUtils.isNotBlank(checkValue)){
            return JSON.parseObject(checkValue, ValidateItem.class);
        }
        return null;
    }
}
