package cn.caijiajia.payment.service.paychannel.yqb.service.iaps.util;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbSignApplyResp;
import cn.caijiajia.payment.service.paychannel.yqb.constant.BizCode;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019-01-14
 */
public class IapsUtils {

    private IapsUtils() {
    }

    public static void fixSignApplyResp(YqbSignApplyResp resp) {
        if (resp == null) {
            return;
        }
        if (BizCode.RESP_CODE_SUCCESS.equals(resp.getRespCode())) {
            if ("1".equals(resp.getNeedSendSMS())) {
                resp.setSendVcode(true);
            } else if ("0".equals(resp.getNeedSendSMS())) {
                resp.setSendVcode(false);
            }
        } else if (BizCode.RESP_CODE_CARD_BINDED.equals(resp.getRespCode())) {
            resp.setSendVcode(false);
            if (StringUtils.isBlank(resp.getBankId())) {
                throw new CjjServerException(500, "未正确返回BankId " + JSON.toJSONString(resp));
            }
        }
    }

}
