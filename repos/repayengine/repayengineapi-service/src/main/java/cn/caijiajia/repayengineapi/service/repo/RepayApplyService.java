package cn.caijiajia.repayengineapi.service.repo;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengineapi.bo.RepayApply;
import cn.caijiajia.repayengineapi.bo.RepayApplyPayItem;
import cn.caijiajia.repayengineapi.bo.RepayApplyStagePlanItem;
import cn.caijiajia.repayengineapi.repository.dto.*;
import cn.caijiajia.repayengineapi.repository.mapper.TRepayApplyMapper;
import cn.caijiajia.repayengineapi.repository.mapper.TRepayApplyPayItemMapper;
import cn.caijiajia.repayengineapi.repository.mapper.TRepayApplyStagePlanItemMapper;
import cn.caijiajia.repayengineapi.utils.ConvertUtil;
import cn.caijiajia.repayengineapi.utils.REExceptionUtil;
import cn.caijiajia.tradecommon.tradeutil.Args;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 还款申请单
 * @description: 还款申请单
 * @author: wuqingwu
 * @create: 2024/09/23 11:00
 */
@Slf4j
@Service
public class RepayApplyService{

    @Autowired
    private TRepayApplyMapper tRepayApplyMapper;

    @Autowired
    private TRepayApplyPayItemMapper tRepayApplyPayItemMapper;

    @Autowired
    private TRepayApplyStagePlanItemMapper tRepayApplyStagePlanItemMapper;


    @Autowired
    private ModelMapper modelMapper;

    /**
     * 保存还款申请记录
     * @param repayApply 还款申请
     * @return 申请流水号
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager0")
    public String insertRepay(RepayApply repayApply) {
        Args.notNull(repayApply, "repayApply");
        TRepayApply insertRecord = new TRepayApply();
        modelMapper.map(repayApply, insertRecord);
        insertRecord.setRepayLockSerial(repayApply.getRepayApplyNo());
        insertRecord.setStatusDesc(repayApply.getRepayStatus().getCaption());
        Map<String,String> extMap = ObjectUtils.defaultIfNull(repayApply.getExtInfoMap(), Maps.newHashMap());
        insertRecord.setExtField(JSON.toJSONString(extMap));
        tRepayApplyMapper.insertSelective(insertRecord);

        List<RepayApplyStagePlanItem> stagePlanItemList = repayApply.getStagePlanItemList();
        if (CollectionUtils.isNotEmpty(stagePlanItemList)) {
            List<TRepayApplyStagePlanItem> stagePlanItems = ConvertUtil.convert(stagePlanItemList,
                    source -> {
                        TRepayApplyStagePlanItem target = new TRepayApplyStagePlanItem();
                        modelMapper.map(source, target);
                        target.setRepayApplyNo(insertRecord.getRepayApplyNo());
                        return target;
                    });
            tRepayApplyStagePlanItemMapper.insertBatch(stagePlanItems);
        }
        List<RepayApplyPayItem> payItemList = repayApply.getPayItemList();
        if (CollectionUtils.isNotEmpty(payItemList)) {
            List<TRepayApplyPayItem> payItems =
                    ConvertUtil.convert(payItemList, source -> {
                        TRepayApplyPayItem target = new TRepayApplyPayItem();
                        modelMapper.map(source, target);
                        target.setRepayApplyNo(insertRecord.getRepayApplyNo());
                        return target;
                    });
            tRepayApplyPayItemMapper.insertBatch(payItems);
        }
        return insertRecord.getRepayApplyNo();
    }


    /**
     * 查询还款申请
     * @param bizSerial 流水号
     * @param fetchItems 是否查询订单及支付信息
     * @return 还款申请
     */
    public RepayApply getByBizSerial(String bizSerial, Boolean fetchItems) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TRepayApply> tRepayApplies = tRepayApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepayApplies)) {
            return null;
        }
        TRepayApply tRepayApply = tRepayApplies.get(0);
        RepayApply repayApply = convertRepayApply(tRepayApply);
        if (fetchItems) {
            TRepayApplyPayItemExample payItemExample = new TRepayApplyPayItemExample();
            payItemExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
            List<TRepayApplyPayItem> tRepayApplyPayItems = tRepayApplyPayItemMapper.selectByExample(payItemExample);
            List<RepayApplyPayItem> payItems =
                    ConvertUtil.convertByMapper(tRepayApplyPayItems, RepayApplyPayItem.class, modelMapper);
            TRepayApplyStagePlanItemExample stagePlanItemExample = new TRepayApplyStagePlanItemExample();
            stagePlanItemExample.createCriteria().andRepayApplyNoEqualTo(repayApply.getRepayApplyNo());
            List<TRepayApplyStagePlanItem> tRepayApplyStagePlanItems =
                    tRepayApplyStagePlanItemMapper.selectByExample(stagePlanItemExample);
            List<RepayApplyStagePlanItem> stagePlanItems =
                    ConvertUtil.convertByMapper(tRepayApplyStagePlanItems, RepayApplyStagePlanItem.class, modelMapper);
            repayApply.setPayItemList(payItems);
            repayApply.setStagePlanItemList(stagePlanItems);
        }
        return repayApply;
    }

    /**
     * 更新状态和金额
     * @param repayApplyNo 流水号
     * @param successAmount 成功金额
     * @param status 还款状态
     */
    public void updateAmountAndStatus(String repayApplyNo, Integer successAmount, RepayStatus status){
        Args.notNull(repayApplyNo, "repayApplyNo");
        TRepayApply sourceRepayApply = getTRepayApplyWithEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo)
                .andEdtionEqualTo(sourceRepayApply.getEdtion());
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepaySuccessAmount(successAmount);
        tRepayApply.setRepayFailureAmount(Math.max(IntegerUtil.subtract(successAmount,sourceRepayApply.getRepayAmount()),0));
        tRepayApply.setRepayStatus(status == null ? null : status.name());
        tRepayApply.setStatusDesc(status == null ? null : status.getCaption());
        tRepayApply.setEdtion(sourceRepayApply.getEdtion());
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        checkUpdateResult(repayApplyNo, count);
    }


    /**
     * 还款申请置为失败
     * @param bizSerial 流水号
     * @param message 描述
     * @return 是否完成
     */
    public boolean initAbortByBizSerial(String bizSerial, String message){
        Args.notNull(bizSerial, "bizSerial");
        TRepayApply tRepayApplySource = getTRepayApplyWithBizSerialEdition(bizSerial);
        if (tRepayApplySource == null 
                || (!RepayStatus.INIT.name().equals(tRepayApplySource.getRepayStatus()) && !RepayStatus.PROCESSING.name().equals(tRepayApplySource.getRepayStatus()))) {
            return false;
        }
        Integer edition = tRepayApplySource.getEdtion();
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepayStatus(RepayStatus.INIT_ABORT.name());
        String statusDesc = RepayStatus.INIT_ABORT.getCaption() + message;
        tRepayApply.setStatusDesc(statusDesc.substring(0, Math.min(statusDesc.length(), 128)));
        tRepayApply.setEdtion(edition);
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        return count > 0;
    }

    /**
     * 更新状态
     * @param repayApplyNo 还款流水号
     * @param status 状态
     * @param statusDesc 状态描述
     */
    public void updateStatus(String repayApplyNo, RepayStatus status, String statusDesc) {
        Args.notNull(repayApplyNo, "repayApplyNo");
        Args.notNull(status, "status");
        TRepayApply tRepayApplySource = getTRepayApplyWithEdition(repayApplyNo);
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        TRepayApply tRepayApply = new TRepayApply();
        tRepayApply.setRepayStatus(status.toString());
        tRepayApply.setStatusDesc(StringUtils.left(statusDesc, 128));
        tRepayApply.setEdtion(tRepayApplySource.getEdtion());
        if (tRepayApply.getStatusDesc() == null && tRepayApply.getRepayStatus() != null) {
            tRepayApply.setStatusDesc(status.getCaption());
        }
        int count = tRepayApplyMapper.updateByExampleSelective(tRepayApply, example);
        checkUpdateResult(repayApplyNo, count);
    }


    /**
     * 获取还款申请
     * @param repayApplyNo 流水号
     * @return 还款申请单
     */
    private TRepayApply getTRepayApplyWithEdition(String repayApplyNo) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andRepayApplyNoEqualTo(repayApplyNo);
        List<TRepayApply> tRepayApplyList = tRepayApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepayApplyList)) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_DATA_TABLE_NOT_FOUND,
                    "repayApplyNo:" + repayApplyNo);
        }
        return tRepayApplyList.get(0);
    }


    /**
     * 对象转换
     * @param tRepayApply 原始还款单
     * @return 还款单
     */
    private RepayApply convertRepayApply(TRepayApply tRepayApply) {
        RepayApply repayApply = new RepayApply();
        modelMapper.map(tRepayApply, repayApply);
        repayApply.setExtInfoMap(ConvertUtil.convertExtInfo(tRepayApply.getExtField()));
        return repayApply;
    }

    /**
     * 获取还款申请单
     * @param bizSerial 流水号
     * @return 还款申请单
     */
    private TRepayApply getTRepayApplyWithBizSerialEdition(String bizSerial) {
        TRepayApplyExample example = new TRepayApplyExample();
        example.createCriteria().andBizSerialEqualTo(bizSerial);
        List<TRepayApply> tRepayApplyList = tRepayApplyMapper.selectByExample(example);
        if (CollectionUtils.isEmpty(tRepayApplyList)) {
            return null;
        }
        return tRepayApplyList.get(0);
    }

    /**
     * 校验更新结果
     * @param repayApplyNo 流水号
     * @param count 处理数量
     */
    private void checkUpdateResult(String repayApplyNo, int count) {
        if (count < 1) {
            throw REExceptionUtil.newServerException(ErrorCode.REPAY_DATA_TABLE_UPDATE_ERROR,
                    "repayApplyNo:" + repayApplyNo);
        }
    }

}
