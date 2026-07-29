package cn.caijiajia.accountingoperation.util;

import cn.caijiajia.accountingoperation.common.bo.CommonGraySwitchConfigBo;
import cn.hutool.core.collection.CollUtil;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.Objects;

/**
 * @Author: Xia Yu
 * @Description: 通用灰度配置工具类
 * @Date:Create: in 2024/4/1 16:06
 */
public class CommonGrayUtil {
    public static boolean inGray(CommonGraySwitchConfigBo commonGraySwitchConfigBo, String uid) {
        if (Objects.isNull(commonGraySwitchConfigBo))
            return false;
        List<String> uidList = commonGraySwitchConfigBo.getGrayUidPrefixList();
        switch (commonGraySwitchConfigBo.getCommonGrayFlag()) {
            case TRUE:
                return true;
            case FALSE:
                return false;
            case GRAY:
                return uidGrayFlag(uid, uidList);
        }
        return true;
    }


    /**
     * uid灰度逻辑
     * @param uid
     * @param grayUids
     * @return
     */
    public static boolean uidGrayFlag(String uid, List<String> grayUids) {
        if (StringUtils.isBlank(uid) || CollUtil.isEmpty(grayUids))
            return false;
        for (String preUid : grayUids) {
            if(uid.startsWith(preUid)) {
                return true;
            }
        }
        return false;
    }

}
