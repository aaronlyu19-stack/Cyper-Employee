package cn.caijiajia.channelcore.integration.http.feign.sequence;

import cn.caijiajia.sequence.client.SequenceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * <pre>
 * 调用sequence应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/9
 */
@Slf4j
@Component("apiSequenceDelegator")
public class SequenceDelegator {

    @Autowired
    private SequenceClient sequenceClient;

    /**
     * 获取批量序列号
     *
     * @param key 序列号key
     * @return Map<String, Object>
     */
    public Map<String, Object> getBatchSeqNum(String key) {
        return sequenceClient.getBatchSeqNum(key);
    }
}
