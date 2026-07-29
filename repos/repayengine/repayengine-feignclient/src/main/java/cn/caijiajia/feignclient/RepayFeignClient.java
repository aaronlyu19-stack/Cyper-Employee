package cn.caijiajia.feignclient;

import cn.caijiajia.feign.client.HttpClientServiceTemplate;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.FeignMethodUrlConst;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.api.req.BatchRefundApplyReq;
import cn.caijiajia.repayengine.common.api.req.RefundApplyReq;
import cn.caijiajia.repayengine.common.api.resp.BatchRefundApplyResp;
import cn.caijiajia.repayengine.common.api.resp.RefundApplyResp;
import cn.caijiajia.repayengine.common.req.*;
import cn.caijiajia.repayengine.common.resp.*;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * 分离式部署feign改造
 *
 * @author wqw
 * @date
 */
@Slf4j
@Service
public class RepayFeignClient {
    @Resource
    private HttpClientServiceTemplate httpClient;
    @Autowired
    private GrayApiConfigs grayApiConfigs;


    //@RequestMapping(value = "/repay_trial/v2.0.0", method = RequestMethod.POST)
    public RepayTrialResp repayTrial(RepayTrialReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.REPAY_TRIAL_V2_0_0, req);
        return stringToObject(result, RepayTrialResp.class);
    }

    //    @RequestMapping(value = "/repay_trial", method = RequestMethod.POST)
    public RepayTrialCalculationResp repayTrialCalculation(RepayTrialCalculationReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.REPAY_TRIAL, req);
        return stringToObject(result, RepayTrialCalculationResp.class);
    }

    //    @RequestMapping(value = "/repay/apply_submit", method = RequestMethod.POST)
    public RepayApplySubmitResp repayApply(RepayApplySubmitReq req) {
        String result;
        if (RepayWay.AUTO_DEDUCT.name().equals(req.getRepayWay().name())
                && !CollectionUtils.isEmpty(req.getExtInfoMap())
                && FeignMethodUrlConst.ADD_BATCH.equals(req.getExtInfoMap().get(FeignMethodUrlConst.BATCH_FLAG))) {
            List<String> uidList = grayApiConfigs.getRepaySubmitGrayUidList();
            //不进行uid灰度配置默认都走小金额批扣服务
            if (CollectionUtils.isEmpty(uidList)) {
                result = doPost(getFeignServiceName(FeignMethodUrlConst.AUTO_DEDUCT_ADDBATCH), "/" + getFeignServiceName(FeignMethodUrlConst.AUTO_DEDUCT_ADDBATCH) + FeignMethodUrlConst.REPAY_APPLY_SUBMIT, req);
                return stringToObject(result, RepayApplySubmitResp.class);
            }
            if (uidList.stream().anyMatch(str -> req.getUid().startsWith(str))) {
                result = doPost(getFeignServiceName(FeignMethodUrlConst.AUTO_DEDUCT_ADDBATCH), "/" + getFeignServiceName(FeignMethodUrlConst.AUTO_DEDUCT_ADDBATCH) + FeignMethodUrlConst.REPAY_APPLY_SUBMIT, req);
                return stringToObject(result, RepayApplySubmitResp.class);
            }
            result = doPost(getDefaultFeignServiceName(), "/" + getDefaultFeignServiceName() + FeignMethodUrlConst.REPAY_APPLY_SUBMIT, req);
            return stringToObject(result, RepayApplySubmitResp.class);
        }
        result = doPost(getDefaultFeignServiceName(), "/" + getDefaultFeignServiceName() + FeignMethodUrlConst.REPAY_APPLY_SUBMIT, req);
        return stringToObject(result, RepayApplySubmitResp.class);
    }


    //    @RequestMapping(value = "/repay/apply_result", method = RequestMethod.GET)
    public RepayApplyResultResp queryApplyResult(RepayApplyResultReq req) {
        Map<String, String> parameters = Maps.newHashMap();
        parameters.put("bizSerial", req.getBizSerial());
        parameters.put("repayApplyNo", req.getRepayApplyNo());
        String result = doGet(getDefaultFeignServiceName(), "/" + getDefaultFeignServiceName() + FeignMethodUrlConst.REPAY_APPLY_RESULT, parameters);
        if (StringUtils.isNotEmpty(result)) {
            return stringToObject(result, RepayApplyResultResp.class);
        }
        Map<String, String> map = grayApiConfigs.getRepaySubmitHuiduBusinessMap();
        map.remove(FeignMethodUrlConst.DEFAULT);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            result = doGet(entry.getValue(), "/" + entry.getValue() + FeignMethodUrlConst.REPAY_APPLY_RESULT, parameters);
            if (StringUtils.isNotEmpty(result)) {
                break;
            }
        }
        return stringToObject(result, RepayApplyResultResp.class);
    }

    @Deprecated
//    @RequestMapping(value = "/apply_result", method = RequestMethod.GET)
    public RepayApplyResultResp repayApplyResult(RepayApplyResultReq req) {
        Map<String, String> parameters = Maps.newHashMap();
        parameters.put("bizSerial", req.getBizSerial());
        parameters.put("repayApplyNo", req.getRepayApplyNo());
        String result = doGet(getDefaultFeignServiceName(), "/" + getDefaultFeignServiceName() + FeignMethodUrlConst.APPLY_RESULT, parameters);
        if (StringUtils.isNotEmpty(result)) {
            return stringToObject(result, RepayApplyResultResp.class);
        }
        Map<String, String> map = grayApiConfigs.getRepaySubmitHuiduBusinessMap();
        map.remove(FeignMethodUrlConst.DEFAULT);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            result = doGet(entry.getValue(), "/" + entry.getValue() + FeignMethodUrlConst.APPLY_RESULT, parameters);
            if (StringUtils.isNotEmpty(result)) {
                break;
            }
        }
        return stringToObject(result, RepayApplyResultResp.class);
    }


    //    @RequestMapping(value = "/data_manage/query/repay_apply", method = RequestMethod.POST)
    public QueryRepayApplyResp queryRepayApplyForDataManage(QueryRepayApplyReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.DATA_MANAGE_QUERY_REPAY_APPLY, req);
        return stringToObject(result, QueryRepayApplyResp.class);
    }

    //    @RequestMapping(value = "/data_manage/query/deduct_bill", method = RequestMethod.POST)
    public QueryDeductBillResp queryDeductBillForDataManage(QueryDeductBillReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.DATA_MANAGE_QUERY_DEDUCT_BILL, req);
        return stringToObject(result, QueryDeductBillResp.class);
    }

    //    @RequestMapping(value = "/data_manage/query/refund_bill", method = RequestMethod.POST)
    public QueryRefundBillResp queryRefundBillForDataManage(QueryRefundBillReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.DATA_MANAGE_QUERY_REFUND_BILL, req);
        return stringToObject(result, QueryRefundBillResp.class);
    }

    /**
     * 查询交易返现信息
     */
    public QueryRebackInfoResp queryRebackInfo(QueryRebackInfoReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.DATA_MANAGE_QUERY_REBACK_BILL, req);
        return stringToObject(result, QueryRebackInfoResp.class);
    }

    /**
     * 开票退款接口
     */
    public RefundApplyResp refundApply(RefundApplyReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.REFUND_APPLY, req);
        return stringToObject(result, RefundApplyResp.class);
    }

    /**
     * 批量退款接口
     */
    public BatchRefundApplyResp batchRefundApply(BatchRefundApplyReq req) {
        String result = doPost(getDefaultFeignServiceName(), FeignMethodUrlConst.REFUND_BATCH_APPLY, req);
        return stringToObject(result, BatchRefundApplyResp.class);
    }

    private String doPost(String serviceId, String uri, Object req) {
        return this.httpClient.doPostJson(serviceId, uri, JSONObject.toJSONString(req), (Map) null, (MediaType) null);
    }

    private String doGet(String serviceId, String uri, Map<String, String> req) {
        return this.httpClient.doGet(serviceId, uri, req, (Map) null, (MediaType) null);
    }

    private String getDefaultFeignServiceName() {
        return getFeignServiceName(null);
    }

    private String getFeignServiceName(String str) {
        if (StringUtils.isEmpty(str)) {
            return grayApiConfigs.getRepaySubmitHuiduBusinessMap().get(FeignMethodUrlConst.DEFAULT);
        } else {
            return grayApiConfigs.getRepaySubmitHuiduBusinessMap().get(str);
        }
    }

    public <T> T stringToObject(String text, Class<T> clazz) {
        if (StringUtils.isNotEmpty(text)) {
            return JSONObject.parseObject(text, clazz);
        } else {
            return null;
        }
    }
}
