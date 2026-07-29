package cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.service;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.LeLogMonitor;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.constants.LeLogMonitorEntranceKey;
import cn.caijiajia.lendengine.lendapply.service.middleware.logmonitor.dto.EntranceExceptionTraceDto;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Supplier;

/**
 * @author limingliang
 */
@Slf4j
public class EntranceExceptionTraceService {

    private EntranceExceptionTraceService() {
    }

    public static void trace(EntranceExceptionTraceDto traceDto, Runnable runnable) {
        try {
            runnable.run();
        } catch (CjjException e) {
            logMonitor(traceDto, e);
            throw e;
        } catch (Exception e) {
            logMonitor(traceDto, e);
            throw e;
        }
    }

    public static <T> T trace(EntranceExceptionTraceDto traceDto, Supplier<T> supplier) {
        try {
            return supplier.get();
        } catch (CjjException e) {
            LELog.warn(log, e, () -> String.format("业务执行时发生指定异常「%s」", traceDto.getEntranceKey().getCaption()));
            logMonitor(traceDto, e);
            throw e;
        } catch (Exception e) {
            LELog.warn(log, e, () -> String.format("业务执行时发生指定异常「%s」", traceDto.getEntranceKey().getCaption()));
            logMonitor(traceDto, e);
            throw e;
        }
    }

    public static <T> T traceForEntranceNotSupport(Supplier<T> supplier) {
        EntranceExceptionTraceDto traceDto = EntranceExceptionTraceDto.of(LeLogMonitorEntranceKey.LEND_APPLY_COMMIT_BIZ_FLOW_NOT_SUPPORT);
        return trace(traceDto, supplier);
    }

    public static void logMonitor(EntranceExceptionTraceDto dto, Exception e) {
        dto.setErrorCode(ErrorRspCode.COMMON_ERROR_CODE.getCode());
        dto.setErrorMsg(e.getMessage());
        LeLogMonitor.entranceException(dto);
    }

    public static void logMonitor(EntranceExceptionTraceDto dto, CjjException e) {
        dto.setErrorCode(e.getCode());
        dto.setErrorMsg(e.getMessage());
        LeLogMonitor.entranceException(dto);
    }
}
