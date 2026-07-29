package cn.caijiajia.payment.service.paychannel.lianlianpay.client.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayConfirmInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPaySubmitInnerReq;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.extra.util.SignUtils;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.extra.util.TraderRSAUtils;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Component
public class LlPayChecker {

    @Autowired
    private PayPropertyValidator validator;

    public static void checkSign(String respStr, String publicKey, String sign) {
        JSONObject respJson = JSON.parseObject(respStr);
        boolean signCheck = TraderRSAUtils.checkSign(publicKey, SignUtils.genSignData(respJson), sign);
        if (!signCheck) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.LIANLIAN_SIGN_VERIFY_ERROR, LogPayLoad.of(publicKey, respStr).toString());
        }
    }

    public void instantPayToCorporate(InstantPaySubmitInnerReq req) {
        Preconditions.checkArgument(StringUtils.equals("1", req.getTradeFlag()), "请确认是对公打款");
        Args.notBlank(req.getBankCode(), "银行编码不能为空");
        Args.notBlank(req.getCityCode(), "开户行所在省市编码不能为空");
        Args.notBlank(req.getBranchBankName(), "开户支行名称不能为空");
        validator.validate(req);
    }

    public void instantPayConfirm(InstantPayConfirmInnerReq req) {
        validator.validate(req);
    }

    public void instantPayResult(InstantPayResultInnerReq req) {
        validator.validate(req);
    }
}
