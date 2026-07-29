package cn.caijiajia.repayfront.middleware.sequence.service;

import cn.caijiajia.repayfront.middleware.sequence.constants.SeqNumCode;
import cn.caijiajia.sequence.client.SequenceClient;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Service
public class RepaySequenceNumService {

    @Autowired
    private SequenceClient sequenceClient;

    public ImmutablePair<String, String> batchSeqNum(SeqNumCode seqNumCode) {
        Map<String, Object> map = sequenceClient.getBatchSeqNum(seqNumCode.getKey());
        String date = map.get("date").toString();
        String value = map.get("value").toString();
        return ImmutablePair.of(date, value);
    }
}
