package cn.caijiajia.lendengine.consumer;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.LendFuseConfigBo;
import cn.caijiajia.lendengine.common.bo.LendHoldConfigBo;
import cn.caijiajia.lendengine.common.req.LendFuseConfigReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigBaseReq;
import cn.caijiajia.lendengine.common.req.LendHoldConfigReq;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendFuseConfigService;
import cn.caijiajia.lendengine.lendcommonservice.service.lendconfig.ILendHoldConfigService;
import cn.caijiajia.lendengine.util.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * lendengine获取资金配置消费
 *
 * @author 付晓飞
 * @date 2024/8/1 下午4:47
 */
@Component
@Slf4j
public class LeOwoConfigConsumer {

    // fuse 操作类型
    public static final String FUSE_TYPE = "FUSE";
    // hold 操作类型
    public static final String HOLD_TYPE = "HOLD";
    // 临时暗期
    public static final String TEMPORARY_DARK_PERIOD_TYPE = "TEMPORARY_DARK_PERIOD";
    // 暗期类型
    private static final String DARK_PERIOD_TYPE = "DARK_PERIOD";
    // 停放款类型
    private static final String STOP_RECOVER_TRADE_TYPE = "STOP_RECOVER_TRADE";
    // 十分钟的毫秒数
    private static final long TEN_MINUTES = 10 * 60 * 1000L;
    /**
     * 暗期日期格式
     */
    private static final String DARK_DATE_FORMAT = "%s %s:00";
    @Autowired
    private ILendHoldConfigService lendHoldConfigService;
    @Autowired
    private ILendFuseConfigService lendFuseConfigService;
    @Autowired
    private ModelMapper modelMapper;

    /**
     * 构建日期区间对象
     *
     * @param darkPeriod 包含“darkStartDate”, “darkEndDate”, “darkStartTime”, “darkEndTime”信息的JSON对象
     * @return 构建好的LendFuseConfigReq.DatePeriod对象
     */
    private static LendFuseConfigReq.DatePeriod buildDatePeriod(JSONObject darkPeriod) {
        String darkStartDateStr = darkPeriod.getString("darkStartDate");
        String darkEndDateStr = darkPeriod.getString("darkEndDate");
        String darkStartTimeStr = darkPeriod.getString("darkStartTime");
        String darkEndTimeStr = darkPeriod.getString("darkEndTime");
        LendFuseConfigReq.DatePeriod datePeriod = new LendFuseConfigReq.DatePeriod();
        // 开始时间和结束时间都加上十分钟
        String beginDateStr = String.format(DARK_DATE_FORMAT, darkStartDateStr, darkStartTimeStr);
        Date beginDate = DateUtil.convert2Date(beginDateStr, DateUtil.PATTERN_ALL);
        datePeriod.setBeginDate(DateUtil.convert2Str(new Date(beginDate.getTime() - TEN_MINUTES), DateUtil.PATTERN_ALL));
        String endDateStr = String.format(DARK_DATE_FORMAT, darkEndDateStr, darkEndTimeStr);
        Date endDate = DateUtil.convert2Date(endDateStr, DateUtil.PATTERN_ALL);
        datePeriod.setEndDate(DateUtil.convert2Str(new Date(endDate.getTime() + TEN_MINUTES), DateUtil.PATTERN_ALL));
        return datePeriod;
    }

    private static LendFuseConfigReq buildFuseConfig(String sourceType,
                                                     String submitter,
                                                     String assetId,
                                                     boolean fuse,
                                                     List<LendFuseConfigReq.DatePeriod> reserveTimes) {
        LendFuseConfigReq lendFuseConfigReq = new LendFuseConfigReq();
        lendFuseConfigReq.setAssetProductId(assetId);
        lendFuseConfigReq.setFuseStatus(fuse ? "1" : "0");
        lendFuseConfigReq.setFuseType("reserve");
        lendFuseConfigReq.setFreezeTime(1);
        lendFuseConfigReq.setCreatedBy(sourceType);
        lendFuseConfigReq.setUpdatedBy(submitter);
        lendFuseConfigReq.setSource(sourceType);
        lendFuseConfigReq.setReserveTimes(reserveTimes);
        return lendFuseConfigReq;
    }

    /**
     * 接收并处理Owo配置消息
     *
     * @param message Owo配置消息对象，包含工作订单号、同步数据、银行代码、资产ID列表、子工作订单类型、提交者和期望时间等信息
     *                示例消息格式：
     *                {
     *                "workOrderNo": "",
     *                "syncData": "",
     *                "bankCode": "",
     *                "assetIdList": [
     *                ""
     *                ],
     *                "subWorkOrderType": "DARK_PERIOD",
     *                "submitter": "",
     *                "wishTime": "2024-07-31 14:10:38",
     *                "routingRadio":"HOLD"
     *                }
     */
    public void receiveOwoConfig(@Payload JSONObject message) {
        if (message == null) {
            log.warn("接收消息异常，method :receiveOwoConfig");
            return;
        }
//        JSONObject message = JSON.parseObject(message.toString());
        String orderType = message.getString("subWorkOrderType");
        JSONObject syncData = message.getJSONObject("syncData");
        String bankCode = message.getString("bankCode");
        JSONArray assetIdList = message.getJSONArray("assetIdList");
        String submitter = message.getString("submitter");
        ParameterThreadLocal.setName(submitter);
        String routingRadio = message.getString("routingRadio");
        if (CollectionUtils.isEmpty(assetIdList) || StringUtils.isBlank(bankCode)) {
            log.warn("bankCode 或 assetIdList 为空:{}", message);
            return;
        }
        switch (orderType) {
            case DARK_PERIOD_TYPE:
                assetIdList.forEach(assetId -> processDarkPeriod(syncData, submitter, String.valueOf(assetId), routingRadio));
                break;
            case STOP_RECOVER_TRADE_TYPE:
                processStopRecoverTrade(syncData, submitter, routingRadio);
                break;
            default:
                log.warn("不支持的订单类型:{}", orderType);
                break;
        }
    }

    /**
     * 处理暗期配置
     * 该方法根据同步数据中的暗期信息，构建并更新借贷熔断配置和持有配置
     * 消息格式：
     * {
     * "darkPeriodType": "TEMPORARY_DARK_PERIOD",
     * "afterLendDarkPeriods": [
     * {
     * "darkStartDate": "2024-07-30",
     * "darkEndDate": "2024-07-31",
     * "darkStartTime": "14:19",
     * "darkEndTime": "14:19"
     * }
     * ]
     * }
     *
     * @param syncData     同步的暗期数据
     * @param submitter    提交者
     * @param assetId      资产ID
     * @param routingRadio 操作类型
     */
    private void processDarkPeriod(JSONObject syncData, String submitter, String assetId, String routingRadio) {
        // 非临时黑暗期不做处理
        if (!StringUtils.equals(TEMPORARY_DARK_PERIOD_TYPE, syncData.getString("darkPeriodType"))) {
            return;
        }
        JSONArray lendDarkPeriods = syncData.getJSONArray("afterLendDarkPeriods");
        if (CollectionUtils.isEmpty(lendDarkPeriods)) {
            return;
        }
        List<LendFuseConfigReq.DatePeriod> reverseTimes = new ArrayList<>();
        for (int i = 0; i < lendDarkPeriods.size(); i++) {
            JSONObject darkPeriod = lendDarkPeriods.getJSONObject(i);
            LendFuseConfigReq.DatePeriod datePeriod = buildDatePeriod(darkPeriod);
            reverseTimes.add(datePeriod);
            datePeriod.setStatus("1");
        }
        if (StringUtils.equals(routingRadio, FUSE_TYPE)) {
            // 构建熔断配置
            LendFuseConfigReq lendFuseConfigReq = buildFuseConfig("tempDarkPeriod", submitter, assetId, false, reverseTimes);
            LendFuseConfigBo configBo = lendFuseConfigService.queryFuseConfigByAssetId(assetId);
            if (configBo != null) {
                List<LendFuseConfigReq.DatePeriod> reserveTimes = lendFuseConfigReq.getReserveTimes();
                modelMapper.map(configBo, lendFuseConfigReq);
                lendFuseConfigReq.setReserveTimes(reserveTimes);
                lendFuseConfigReq.setUpdatedBy(submitter);
                lendFuseConfigReq.setId(configBo.getId());
                lendFuseConfigService.updateFuseConfig(lendFuseConfigReq);
            } else {
                lendFuseConfigService.createFuseConfig(lendFuseConfigReq);
            }
        }
        if (StringUtils.equals(routingRadio, HOLD_TYPE)) {
            // 构建hold配置
            LendHoldConfigReq holdConfigReq = buildHoldConfig("tempDarkPeriod", submitter, assetId, false, reverseTimes);
            LendHoldConfigBo holdConfig = lendHoldConfigService.queryHoldConfigByAssetId(assetId, "PUSH_ORDER");
            if (holdConfig == null) {
                lendHoldConfigService.createHoldConfig(holdConfigReq);
            } else {
                List<LendFuseConfigReq.DatePeriod> reserveTimes = holdConfigReq.getReserveTimes();
                String totalAmount = holdConfig.getTotalAmount();
                holdConfig.setTotalAmount(totalAmount == null ? null : String.valueOf(Double.valueOf(totalAmount).intValue()));
                modelMapper.map(holdConfig, holdConfigReq);
                holdConfigReq.setReserveTimes(reserveTimes);
                holdConfigReq.setUpdatedBy(submitter);
                holdConfigReq.setId(holdConfig.getId());
                lendHoldConfigService.updateHoldConfig(holdConfigReq);
            }
        }
    }

    /**
     * 处理停止/恢复放款操作
     * 消息格式：
     * {
     * "assetStopRecoverTradeAdjustList": [
     * {
     * "assetId": "",
     * "assetName": "",
     * "guaranteeModel": "",
     * "guaranteeCompany": "",
     * "cooperateModel": "",
     * "cooperateModelDesc": "",
     * "stopLendTime": "2024-07-31 14:19:42",
     * "recoverLendTime": "2024-07-31 14:19:42",
     * "stopOrRecoverLend": "STOP"
     * }
     * ]
     * }
     *
     * @param syncData     同步数据，包含需要调整的放款信息
     * @param submitter    提交人，用于记录或审批流程中的操作
     * @param routingRadio 操作类型
     */
    private void processStopRecoverTrade(JSONObject syncData, String submitter, String routingRadio) {
        if (syncData == null) {
            log.warn("停止/恢复放款的数据为空。");
            return;
        }
        JSONArray adjustList = syncData.getJSONArray("assetStopRecoverTradeAdjustList");
        if (CollectionUtils.isEmpty(adjustList)) {
            log.warn("停止/恢复放款的调整数据为空：{}", syncData);
            return;
        }
        for (int i = 0; i < adjustList.size(); i++) {
            JSONObject adjustConfig = adjustList.getJSONObject(i);
            String assetId = adjustConfig.getString("assetId");
            String type = adjustConfig.getString("stopOrRecoverLend");
            // STOP-停止放款；RECOVER-恢复放款
            boolean stop = StringUtils.equals(type, "STOP");
            if (StringUtils.equals(routingRadio, FUSE_TYPE)) {
                // 处理熔断配置
                processFuseConfig("stopOrRecoverLend", submitter, assetId, stop);
            }
            if (StringUtils.equals(routingRadio, HOLD_TYPE)) {
                processHoldConfig("stopOrRecoverLend", submitter, assetId, stop);
            }
        }

    }

    /**
     * 处理熔断配置
     * 根据提供的参数，查询或更新熔断配置，以确保系统的稳定性
     * 当需要熔断而尚未配置时，将创建新的熔断配置；当已存在配置但状态需要变更时，将更新配置状态
     *
     * @param sourceType 业务来源类型，用于构建熔断配置
     * @param submitter  操作人，用于记录熔断配置的创建或更新者
     * @param assetId    资产ID，用于查询熔断配置
     * @param isFuse     是否需要熔断，true表示需要熔断，false表示不需要熔断
     */
    private void processFuseConfig(String sourceType, String submitter, String assetId, boolean isFuse) {
        LendFuseConfigBo configBo = lendFuseConfigService.queryFuseConfigByAssetId(assetId);
        if (configBo == null) {
            // 停止放款且没有熔断配置，构建熔断配置
            if (isFuse) {
                // 构建熔断配置
                LendFuseConfigReq lendFuseConfigReq = buildFuseConfig(sourceType, submitter, assetId, isFuse, null);
                lendFuseConfigService.createFuseConfig(lendFuseConfigReq);
            }
        } else {
            if (isFuse == StringUtils.equals(configBo.getFuseStatus(), "0")) {
                // 停止放款且未熔断，更新熔断配置
                LendFuseConfigReq fuseConfigReq = new LendFuseConfigReq();
                modelMapper.map(configBo, fuseConfigReq);
                fuseConfigReq.setUpdatedBy(submitter);
                fuseConfigReq.setFuseStatus(isFuse ? "1" : "0");
                fuseConfigReq.setReserveTimes(null);
                lendFuseConfigService.updateFuseConfig(fuseConfigReq);
            }
        }
    }

    /**
     * 处理hold配置
     * 根据提供的参数决定是否创建或更新贷款冻结配置
     *
     * @param holdType  冻结类型，标识冻结的类别
     * @param submitter 操作人，即提交或更新配置的用户
     * @param assetId   资产ID，用于查询或指定冻结配置
     * @param hold      是否进行冻结，true表示冻结，false表示解冻
     */
    private void processHoldConfig(String holdType, String submitter, String assetId, boolean hold) {
        LendHoldConfigBaseReq baseReq = new LendHoldConfigBaseReq();
        baseReq.setAssetProductId(assetId);
        List<LendHoldConfigBo> tLendHoldConfigs = lendHoldConfigService.queryHoldConfigs(baseReq).getRecords();
        if (CollectionUtils.isEmpty(tLendHoldConfigs)) {
            // 停止放款且没有冻结配置，构建冻结配置
            if (hold) {
                // 构建冻结配置
                LendHoldConfigReq holdConfigReq = buildHoldConfig(holdType, submitter, assetId, true, null);
                lendHoldConfigService.createHoldConfig(holdConfigReq);
            }
        } else {
            LendHoldConfigBo holdConfig = tLendHoldConfigs.get(0);
            // 如果当前工单hold账开关和数据库中hold开关状态不一致，则更新hold账开关
            if (hold == StringUtils.equals(holdConfig.getHoldStatus(), "0")) {
                LendHoldConfigReq holdConfigReq = new LendHoldConfigReq();
                String totalAmount = holdConfig.getTotalAmount();
                holdConfig.setTotalAmount(totalAmount == null ? null : String.valueOf(Double.valueOf(totalAmount).intValue()));
                modelMapper.map(holdConfig, holdConfigReq);
                holdConfigReq.setReserveTimes(null);
                holdConfigReq.setHoldStatus(hold ? "1" : "0");
                holdConfigReq.setUpdatedBy(submitter);
                lendHoldConfigService.updateHoldConfig(holdConfigReq);
            }
        }

    }

    private LendHoldConfigReq buildHoldConfig(String sourceType,
                                              String submitter,
                                              String assetId,
                                              boolean hold,
                                              List<LendFuseConfigReq.DatePeriod> reserveTimes) {
        LendHoldConfigReq holdConfigReq = new LendHoldConfigReq();
        holdConfigReq.setAssetProductId(assetId);
        holdConfigReq.setHoldStatus(hold ? "1" : "0");
        holdConfigReq.setHoldType("PUSH_ORDER");
        holdConfigReq.setCreatedBy(sourceType);
        holdConfigReq.setUpdatedBy(submitter);
        holdConfigReq.setFreezeTime(1);
        holdConfigReq.setReserveTimes(reserveTimes);
        return holdConfigReq;
    }


}
