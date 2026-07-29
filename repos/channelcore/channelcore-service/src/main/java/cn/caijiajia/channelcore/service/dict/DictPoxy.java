package cn.caijiajia.channelcore.service.dict;

import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.dict.starter.DictClient;
import cn.caijiajia.dict.starter.annotations.Dict;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.dict.starter.listeners.DictChangeEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.text.MessageFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 请求数据字典代理类
 * @author: xiajiyun
 * @createDate: 2023-02-21 10:52 上午
 */
@Service
@Slf4j
public class DictPoxy {

    @Dict(code = CommonConsts.CHANNELCORE_API_ERROR_MSG)
    private LinkedHashMap<String, DictItem> dictItemLinkedHashMap;

    @Autowired
    private DictClient dictClient;

    /**
     * 对指定key的字典变更进行监听
     *
     * @param event
     */
    @EventListener(condition = "#event.key == 'CHANNELCORE_API_ERROR_MSG'")
    public void onDictChanges(DictChangeEvent event) {
        // 重新查询
        LinkedHashMap<String, DictItem> dictItemByCodeLevel = dictClient.getDictItemByCodeLevel(CommonConsts.CHANNELCORE_API_ERROR_MSG, 0);
        dictItemLinkedHashMap = new LinkedHashMap<>();
        dictItemLinkedHashMap.putAll(dictItemByCodeLevel);
    }

    /**
     * 获取字典信息
     * 如果传了三级字典code，才去拿三级字典，否则只拿2级字典
     *
     * @param code     二级字典code
     * @param itemCode 三级字典code
     * @return
     */
    private String getDictMsg(String code, String itemCode) {
        log.info("获取字典，code = {}, itemCode = {}", code, itemCode);
        DictItem dictItem = dictItemLinkedHashMap.get(code);
        if (Objects.isNull(dictItem)) {
            log.warn("未找到二级字典，请检查配置");
            return CommonConsts.EMPTY;
        }
        // 三级
        if (StringUtils.isNotBlank(itemCode)) {
            // 因配置项不能重复，做拼接成唯一
            itemCode = String.format("%s_%s", code, itemCode);
            List<DictItem> children = dictItem.getChildren();
            if (CollectionUtils.isEmpty(children)) {
                log.warn("二级字典code = {}, 未配置三级字典code，请检查配置", code);
                return CommonConsts.EMPTY;
            }
            Map<String, String> collect = children.stream().collect(Collectors.toMap(DictItem::getDictItemCode, DictItem::getDictItemName,
                    (oldData, newDate) -> newDate));
            String dictMsg = collect.get(itemCode);
            // 未找到指定三级code，取三级code的default
            return StringUtils.isBlank(dictMsg) ? collect.get(code + CommonConsts.API_DICT_DEFAULT_CODE) : dictMsg;
        }
        return dictItem.getDictItemName();
    }

    /**
     * 获取字典话术，会主动抛出异常
     * 字典配置的话术中，支持占位符
     *
     * @param code        二级字典code
     * @param itemCode    三级字典code
     * @param defaultCode 必传，当未查询到数据字典话术，使用的兜底话术
     * @param arguments   替换字典中的占位符，占位符例子：{0}  {1} {2}
     */
    public void getDictErrorMsgThrow(String code, String itemCode, ChannelBusinessErrorEnum defaultCode, Object... arguments) {
        String dictErrorMsg = getDictErrorMsg(code, itemCode, defaultCode);
        if (StringUtils.isNotBlank(dictErrorMsg) && Objects.nonNull(arguments)) {
            dictErrorMsg = MessageFormat.format(dictErrorMsg, arguments);
        }
        throw new ServiceException(defaultCode.getCode(), dictErrorMsg);
    }


    /**
     * 获取字典话术
     *
     * @param code        二级字典code
     * @param itemCode    三级字典code
     * @param defaultCode 必传，当未查询到数据字典话术，使用的默认话术
     * @return
     */
    public String getDictErrorMsg(String code, String itemCode, ChannelBusinessErrorEnum defaultCode) {
        if (StringUtils.isBlank(itemCode)) {
            // 读取字典中的默认code
            itemCode = code + CommonConsts.API_DICT_DEFAULT_CODE;
            log.info("拿兜底话术");
        }
        String dictMsg = getDictMsg(code, itemCode);
        if (StringUtils.isBlank(dictMsg)) {
            return defaultCode.getMsg();
        }
        return dictMsg;
    }


}
