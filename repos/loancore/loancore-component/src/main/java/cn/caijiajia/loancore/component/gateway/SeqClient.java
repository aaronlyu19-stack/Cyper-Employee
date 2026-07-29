package cn.caijiajia.loancore.component.gateway;

import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.sequence.client.SequenceClient;
import com.google.common.collect.ImmutableMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2025/5/14 3:34 PM
 */
@Component
public class SeqClient {


    @Autowired
    private SequenceClient sequenceClient;

    /**
     * 获取批量序列号
     *
     * @param key key
     * @return getBatchSeqNum
     */
    public Map<String, Object> getBatchSeqNum(String key) {
        Map<String, Object> batchSeqNum = sequenceClient.getBatchSeqNum(key);
        ExceptionUtils.checkArgument(batchSeqNum != null && batchSeqNum.containsKey("value") && batchSeqNum.containsKey("date"), "获取序列号失败");
        long returnValue = (long) batchSeqNum.get("value");
        return ImmutableMap.of("date", batchSeqNum.get("date"), "value", returnValue);
    }
}
