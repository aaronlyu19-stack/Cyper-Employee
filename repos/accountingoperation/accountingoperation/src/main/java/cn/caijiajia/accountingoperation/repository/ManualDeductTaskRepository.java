package cn.caijiajia.accountingoperation.repository;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bo.JobCommonBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.DeductDetailBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskDetailBo;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskRequestBo;
import cn.caijiajia.accountingoperation.common.bo.querycard.CardInfoOutResult;
import cn.caijiajia.accountingoperation.common.constants.manualdeduct.ManualDeductTaskStatus;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.accountingoperation.domain.*;
import cn.caijiajia.accountingoperation.mapper.ManualDeductTaskDetailMapper;
import cn.caijiajia.accountingoperation.mapper.ManualDeductTaskMapper;
import cn.caijiajia.accountingoperation.mapper.ManualDeductTaskRequestMapper;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/2 09:57
 */
@Repository
@Slf4j
public class ManualDeductTaskRepository {

    @Autowired
    private ManualDeductTaskRequestMapper manualDeductTaskRequestMapper;

    @Autowired
    private ManualDeductTaskMapper manualDeductTaskMapper;

    @Autowired
    private ManualDeductTaskDetailMapper manualDeductTaskDetailMapper;


    /**
     * 转换数据对象_ManualDeductTaskRequest
     * @param manualDeductTaskRequestBo 扣款任务
     * @return 扣款请求任务
     */
    public ManualDeductTaskRequest convertManualDeductTaskRequest(ManualDeductTaskRequestBo manualDeductTaskRequestBo) {
        return ManualDeductTaskRequest.builder()
                .requestSerial(manualDeductTaskRequestBo.getRequestSerial())
                .entrance(manualDeductTaskRequestBo.getEntrance().name())
                .requestType(manualDeductTaskRequestBo.getRequestType().name())
                .batchNo(manualDeductTaskRequestBo.getBatchNo())
                .operator(manualDeductTaskRequestBo.getOperator())
                .extraOperator(manualDeductTaskRequestBo.getExtraOperator())
                .deductType(manualDeductTaskRequestBo.getDeductType().name())
                .requestStatus(manualDeductTaskRequestBo.getManualDeductTaskStatus().name())
                .statusDesc(manualDeductTaskRequestBo.getManualDeductTaskStatus().getDesc())
                .userRequired(manualDeductTaskRequestBo.getUserRequired()).build();

    }

    /**
     * 转换数据对象_ManualDeductTask
     * @param manualDeductTaskBo 扣款任务
     * @return 扣款任务
     */
    public ManualDeductTask convertManualDeductTask(ManualDeductTaskBo manualDeductTaskBo) {
        return ManualDeductTask.builder()
                .deductNo(manualDeductTaskBo.getDeductNo())
                .requestSerial(manualDeductTaskBo.getRequestSerial())
                .uid(manualDeductTaskBo.getUid())
                .deductAmountOrder(manualDeductTaskBo.getDeductOrderAmount())
                .deductAmountStmt(manualDeductTaskBo.getDeductBillAmount())
                .deductAmount(manualDeductTaskBo.getDeductAmount())
                .status(manualDeductTaskBo.getManualDeductTaskStatus().name())
                .statusDesc(manualDeductTaskBo.getManualDeductTaskStatus().getDesc())
                .build();
    }

    /**
     * 保存扣款任务
     * @param manualDeductTaskRequest 扣款请求
     * @param manualDeductTaskList 扣款任务
     */
    @Transactional(transactionManager = "transactionManager0")
    public void saveManualDeductTask(ManualDeductTaskRequest manualDeductTaskRequest, List<ManualDeductTask> manualDeductTaskList) {
        log.info("保存扣款任务manualDeductTaskRequest:{}, manualDeductTaskList:{}", manualDeductTaskRequest, manualDeductTaskList);
        manualDeductTaskRequestMapper.insertSelective(manualDeductTaskRequest);
        manualDeductTaskMapper.batchInsert(manualDeductTaskList);
    }

    /**
     * 保存卡策略信息
     * @param deductNo 扣款单号
     * @param requestSerial 请求流水号
     * @param manualDeductTaskContext 扣款列表
     */
    public void saveCardStrategyInfo(String deductNo, String requestSerial, ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskExample manualDeductTaskExample = new ManualDeductTaskExample();
        manualDeductTaskExample.createCriteria().andDeductNoEqualTo(deductNo).andRequestSerialEqualTo(requestSerial);
        ManualDeductTaskWithBLOBs manualDeductTask = new ManualDeductTaskWithBLOBs();
        manualDeductTask.setCardStrategyInfo(JSON.toJSONString(manualDeductTaskContext.getManualDeductList()));
        manualDeductTask.setDeductDetail(JSON.toJSONString(manualDeductTaskContext.getSplitDeductDetails()));
        manualDeductTaskMapper.updateByExampleSelective(manualDeductTask, manualDeductTaskExample);
    }

    /**
     * 保存扣款任务明细
     * @param manualDeductTaskDetailWithBLOBs 扣款任务明细
     */
    public void saveManualDeductTaskDetail(List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs) {
        manualDeductTaskDetailMapper.batchInsert(manualDeductTaskDetailWithBLOBs);
    }

    /**
     * @param requestSerial 请求序列号
     * @param deductNo 扣款编号
     * @param manualDeductTaskStatus 状态
     * @return 扣款任务明细
     */

    public List<ManualDeductTaskWithBLOBs> getManualDeductTaskWithBLOBs(String requestSerial, String deductNo, ManualDeductTaskStatus manualDeductTaskStatus) {
        ManualDeductTaskExample manualDeductTaskExample = new ManualDeductTaskExample();
        ManualDeductTaskExample.Criteria criteria = manualDeductTaskExample.createCriteria();
        if (StringUtils.isNotBlank(requestSerial))
            criteria.andRequestSerialEqualTo(requestSerial);
        if (StringUtils.isNotBlank(deductNo))
            criteria.andDeductNoEqualTo(deductNo);
        if (manualDeductTaskStatus != null)
            criteria.andStatusEqualTo(manualDeductTaskStatus.name());
        return manualDeductTaskMapper.selectByExampleWithBLOBs(manualDeductTaskExample);

    }

    /**
     * 保存当前人工扣款任务所属的扣款组
     * @param requestSerial 请求序列号
     * @param deductNo 扣款编号
     * @param currentCardStrategyInfo 当前人工扣款任务所属的扣款组
     */
    public void saveCurrentCardStrategyInfo(String requestSerial, String deductNo, CardInfoOutResult.ManualDeductGroup currentCardStrategyInfo) {
        ManualDeductTaskExample manualDeductTaskExample = new ManualDeductTaskExample();
        manualDeductTaskExample.createCriteria().andRequestSerialEqualTo(requestSerial).andDeductNoEqualTo(deductNo);
        ManualDeductTaskWithBLOBs manualDeductTaskWithBLOBs = new ManualDeductTaskWithBLOBs();
        manualDeductTaskWithBLOBs.setCurrentCardStrategy(JSON.toJSONString(currentCardStrategyInfo));
        manualDeductTaskMapper.updateByExampleSelective(manualDeductTaskWithBLOBs, manualDeductTaskExample);
    }

    /**
     * 根据状态获取扣款明细
     *
     * @param requestSerial          请求序列号
     * @param deductNo               扣款编号
     * @param manualDeductTaskStatus 状态
     * @param currentDeductTag
     * @return 扣款明细
     */
    public List<ManualDeductTaskDetailWithBLOBs> getManualDeductTaskDetailWithBLOBs(String requestSerial, String deductNo, ManualDeductTaskStatus manualDeductTaskStatus, DeductTagEnum currentDeductTag) {
        ManualDeductTaskDetailExample manualDeductTaskDetailExample = new ManualDeductTaskDetailExample();
        ManualDeductTaskDetailExample.Criteria criteria = manualDeductTaskDetailExample.createCriteria();
        if (StringUtils.isNotBlank(requestSerial))
            criteria.andRequestSerialEqualTo(requestSerial);
        if (StringUtils.isNotBlank(deductNo))
            criteria.andDeductNoEqualTo(deductNo);
        if (manualDeductTaskStatus != null)
            criteria.andStatusEqualTo(manualDeductTaskStatus.name());
        if (currentDeductTag != null)
            criteria.andDeductTagEqualTo(currentDeductTag.name());
        List<ManualDeductTaskDetailWithBLOBs> manualDeductTaskDetailWithBLOBs = manualDeductTaskDetailMapper.selectByExampleWithBLOBs(manualDeductTaskDetailExample);
        return CollectionUtils.isNotEmpty(manualDeductTaskDetailWithBLOBs) ? manualDeductTaskDetailWithBLOBs : Lists.newArrayList();
    }

    /**
     * 更新待扣款明细信息
     *
     * @param manualDeductTaskDetailBo 扣款明细
     * @param currentDeductTag
     */
    public int updateManualDeductTaskDetail(ManualDeductTaskDetailBo manualDeductTaskDetailBo, DeductTagEnum currentDeductTag) {
        ManualDeductTaskDetailExample manualDeductTaskDetailExample = new ManualDeductTaskDetailExample();
        ManualDeductTaskDetailExample.Criteria criteria = manualDeductTaskDetailExample.createCriteria();
        criteria.andRequestSerialEqualTo(manualDeductTaskDetailBo.getRequestSerial());
        criteria.andDeductNoEqualTo(manualDeductTaskDetailBo.getDeductNo());
        criteria.andBizserialEqualTo(manualDeductTaskDetailBo.getBizserial());
        if (currentDeductTag != null) {
            criteria.andDeductTagEqualTo(currentDeductTag.name());
        }
        ManualDeductTaskDetailWithBLOBs manualDeductTaskDetail = new ManualDeductTaskDetailWithBLOBs();
        manualDeductTaskDetail.setStatus(manualDeductTaskDetailBo.getStatus().name());
        manualDeductTaskDetail.setStatusDesc(manualDeductTaskDetailBo.getStatusDesc());
        manualDeductTaskDetail.setSequence(String.valueOf(manualDeductTaskDetailBo.getSequence()));
        manualDeductTaskDetail.setDeductCardStrategy(JSON.toJSONString(manualDeductTaskDetailBo.getCurrentDeductGroup()));
        return manualDeductTaskDetailMapper.updateByExampleSelective(manualDeductTaskDetail, manualDeductTaskDetailExample);

    }

    /**
     * 更新待扣款明细状态
     *
     * @param requestSerial           请求序列号
     * @param deductNo                扣款编号
     * @param bizserial               流水号
     * @param deductTag
     * @param currentTaskDetailStatus 当前任务明细状态
     * @return 成功1，失败0
     */
    public int updateManualDeductTaskDetailStatus(String requestSerial, String deductNo, String bizserial, String deductTag, ManualDeductTaskStatus currentTaskDetailStatus) {
        ManualDeductTaskDetailExample manualDeductTaskDetailExample = new ManualDeductTaskDetailExample();
        ManualDeductTaskDetailExample.Criteria criteria = manualDeductTaskDetailExample.createCriteria();
        criteria.andRequestSerialEqualTo(requestSerial);
        criteria.andDeductNoEqualTo(deductNo);
        criteria.andBizserialEqualTo(bizserial);
        if (StringUtils.isNotBlank(deductTag)) {
            criteria.andDeductTagEqualTo(deductTag);
        }
        ManualDeductTaskDetailWithBLOBs manualDeductTaskDetail = new ManualDeductTaskDetailWithBLOBs();
        manualDeductTaskDetail.setStatus(currentTaskDetailStatus.name());
        manualDeductTaskDetail.setStatusDesc(currentTaskDetailStatus.getDesc());
        return manualDeductTaskDetailMapper.updateByExampleSelective(manualDeductTaskDetail, manualDeductTaskDetailExample);
    }

    /**
     * 更新待扣款明细状态
     * @param taskDetailsOfCurrentDeductGroup 扣款当前扣款组
     * @param manualDeductTaskStatus 扣款状态
     */

    public void updateManualDeductTaskDetailStatus(List<ManualDeductTaskDetailWithBLOBs> taskDetailsOfCurrentDeductGroup, ManualDeductTaskStatus manualDeductTaskStatus) {
        taskDetailsOfCurrentDeductGroup.forEach(
                manualDeductTaskDetailWithBLOBs -> this.updateManualDeductTaskDetailStatus(manualDeductTaskDetailWithBLOBs.getRequestSerial(), manualDeductTaskDetailWithBLOBs.getDeductNo(), manualDeductTaskDetailWithBLOBs.getBizserial(), manualDeductTaskDetailWithBLOBs.getDeductTag(), manualDeductTaskStatus));
    }

    /**
     * 更新人工扣款任务状态
     * @param requestSerial 请求序列号
     * @param deductNo 扣款编号
     * @param manualDeductTaskStatus 人工扣款状态
     * @param orginManualDeductTaskStatus 原始状态
     * @param errorMsg 错误信息
     */
    public void updateManualDeductTaskStatus(String requestSerial, String deductNo, ManualDeductTaskStatus manualDeductTaskStatus, ManualDeductTaskStatus orginManualDeductTaskStatus, String errorMsg) {
        ManualDeductTaskWithBLOBs manualDeductTask = new ManualDeductTaskWithBLOBs();
        manualDeductTask.setStatus(manualDeductTaskStatus.name());
        if (StringUtils.isNotBlank(errorMsg)) {
            manualDeductTask.setStatusDesc(errorMsg);
        } else {
            manualDeductTask.setStatusDesc(manualDeductTaskStatus.getDesc());
        }
        ManualDeductTaskExample manualDeductTaskExample = new ManualDeductTaskExample();
        ManualDeductTaskExample.Criteria criteria = manualDeductTaskExample.createCriteria();
        criteria.andRequestSerialEqualTo(requestSerial);
        if (StringUtils.isNotBlank(deductNo)) {
            criteria.andDeductNoEqualTo(deductNo);
        }
        if (orginManualDeductTaskStatus != null) {
            criteria.andStatusEqualTo(orginManualDeductTaskStatus.name());
        }
        manualDeductTaskMapper.updateByExampleSelective(manualDeductTask, manualDeductTaskExample);
    }

    /**
     * 更新人工扣款请求状态
     * @param requestSerial 请求序列号
     * @param manualDeductTaskStatus 状态
     * @param orginManualDeductTaskStatus 原始状态
     * @param errorMsg 错误信息
     */
    public void updateManualDeductTaskRequestStatus(String requestSerial, ManualDeductTaskStatus manualDeductTaskStatus, ManualDeductTaskStatus orginManualDeductTaskStatus, String errorMsg) {
        ManualDeductTaskRequest manualDeductTaskRequest = new ManualDeductTaskRequest();
        manualDeductTaskRequest.setRequestStatus(manualDeductTaskStatus.name());
        if (StringUtils.isNotBlank(errorMsg)) {
            manualDeductTaskRequest.setStatusDesc(errorMsg);
        } else {
            manualDeductTaskRequest.setStatusDesc(manualDeductTaskStatus.getDesc());
        }
        ManualDeductTaskRequestExample manualDeductTaskRequestExample = new ManualDeductTaskRequestExample();
        ManualDeductTaskRequestExample.Criteria criteria = manualDeductTaskRequestExample.createCriteria();
        criteria.andRequestSerialEqualTo(requestSerial);
        if (orginManualDeductTaskStatus != null) {
            criteria.andRequestStatusEqualTo(orginManualDeductTaskStatus.name());
        }
        manualDeductTaskRequestMapper.updateByExampleSelective(manualDeductTaskRequest, manualDeductTaskRequestExample);
    }

    /**
     * 查询待处理数据
     * @param jobCommonBo job参数
     * @return 扣款任务列表
     */
    public List<ManualDeductTaskRequest> queryHandleDatas(JobCommonBo jobCommonBo) {
        return manualDeductTaskRequestMapper.queryHandleDatas(jobCommonBo);
    }

    /**
     * 更新试算金额到人工扣款任务
     * @param deductOrderAmount 订单扣款金额
     * @param deductBillAmount 账单扣款金额
     * @param requestSerial 请求序列号
     * @param deductNo 扣款编号
     */
    public void updateTrialAmountToManualDeductTask(Integer deductOrderAmount, Integer deductBillAmount, String requestSerial, String deductNo) {
        ManualDeductTaskWithBLOBs manualDeductTask = new ManualDeductTaskWithBLOBs();
        manualDeductTask.setDeductAmountOrder(deductOrderAmount);
        manualDeductTask.setDeductAmountStmt(deductBillAmount);
        ManualDeductTaskExample manualDeductTaskExample = new ManualDeductTaskExample();
        manualDeductTaskExample.createCriteria().andRequestSerialEqualTo(requestSerial).andDeductNoEqualTo(deductNo);
        manualDeductTaskMapper.updateByExampleSelective(manualDeductTask, manualDeductTaskExample);
    }

    /**
     * 更新人工扣款明细状态为失败
     *
     * @param requestSerial          请求序列号
     * @param deductNo               扣款编号
     * @param currentDeductTag
     * @param manualDeductTaskStatus 状态
     */
    public void updateManualDeductTaskDetailFail(String requestSerial, String deductNo, DeductTagEnum currentDeductTag, ManualDeductTaskStatus manualDeductTaskStatus) {
        List<String> notTerminalStatus = ManualDeductTaskStatus.getManualDeductTaskNotTerminalStatus().stream().map(ManualDeductTaskStatus::name).collect(Collectors.toList());
        ManualDeductTaskDetailExample manualDeductTaskDetailExample = new ManualDeductTaskDetailExample();
        ManualDeductTaskDetailExample.Criteria criteria = manualDeductTaskDetailExample.createCriteria();
        criteria.andRequestSerialEqualTo(requestSerial)
                .andDeductNoEqualTo(deductNo)
                .andStatusIn(notTerminalStatus);
        if (currentDeductTag != null) {
            criteria.andDeductTagEqualTo(currentDeductTag.name());
        }
        ManualDeductTaskDetailWithBLOBs manualDeductTaskDetailWithBLOBs = new ManualDeductTaskDetailWithBLOBs();
        manualDeductTaskDetailWithBLOBs.setStatus(manualDeductTaskStatus.name());
        manualDeductTaskDetailWithBLOBs.setStatusDesc(manualDeductTaskStatus.getDesc());
        manualDeductTaskDetailMapper.updateByExampleSelective(manualDeductTaskDetailWithBLOBs, manualDeductTaskDetailExample);
    }

    /**
     * 扣款任务请求失败
     * @param requestSerial 请求序列号
     * @param errorMsg 错误信息
     */
    @Transactional(transactionManager = "transactionManager0")
    public void validTaskRequest(String requestSerial, String errorMsg) {
        updateManualDeductTaskRequestStatus(requestSerial, ManualDeductTaskStatus.FAILURE, ManualDeductTaskStatus.INIT, errorMsg);
        updateManualDeductTaskStatus(requestSerial, null, ManualDeductTaskStatus.FAILURE, ManualDeductTaskStatus.INIT, errorMsg);
    }

    /**
     * 更新人工扣款任务信息
     * @param manualDeductTaskBo 手工扣款任务
     * @param splitDeductDetails 手工扣款明细
     */
    public void updateManualDeductTask(ManualDeductTaskBo manualDeductTaskBo, List<DeductDetailBo> splitDeductDetails) {
        ManualDeductTaskWithBLOBs manualDeductTask = new ManualDeductTaskWithBLOBs();
        manualDeductTask.setDeductDetail(JSON.toJSONString(splitDeductDetails));
        ManualDeductTaskExample manualDeductTaskExample = new ManualDeductTaskExample();
        manualDeductTaskExample.createCriteria().andRequestSerialEqualTo(manualDeductTaskBo.getRequestSerial()).andDeductNoEqualTo(manualDeductTaskBo.getDeductNo());
        manualDeductTaskMapper.updateByExampleSelective(manualDeductTask, manualDeductTaskExample);
    }

    /**
     * 更新人工扣款任务信息
     * @param manualDeductTaskBo 手工扣款任务
     * @param currentDeductTag 当前扣款阶段
     */
    public void updateManualDeductTask(ManualDeductTaskBo manualDeductTaskBo, DeductTagEnum currentDeductTag) {
        ManualDeductTaskWithBLOBs manualDeductTask = new ManualDeductTaskWithBLOBs();
        manualDeductTask.setDeductTag(currentDeductTag.name());
        manualDeductTask.setStatus(ManualDeductTaskStatus.PROCESSING.name());
        manualDeductTask.setStatusDesc(ManualDeductTaskStatus.PROCESSING.getDesc());
        manualDeductTask.setCardStrategyInfo(null);
        manualDeductTask.setCurrentCardStrategy(null);
        ManualDeductTaskExample manualDeductTaskExample = new ManualDeductTaskExample();
        manualDeductTaskExample.createCriteria().andRequestSerialEqualTo(manualDeductTaskBo.getRequestSerial()).andDeductNoEqualTo(manualDeductTaskBo.getDeductNo());
        manualDeductTaskMapper.updateCurrentInfo(manualDeductTask, manualDeductTaskExample);
    }
}
