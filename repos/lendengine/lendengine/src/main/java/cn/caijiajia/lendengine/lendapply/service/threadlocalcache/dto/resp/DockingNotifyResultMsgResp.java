package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * 借款审核结果
 *
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DockingNotifyResultMsgResp {

    /**
     * 业务流水号，流程串联
     */
    private String bizSerial;

    /**
     * 本次放款业务流水号
     */
    private String lendRecordBizSerial;

    /**
     * 接收到的消息数据
     */
    private Map<String, Object> receivedMsg;

    /**
     * 已处理
     */
    private Boolean resolved;
}
