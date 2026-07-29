package cn.caijiajia.payment.domain.bo.common.bizflow;

import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * ChannelRouterResultBo
 *
 * @author kancy
 * @date 2020/11/15 12:12
 */
@Data
public class ChannelRouterResultBo {

    public static ChannelRouterResultBo empty(){
        return new ChannelRouterResultBo();
    }
    /**
     * 可用扣款渠道费用
     */
    private Map<String, BigDecimal> channelCostMap = Collections.emptyMap();
    /**
     * 可用扣款渠道列表
     */
    private List<String> channelsList = Collections.emptyList();

    /**
     * 获取验卡、协议签约渠道枚举列表
     * @return
     */
    public List<ThirdPartyChannel> getThirdPartyChannelList(){
        if (channelsList.isEmpty()){
            return Collections.emptyList();
        }
        return channelsList.stream().map(c -> ThirdPartyChannel.valueOf(c)).collect(Collectors.toList());
    }

    /**
     * 获取验卡、协议签约渠道枚举列表
     * @return
     */
    public List<ValidationChannel> getValidationChannelList() {
        if (channelsList.isEmpty()){
            return Collections.emptyList();
        }
        return channelsList.stream().map(c -> ValidationChannel.valueOf(c)).collect(Collectors.toList());
    }

    /**
     * 解析并获取渠道费用信息
     * @param channelCostInfo
     * @return
     */
    public Map<String, BigDecimal> parseAndGetChannelCostMap(String channelCostInfo) {
        Map<String, String> stringStringMap = deserializeToStringMap(channelCostInfo);
        if (stringStringMap.isEmpty()){
            return Collections.emptyMap();
        }


        Map<String,BigDecimal> channelCostMap = null;
        try {
            channelCostMap = new HashMap<>();
            for (Map.Entry<String, String> entry : stringStringMap.entrySet()) {
                if (Objects.nonNull(entry.getValue()) && StringUtils.isNotBlank(entry.getValue())){
                    channelCostMap.put(entry.getKey(), new BigDecimal(String.valueOf(entry.getValue())));
                }
            }
        } catch (Exception e) {
            return Collections.emptyMap();
        }
        return channelCostMap;
    }

    /**
     * 反序列化
     * @param mapToString
     * @return
     */
    private Map<String, String> deserializeToStringMap(String mapToString) {
        if (Objects.isNull(mapToString) || mapToString.isEmpty()){
            return Collections.emptyMap();
        }
        if (Objects.equals(mapToString, "{}")){
            return Collections.emptyMap();
        }
        String mapStr = mapToString.substring(1, mapToString.length() - 1);
        String[] strings = mapStr.split(",");
        Map<String, String> dataMap = new HashMap<>();
        for (String string : strings) {
            String[] split = string.split("=", 2);
            String key = split[0];
            String value = split[1];
            if (org.springframework.util.StringUtils.hasLength(key)){
                dataMap.put(key.trim(), value);
            }
        }
        return dataMap;
    }
}
