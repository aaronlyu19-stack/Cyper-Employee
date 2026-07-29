package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.util.CollectionMoreUtils;
import cn.caijiajia.bizflow.process.domain.*;
import cn.caijiajia.bizflow.process.mapper.BfExecutionMapper;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizflow.process.mapper.BfProcessInfoMapper;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 工作流查询服务
 *
 * @Author wangjingyuan
 * @Date 2019-05-02 10:06
 * @Version 1.0
 **/
@Slf4j
@Service
public class BfFlowService {

    @Autowired
    private BfProcessInfoMapper bfProcessInfoMapper;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    @Autowired
    private BfExecutionMapper bfExecutionMapper;

    @Autowired
    private Configs configs;

    /**
     * 检查某业务流是否跨天处理
     */
    public boolean checkBizFlowStrideDay(String bizSerial) {
        BfFlowInfo bfFlowInfo = queryBfFlow(bizSerial, null);
        if (bfFlowInfo != null) {
            return DateUtils.betweenDays(bfFlowInfo.getCreatedAt(), DateTime.now().toDate()) != 0;
        }
        return false;
    }

    /**
     * 检查process是否已超出限制时间
     *
     * @param bizSerial
     * @param processName
     * @param timeoutMinutes
     * @return
     */
    public boolean checkProcessTimeout(String bizSerial, String processName, Integer timeoutMinutes) {
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria().andBizSerialEqualTo(bizSerial).andNameEqualTo(processName);
        bfProcessInfoExample.setOrderByClause("id desc limit 1");
        List<BfProcessInfo> processInfoList = bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
        return checkProcessTimeOut(processInfoList, timeoutMinutes);
    }

    public boolean checkProcessTimeOut(List<BfProcessInfo> processInfoList, Integer timeoutMinutes) {
        if (processInfoList != null && !processInfoList.isEmpty()) {
            return processInfoList.stream().anyMatch(processInfo -> {
                if (new DateTime(processInfo.getCreatedAt()).plusMinutes(timeoutMinutes).isBefore(DateTime.now())) {
                    return true;
                }
                return false;
            });
        }
        return false;

    }

    public BfProcessInfo queryProcessByBizSerialAndExecStatusNotEqual(String bizSerial, String execStatus) {
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria()
                .andBizSerialEqualTo(bizSerial)
                .andExecStatusNotEqualTo(execStatus);
        bfProcessInfoExample.setOrderByClause("id desc");
        List<BfProcessInfo> bfProcessInfos = bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
        if (bfProcessInfos.isEmpty()) {
            return null;
        }
        return bfProcessInfos.get(0);
    }

    public List<BfProcessInfo> queryProcessList(String bizSerial) {
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria().andBizSerialEqualTo(bizSerial);
        bfProcessInfoExample.setOrderByClause("order_number desc");
        return bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
    }

    /**
     * 判断流是否已结束
     *
     * @param bizSerial
     * @return
     */
    public boolean isFlowSuccess(String bizSerial) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial).andExecStatusEqualTo(BizFlowStatus.SUCCESS.name());
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        return !CollectionUtils.isEmpty(bfFlowInfos);
    }

    /**
     * 查询决策流
     *
     * @param transSerial
     * @return
     */
    public BfFlowInfo queryBfFlow(String transSerial, BizFlowStatus bizFlowStatus) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        BfFlowInfoExample.Criteria criteria = bfFlowInfoExample.createCriteria();
        if (StringUtils.isNotBlank(transSerial)) {
            criteria.andBizSerialEqualTo(transSerial);
        }
        if (bizFlowStatus != null) {
            criteria.andExecStatusEqualTo(bizFlowStatus.name());
        }
        List<BfFlowInfo> bfFlowInfos = bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
        if (CollectionUtils.isEmpty(bfFlowInfos)) {
            return null;
        }
        return bfFlowInfos.get(0);
    }


    public BfProcessInfo queryRepayLastBfProcess(String bizSerial, String processName) {
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria().andBizSerialEqualTo(bizSerial).andNameEqualTo(processName);
        bfProcessInfoExample.setOrderByClause("id desc limit 1");
        List<BfProcessInfo> processInfoList = bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
        return CollectionUtils.isNotEmpty(processInfoList) ? processInfoList.get(0) : null;
    }

    public boolean taskIsFinish(String bsKey, Date date) {
        Date afterDate = new DateTime(date).plusDays(1).toDate();
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andCreatedAtBetween(date, afterDate).andBizKeyEqualTo(bsKey).andExecStatusNotEqualTo("SUCCESS");
        bfFlowInfoExample.setOrderByClause("updated_at limit 1");
        return bfFlowInfoMapper.countByExample(bfFlowInfoExample) == 0;
    }

    // 统计某个任务状态的总数
    public Integer countBfFlowInfoExampleByTaskAndStatus(List<String> bsKeyList, BizFlowStatus bizFlowStatus) {
        return bfFlowInfoMapper.countByExample(createBfFlowInfoExampleByTaskAndStatus(bsKeyList, bizFlowStatus));
    }

    public BfFlowInfoExample createBfFlowInfoExampleByTaskAndStatus(List<String> bsKeyList, BizFlowStatus bizFlowStatus) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizKeyIn(bsKeyList)
                .andExecStatusEqualTo(bizFlowStatus.toString());
        return bfFlowInfoExample;
    }

    public List<BfFlowInfo> getBfFlowInfoExampleByTaskAndStatusByLimit(List<String> bsKeyList, BizFlowStatus bizFlowStatus, Integer limit) {
        BfFlowInfoExample bfFlowInfoExample = setLimitQuery(createBfFlowInfoExampleByTaskAndStatus(bsKeyList, bizFlowStatus), limit);
        return bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
    }

    public BfFlowInfoExample setLimitQuery(BfFlowInfoExample bfFlowInfoExample, Integer limit) {
        bfFlowInfoExample.setOrderByClause("updated_at limit " + limit);
        return bfFlowInfoExample;
    }

    /**
     * 获取指定process的信息
     *
     * @param bizSerial
     * @param processName
     * @return
     */
    public List<BfProcessInfo> queryBfProcessBySerialAndProcessBeanName(String bizSerial, String processName) {
        BfProcessInfoExample exmaple = new BfProcessInfoExample();
        exmaple.createCriteria().andBizSerialEqualTo(bizSerial).andBeanNameEqualTo(processName);
        return bfProcessInfoMapper.selectByExample(exmaple);
    }

    /**
     * 将业务流状态置终态
     *
     * @param bizSerialList
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateFlowStatusToSuc(List<String> bizSerialList) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialIn(bizSerialList).andExecStatusNotEqualTo(BizFlowStatus.SUCCESS.name());
        BfFlowInfo flowInfo = new BfFlowInfo();
        flowInfo.setExecStatus(BizFlowStatus.SUCCESS.name());
        bfFlowInfoMapper.updateByExampleSelective(flowInfo, bfFlowInfoExample);

        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria().andBizSerialIn(bizSerialList).andExecStatusNotEqualTo(BizFlowStatus.SUCCESS.name());
        BfProcessInfo bfProcessInfo = new BfProcessInfo();
        bfProcessInfo.setExecStatus(BizFlowStatus.SUCCESS.name());
        bfProcessInfoMapper.updateByExampleSelective(bfProcessInfo, bfProcessInfoExample);

        // 1.5的业务流
        BfExecutionExample bfExecutionExample = new BfExecutionExample();
        bfExecutionExample.createCriteria().andBizSerialIn(bizSerialList);
        BfExecution bfExecution = new BfExecution();
        bfExecution.setStatus(BizFlowStatus.SUCCESS.name());
        bfExecutionMapper.updateByExampleSelective(bfExecution, bfExecutionExample);
    }

    /**
     * 查询外部卡单的业务流
     *
     * @param
     */
    public List<BfProcessInfo> queryOutPausedProcess(List<String> bizSerialList) {
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria()
                .andBizSerialIn(bizSerialList)
                .andExecStatusEqualTo(BizFlowStatus.PAUSED.name())
                .andBeanNameLike("fundStandardOut%");
        return bfProcessInfoMapper.selectByExample(bfProcessInfoExample);
    }

    public List<BfFlowInfo> queryBizFlowInfoList(List<String> bizSerialList, List<String> bizFlowStatus) {
        if (CollectionUtils.isEmpty(bizSerialList) || bizSerialList.size() > 1000) {
            log.info("query bizflow info bizSerial size too large");
            return null;
        }

        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria()
                .andBizSerialIn(bizSerialList)
                .andExecStatusIn(bizFlowStatus);
        return bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
    }

    /**
     * 根据bizKey，bizSerial查询执行记录表
     *
     * @param bizKey
     * @param bizSerial
     * @return
     */
    public BfExecution queryBfExecutionByBizKeyAndSerial(String bizKey, String bizSerial) {
        BfExecutionExample bfExecutionExample = createBfExecutionExampleByBizKeyAndSerial(bizKey, bizSerial);
        List<BfExecution> bfExecutions = bfExecutionMapper.selectByExample(bfExecutionExample);
        return CollectionMoreUtils.getFirst(bfExecutions);
    }

    /**
     * 根据bizSerial查询执行记录表
     * @param bizSerial
     * @return
     */
    public List<BfExecution> queryBfExecutionBySerial(String bizSerial) {
        BfExecutionExample bfExecutionExample = createBfExecutionExampleBySerial(bizSerial);
        List<BfExecution> bfExecutions = bfExecutionMapper.selectByExample(bfExecutionExample);
        return bfExecutions;
    }

    private BfExecutionExample createBfExecutionExampleByBizKeyAndSerial(String bizKey, String bizSerial) {
        BfExecutionExample bfExecutionExample = new BfExecutionExample();
        BfExecutionExample.Criteria criteria = bfExecutionExample.createCriteria().andBizSerialEqualTo(bizSerial);
        if (StringUtils.isNotBlank(bizKey)) {
            criteria.andBizKeyEqualTo(bizKey);
        }

        return bfExecutionExample;
    }

    private BfExecutionExample createBfExecutionExampleBySerial(String bizSerial) {
        BfExecutionExample bfExecutionExample = new BfExecutionExample();
        BfExecutionExample.Criteria criteria = bfExecutionExample.createCriteria().andBizSerialEqualTo(bizSerial);
        return bfExecutionExample;
    }

    /**
     * 根据流水号查询最新的一个Execution记录
     * @author bazhandao
     * @date 2023-08-11
     * @param bizSerial
     * @return
     */
    public BfExecution findTop1ByBizSerialOrderByIdDesc(String bizSerial) {
        BfExecutionExample bfExecutionExample = new BfExecutionExample();
        BfExecutionExample.Criteria criteria = bfExecutionExample.createCriteria().andBizSerialEqualTo(bizSerial);
        bfExecutionExample.setOrderByClause("id desc limit 1");
        List<BfExecution> bfExecutions = bfExecutionMapper.selectByExample(bfExecutionExample);
        return CollectionMoreUtils.getFirst(bfExecutions);
    }

    /**
     * 根据业务流的创建时间，判断是否超时
     *
     * @param bizSerial
     * @param facts
     * @param timeoutMinutes
     * @return
     */
    public boolean checkCurrentProcessExecuteTime(String bizSerial, String processName, Map<String, Object> facts, Integer timeoutMinutes) {
        boolean checkResult = false;
        Object createStr = facts.get(processName);

        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        timeoutMinutes = timeoutMinutes != null ? timeoutMinutes : configs.getQueryTimeOutConfig().getOrDefault(bank, configs.getQueryTimeOutConfig().get("DEFAULT"));
        try {
            checkResult = checkProcessTimeout(bizSerial, processName, timeoutMinutes);

            if (!checkResult) {
                Date createdAt = DateUtils.stringToDate(String.valueOf(createStr), DateStyle.YYYY_MM_DD_HH_MM_SS);
                checkResult = new DateTime(createdAt).plusMinutes(timeoutMinutes).isBefore(DateTime.now());
            }

        } catch (Exception e) {
            log.warn("{}业务流超时判断异常", bizSerial, e);
        }
        return checkResult;
    }

    public Integer getExecutionHandledTimes(String processName, Map<String, Object> facts) {
        String processHandledTimesKey = String.format(CommonConstant.PROCESS_HANDLED_TIME, processName);
        Integer handledTimes = (Integer) facts.get(processHandledTimesKey);

        handledTimes = handledTimes == null ? 0 : handledTimes + 1;

        facts.put(processHandledTimesKey, handledTimes);

        return handledTimes;
    }

    /**
     * 修改execution
     * @param bfExecution
     */
    public void updateBfExecutionById(BfExecution bfExecution) {
        bfExecutionMapper.updateByPrimaryKeySelective(bfExecution);
    }

    public void updateBfFlowInfoById(BfFlowInfo updateBfFlowInfo) {
        bfFlowInfoMapper.updateByPrimaryKeySelective(updateBfFlowInfo);
    }

    /**
     * 修复业务流状态，当业务流状态不等于，SUCCESS、INIT、PAUSED就会置为PAUSED
     *
     * @param bizKey
     * @param bizSerialLists
     * @param bfFlowInfo
     * @param bfExecution
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateFlowStatus(String bizKey, List<String> bizSerialLists, BfFlowInfo bfFlowInfo, BfExecution bfExecution) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizKeyEqualTo(bizKey).andBizSerialIn(bizSerialLists)
                .andExecStatusNotIn(Lists.newArrayList(BizFlowStatus.SUCCESS.name(), BizFlowStatus.PAUSED.name(), BizFlowStatus.INIT.name()));
        bfFlowInfoMapper.updateByExampleSelective(bfFlowInfo, bfFlowInfoExample);

        BfExecutionExample bfExecutionExample = new BfExecutionExample();
        bfExecutionExample.createCriteria().andBizSerialIn(bizSerialLists)
                .andStatusNotIn(Lists.newArrayList(BizFlowStatus.SUCCESS.name(), BizFlowStatus.PAUSED.name(), BizFlowStatus.INIT.name()));
        bfExecutionMapper.updateByExampleSelective(bfExecution, bfExecutionExample);
    }
}
