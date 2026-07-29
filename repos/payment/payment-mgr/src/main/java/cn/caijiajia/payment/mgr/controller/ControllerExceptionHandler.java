package cn.caijiajia.payment.mgr.controller;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.resp.base.ResponseData;
import cn.caijiajia.payment.mgr.util.ResponseUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理类
 * 需指定Controller
 *
 * @author: wuqingwu
 * @create: 2025年08月14日10:41:37
 */
// 指定只处理xxx的异常
@ControllerAdvice(assignableTypes = {AccountManageController.class})
@Slf4j
public class ControllerExceptionHandler {

    /**
     * 处理自定义业务异常
     * @param e cjj异常
     * @return 响应对象
     */
    @ExceptionHandler(CjjServerException.class)
    @ResponseBody
    public ResponseData<Void> handleBusinessException(CjjServerException e) {
        // 可以根据异常代码自定义响应码
        return ResponseUtil.fail(e.getCode(),e.getMessage());
    }

    /**
     * 处理未知异常
     * @param e 未知异常
     * @return 响应对象
     */
    @ExceptionHandler(Exception.class)
    @ResponseBody
    public ResponseData<Void> handleSystemException(Exception e) {
        // 记录异常日志
        log.error("未知异常:{}", e.getMessage());
        return ResponseUtil.fail(e.getMessage());
    }
}
