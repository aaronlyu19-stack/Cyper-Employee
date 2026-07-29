package cn.caijiajia.user.producer.msg;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * EsignMsg
 *
 * @author huangchengkang
 * @date 2021/8/9 19:25
 */
@Data
public class EsignMsg {
    /**
     * true,false
     */
    private String repair;
    private String borrowerUid;
    private String bizSerial;
    private String templateCode;
    private Map<String,Object> param = new HashMap<>();
}
