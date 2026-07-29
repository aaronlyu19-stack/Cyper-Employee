package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto;

import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowKeyEnum;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorEntranceKey;
import lombok.Getter;
import lombok.Setter;

/**
 * @author limingliang
 */
@Getter
@Setter
public class EntranceExceptionTraceDto {

    private LeLogMonitorEntranceKey entranceKey;

    private BizFlowKeyEnum bizFlowKey;

    private String bizFlowBizSerial;

    private Object errorCode;

    private String errorMsg;

    public static EntranceExceptionTraceDto of(LeLogMonitorEntranceKey entranceKey) {
        return of(entranceKey, null, null, null);
    }

    public static EntranceExceptionTraceDto of(LeLogMonitorEntranceKey entranceKey, BizFlowKeyEnum bizFlowKey, Object errorCode, String errorMsg) {
        EntranceExceptionTraceDto dto = new EntranceExceptionTraceDto();
        dto.setEntranceKey(entranceKey);
        dto.setBizFlowKey(bizFlowKey);
        dto.setErrorCode(errorCode);
        dto.setErrorMsg(errorMsg);
        return dto;
    }
}
