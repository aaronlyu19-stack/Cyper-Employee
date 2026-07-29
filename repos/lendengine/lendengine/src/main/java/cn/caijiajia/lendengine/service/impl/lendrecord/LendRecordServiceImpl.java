package cn.caijiajia.lendengine.service.impl.lendrecord;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.common.mq.LendIntervalMsg;
import cn.caijiajia.lendengine.common.resp.LendRecordResp;
import cn.caijiajia.lendengine.common.resp.OrderInfoResp;
import cn.caijiajia.lendengine.domain.TLendRecord;
import cn.caijiajia.lendengine.domain.TLendRecordExample;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.mapper.TLendRecordMapper;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendenginelog.ILendengineLogService;
import cn.caijiajia.lendengine.service.lendenginelog.LendengineLog;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ConvertUtils;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.loanutil.bo.CardBo;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Optional;

/**
 * @Auther: houjun
 * @Date: 2018/5/31 14:20
 * @Description:
 */
@Service
@Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
@Slf4j
public class LendRecordServiceImpl implements ILendRecordService {

    @Autowired
    protected LendengineProducer lendengineProducer;
    @Autowired
    private ILendApplyService lendApplyService;
    @Autowired
    private TLendRecordMapper lendRecordMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ILendengineLogService logService;

    @Autowired
    private LendBizCacheProxyService lendBizCacheProxyService;

    /**
     * 内层事务回滚时，避免影响到外层事务，需要使用事务传播级别 NESTED :<br/>
     * - 主事务和嵌套事务属于同一个事务<br/>
     * - 嵌套事务出错回滚不会影响到主事务<br/>
     * - 主事务回滚会将嵌套事务一起回滚了<br/>
     */
    @Override
    @Transactional(rollbackFor = RuntimeException.class, propagation = Propagation.NESTED, value = "lendengineTransactionManager")
    public void saveNoLock(LendRecord lendRecord) {
        Args.notNull(lendRecord, "lendRecord");
        TLendRecord perz = new TLendRecord();
        modelMapper.map(lendRecord, perz);
        lendRecordMapper.insertSelective(perz);
    }

    @Override
    public void update(LendRecord lendRecord) {
        Args.notNull(lendRecord, "lendRecord");
        Args.notNull(lendRecord.getBizSerial(), "bizSerial");
        Args.notNull(lendRecord.getLendStatus(), "lendStatus");
        lendRecord.setStatusDesc(TradeUtils.nvl(lendRecord.getStatusDesc(), lendRecord.getLendStatus().getCaption()));

        TLendRecordExample example = new TLendRecordExample();
        example.createCriteria().andBizSerialEqualTo(lendRecord.getBizSerial());
        TLendRecord tLendRecordSrc = fetchLendRecord(example);

        TLendRecord tLendRecord = new TLendRecord();
        tLendRecord.setLendStatus(lendRecord.getLendStatus().name());
        tLendRecord.setStatusDesc(lendRecord.getStatusDesc());
        tLendRecord.setLendSnapshot(lendRecord.getLendSnapshot());

        if (lendRecordMapper.updateByExampleSelective(tLendRecord, example) == 0) {
            //状态变更未成功
            throw ExceptionUtils.newServerException(ErrorRspCode.ORDER_LOSE_EFFICACY, lendRecord.getBizSerial());
        }
        if (StringUtils.equals(tLendRecord.getLendStatus(), tLendRecordSrc.getLendStatus())) {
            return;
        }
        //变更成功插一条变更日志
        LendengineLog lendengineLog = LendengineLog.builder()
                .bizNo(lendRecord.getBizSerial())
                .biz(LendengineLog.BIZ_LEND_RECORD)
                .action(lendRecord.getLendStatus().name())
                .actionMsg(lendRecord.getStatusDesc())
                .build();
        logService.saveLog(lendengineLog, LEConstants.SYSTEM);

        if (LendStatus.isLent(lendRecord.getLendStatus()) || LendStatus.isLendFailed(lendRecord.getLendStatus())) {
            TLendRecord srcLendRecord = safeGet(lendRecord.getBizSerial());
            this.buildAndSendLendIntervalMsg(srcLendRecord, lendRecord.getLendStatus(), lendRecord.getStatusDesc());
        }
    }

    @Override
    public void updateSnapShot(String bizSerial, String snapShot) {
        Args.notNull(bizSerial, "bizSerial");
        Args.notNull(snapShot, "snapShot");
        TLendRecordExample example = new TLendRecordExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        TLendRecord tLendRecord = new TLendRecord();
        tLendRecord.setLendSnapshot(snapShot);

        if (lendRecordMapper.updateByExampleSelective(tLendRecord, example) == 0) {
            //状态变更未成功
            throw ExceptionUtils.newServerException(ErrorRspCode.ORDER_LOSE_EFFICACY, bizSerial);
        }
        //变更成功插一条变更日志
        LendengineLog lendengineLog = LendengineLog.builder()
                .bizNo(bizSerial)
                .biz(LendengineLog.BIZ_LEND_RECORD)
                .action("updateSnapShot")
                .actionMsg("更新快照")
                .build();
        logService.saveLog(lendengineLog);
    }


    private TLendRecord fetchLendRecord(TLendRecordExample example) {
        List<TLendRecord> list = lendRecordMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(list)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_RECORD_NOT_FOUND);
        }
        return list.get(0);
    }

    @Override
    public void updateBankV2(String bizSerial, String assetBank, String assetId, String fundTag, String lendSnapshot) {
        Args.notNull(bizSerial, "bizSerial");
        Args.notNull(assetBank, "assetBank");
        Args.notNull(assetId, "assetId");

        TLendRecord srcLendRecord = safeGet(bizSerial);

        TLendRecordExample example = new TLendRecordExample();
        example.createCriteria()
                .andVersionNumberEqualTo(srcLendRecord.getVersionNumber())
                .andIdEqualTo(srcLendRecord.getId());

        TLendRecord targetLendRecord = new TLendRecord();
        targetLendRecord.setAssetBank(assetBank);
        targetLendRecord.setAssetProductId(assetId);
        targetLendRecord.setLendSnapshot(lendSnapshot);
        targetLendRecord.setFundTag(fundTag);

        if (lendRecordMapper.updateByExampleSelective(targetLendRecord, example) == 0) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ORDER_LOSE_EFFICACY, bizSerial);
        }
    }

    /**
     * 发送放款失效监控消息
     */
    public void buildAndSendLendIntervalMsg(TLendRecord tLendRecord, LendStatus status, String statusDesc) {
        try {
            long start = tLendRecord.getCreatedAt().getTime();
            long end = System.currentTimeMillis();

            LendApply lendApply = lendApplyService.getByOrderNo(tLendRecord.getOrderNo(), false);

            if (lendApply == null) {
                return;
            }

            LendIntervalMsg lendIntervalMsg = LendIntervalMsg.builder()
                    .uid(tLendRecord.getUid())
                    .assetBank(tLendRecord.getAssetBank())
                    .assetProductId(tLendRecord.getAssetProductId())
                    .bizType(tLendRecord.getBizType())
                    .interval(end - start)
                    .lendAmount(lendApply.getLendAmount())
                    .lendResult(status.name())
                    .lendResultDesc(statusDesc)
                    .lendSource(lendApply.getSource())
                    .orderNo(tLendRecord.getOrderNo())
                    .stage(lendApply.getStage())
                    .type("byAssetBank")
                    .build();
            lendengineProducer.sendLendIntervalMsg(lendIntervalMsg);
        } catch (Exception e) {
            log.warn("lendRecord 放款时效监控异常", e);
        }

    }

    @Override
    public LendRecord getByBizSerial(String bizSerial, boolean snapShot) {
        if (StringUtils.isNotBlank(bizSerial)) {
            TLendRecordExample tLendRecordExample = new TLendRecordExample();
            tLendRecordExample.createCriteria().andBizSerialEqualTo(bizSerial);
            return getLendRecord(tLendRecordExample, snapShot);
        }
        return null;
    }

    @Override
    public LendRecord getByOrderNo(String orderNo) {
        if (StringUtils.isNotBlank(orderNo)) {
            TLendRecordExample tLendRecordExample = new TLendRecordExample();
            tLendRecordExample.createCriteria().andOrderNoEqualTo(orderNo);
            tLendRecordExample.setOrderByClause("id limit 1");
            return getLendRecord(tLendRecordExample, true);
        }
        return null;
    }

    @Override
    public LendRecord getRecentlyByOrderNo(String orderNo) {
        Args.notNull("orderNo", orderNo);
        TLendRecordExample tLendRecordExample = new TLendRecordExample();
        tLendRecordExample.createCriteria().andOrderNoEqualTo(orderNo);
        tLendRecordExample.setOrderByClause("id desc limit 1");
        return getLendRecord(tLendRecordExample, true);
    }

    private LendRecord getLendRecord(TLendRecordExample tLendRecordExample, boolean snapshot) {
        List<TLendRecord> lendRecords;
        if (snapshot) {
            lendRecords = lendRecordMapper.selectByExampleWithBLOBs(tLendRecordExample);
        } else {
            lendRecords = lendRecordMapper.selectByExample(tLendRecordExample);
        }
        if (CollectionUtils.isEmpty(lendRecords)) {
            return null;
        }
        LendRecord lendRecord = new LendRecord();
        TLendRecord tLendRecord = lendRecords.get(0);
        modelMapper.map(tLendRecord, lendRecord);
        return lendRecord;
    }

    @Override
    public List<LendRecord> getListByOrderNo(String stageOrderNo, boolean fetchSnapShot) {
        Args.notNull(stageOrderNo, "stageOrderNo 不能为空");
        TLendRecordExample tLendRecordExample = new TLendRecordExample();
        tLendRecordExample.createCriteria().andOrderNoEqualTo(stageOrderNo);
        List<TLendRecord> tLendRecords;
        if (fetchSnapShot) {
            tLendRecords = lendRecordMapper.selectByExampleWithBLOBs(tLendRecordExample);
        } else {
            tLendRecords = lendRecordMapper.selectByExample(tLendRecordExample);
        }
        if (CollectionUtils.isEmpty(tLendRecords)) {
            return Lists.newArrayList();
        }
        return ConvertUtils.convertByMapper(tLendRecords, LendRecord.class, modelMapper);
    }

    @Override
    public List<TLendRecord> getRecords(String orderNo) {
        if (StringUtils.isNotBlank(orderNo)) {
            TLendRecordExample tLendRecordExample = new TLendRecordExample();
            tLendRecordExample.createCriteria().andOrderNoEqualTo(orderNo);
            List<TLendRecord> tLendRecords = lendRecordMapper.selectByExampleWithBLOBs(tLendRecordExample);
            if (CollectionUtils.isEmpty(tLendRecords)) {
                return null;
            }
            return tLendRecords;
        }
        return null;
    }

    private TLendRecord safeGet(String bizSerial) {
        TLendRecordExample tLendRecordExample = new TLendRecordExample();
        tLendRecordExample.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TLendRecord> tLendRecords = lendRecordMapper.selectByExample(tLendRecordExample);
        if (CollectionUtils.isEmpty(tLendRecords)) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ENTITY_NOT_FOUND, bizSerial);
        }

        return tLendRecords.get(0);
    }

    @Override
    public LendRecord getByOrderNo(String orderNo, String applyStatus) {
        Args.notNull(orderNo, "orderNo");
        Args.notNull(applyStatus, "applyStatus");
        TLendRecordExample tLendRecordExample = new TLendRecordExample();
        tLendRecordExample.createCriteria()
                .andOrderNoEqualTo(orderNo)
                .andLendStatusEqualTo(applyStatus);

        List<TLendRecord> tLendRecords = lendRecordMapper.selectByExampleWithBLOBs(tLendRecordExample);
        if (CollectionUtils.isEmpty(tLendRecords)) {
            return null;
        }

        return modelMapper.map(tLendRecords.get(0), LendRecord.class);
    }

    @Override
    public List<TLendRecord> getRecordsForConfirmLimit(String begin, String end, String status) {
        List<TLendRecord> records = lendRecordMapper.queryRecordsForConfirmLimit(begin, end, status);

        return records;
    }

    @Override
    public List<LendRecordResp> getListByOrderNoOrBizSerial(String orderNo) {
        if (StringUtils.isEmpty(orderNo)) {
            return Lists.newArrayList();
        }
        TLendRecordExample tLendRecordExample = new TLendRecordExample();
        TLendRecordExample.Criteria criteria = tLendRecordExample.createCriteria();
        criteria.andOrderNoEqualTo(orderNo);
        List<TLendRecord> tendRecords = lendRecordMapper.selectByExample(tLendRecordExample);
        if (CollectionUtils.isEmpty(tendRecords)) {
            return Lists.newArrayList();
        }
        return JSON.parseArray(JSON.toJSONString(tendRecords, SerializerFeature.DisableCircularReferenceDetect), LendRecordResp.class);
    }

    @Override
    public OrderInfoResp getOrderInfo(String orderNo) {
        OrderInfoResp orderInfoResp = OrderInfoResp.builder().stageOrderNo(orderNo).build();

        LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
        if (lendApply == null) {
            return orderInfoResp;
        }

        // 否见通用信息
        orderInfoResp = OrderInfoResp.builder()
                .stage(lendApply.getStage())
                .lendAmount(lendApply.getLendAmount())
                .lnRate(lendApply.getLendFeeRate())
                .annualFeeRate(lendApply.getLendFeeRate())
                .lendSource(lendApply.getSource())
                .applyStatus(lendApply.getApplyStatus().name())
                .uid(lendApply.getUid())
                .bizSerial(lendApply.getBizSerial())
                .stageOrderNo(lendApply.getOrderNo())
                .comUseType(lendApply.getLendPurpose())
                .auditTime(lendApply.getUpdatedAt())
                .build();
        fillWithCardInfo(orderInfoResp, lendApply);
        return orderInfoResp;
    }

    /**
     * 填充卡信息
     *
     * @param orderInfoResp
     * @param lendApply
     */
    private void fillWithCardInfo(OrderInfoResp orderInfoResp, LendApply lendApply) {
        try {
            //构建卡相关信息
            Optional<CardBo> lendCard =
                    Optional.ofNullable(lendBizCacheProxyService.safetyLendCard(lendApply.getBizSerial(),
                            lendApply.getLendCardId()
                            , null));
            Optional<CardBo> repayCard =
                    Optional.ofNullable(lendBizCacheProxyService.safetyRepayCard(lendApply.getBizSerial(),
                            lendApply.getRepayCardId(), null));

            orderInfoResp.setLendCardNo(lendCard.map(CardBo::getCardNo).orElse(null));
            orderInfoResp.setLendCardReservedPhone(lendCard.map(CardBo::getMobile).orElse(null));
            orderInfoResp.setRepayCardNo(repayCard.map(CardBo::getCardNo).orElse(null));

            orderInfoResp.setRepayCardReservedPhone(repayCard.map(CardBo::getMobile).orElse(null));
        } catch (Exception e) {
            log.error("fillWithCardInfo have error", e);
        }
    }

}
