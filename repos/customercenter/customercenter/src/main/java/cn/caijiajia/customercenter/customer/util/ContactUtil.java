package cn.caijiajia.customercenter.customer.util;


import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * 联系人工具类
 *
 * @author weiguangshuai
 * @date 2024/10/28
 */
@Service
public class ContactUtil implements ApplicationContextAware {

    private static CustomerConfigs customerConfigs;

    private static final String NAME_TYPE = "name";

    /**
     * 过滤联系人姓名中的特殊字符
     *
     * @param name 联系人姓名
     * @return 过滤后的姓名
     */
    public static String filterNameEmojiCharacter(String name) {
        Map<String, List<String>> codePointList = customerConfigs.getCodePointList();
        if (StringUtils.isBlank(name)
                || CollectionUtils.isEmpty(codePointList)
                || CollectionUtils.isEmpty(codePointList.get(NAME_TYPE))) {
            return name;
        }
        StringBuilder sb = new StringBuilder();
        for (int index = 0; index < name.length(); index++) {
            if (isNoneEmojiCharacter(name.charAt(index), codePointList.get(NAME_TYPE))) {
                sb.append(name.charAt(index));
            }
        }
        String outInfo = sb.toString();
        if (StringUtils.isNotBlank(outInfo)) {
            return outInfo;
        } else {
            return "未知";
        }
    }

    /**
     * 判断是否为特殊字符和emoji标签
     *
     * @param character 需要判断的字符
     * @param list      特殊字符和emoji列表
     * @return true：非特殊字符，false：是特殊字符
     */
    private static boolean isNoneEmojiCharacter(char character, List<String> list) {
        String toHexString = Integer.toHexString(character);
        int codePoint = Integer.parseInt(toHexString, 16);
        for (String code : list) {
            String[] split = code.split(",");
            if (split.length == 1 && Integer.parseInt(split[0], 16) == codePoint) {
                return true;
            } else if (split.length == 2
                    && (codePoint >= Integer.parseInt(split[0], 16)) && codePoint <= Integer.parseInt(split[1], 16)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        customerConfigs = applicationContext.getBean(CustomerConfigs.class);
    }
}
