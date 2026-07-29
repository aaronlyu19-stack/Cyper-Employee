package cn.caijiajia.channelcoreapi.service.lend;

import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.repository.LendRecordRepository;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.List;
import java.util.Optional;

/**
 * 借款服务
 *
 * @author: wuqingwu
 * @create: 2025/02/25 16:53
 */
@Service("apiLendRecordService")
public class LendRecordService {


    @Autowired
    private LendRecordRepository lendRecordRepository;

    /**
     * 根据渠道查询用户首借订单
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return 首借订单
     */
    public LendRecord queryFirstByChannelAndUid(String channel, String uid) {
        return lendRecordRepository.queryFirstByChannelAndUid(channel, uid);
    }

    /**
     * 根据渠道查询用户最新借款订单
     *
     * @param channel 渠道
     * @param uid     用户id
     * @return 首借订单
     */
    public LendRecord queryLastByChannelAndUid(String channel, String uid) {
        ValidateUtil.checkArgument(StringUtils.isNotBlank(uid), "uid不能为空");
        if (StringUtils.isNotBlank(channel)) {
            return lendRecordRepository.queryLastByChannelAndUid(channel, uid);
        } else {
            return lendRecordRepository.queryRdLastByUid(uid);
        }
    }


    /**
     * 根据订单号查询借款记录
     *
     * @param orderNos 订单号列表
     * @return 借款记录
     */
    public List<LendRecord> queryByOrderNos(String channel, List<String> orderNos) {
        return lendRecordRepository.queryByOrderNos(channel, orderNos);
    }
    
    /**
     * 查询放款成功的订单
     * @param uid uid
     * @param channel 渠道
     * @param orderNos 内部订单号
     * @return 借款记录
     */
    public List<LendRecord> queryByUidAndChannelAndOrders(String uid, String channel, List<String> orderNos) {
        return lendRecordRepository.findLoanSuccessByuidAndChannel(uid,channel,orderNos);
    }

    /**
     * 根据渠道和渠道借款流水号获取借款记录
     *
     * @param channel           渠道
     * @param channelLendSerial 渠道借款流水
     * @return 已存在的借款提交
     */
    public LendRecord queryByChannelSerialAndChannel(String channel, String channelLendSerial) {
        return lendRecordRepository.queryByChannelSerialAndChannel(channelLendSerial, channel);
    }

    /**
     * 根据渠道参数获取借款记录
     *
     * @param channel           渠道
     * @param channelLendSerial 渠道借款流水
     * @param channelLoanId     渠道订单号
     * @return 借款记录
     */
    public LendRecord queryByChannelParam(String channel, String channelLendSerial, String channelLoanId) {
        if (StringUtils.isNotBlank(channelLendSerial)) {
            return this.queryByChannelSerialAndChannel(channel, channelLendSerial);
        }
        if (StringUtils.isNotBlank(channelLoanId)) {
            return this.queryByChannelLoanIdAndChannel(channelLoanId, channel);
        }
        return null;
    }

    /**
     * 根据渠道订单号和渠道查询借款记录
     *
     * @param channelLoanId 渠道订单号
     * @param channel       渠道
     * @return 借款记录
     */
    public LendRecord queryByChannelLoanIdAndChannel(String channelLoanId, String channel) {
        return lendRecordRepository.queryByChannelLoanIdAndChannel(channelLoanId, channel);
    }

    /**
     * 根据渠道和借款流水号获取借款记录
     *
     * @param channel    渠道
     * @param lendSerial 借款流水号
     * @return 借款记录
     */
    public LendRecord getLendRecord(String channel, String lendSerial) {
        return lendRecordRepository.queryByLendSerial(channel, lendSerial);
    }
    
    /**
     * 查询最新借款终态订单
     * @param channel
     * @param uid
     * @return
     */
    public LendRecord getLendRecordLatest(String channel, String uid) {
    	return lendRecordRepository.queryLatestByChannelAndUid(channel, uid);
    }
    
    /**
     * 根据渠道+UID+审核状态查询最新的订单
     * @param channel
     * @param uid
     * @return
     */
    public LendRecord queryLatestByChannelAndUidAndAuditStatus(String channel, String uid, AuditStatus auditStatus) {
    	return lendRecordRepository.queryLatestByChannelAndUidAndAuditStatus(channel, uid, auditStatus);
    }

    /**
     * 根据借款流水号获取借款记录
     *
     * @param lendSerial 借款流水号
     * @return 借款记录
     */
    public LendRecord getLendRecord(String lendSerial) {
        return lendRecordRepository.queryByLendSerial(lendSerial);
    }

    /**
     * 保存借款记录
     *
     * @param lendSubmitBO 借款提交业务对象
     */
    public void saveLendRecord(LendSubmitBO lendSubmitBO) {
        LendRecord lendRecordBO = LendMapping.INSTANCE.convertToLendRecord(lendSubmitBO);
        lendRecordRepository.save(lendRecordBO);
    }

    /**
     * 半流程保存借款记录
     *
     * @param lendSubmitBO 借款提交业务对象
     */
    public void saveApiHalfLendRecord(LendSubmitBO lendSubmitBO) {
        LendRecord lendRecordBO = LendMapping.INSTANCE.convertToLendRecord(lendSubmitBO);
        lendRecordBO.setLendInfo(JSON.toJSONString(lendSubmitBO));
        lendRecordRepository.save(lendRecordBO);
    }

    /**
     * 更新借款记录
     *
     * @param lendSerial   借款状态
     * @param lendSubmitBO 借款业务对象
     */
    public void updateLendRecord(String channel, String lendSerial, LendSubmitBO lendSubmitBO) {
        final LendRecord lendRecord = lendRecordRepository.queryByLendSerial(channel, lendSerial);
        ValidateUtil.checkArgument(lendRecord != null, "lendRecord is null");
        if (lendSubmitBO.getLendStatus() != null) {
            lendRecord.setLoanStatus(lendSubmitBO.getLendStatus());
        }
        if (lendSubmitBO.getCode() != null) {
            lendRecord.setCode(lendSubmitBO.getCode());
        }
        if (StringUtils.isNotBlank(lendSubmitBO.getChannelLoanId())) {
            lendRecord.setChannelLoanId(lendSubmitBO.getChannelLoanId());
        }
        if (StringUtils.isNotBlank(lendSubmitBO.getMsg())) {
            lendRecord.setMessage(lendSubmitBO.getMsg());
        }
        if (StringUtils.isNotBlank(lendSubmitBO.getOrderNo())) {
            lendRecord.setOrderNo(lendSubmitBO.getOrderNo());
        }
        if (StringUtils.isNotBlank(lendSubmitBO.getBusinessType())) {
            lendRecord.setBusinessType(lendSubmitBO.getBusinessType());
        }
        if (lendSubmitBO.getLentTime() != null) {
            lendRecord.setLentTime(lendSubmitBO.getLentTime());
        }
        if (StringUtils.isNotBlank(lendSubmitBO.getBank())) {
            lendRecord.setBank(lendSubmitBO.getBank());
        }
        if (StringUtils.isNotBlank(lendSubmitBO.getAssetId())) {
            lendRecord.setAssetId(lendSubmitBO.getAssetId());
        }
        if (lendSubmitBO.getAuditStatus() != null) {
            lendRecord.setAuditStatus(lendSubmitBO.getAuditStatus());
        }
        // 中禾信提审注册成功时更新借款记录uid
        if (lendSubmitBO.getUid() != null) {
            lendRecord.setUid(lendSubmitBO.getUid());
        }
        lendRecord.setLendInfo(JSON.toJSONString(lendSubmitBO));
        lendRecordRepository.updateByLendSerial(lendRecord);
    }


    /**
     * 初始化借款记录
     *
     * @param lendSubmitBO BO
     */
    public void initLendRecord(LendSubmitBO lendSubmitBO) {
        lendSubmitBO.setLendStatus(LendStatus.INIT);
        this.saveLendRecord(lendSubmitBO);
    }

    /**
     * 分片查询短信处理中的订单
     *
     * @param channel       渠道
     * @param limit         条数
     * @param shardingTotal 总分片数
     * @param shardingItem  当前分片
     * @param startDiff     开始时间间隔-默认24
     * @param endDiff       结束时间间隔-默认6
     * @param unit          时间单位（TemporalUnit）-默认小时
     * @return 订单列表
     */
    public List<LendRecord> querySmsProcessingRecord(String channel, Integer limit, Integer shardingTotal, Integer shardingItem, Integer startDiff, Integer endDiff, TemporalUnit unit) {
        // 数据修复开始时间
        final TemporalUnit temporalUnit = Optional.ofNullable(unit).orElse(ChronoUnit.HOURS);
        final LocalDateTime startTime = LocalDateTime.now().minus(Optional.ofNullable(startDiff).orElse(24), temporalUnit);
        final LocalDateTime endTime = LocalDateTime.now().minus(Optional.ofNullable(endDiff).orElse(6), temporalUnit);
        return lendRecordRepository.queryLendRecordList(channel, limit, shardingTotal, shardingItem, startTime, endTime, LendStatus.PRE_PROCESSING);
    }
}
