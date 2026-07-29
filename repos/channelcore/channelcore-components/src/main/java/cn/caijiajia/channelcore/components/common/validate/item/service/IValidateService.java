package cn.caijiajia.channelcore.components.common.validate.item.service;

import cn.caijiajia.channelcore.components.common.validate.item.ValidateItem;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 15:16
 */
public interface IValidateService {
    String getValidateType();

    void validate(ValidateItem validateItem);

    ValidateItem convertToValidateItem(String checkValue);
}
