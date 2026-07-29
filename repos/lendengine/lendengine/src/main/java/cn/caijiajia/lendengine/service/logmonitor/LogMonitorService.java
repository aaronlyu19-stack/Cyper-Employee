package cn.caijiajia.lendengine.service.logmonitor;

import cn.caijiajia.lendengine.common.bo.CouponInfoBo;
import cn.caijiajia.lendengine.common.req.CouponAvailableReq;
import cn.caijiajia.lendengine.common.req.CouponFilterReq;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LogMonitorUtil;
import cn.caijiajia.lendengine.service.impl.lend.LendUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.logmonitor.logger.MetricsLogger;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 日志服务
 *
 * @author gyk
 * @date 2022/12/1 3:48 PM
 */
@Service
@Slf4j
public class LogMonitorService {

    public static final String STAGE_AMT_MAPPING_EMPTY = "EMPTY";
    public static final String STAGE_AMT_MAPPING_LACK = "LACK";
    public static final String STAGE_AMT_MAPPING_DATA_ERR = "DATA_ERR";

    private static final String MARKET_COUPON_INFO_COST = "log_monitor_market_coupon_info_cost";
    private static final String COUPON_AVAILABLE_COST = "log_monitor_coupon_available_cost";
    private static final String FILTER_COUPON_NOT_AVAILABLE_LOG = "filter_coupon_not_available_log";

    private static final String LEND_SUBMIT_CREDIT_ERR_LOG = "lend_submit_credit_err_log";

    public static final String HB_PAY = "HB_PAY";

    public static final String FLASH_PAY = "DCP_TRANS";
    private static final String VARIABLE_INTEREST_RATE_WITH_NULL = "variable_interest_rate_with_null";
    private static final String STAGE_AMT_MAPPING_ERR = "log_monitor_stage_amt_mapping_err";
    @Autowired
    private Configs configs;

    /**
     * 按照基础次数打印日志
     *
     * @param key
     */
    public void recordTimesException(String key) {
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("times", 1);
        MetricsLogger.logJson(key, jsonMap);
    }

    /**
     * 通过日志sls生成表
     *
     * @param key
     */
    public void recordEstablishTable(String key, Object object) {
        MetricsLogger.logJson(key, object);
    }

    /**
     * json 打印
     */
    public void logJson(String bizKey, String key, Object value) {
        Map<String, Object> map = new HashMap<>(1);
        map.put(key, value);
        MetricsLogger.logJson(bizKey, map);
    }

    public void availableCouponFilterMonitoring(long startTime, CouponFilterReq couponFilterReq) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("assetBank", couponFilterReq.getAssetBank());
            jsonMap.put("cost", System.currentTimeMillis() - startTime);
            MetricsLogger.logJson(COUPON_AVAILABLE_COST, jsonMap);
        } catch (Exception e) {
            log.info("优惠券监控耗时打印失败：{}", JSON.toJSONString(couponFilterReq));
        }
    }

    /**
     * 打印券不可用信息，发到sls，最终数据到hive，以便排查
     *
     * @param couponInfoBo
     */
    public void filterCouponNotAvailableLog(CouponInfoBo couponInfoBo, String uid, String scene, CouponFilterReq couponFilterReq) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("uid", uid);
            jsonMap.put("scene", scene);
            jsonMap.put("disable_msg", couponInfoBo.getDisableMsg());
            jsonMap.put("coupon_id", couponInfoBo.getCouponId());
            jsonMap.put("biz_serial", couponFilterReq.getBizSerial());
            jsonMap.put("loanLifeToken", couponFilterReq.getLoanLifeToken());
            jsonMap.put("created_at", new Date());
            jsonMap.put("updated_at", new Date());
            MetricsLogger.logJson(FILTER_COUPON_NOT_AVAILABLE_LOG, jsonMap);
        } catch (Exception e) {
            log.info(" 打印券不可用信息失败", e);
        }
    }

    public void marketCouponInfoMonitoring(long startTime, CouponAvailableReq couponAvailableReq) {
        Map<String, String> config = configs.getCouponFrontApiCostConfig();
        Long threshold = Long.valueOf(config.get("marketCouponInfo"));
        if (System.currentTimeMillis() - startTime > threshold) {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("assetBank", couponAvailableReq.getAssetBank());
            MetricsLogger.logJson(MARKET_COUPON_INFO_COST, jsonMap);
        }
    }

    /**
     * 打印分期上下限制获取异常监控日志
     *
     * @param uid       uid
     * @param bizSerial 当前借款路由流水号
     * @param errType   异常类型
     */
    public void stageAmtMappingErr(String uid, String bizSerial, String errType) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("uid", uid);
            jsonMap.put("bizSerial", bizSerial);
            jsonMap.put("errType", errType);
            MetricsLogger.logJson(STAGE_AMT_MAPPING_ERR, jsonMap);
        } catch (Exception e) {
            log.error("打印分期上下限制获取异常监控日志失败,{},{}", bizSerial, errType, e);
        }
    }

    /**
     * 浮动利率获取为空入账失败监控
     *
     * @param queryResult 查询结果
     */
    public void variableInterestRateWithNull(Map<String, Object> queryResult) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("input", JSON.toJSONString(queryResult));
            MetricsLogger.logJson(VARIABLE_INTEREST_RATE_WITH_NULL, jsonMap);
        } catch (Exception e) {
            log.info("浮动利率获取为空入账失败监控打印失败：{}", JSON.toJSONString(queryResult));
        }
    }


    /**
     * 试算耗时监控
     *
     * @param assetBank 资金包
     * @param startTime 借款试算起始时间
     */
    public void trailLog(String assetBank, long startTime) {
        try {
            boolean isPresent = Optional.ofNullable(assetBank).isPresent();
            if (!isPresent) {
                return;
            }
            long spend = System.currentTimeMillis() - startTime;
            LogMonitorUtil.log(LogMonitorUtil.LEND_TRIAL_COST, () -> {
                Map<String, Object> jsonMap = new HashMap<>();
                jsonMap.put("bank", assetBank);
                jsonMap.put("bankName", BankEnum.valueOf(assetBank).getBankName());
                jsonMap.put("cost", spend);
                jsonMap.put("times", 1);
                jsonMap.put("accountType", LendUtils.isLightAsset(assetBank, configs) ? "L" : "H");
                return jsonMap;
            });
        } catch (Exception e) {
            log.warn("log monitor error.", e);
        }
    }

    /**
     * 打印借款提交增信异常记录
     *
     * @param assetBank 资方bank
     * @param assetId   资金包
     * @param bizSerial 当前流水号
     * @param uid       用户id
     */
    public void lendSubmitCreditErr(String assetBank, String assetId, String bizSerial, String uid) {
        try {
            Map<String, Object> jsonMap = new HashMap<>();
            jsonMap.put("times", 1);
            jsonMap.put("assetBank", assetBank);
            jsonMap.put("assetId", assetId);
            jsonMap.put("uid", uid);
            jsonMap.put("bizSerial", bizSerial);
            MetricsLogger.logJson(LEND_SUBMIT_CREDIT_ERR_LOG, jsonMap);
        } catch (Exception e) {
            log.info("打印借款提交增信异常记录打印失败error：bizserial:{}", bizSerial);
        }
    }
}
