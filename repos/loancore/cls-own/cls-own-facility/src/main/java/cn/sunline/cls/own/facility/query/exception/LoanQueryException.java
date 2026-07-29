package cn.sunline.cls.own.facility.query.exception;

import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * 订单异常
 *
 *
 * @author wangtaotao
 * @date 2021/1/4
 */
public class LoanQueryException extends CjjClientException {

    private static final long serialVersionUID = 338227366314353830L;

    public LoanQueryException(int errorCode, String errorMsg) {
        super(errorCode, errorMsg);
    }
}
