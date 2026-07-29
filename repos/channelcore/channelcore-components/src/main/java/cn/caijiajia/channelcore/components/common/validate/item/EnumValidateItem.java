package cn.caijiajia.channelcore.components.common.validate.item;

import com.alibaba.fastjson.JSONArray;
import lombok.Getter;
import lombok.Setter;

/**
 * @author wuxiaoxing
 * @date 2023/4/24 15:38
 */
@Getter
@Setter
public class EnumValidateItem extends ValidateItem {
   private JSONArray enums;
}
