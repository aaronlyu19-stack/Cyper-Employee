package cn.caijiajia.payment.controller.fetchresult;

import cn.caijiajia.payment.common.constant.BizLogMonitorConstant;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.global.constants.PayLogKeyWord;
import cn.caijiajia.payment.service.channel.SyncLogService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.tradecommon.logmonitor.base.LogAopSlice;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Created by roderickWang on 1/19/16.
 */
@Slf4j
@RestController
public class SyncLogController {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private SyncLogService syncLogService;

    @Autowired
    private TransLogService transLogService;

    /**
     * 待废弃，后续使用 searchLogV2
     *
     * @param form
     * @return
     * @throws Exception
     */
    @Deprecated
    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/searchLog", method = RequestMethod.GET)
    public Map<String,Object> searchLog(@SpringQueryMap SearchLogForm form) throws Exception {
        return syncLogService.searchLog(form);
    }

    @LogAopSlice(logBizKey = BizLogMonitorConstant.PAYMENT_LOG_BIZ_KEY)
    @RequestMapping(value = "/searchLogV2", method = RequestMethod.POST)
    @ApiOperation(value = "交易结果查询")
    public TransLogResp searchLogV2(@RequestBody SearchLogForm form) {
        return syncLogService.searchLogV2(form);
    }

    @RequestMapping(value = "/queryThirdPartyResult", method = RequestMethod.GET)
    public Object queryThirdPartyResult(@SpringQueryMap SearchLogForm form){
        PAY_LOG.warn(null, PayLogKeyWord.ERROR_SUPPRESS + "该接口已废弃，但是显示被调用");
        throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_OFFLINE);
    }

    /**
     * 根据扣款流水号查询商户号
     *
     * @param bizSerial
     * @return
     */
    @RequestMapping(value = "/merchId", method = RequestMethod.GET)
    public Map<String, String> getMerchIdByBizSerial(String bizSerial) {
        return transLogService.getMerchIdByBizSerial(bizSerial);
    }

}
