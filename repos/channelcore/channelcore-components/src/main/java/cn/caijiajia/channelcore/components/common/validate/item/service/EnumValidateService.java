package cn.caijiajia.channelcore.components.common.validate.item.service;

import cn.caijiajia.channelcore.components.common.validate.item.EnumValidateItem;
import cn.caijiajia.channelcore.components.common.validate.item.ValidateItem;
import cn.caijiajia.channelcore.constants.channelfront.FieldTypeEnum;
import cn.caijiajia.channelcore.constants.channelfront.ValidateTypeEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.utils.Checker;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 15:20
 */
@Service
public class EnumValidateService implements IValidateService {

    @Override
    public String getValidateType() {
        return ValidateTypeEnum.ENUM.name();
    }

    @Override
    public void validate(ValidateItem validateItem) {
        EnumValidateItem enumValidateItem = (EnumValidateItem) validateItem;
        if (FieldTypeEnum.LIST.name().equalsIgnoreCase(validateItem.getFieldType())) {
            if (Objects.nonNull(enumValidateItem.getFieldValue())) {
                JSONArray jsonArray = JSON.parseArray(JSON.toJSONString(enumValidateItem.getFieldValue()));
                jsonArray.forEach(e ->
                        checkPass(enumValidateItem.getEnums().contains(e), validateItem.getFieldName() + "参数非法！"));
            }
        } else {
            checkPass(enumValidateItem.getEnums().contains(enumValidateItem.getFieldValue()), validateItem.getFieldName() + "参数非法！");
        }
    }

    @Override
    public ValidateItem convertToValidateItem(String checkValue) {
        if(StringUtils.isNotBlank(checkValue)){
            return JSON.parseObject(checkValue,EnumValidateItem.class);
        }
        return null;
    }


    public void checkPass(boolean checkPass, String message) {
        if (!checkPass) {
            Checker.throwSeverException(ChannelBusinessErrorEnum.PARAM_ERROR, message);
        }
    }
}
