package cn.caijiajia.lendengine.lendapply.service.threadlocalcache.dto.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 借款审核结果
 *
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BxCallbackResultMsgResp {

    /**
     * 业务流水号，流程串联
     */
    private String bizSerial;

    /**
     * 本次放款业务流水号
     */
    private String lendRecordBizSerial;

    /**
     * 交易结果
     */
    private String status;

    /**
     * 已处理
     */
    private Boolean resolved;
}
