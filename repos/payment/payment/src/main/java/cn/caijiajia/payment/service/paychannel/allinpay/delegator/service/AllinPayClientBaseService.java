package cn.caijiajia.payment.service.paychannel.allinpay.delegator.service;

import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.allinpay.service.AllinpayService;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/11/22
 */
@Service
public class AllinPayClientBaseService {

    @Autowired
    private AllinpayService allinpayService;

    public Map<String, Object> safetyCallAllinPay(AllinpayRequestBo allinpayRequestBo) {
        Map<String, Object> rawResp;
        try {
            rawResp = allinpayService.callAllinpay(allinpayRequestBo);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new CjjServerException(e);
        }
        return rawResp;
    }
}
