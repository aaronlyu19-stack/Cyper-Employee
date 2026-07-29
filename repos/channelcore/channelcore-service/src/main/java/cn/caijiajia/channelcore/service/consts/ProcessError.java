package cn.caijiajia.channelcore.service.consts;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * <pre>
 * 业务流执行过程产生的异常
 * </pre>
 *
 * @author wangtaotao
 * @date 2020/12/10
 */
@Getter
@AllArgsConstructor
public enum ProcessError {

    /**
     * 系统异常
     */
    SYSTEM_ERROR(5000, "deduct system error"),
    /**
     * 业务流入参错误
     */
    PARAM_ERROR(5001, "biz flow param error"),
    /**
     * 调用外部系统异常
     */
    CALL_EXTERNAL_SYSTEM_ERROR(5002, "deduct call external system error"),
    ;

    private Integer errorCode;

    private String errorMsg;

    public static ProcessError valueFrom(Integer errorCode) {
        return Arrays.stream(ProcessError.values())
                .filter(processError -> processError.getErrorCode().equals(errorCode))
                .findFirst()
                .orElse(SYSTEM_ERROR);
    }

    public static ProcessError valueFrom(String name) {
        return Arrays.stream(ProcessError.values())
                .filter(processError -> processError.name().equals(name))
                .findFirst()
                .orElse(SYSTEM_ERROR);
    }
}
