package cn.caijiajia.channelcore.components.common.validate.item;

import lombok.Getter;
import lombok.Setter;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 15:38
 */
@Getter
@Setter
public class RangeValidateItem  extends ValidateItem {
    private String min;
    private String max;
}
