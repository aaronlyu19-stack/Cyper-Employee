package cn.sunline.cls.base.service.comm.respcode;

import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.RespInfo;

import java.util.Optional;

/**
 * <pre>
 * 通用接口返回码
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/9
 */
public interface BaseRespCode {

    /**
     * 响应code
     * @return
     */
    String code();

    /**
     * 响应消息
     * @return
     */
    String message();

    /**
     * 抛processException异常
     */
    default void processException() {
        throw new ProcessException(this.code(), this.message());
    }

    /**
     * 抛processException异常
     */
    default ProcessException getProcessException() {
        return new ProcessException(this.code(), this.message());
    }

    /**
     * 抛processException异常
     */
    default ProcessException getProcessException(Object... args) {
        return new ProcessException(this.code(), String.format(this.message(), args));
    }

    /**
     * 设值返回对象
     *
     * @param respInfo
     */
    default void putResp(RespInfo respInfo) {
        Optional.ofNullable(respInfo).ifPresent(resp -> resp.putResp(this.code(), this.message()));
    }

    /**
     * 设值返回对象
     *
     * @param respInfo
     */
    default void putResp(RespInfo respInfo, String message) {
        Optional.ofNullable(respInfo).ifPresent(resp -> resp.putResp(this.code(), message));
    }
}
