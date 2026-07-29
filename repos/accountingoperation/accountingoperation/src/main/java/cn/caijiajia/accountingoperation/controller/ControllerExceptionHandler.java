package cn.caijiajia.accountingoperation.controller;

import cn.caijiajia.accountingoperation.common.resp.ares.BaseResp;
import cn.caijiajia.accountingoperation.util.RespAresUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理类
 * 需指定Controller
 *
 * @author: wuqingwu
 * @create: 2025年10月15日19:16:55
 */
// 指定只处理xxx的异常
@ControllerAdvice(assignableTypes = {OfflineRepayReserveAresController.class})
@Slf4j
public class ControllerExceptionHandler {

    /**
     * 处理自定义业务异常
     * @param e cjj异常
     * @return 响应对象
     */
    @ExceptionHandler({CjjServerException.class})
    @ResponseBody
    public BaseResp handleServerException(CjjServerException e) {
        // 可以根据异常代码自定义响应码
        return RespAresUtil.createErrorResp(e.getCode(),e.getMessage());
    }

    /**
     * 处理自定义业务异常
     * @param e cjj异常
     * @return 响应对象
     */
    @ExceptionHandler({CjjClientException.class})
    @ResponseBody
    public BaseResp handleClientException(CjjClientException e) {
        // 可以根据异常代码自定义响应码
        return RespAresUtil.createErrorResp(e.getCode(),e.getMessage());
    }

    /**
     * 处理未知异常
     * @param e 未知异常
     * @return 响应对象
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public BaseResp handleSystemException(Exception e) {
        // 记录异常日志
        log.error("未知异常:", e);
        return RespAresUtil.createErrorResp(e.getMessage());
    }
}
