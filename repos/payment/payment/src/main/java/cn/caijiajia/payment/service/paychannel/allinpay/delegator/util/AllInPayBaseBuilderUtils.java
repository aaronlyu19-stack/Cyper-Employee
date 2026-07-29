package cn.caijiajia.payment.service.paychannel.allinpay.delegator.util;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.paychannel.allinpay.constants.AllInPayTransCode;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayWithBizCodeBaseResp;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/11/22
 */
public class AllInPayBaseBuilderUtils {

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    public static final DateTimeFormatter SUMMARY_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    private AllInPayBaseBuilderUtils() {
    }

    public static void assembleTransCode(AllinpayInfo info, AllInPayTransCode transCode) {
        info.setTrxCode(transCode.getCode());
        info.setVersion(transCode.getVersion());
    }

    public static void assembleBaseResp(Map<String, Object> rawResp, AllInPayBaseResp resp) {
        JSONObject info = JSON.parseObject(JSON.toJSONString(rawResp.get("INFO")));
        if (info != null) {
            resp.setRespCode(info.getString("RET_CODE"));
            resp.setRespMsg(info.getString("ERR_MSG"));
        }
    }

    public static void calcAndRefreshExecStatus(AllInPayWithBizCodeBaseResp resp, Date launchTime, Configs configs) {
        if (resp.getRespStatus() != AllInPayBaseResp.Status.SUCCESS) {
            TransResult transResult = AllInPayResultUtils.convertResult(resp.getRespCode(), resp.getBizRespCode(), launchTime, configs);
            switch (transResult.getResult()) {
                case SUCCESS:
                    resp.setRespStatus(AllInPayBaseResp.Status.SUCCESS);
                    break;
                case FAILED:
                    resp.setRespStatus(AllInPayBaseResp.Status.FAILURE);
                    break;
                default:
                    resp.setRespStatus(AllInPayBaseResp.Status.PROCESSING);
            }
        }
    }

    public static PayStatus calcPayStatus(AllInPayBaseResp.Status respStatus) {
        switch (respStatus) {
            case SUCCESS:
                return PayStatus.SUCCESS;
            case FAILURE:
                return PayStatus.FAILED;
            case PROCESSING:
                return PayStatus.UNKNOWN;
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.STATUS_NOT_FOUND, respStatus.name());
        }
    }

    public static TransResultStatus calcStatus(AllInPayBaseResp.Status respStatus) {
        switch (respStatus) {
            case SUCCESS:
                return TransResultStatus.SUCCESS;
            case FAILURE:
                return TransResultStatus.FAILED;
            case PROCESSING:
                return TransResultStatus.UNKNOWN;
            default:
                throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.STATUS_NOT_FOUND, respStatus.name());
        }
    }
}
