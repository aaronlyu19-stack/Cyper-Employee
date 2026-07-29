package cn.caijiajia.channelcore.service.dict;

import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.dict.starter.annotations.Dict;
import cn.caijiajia.dict.starter.entity.DictItem;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;

/**
 * API回调可忽略的异常配置
 */
@Slf4j
@Service
public class ApiDictService {

    @Dict(code = CommonConsts.API_NOTIFY_IGNORE_ERROR, level = 1)
    private LinkedHashMap<String, DictItem> apiNotifyIgnoreErrorMap;

    /**
     * API回调可忽略的异常配置
     *
     * @param channel
     * @return
     */
    public boolean notifyErrorIgnore(String channel, String error) {
        if (StringUtils.isAnyBlank(channel, error)) {
            return false;
        }
        String dictItemCode = CommonConsts.API_NOTIFY_IGNORE_ERROR + "_" + channel;
        if (MapUtils.isNotEmpty(apiNotifyIgnoreErrorMap)) {
            return apiNotifyIgnoreErrorMap.values().stream()
                    .filter(dictItem -> dictItem.getParentItemCode().equals(dictItemCode))
                    .anyMatch(item -> item.getDictItemName().equals(error));
        }
        return false;
    }


}
