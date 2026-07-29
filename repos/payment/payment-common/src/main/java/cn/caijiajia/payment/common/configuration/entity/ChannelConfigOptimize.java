package cn.caijiajia.payment.common.configuration.entity;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-06-24
 */
@Slf4j
@Data
public class ChannelConfigOptimize {

    private Boolean enabled;
    private Boolean uidBlockDisabled;
    private Boolean cacheDisabled;
    private List<String> uidStartWithEnabledList;
    private Boolean bizCodeBlockDisabled;
    private List<String> bizCodeEnabledList;

    public boolean enabled(String bizCode, String uid) {
        if (BooleanUtils.isNotTrue(enabled)) {
            return false;
        }
        if (BooleanUtils.isNotTrue(uidBlockDisabled)) {
            if (uidStartWithEnabledList == null) {
                return false;
            }
            if (!StringUtils.isBlank(uid) && !uidStartWith(uid)) {
                return false;
            }
        }
        if (BooleanUtils.isNotTrue(bizCodeBlockDisabled)) {
            if (bizCodeEnabledList == null) {
                return false;
            }
            if (!StringUtils.isBlank(bizCode) && !bizCodeEnabledList.contains(bizCode)) {
                return false;
            }
        }
        return true;
    }

    private boolean uidStartWith(String uid) {
        for (String start : uidStartWithEnabledList) {
            if (uid.startsWith(start)) {
                return true;
            }
        }
        return false;
    }
}
