package cn.caijiajia.channelcore.service.common.datafix.impl;

import cn.caijiajia.channelcore.dal.mybatis.model.DataRepairRecord;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RepairStatusEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.datafix.BaseApiDataFixService;
import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.common.repay.IRepayResultNotifyService;
import cn.caijiajia.channelcore.service.util.UuidUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * <pre>
 * 修复api绑卡流程问题导致的绑卡未签约完成但卡系统已绑定问题
 * 1. 从dp读取需要修复的uid和cardId
 * 2. 判断api未签约,并且在卡系统绑定
 * 3. 检查在贷订单数据校验是否可解绑
 * 4. 调用卡系统解绑接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/10/17
 */
@Slf4j
@Service
public class RepayResultNotifyCompensateServiceImpl extends BaseApiDataFixService implements IApiDataFixService {

    @Autowired
    private IRepayBasicService repayBasicService;
    @Autowired
    private List<IRepayResultNotifyService> repayResultNotifyServices;
    @Resource
    private ILendBasicService lendBasicService;
    @Resource
    private IRepayPlanService repayPlanService;

    private static final String CHANNEL = "channel";
    private static final String FIX_DATA = "fixData";
    private static final String REPAY_SERIAL = "repaySerial";
    private static final String UID = "uid";

    @Override
    public String fixType() {
        return "REPAY_RESULT_NOTIFY_COMPENSATE";
    }

    /**
     * 根据传参配置修复
     * 该方法解析外部数据中的渠道信息，并根据渠道获取信用配置，然后对每个用户ID执行修复操作
     *
     * @param externalData 包含渠道和用户ID等信息的外部数据字符串
     */
    @Override
    public void fixByJob(String externalData) {
        // 解析外部数据为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 从JSON对象中获取渠道字符串
        String channel = jsonObject.getString(CHANNEL);
        // 生成唯一的批次号
        String batchNo = UuidUtil.uuid();
        // 获取JSON对象中的fixData数组
        JSONArray fixDatas = jsonObject.getJSONArray(FIX_DATA);
        // 将用户ID字符串分割成列表，并对每个用户ID执行修复操作
        fixDatas.forEach(fixData -> {
            JSONObject data = (JSONObject) fixData;
            // 执行修复操作，参数包括批次号、用户ID、渠道和信用配置
            this.compensate(batchNo, data.getString(UID), data.getString(REPAY_SERIAL), channel);
        });
    }

    /**
     * 根据DP修复数据
     * 该方法通过解析外部数据源，获取渠道配置，并基于这些配置异步处理数据修复请求
     *
     * @param externalData 外部数据源，通常为JSON格式，包含修复所需的信息
     */
    @Override
    public void fixByDp(String externalData) {
        // 解析外部数据源为JSON对象
        JSONObject jsonObject = JSON.parseObject(externalData);
        // 从JSON对象中提取渠道信息
        String channel = jsonObject.getString(CHANNEL);
        // 生成一个唯一的批次号，用于跟踪修复过程
        String batchNo = UuidUtil.uuid();
        // 调用父类的异步修复方法，传递外部数据和一个修复逻辑的Lambda表达式
        super.fixAsync(externalData, () -> super.fixFromOssFile(externalData, dataLineMap -> {
            // 从数据行映射中获取用户ID
            final String repaySerial = dataLineMap.get(REPAY_SERIAL);
            final String uid = dataLineMap.get(UID);
            // 调用修复方法，传递批次号、用户ID、渠道信息和信用配置
            this.compensate(batchNo, uid, repaySerial, channel);
        }));
    }

    /**
     * 修复数据并保存修复记录
     */
    private void compensate(String batchNo, String uid, String repaySerial, String channel) {
        try {
            RepayOrder repayOrder = repayBasicService.queryBySerialAndChannel(repaySerial,channel);
            if (Objects.nonNull(repayOrder)) {
                LendOrder lendOrder = lendBasicService.queryByOrderNoAndChannel(repayOrder.getOrderNo(), repayOrder.getChannel());
                OrderInfoResp orderInfoResp = repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(repayOrder.getOrderNo()).build());
                IRepayResultNotifyService repayResultNotifyService = getIRepayResultNotifyService(channel);
                if (Objects.isNull(repayResultNotifyService)) {
                    log.warn("未获取还款结果通知实现类,serial: {}", repaySerial);
                    throw new ServiceException(ChannelBusinessErrorEnum.SERVICE_ERROR.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getMsg());
                }
                repayResultNotifyService.repayResultNotify(repayOrder,lendOrder,orderInfoResp);
                saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.SUCCESS.name(), "成功", repaySerial, fixType());
            } else {
                saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.IGNORE.name(), "未查询到还款记录，忽略", repaySerial, fixType());
            }
        } catch (Exception e) {
            String desc = String.format("还款结果通知补偿失败，%S", StringUtils.substring(e.getMessage(), 0, 500));
            log.warn("repayResultNotifyCompensate {}，repaySerial {}", desc, repaySerial);
            saveRepairRecord(batchNo, uid, channel, RepairStatusEnum.FAIL.name(), desc, repaySerial, fixType());
        }
    }

    private IRepayResultNotifyService getIRepayResultNotifyService(String channel) {
        for (int i = 0; (repayResultNotifyServices != null
                && i < repayResultNotifyServices.size()); i++) {
            if (channel.equals(repayResultNotifyServices.get(i).getCreditChannel())) {
                return repayResultNotifyServices.get(i);
            }
        }
        return null;
    }


    /**
     * 保存修复记录
     */
    private void saveRepairRecord(String batchNo, String uid, String channel, String status, String desc, String repaySerial,String fixType) {
        DataRepairRecord dataRepairRecord = new DataRepairRecord();
        dataRepairRecord.setBatchNo(batchNo);
        dataRepairRecord.setBizKey(fixType);
        dataRepairRecord.setUid(uid);
        dataRepairRecord.setChannel(channel);
        dataRepairRecord.setDealStatus(status);
        dataRepairRecord.setMsg(desc);
        JSONObject extInfo = new JSONObject();
        extInfo.put(REPAY_SERIAL, repaySerial);
        dataRepairRecord.setExtInfo(extInfo.toJSONString());
        super.saveRepairRecord(dataRepairRecord);
    }
}
