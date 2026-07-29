package cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.exception;

import cn.caijiajia.framework.exceptions.CjjException;
import com.alibaba.fastjson.JSON;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
public class KqRespErrorException extends CjjException {

    @Getter
    private final KqRespErrorMsg kqRespErrorMsg;

    public KqRespErrorException(int code, String message, KqRespErrorMsg kqRespErrorMsg) {
        super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, JSON.toJSONString(kqRespErrorMsg));
        this.kqRespErrorMsg = kqRespErrorMsg;
    }
}
