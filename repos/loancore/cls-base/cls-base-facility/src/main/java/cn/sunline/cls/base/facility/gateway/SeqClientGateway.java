package cn.sunline.cls.base.facility.gateway;

import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.sequence.client.SequenceClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Slf4j
public class SeqClientGateway {
    @Autowired
    private SequenceClient sequenceClient;

    /**
     * 返回日期和序列最好使用返回的日期
     * @param key
     * @return
     */
    public SeqData getSeqData(String key){
        Map<String, Object> batchSeqNum = sequenceClient.getBatchSeqNum(key);
        ExceptionUtils.checkArgument(batchSeqNum != null && batchSeqNum.containsKey("value") && batchSeqNum.containsKey("date"), "获取序列号失败");
        long returnValue = Long.parseLong(batchSeqNum.get("value").toString());
        return new SeqData(batchSeqNum.get("date").toString(), returnValue);
    }
}
