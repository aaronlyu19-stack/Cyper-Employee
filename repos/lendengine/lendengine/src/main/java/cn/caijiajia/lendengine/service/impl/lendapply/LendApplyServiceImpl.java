package cn.caijiajia.lendengine.service.impl.lendapply;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.constant.LEConstants;
import cn.caijiajia.lendengine.common.mq.LendIntervalMsg;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.domain.TLendRecord;
import cn.caijiajia.lendengine.domain.TLendRecordExample;
import cn.caijiajia.lendengine.lendapply.util.LendStatusConditionUtils;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.mapper.TLendRecordMapper;
import cn.caijiajia.lendengine.producer.LendengineProducer;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendenginelog.ILendengineLogService;
import cn.caijiajia.lendengine.service.lendenginelog.LendengineLog;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.lendengine.util.IDUtils;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.tradecommon.tradeutil.ConvertUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 借款申请实现类
 *
 * @author guoxijin
 * @date 2018/5/18 14:28
 */
@Slf4j
@Service
public class LendApplyServiceImpl implements ILendApplyService {

    @Autowired
    protected LendengineProducer lendengineProducer;

    @Autowired
    private TLendApplyMapper tLendApplyMapper;

    @Autowired
    private TLendRecordMapper tLendRecordMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private ILendengineLogService iLendengineLogService;

    @Autowired
    private IExtendService iExtendService;

    @Override
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public void saveNewV2(LendApply lendApply, String operator) {
        Args.notNull(lendApply, "lendApply");
        Args.notNull(lendApply.getLendApplyNo(), "lendApplyNo");
        saveNew(lendApply, operator, lendApply.getLendApplyNo());
    }

    private void saveNew(LendApply lendApply, String operator, String lendApplyNo) {
        //没有订单号先放applyNo
        if (StringUtils.isBlank(lendApply.getOrderNo())) {
            lendApply.setOrderNo(lendApplyNo);
        }
        TLendApply tLendApply = new TLendApply();
        modelMapper.map(lendApply, tLendApply);

        tLendApply.setLendApplyNo(lendApplyNo);
        tLendApply.setCreateBy(operator);
        tLendApply.setUpdateBy(operator);
        //save Extend
        if (lendApply.getExtField() != null) {
            String extNo = IDUtils.genId();
            iExtendService.save(extNo, JSON.toJSONString(lendApply.getExtField()));
            tLendApply.setExtNo(extNo);
        }

        tLendApplyMapper.insertSelective(tLendApply);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
    public void updateStatus(String orderNo, LendApplyStatus status, String statusDesc, String operator) throws CjjServerException {
        Args.notNull(orderNo, "orderNo");
        Args.notNull(status, "status");

        TLendApply srcTLendApply = safeGetByOrderNo(orderNo);

        updateStatus(srcTLendApply, status, statusDesc, operator);
    }

    @Override
    public void updateStatusNoLockByOrderNo(LendApplyStatus applyStatus, String desc, String orderNo) throws CjjServerException {
        Args.notNull(applyStatus, "applyStatus");
        Args.notNull(orderNo, "orderNo");
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        tLendApplyExample.createCriteria()
                .andOrderNoEqualTo(orderNo);
        TLendApply tLendApply = new TLendApply();
        tLendApply.setApplyStatus(applyStatus.name());
        if (StringUtils.isBlank(desc)) {
            desc = applyStatus.getCaption();
        }
        tLendApply.setStatusDesc(desc);
        if (tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample) == 0) {
            //状态变更未成功
            throw ExceptionUtils.newServerException(ErrorRspCode.ORDER_LOSE_EFFICACY, orderNo);
        }
        //变更成功插一条变更日志
        LendengineLog lendengineLog = LendengineLog.builder()
                .bizNo(orderNo)
                .biz(LendengineLog.BIZ_LEND_APPLY)
                .action(applyStatus.name())
                .actionMsg(desc)
                .build();
        iLendengineLogService.saveLog(lendengineLog, LEConstants.SYSTEM);
    }

    @Override
    @Transactional(rollbackFor = Exception.class, value = "lendengineTransactionManager")
    public void updateStatusBySerial(String bizSerial, LendApplyStatus status, String statusDesc, String operator) throws CjjServerException {
        Args.notNull(bizSerial, "bizSerial");
        Args.notNull(status, "status");

        TLendApply srcTLendApply = safeGetByBizSerial(bizSerial);

        updateStatus(srcTLendApply, status, statusDesc, operator);
    }

    private void updateStatus(TLendApply srcTLendApply, LendApplyStatus status, String statusDesc, String operator) {
        // 状态相同直接返回(允许审核中状态的描述变更)
        if (StringUtils.equals(srcTLendApply.getApplyStatus(), status.toString()) &&
                (!LendApplyStatus.isAuditing(status) || (LendApplyStatus.isAuditing(status) && StringUtils.equals(srcTLendApply.getApplyStatus(), statusDesc)))) {
            return;
        }

        // 审核拒绝,已放款,取消 状态不可再被变更
        if (LendApplyStatus.isRejected(srcTLendApply.getApplyStatus()) || LendApplyStatus.isLent(srcTLendApply.getApplyStatus())
                || LendApplyStatus.isCanceled(srcTLendApply.getApplyStatus())) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ILLEGAL_STATUS_UPDATE, srcTLendApply.getOrderNo(), srcTLendApply.getApplyStatus(), status);
        }

        //错误状态
        boolean illegalStatus = true;
        //初始化 只能转变为 确认和取消
        if (LendApplyStatus.isInit(srcTLendApply.getApplyStatus())) {
            if (LendApplyStatus.isCanceled(status) || LendApplyStatus.isConfirmed(status) || LendApplyStatus.isLendFailed(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isConfirmed(srcTLendApply.getApplyStatus())) {
            if (LendApplyStatus.isAudited(status) || LendApplyStatus.isAuditing(status) || LendApplyStatus.isRejected(status) || LendApplyStatus.isLendFailed(status)
                    || LendApplyStatus.isLent(status) || LendApplyStatus.isPayOff(status) || LendApplyStatus.isSigning(status) || LendApplyStatus.isCrediting(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isSigning(srcTLendApply.getApplyStatus())) {
            if (LendApplyStatus.isAudited(status) || LendApplyStatus.isAuditing(status) || LendApplyStatus.isRejected(status) || LendApplyStatus.isLendFailed(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isAuditing(srcTLendApply.getApplyStatus())) {
            if (LendApplyStatus.isAudited(status) || LendApplyStatus.isRejected(status) || LendApplyStatus.isLendFailed(status) || LendApplyStatus.isCrediting(status) || LendApplyStatus.isAuditing(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isAudited(srcTLendApply.getApplyStatus())) {
            if (LendApplyStatus.isLending(status) || LendApplyStatus.isLendFailed(status) || LendApplyStatus.isLent(status) || LendApplyStatus.isLendHold(status)
                    || LendApplyStatus.isPayOff(status) || LendApplyStatus.isCrediting(status) || LendApplyStatus.isEquityHold(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isLending(srcTLendApply.getApplyStatus())) {
            if (LendApplyStatus.isRejected(status) || LendApplyStatus.isLendFailed(status) || LendApplyStatus.isLent(status) || LendApplyStatus.isPayOff(status) || LendApplyStatus.isCrediting(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isLendFailed(srcTLendApply.getApplyStatus())) {
            if (LendApplyStatus.isLending(status) || LendApplyStatus.isLent(status) || LendApplyStatus.isPayOff(status) || LendApplyStatus.isCrediting(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isLendHold(srcTLendApply.getApplyStatus())) {
            illegalStatus = false;
        } else if (LendApplyStatus.isCrediting(srcTLendApply.getApplyStatus())) {
            // 轻资产轮询场景，授信后允许放款，可以修改成lending
            if (LendApplyStatus.isAuditing(status) || LendApplyStatus.isLendFailed(status) || LendApplyStatus.isRejected(status) || LendApplyStatus.isLending(status)) {
                illegalStatus = false;
            }
        } else if (LendApplyStatus.isEquityHold(srcTLendApply.getApplyStatus())) {
            // 轻资产轮询场景，授信后允许放款，可以修改成lending
            if (LendApplyStatus.isPushHold(status) || LendApplyStatus.isLending(status)) {
                illegalStatus = false;
            }
        }

        if (illegalStatus) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ILLEGAL_STATUS_UPDATE, srcTLendApply.getOrderNo(), srcTLendApply.getApplyStatus(), status);
        }

        //更新状态   并且记录操作日志
        TLendApplyExample tLendApplyUpdateExample = new TLendApplyExample();
        tLendApplyUpdateExample.createCriteria().andVersionNumberEqualTo(srcTLendApply.getVersionNumber())
                .andIdEqualTo(srcTLendApply.getId());

        TLendApply tLendApply = new TLendApply();
        tLendApply.setApplyStatus(status.toString());
        tLendApply.setStatusDesc(StringUtils.left(statusDesc, 60));
        tLendApply.setUpdateBy(operator);

        if (tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyUpdateExample) == 0) {
            //状态变更未成功
            throw ExceptionUtils.newServerException(ErrorRspCode.ORDER_LOSE_EFFICACY, srcTLendApply.getOrderNo());
        }

        //变更成功插一条变更日志
        LendengineLog lendengineLog = LendengineLog.builder()
                .bizNo(srcTLendApply.getLendApplyNo())
                .biz(LendengineLog.BIZ_LEND_APPLY)
                .action(status.toString())
                .actionMsg(statusDesc)
                .build();
        iLendengineLogService.saveLog(lendengineLog, operator);

        if (LendApplyStatus.isLent(status) || LendApplyStatus.isLendFailed(status) || LendApplyStatus.isRejected(status)) {
            this.buildAndSendLendIntervalMsg(srcTLendApply, status, statusDesc);
        }
    }

    /**
     * 发送放款时效监控消息
     */
    public void buildAndSendLendIntervalMsg(TLendApply tLendApply, LendApplyStatus status, String statusDesc) {
        try {
            long start = tLendApply.getCreatedAt().getTime();
            long end = System.currentTimeMillis();
            LendIntervalMsg lendIntervalMsg = LendIntervalMsg.builder()
                    .uid(tLendApply.getUid())
                    .assetBank(tLendApply.getAssetBank())
                    .assetProductId(tLendApply.getAssetProductId())
                    .bizType(tLendApply.getBizType())
                    .interval(end - start)
                    .lendAmount(tLendApply.getLendAmount())
                    .lendResult(status.name())
                    .lendResultDesc(statusDesc)
                    .lendSource(tLendApply.getSource())
                    .orderNo(tLendApply.getOrderNo())
                    .stage((int) tLendApply.getStage())
                    .type("byOrder")
                    .build();
            lendengineProducer.sendLendIntervalMsg(lendIntervalMsg);
        } catch (Exception e) {
            log.warn("lendApply 放款时效监控异常", e);
        }

    }

    @Override
    public LendApply getByOrderNo(String orderNo, boolean fetchExtField) {
        if (StringUtils.isNotBlank(orderNo)) {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria().andOrderNoEqualTo(orderNo);
            List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(tLendApplyExample);
            if (CollectionUtils.isEmpty(tLendApplies)) {
                return null;
            }
            LendApply lendApply = LendApply.builder().build();
            modelMapper.map(tLendApplies.get(0), lendApply);
            lendApply.setExtField(getExtField(tLendApplies.get(0), fetchExtField));
            return lendApply;
        }
        return null;
    }

    @Override
    public LendApply getByBizSerial(String bizSerial, boolean fetchExtField) {
        if (StringUtils.isNotBlank(bizSerial)) {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria().andBizSerialEqualTo(bizSerial);
            List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(tLendApplyExample);
            if (CollectionUtils.isEmpty(tLendApplies)) {
                return null;
            }
            LendApply lendApply = LendApply.builder().build();
            modelMapper.map(tLendApplies.get(0), lendApply);
            lendApply.setExtField(getExtField(tLendApplies.get(0), fetchExtField));
            return lendApply;
        }
        return null;
    }

    /**
     * 兼容未引入 parentBizSerial逻辑
     *
     * @param bizSerial         业务流水号
     * @param fetchExtField     是否拉取扩展信息
     * @return  申请信息
     */
    @Override
    public LendApply getByBizSerialCompatible(String bizSerial, boolean fetchExtField) {
        if (StringUtils.isNotBlank(bizSerial)) {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria().andParentBizSerialEqualTo(bizSerial);
            tLendApplyExample.setOrderByClause("created_at DESC");            //根据父bizSerial查询 的结果可能是多个，取最新一个订单的结果返回

            List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(tLendApplyExample);
            if (CollectionUtils.isEmpty(tLendApplies)) {
                return getByBizSerial(bizSerial, fetchExtField);
            }

            LendApply lendApply = LendApply.builder().build();
            modelMapper.map(tLendApplies.get(0), lendApply);
            lendApply.setExtField(getExtField(tLendApplies.get(0), fetchExtField));
            return lendApply;
        }
        return null;
    }

    /**
     * 批量查询 根据parentBizSerial
     *
     * @param bizSerialList     业务流水号列表
     * @return  申请信息列表
     */
    @Override
    public List<LendApply> getByBizSerialList(List<String> bizSerialList) {
        if (!CollectionUtils.isEmpty(bizSerialList)) {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria().andParentBizSerialIn(bizSerialList);
            List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(tLendApplyExample);
            log.info("tLendApplies返回:{}", JSON.toJSONString(tLendApplies));
            if (!CollectionUtils.isEmpty(tLendApplies)) {
                List<LendApply> lendApplyList = Lists.newArrayList();
                tLendApplies.forEach(x -> {
                    LendApply lendApply = LendApply.builder().build();
                    modelMapper.map(x, lendApply);
                    lendApplyList.add(lendApply);
                });
                log.info("lendApplyList返回:{}", JSON.toJSONString(lendApplyList));
                return lendApplyList;
            }
        }
        return null;
    }

    /**
     * 兼容未引入 parentBizSerial逻辑
     *
     * @param orderNo           订单号
     * @param fetchExtField     是否拉取扩展信息
     * @return      申请信息
     */
    @Override
    public LendApply getByOrderNoCompatible(String orderNo, boolean fetchExtField) {
        LendApply lendApply = getByOrderNo(orderNo, fetchExtField);
        if (lendApply == null) {
            return null;
        }
        LendApply compatibleLendApply = getByBizSerialCompatible(lendApply.getParentBizSerial(), fetchExtField);

        if (compatibleLendApply != null) {
            return compatibleLendApply;
        }
        return lendApply;
    }

    @Override
    public void switchAssetV2(String bizSerial, String bank, String assetId, String operator) {
        Args.notNull(bizSerial, "bizSerial");
        Args.notNull(bank, "bank");
        Args.notNull(assetId, "assetId");

        TLendApply srcTLendApply = safeGetByBizSerial(bizSerial);

        TLendApplyExample example = new TLendApplyExample();
        example.createCriteria()
                .andVersionNumberEqualTo(srcTLendApply.getVersionNumber())
                .andIdEqualTo(srcTLendApply.getId());

        TLendApply tLendApply = new TLendApply();
        tLendApply.setAssetBank(bank);
        tLendApply.setAssetProductId(assetId);
        tLendApply.setUpdateBy(operator);

        if (tLendApplyMapper.updateByExampleSelective(tLendApply, example) == 0) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ORDER_LOSE_EFFICACY, bizSerial);
        }

        //变更成功插一条变更日志
        LendengineLog lendengineLog = LendengineLog.builder()
                .bizNo(srcTLendApply.getLendApplyNo())
                .biz(LendengineLog.BIZ_LEND_APPLY)
                .action("switchAsset")
                .actionMsg(String.format("原值%s:%s,新值%s:%s", srcTLendApply.getAssetBank(),
                        srcTLendApply.getAssetProductId(), bank, assetId))
                .build();
        iLendengineLogService.saveLog(lendengineLog, operator);
    }

    @Override
    public void updateFeeRate(String orderNo, BigDecimal lendFeeRate, BigDecimal customerIrr, BigDecimal feeRate) {
        try {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria()
                    .andOrderNoEqualTo(orderNo);
            TLendApply tLendApply = new TLendApply();
            tLendApply.setLendFeeRate(lendFeeRate);
            tLendApply.setCustomerIrr(customerIrr);
            tLendApply.setFeeRate(feeRate);
            tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample);
        } catch (Exception e) {
            log.warn("更新年化费率失败...orderNo:{}", orderNo, e);
        }
    }

    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    @Override
    public void updateLendAmount(String orderNo, Integer lendAmount) {
        try {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria()
                    .andOrderNoEqualTo(orderNo);
            TLendApply tLendApply = new TLendApply();
            tLendApply.setLendAmount(lendAmount);
            tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample);
            TLendRecordExample tLendRecordExample = new TLendRecordExample();
            tLendRecordExample.createCriteria()
                    .andOrderNoEqualTo(orderNo);
            TLendRecord tLendRecord = new TLendRecord();
            tLendRecord.setLendAmount(lendAmount);
            tLendRecordMapper.updateByExampleSelective(tLendRecord, tLendRecordExample);
        } catch (Exception e) {
            log.warn("更新借款金额失败...orderNo:{}", orderNo, e);
            throw new CjjClientException(e);
        }
    }

    @Override
    public void updateBizTypeTag(String orderNo, String bizTypeTag) {
        try {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria()
                    .andOrderNoEqualTo(orderNo);
            TLendApply tLendApply = new TLendApply();
            tLendApply.setBizTypeTag(bizTypeTag);
            tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample);
        } catch (Exception e) {
            log.warn("更新bizTypeTag...orderNo:{}", orderNo, e);
            throw new CjjClientException(e);
        }
    }

    @Override
    public void updateApplyByApplyNo(String applyNo, LendApplyStatus status, String orderNo, String statusDesc) {
        try {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria()
                    .andLendApplyNoEqualTo(applyNo);
            TLendApply tLendApply = new TLendApply();
            if (status != null) {
                tLendApply.setApplyStatus(status.name());
            }
            tLendApply.setOrderNo(orderNo);
            tLendApply.setStatusDesc(statusDesc);
            tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample);
        } catch (Exception e) {
            log.warn("根据applyNo更新apply表失败...applyNo:{}", applyNo, e);
        }
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, value = "lendengineTransactionManager")
    public boolean safeUpdateApplyStatus(String bizSerial, LendApplyStatus targetStatus, LendApplyStatus sourceStatus, String statusDesc, Date holdTime, String applyNo, String actBizSerial) {
        //状态相同直接返回
        if (StringUtils.equals(sourceStatus.name(), targetStatus.toString())) {
            return false;
        }

        //错误状态
        boolean illegalStatus = LendApplyStatus.isLendFailed(sourceStatus)      //如果订单已经到达终态，调用此方法将拒绝更新
                || LendApplyStatus.isLent(sourceStatus) || LendApplyStatus.isPayOff(sourceStatus);

        if (illegalStatus) {
            return false;
        }

        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        tLendApplyExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andApplyStatusEqualTo(sourceStatus.name());
        TLendApply tLendApply = new TLendApply();
        tLendApply.setStatusDesc(StringUtils.left(statusDesc, 60));
        tLendApply.setApplyStatus(targetStatus.name());
        if (holdTime != null) {
            tLendApply.setHoldTime(holdTime);
        }
        //变更成功插一条变更日志
        LendengineLog lendengineLog = LendengineLog.builder()
                .bizNo(StringUtils.isBlank(actBizSerial) ? applyNo : actBizSerial)
                .biz(StringUtils.isBlank(actBizSerial) ? LendengineLog.BIZ_LEND_APPLY : LendengineLog.BIZ_LEND_RECORD)
                .action(targetStatus.name())
                .actionMsg(statusDesc)
                .build();
        iLendengineLogService.saveLog(lendengineLog);
        return 1 == tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample);
    }

    private TLendApply safeGetByOrderNo(String orderNo) {
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        tLendApplyExample.createCriteria().andOrderNoEqualTo(orderNo);
        List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(tLendApplyExample);
        if (CollectionUtils.isEmpty(tLendApplies)) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ENTITY_NOT_FOUND, orderNo);
        }

        return tLendApplies.get(0);

    }

    private TLendApply safeGetByBizSerial(String bizSerial) {
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        tLendApplyExample.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TLendApply> tLendApplies = tLendApplyMapper.selectByExample(tLendApplyExample);
        if (CollectionUtils.isEmpty(tLendApplies)) {
            throw ExceptionUtils.newServerException(ErrorRspCode.ENTITY_NOT_FOUND, bizSerial);
        }

        return tLendApplies.get(0);

    }

    /**
     * 获取大字段内容
     */
    public Map<String, Object> getExtField(TLendApply tLendApply, boolean fetchExtContent) {
        Map<String, Object> extContent = Maps.newHashMap();
        if (fetchExtContent) {
            String content = iExtendService.getContent(tLendApply.getExtNo());
            if (content != null)
                extContent = JSON.parseObject(content, Map.class);
        }
        return extContent;
    }

    @Override
    public List<TLendApply> getLendApplies(String orderNo) {
        Args.notNull(orderNo, "orderNo");
        LendengineBaseResp lendengineBaseResp = new LendengineBaseResp();
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        tLendApplyExample.createCriteria().andOrderNoEqualTo(orderNo);
        return tLendApplyMapper.selectByExample(tLendApplyExample);
    }

    @Override
    public List<TLendApply> queryLendApply(String uid, String applyStatus, String assetId, Date startTime, Date endTime) {
        if (StringUtils.isBlank(uid)) {
            return Collections.emptyList();
        }
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        TLendApplyExample.Criteria criteria = tLendApplyExample.createCriteria()
                .andUidEqualTo(uid);
        if (StringUtils.isNotBlank(applyStatus)) {
            criteria.andApplyStatusEqualTo(applyStatus);
        }
        if (StringUtils.isNotBlank(assetId)) {
            criteria.andAssetProductIdEqualTo(assetId);
        }
        if (startTime != null) {
            criteria.andApplyTimeGreaterThanOrEqualTo(startTime);
        }
        if (endTime != null) {
            criteria.andApplyTimeLessThanOrEqualTo(endTime);
        }
        return tLendApplyMapper.selectByExample(tLendApplyExample);
    }

    @Override
    public List<LendApply> queryRebuildOrdersByUid(String uid) {
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        if (StringUtils.isBlank(uid)) {
            return Collections.emptyList();
        }
        tLendApplyExample.createCriteria()
                .andParentBizSerialIsNotNull()
                .andAccountTypeNotIn(Lists.newArrayList("ENJOY_PAY", "FUN_PAY"))
                .andUidEqualTo(uid);
        return ConvertUtils.convertByMapper(tLendApplyMapper.selectByExample(tLendApplyExample), LendApply.class, modelMapper);
    }

    @Override
    public int countLightPreLoanNotTerminal(String uid) {
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        Args.notNull(uid, "uid");

        tLendApplyExample.createCriteria()
                .andUidEqualTo(uid)
                .andLendTypeEqualTo(LendTypeCode.LIGHT_PRELOAN.name())
                .andApplyStatusNotIn(LendStatusConditionUtils.LEND_APPLY_STATUS_SET_FOR_LEND_APPLY_COMPLETED.stream()
                        .map(LendApplyStatus::name)
                        .collect(Collectors.toList()));

        return tLendApplyMapper.countByExample(tLendApplyExample);

    }

    @Override
    public void updateCutLineMode(String applyNo, String cutLineMode) {
        try {
            TLendApplyExample tLendApplyExample = new TLendApplyExample();
            tLendApplyExample.createCriteria()
                    .andLendApplyNoEqualTo(applyNo);
            TLendApply tLendApply = new TLendApply();
            tLendApply.setCutLineMode(cutLineMode);
            tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample);
        } catch (Exception e) {
            log.warn("根据applyNo更新apply表失败...applyNo:{}", applyNo, e);
        }
    }

    @Override
    public int updateByApplyNo(LendApply lendApply) {
        String applyNo = lendApply.getLendApplyNo();
        TLendApplyExample tLendApplyExample = new TLendApplyExample();
        tLendApplyExample.createCriteria()
                .andLendApplyNoEqualTo(applyNo);
        TLendApply tLendApply = new TLendApply();
        tLendApply.setCustomerIrr(lendApply.getCustomerIrr());
        tLendApply.setLendFeeRate(lendApply.getLendFeeRate());
        tLendApply.setBizTypeTag(lendApply.getBizTypeTag());
        return tLendApplyMapper.updateByExampleSelective(tLendApply, tLendApplyExample);
    }
}
