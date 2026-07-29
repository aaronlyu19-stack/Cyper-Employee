package cn.caijiajia.channelcore.components.common.validate.item.service;

import cn.caijiajia.channelcore.components.common.param.ParamCheckException;
import cn.caijiajia.channelcore.components.common.validate.item.RangeValidateItem;
import cn.caijiajia.channelcore.components.common.validate.item.ValidateItem;
import cn.caijiajia.channelcore.constants.channelfront.ValidateTypeEnum;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 15:20
 */
@Service
public class RangeValidateService implements IValidateService {

    @Override
    public String getValidateType() {
        return ValidateTypeEnum.RANGE.name();
    }

    @Override
    public void validate(ValidateItem validateItem) {
        RangeValidateItem rangeValidateItem = (RangeValidateItem) validateItem;
        if(Objects.nonNull(rangeValidateItem.getMin())){
            checkPass( new BigDecimal(rangeValidateItem.getMin()).compareTo(new BigDecimal(rangeValidateItem.getFieldValue().toString())) <= 0,
                    rangeValidateItem.getFieldName() + "需要大于" + rangeValidateItem.getMin());
        }

        if(Objects.nonNull(rangeValidateItem.getMax())){
            checkPass( new BigDecimal(rangeValidateItem.getMax()).compareTo(new BigDecimal(rangeValidateItem.getFieldValue().toString())) >= 0,
                    rangeValidateItem.getFieldName() + "需要小于" + rangeValidateItem.getMax());
        }
    }

    @Override
    public ValidateItem convertToValidateItem(String checkValue) {
        if(StringUtils.isNotBlank(checkValue)){
            return JSON.parseObject(checkValue, RangeValidateItem.class);
        }
        return null;
    }

    public void checkPass(boolean checkPass, String message) {
        if (!checkPass) {
            throw new ParamCheckException(message);
        }
    }
}
