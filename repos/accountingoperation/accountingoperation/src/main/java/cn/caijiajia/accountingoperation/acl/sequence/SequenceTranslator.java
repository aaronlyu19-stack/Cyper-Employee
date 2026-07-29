package cn.caijiajia.accountingoperation.acl.sequence;

import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import org.joda.time.LocalDate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * @author wuyichao
 */
@Service
public class SequenceTranslator {

    @Autowired
    private SequenceClient sequenceClient;

    public String generateSequence(String prefix) {
        JSONObject jsonObject = new JSONObject(sequenceClient.getBatchSeqNum("accountingops"));
        Date date = jsonObject.getDate("date");
        Integer value = jsonObject.getInteger("value");
        return prefix + LocalDate.fromDateFields(date).toString("yyyyMMdd") + String.format("%07d", value);
    }


}
