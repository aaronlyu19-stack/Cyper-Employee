package cn.caijiajia.hbloandeal.bo.configs;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

@Data
@Log4j2
@EqualsAndHashCode(callSuper = true)
public class SimpleUidGrayConfig extends BaseGrayConfig {

    /**
     * 判断用户是否属于灰度发布范围
     * 该方法用于根据用户标识和灰度发布配置，判断用户是否满足灰度发布的条件
     *
     * @param key 灰度发布的键，用于从灰度发布映射中获取灰度发布配置
     * @param uid 用户标识，用于判断用户是否属于灰度发布范围
     * @return 如果用户属于灰度发布范围，则返回true；否则返回false
     */
    public boolean isGray(String key, String uid) {
        try {
            // 从灰度发布映射中获取指定键的灰度发布配置
            SimpleGray context = grayMap.get(key);
            // 如果灰度发布配置为空或用户标识为空，则用户不属于灰度发布范围
            if (null == context || StringUtils.isBlank(uid)) {
                return false;
            }
            // 全量
            if (context.isFullDose()){
                return true;
            }
            // 如果灰度开关关闭，则用户不走灰度
            if (! context.isSwitchGray()) {
                return false;
            }
            // 如果配置了用户标识前缀匹配，则判断用户标识是否以配置的前缀之一开始
            if (StringUtils.isNotEmpty(context.getStartWithIn())) {
                return StringUtils.startsWithAny(uid, context.getStartWithIn().split(","));
            }
            // 如果配置了用户标识精确匹配，则判断用户标识是否在配置的标识列表中
            if (StringUtils.isNotEmpty(context.getWithIn())) {
                return Arrays.asList(context.getWithIn().split(",")).contains(uid);
            }
        } catch (Exception e) {
            log.warn("uid gray config error: key-{},uid-{}", key, uid);
        }
        return false;
    }
}
