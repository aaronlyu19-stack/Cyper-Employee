package cn.sunline.cls.base.facility.arch.exception;

import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * 分期归档异常
 *
 *
 * @author wangtaotao
 * @date 2021/1/4
 */
public class TermArchException extends CjjClientException {

    public TermArchException(int errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }
}
