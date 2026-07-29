package cn.caijiajia.channelcoreapi.util;

import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.config.SeqGenerateRule;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.SequenceKeyEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * 序列号生成工具类
 *
 * @author liuchenglong
 * @date 2025-10-10 10:27
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SequenceUtil {

    private final SequenceClient sequenceClient;
    private final ChannelApiConfigs channelApiConfigs;

    private static final String DATA_KEY = "date";
    private static final String SERIAL_KEY = "value";

    /**
     * 获取序列号
     *
     * @param channel         渠道
     * @param sequenceKeyEnum 序列号key
     * @return 序列号
     */
    public String getSeqNo(String channel, SequenceKeyEnum sequenceKeyEnum) {
        if (StringUtils.isBlank(channel) || sequenceKeyEnum == null) {
            log.warn("序列号生成入参为空");
            throw new ApiBizException(ResponseEnum.SYS_ERROR, "序列号生成入参为空");
        }

        Map<String, Map<String, SeqGenerateRule>> channelSeqGenerateRule = channelApiConfigs.getChannelSeqGenerateRule();
        if (MapUtils.isEmpty(channelSeqGenerateRule) || !channelSeqGenerateRule.containsKey(channel)) {
            log.info("渠道序列号配置为空，channel:{}", channel);
            return null;
        }

        String sequenceKey = sequenceKeyEnum.name();
        SeqGenerateRule seqGenerateRule = Optional.ofNullable(channelSeqGenerateRule.get(channel)).map(it -> it.get(sequenceKey)).orElse(null);
        if (seqGenerateRule == null) {
            log.info("渠道对应场景序列号配置为空，channel:{}, sequenceKey:{}", channel, sequenceKey);
            return null;
        }

        JSONObject sequence;
        try {
            sequence = new JSONObject(sequenceClient.getBatchSeqNum(sequenceKey));
        } catch (Exception e) {
            log.warn("获取序列号异常，channel:{}, sequenceKey:{}", channel, sequenceKey);
            throw new ApiBizException(ResponseEnum.SYS_ERROR, "获取序列号异常");
        }

        String dateStr = new DateTime(sequence.getDate(DATA_KEY)).toString(seqGenerateRule.getDateStyle());
        Integer value = sequence.getInteger(SERIAL_KEY);

        int suffixLength = seqGenerateRule.getLength() - seqGenerateRule.getPrefix().length() - seqGenerateRule.getDateStyle().length();
        if (suffixLength <= 0) {
            log.warn("{}的{}序列号规则配置有误", channel, sequenceKey);
            throw new ApiBizException(ResponseEnum.SYS_ERROR, "序列号规则配置有误");
        }

        String seqFormat = seqGenerateRule.getPrefix() + "%s%0" + suffixLength + "d";
        return String.format(seqFormat, dateStr, value);
    }
}
