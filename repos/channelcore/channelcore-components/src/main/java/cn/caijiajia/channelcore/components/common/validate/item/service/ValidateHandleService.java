package cn.caijiajia.channelcore.components.common.validate.item.service;

import cn.caijiajia.channelcore.components.common.ServiceFetchCommon;
import cn.caijiajia.channelcore.components.common.validate.item.ValidateItem;
import cn.caijiajia.channelcore.components.domain.ParamsMapConfigVo;
import cn.caijiajia.channelcore.constants.channelfront.ValidateTypeEnum;
import com.alibaba.fastjson.JSONPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;

/**
 * @author wuxiaoxing
 * @date 2023/4/20 14:53
 */
@Service
public class ValidateHandleService {

    @Autowired
    private ServiceFetchCommon serviceFetchCommon;

    public void checkParam(String requestBody, ParamsMapConfigVo paramsMapConfig) {
        Map<String, ValidateItem> validateItemMap = paramsMapConfig.getValidateItemMap();
        if (Objects.isNull(validateItemMap)) {
            return;
        }
        Object fieldValue = JSONPath.read(requestBody, paramsMapConfig.getOuterFieldPath());
        for (Map.Entry<String, ValidateItem> entry : validateItemMap.entrySet()) {
            final String key = entry.getKey();
            ValidateTypeEnum checkType = ValidateTypeEnum.valueOf(key);
            IValidateService validateService = serviceFetchCommon.fetchValidateService(checkType.name());
            ValidateItem validateItem = validateItemMap.get(key);
            validateItem.setFieldValue(fieldValue);
            validateItem.setFieldName(paramsMapConfig.getFieldName());
            validateItem.setFieldType(paramsMapConfig.getOuterFieldType());
            validateService.validate(validateItem);
        }
    }

}
