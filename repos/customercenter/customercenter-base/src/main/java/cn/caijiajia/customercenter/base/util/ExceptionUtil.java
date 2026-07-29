package cn.caijiajia.customercenter.base.util;

import cn.caijiajia.customercenter.base.enums.CodeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;

/**
 * 异常处理工具类
 *
 * @author 付晓飞
 * @date 2023/2/21 4:16 下午
 */
@Slf4j
public class ExceptionUtil {

    /**
     * 打印失败原因并抛出异常
     *
     * @param codeEnum 异常code码
     * @throws CjjClientException 根据code码抛出 CjjClientException
     */
    public static void throwVerifyException(CodeEnum codeEnum, Object... datas) throws CjjClientException {
        throwExceptionAndPrintLog(codeEnum, "verify", datas);
    }

    /**
     * 抛出异常并打印日志
     *
     * @param code    异常码
     * @param scene   场景
     * @param objects 需要打印的对象
     */
    public static void throwExceptionAndPrintLog(CodeEnum code, String scene, Object... objects) throws CjjClientException {
        LogUtil.warn(code.getDesc(), scene, objects);
        throw new CjjClientException(code.getCode(), code.getDesc());
    }

    /**
     * 抛出异常并打印日志
     *
     * @param code    异常码
     * @param msg     异常信息
     * @param scene   场景
     * @param objects 需要打印的对象
     */
    public static void throwExceptionAndPrintLog(int code, String msg, String scene, Object... objects) throws CjjClientException {
        LogUtil.warn(msg, scene, objects);
        throw new CjjClientException(code, msg);
    }

    /**
     * 抛出异常
     *
     * @param code 异常码
     */
    public static void throwException(CodeEnum code) {
        throw new CjjClientException(code.getCode(), code.getDesc());
    }

    /**
     * 抛出异常
     *
     * @param code 异常码
     * @param msg  异常信息
     */
    public static void throwException(int code, String msg) {
        throw new CjjClientException(code, msg);
    }
}
