package cn.caijiajia.payment.bo;

import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.TransLog;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Created by chencheng on 2017/8/4.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPayQueryBo {
    private TransResult transResult;
    private TransLog transLog;
    private PaymentTrans paymentTrans;
    private Boolean isShare;
    private Map<String, String> requestMap;
    private Map<String,Object> response;
}
