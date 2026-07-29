package cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooCardVerifyInnerResp;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp.BaoFooCardVerifyInnerRespContent;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooCardVerifyResp;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
public class BaoFooCardVerifyRespBuilder {

    private BaoFooCardVerifyRespBuilder() {
    }

    public static BaoFooCardVerifyResp buildBaoFooCardVerifyResp(BaoFooCardVerifyInnerResp innerResp) {
        if (BooleanUtils.isNotTrue(innerResp.getSuccess()) || innerResp.getData() == null) {
            return buildForRespError(innerResp);
        }
        if (StringUtils.equals(innerResp.getData().getCode(), "0")) {
            return buildForSuccess(innerResp);
        }
        return buildForTransError(innerResp);
    }

    private static BaoFooCardVerifyResp buildForRespError(BaoFooCardVerifyInnerResp innerResp) {
        return BaoFooCardVerifyResp.builder()
            .status(PayStatus.FAILED)
            .retCode(innerResp.getErrorCode())
            .retMsg(innerResp.getErrorMsg())
            .rawResp(innerResp)
            .build();
    }

    private static BaoFooCardVerifyResp buildForTransError(BaoFooCardVerifyInnerResp innerResp) {
        BaoFooCardVerifyInnerRespContent content = innerResp.getData();
        return BaoFooCardVerifyResp.builder()
            .status(PayStatus.FAILED)
            .retCode(content.getCode())
            .retMsg(content.getDesc())
            .rawResp(innerResp)
            .build();
    }

    private static BaoFooCardVerifyResp buildForSuccess(BaoFooCardVerifyInnerResp innerResp) {
        return BaoFooCardVerifyResp.builder()
            .status(PayStatus.SUCCESS)
            .retCode(innerResp.getErrorCode())
            .retMsg(innerResp.getErrorMsg())
            .rawResp(innerResp)
            .build();
    }
}
