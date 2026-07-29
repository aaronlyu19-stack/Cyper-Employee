package cn.caijiajia.hbloandeal.service.thirdpay;

import cn.caijiajia.hbloandeal.common.req.PrePayReq;

import java.util.Map;

/**
 * Created by qmac on 17/4/9.
 */
public interface IThirdPayService {

    String PARAM_KEY_PRINCIPAL = "principal";

    String PARAM_KEY_PASS_BACK_PARAM = "passBackParams";

    String PARAM_KEY_BODY = "body";

    String PARAM_CLIENT_IP  = "clientIp";

    String PARAM_BIZ_CODE = "bizCode";

    String PARAM_ORDER_DETAIL = "orderDetail";

    String TRANS_DETAIL = "transDetail";

    String PARAM_PACK = "pack";

    Map<String, Object> getPayParam(PrePayReq prePayReq);

}
