package cn.caijiajia.channelcore.components.common.validate.item;

import lombok.Getter;
import lombok.Setter;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 15:19
 */
@Getter
@Setter
public class ValidateItem {
    private Object fieldValue;
    private String fieldName;
    private String fieldType;
}
