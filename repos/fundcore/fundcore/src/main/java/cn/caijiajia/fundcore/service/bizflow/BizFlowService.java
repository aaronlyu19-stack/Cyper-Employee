package cn.caijiajia.fundcore.service.bizflow;


import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.common.data.ProcessNode;
import cn.caijiajia.bizflow.common.req.BizFlowReq;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.domain.BfProcessInfo;
import cn.caijiajia.bizflow.process.domain.BfProcessInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.bizflow.process.mapper.BfProcessInfoMapper;
import cn.caijiajia.bizflow.process.service.BizFlowEngineService;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.bizFlow.BizInfoNodeRecord;
import cn.caijiajia.fundcore.bo.bizFlow.BizInfoRecord;
import cn.caijiajia.fundcore.bo.bizFlow.ResetBizFlow;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.ClassUtils;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BizFlowService {
    @Autowired
    private BizFlowEngineService bizFlowEngineService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private TransactionTemplate transactionTemplate;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;
    @Autowired
    private BfProcessInfoMapper bfProcessInfoMapper;


    public void createBizFlowBySerial(String bizKey, String serial) {
        createBizFlowBySerial(bizKey, UUID.randomUUID().toString(), serial);
    }

    public void createBizFlowByOrderNo(String bizKey, String stageorderNo) {
        createBizFlowByOrderNo(bizKey, UUID.randomUUID().toString(), stageorderNo);
    }

    public void createBizFlowByOrderNo(String bizKey, String bizSerial, String stageorderNo) {
        log.info("创建 biz_fiow 订单号={}", stageorderNo);
        StageOrder stageOrderByStageOrderNoThrowError = stageOrderService.getStageOrderByStageOrderNoThrowError(stageorderNo);
        createBizFlowBySerial(bizKey, bizSerial, stageOrderByStageOrderNoThrowError.getBizSerial());
    }


    public void createBizFlowBySerial(String bizKey, String bizSerial, String serial) {
        Object flowParams = getFlowParams(serial);
        BizFlowReq<Object> bizFlowReq = BizFlowReq.builder()
                .bizKey(bizKey)
                .bizSerial(bizSerial)
                .requestParam(flowParams)
                .build();
        bizFlowFactory.createBizFlow(bizFlowReq.getBizKey(), bizFlowReq.getBizSerial(), bizFlowReq.getFacts(), bizFlowReq.getRequestParam());
    }

    public Object getFlowParams(String serial) {
        BfFlowInfo bizFlowTaskByBizSerial = bizFlowEngineService.findBizFlowTaskByBizSerial(serial);
        if (bizFlowTaskByBizSerial == null) {
            throw new CjjClientException(1001, "serial 不存在bizFlow" + serial);
        }
        JSONObject requestParam = JSONObject.parseObject(bizFlowTaskByBizSerial.getRequestParam());
        try {
            return JSONObject.parseObject(requestParam.getString("value"), ClassUtils.forName(requestParam.getString("class"), null));
        } catch (ClassNotFoundException e) {
            throw new CjjServerException(1001, "serial 底层数据已经改变请修改代码" + serial, e);
        }
    }

    public String resetBizFlow(ResetBizFlow bizFlow) {
        if (StringUtils.isBlank(bizFlow.getBizSerial())) {
            return "业务流bizSerial不能为空";
        }
        String luck = "reset" + bizFlow.getBizSerial();
        boolean b = distributedLock.tryLock(luck);
        try {
            BfFlowInfo bizFlowTaskByBizSerial = bizFlowEngineService.findBizFlowTaskByBizSerial(bizFlow.getBizSerial());
            if (bizFlowTaskByBizSerial.getExecStatus().equals(BizFlowStatus.RUNNING.toString())) {
                //执行中不运行重置
                return "流成执行中不进行更新";
            }
            transactionTemplate.execute(status -> {
                BfProcessInfo bizFlowProcess = bizFlowEngineService.findBizFlowProcess(bizFlowTaskByBizSerial.getBizKey(), bizFlowTaskByBizSerial.getBizSerial(), bizFlow.getOrder());
                if (bizFlowProcess.getExecStatus().equals(BizFlowStatus.PAUSED.toString())) {
                    //这个节点在处理中直接返回
                    return null;
                }
                String nodeValue = nodeValue(bizFlowProcess);
                resetBizFlow(bizFlowTaskByBizSerial, bizFlowProcess, nodeValue);
                return null;
            });
            return null;
        } finally {
            if (b) {
                distributedLock.unlock(luck);
            }
        }
    }

    private void resetBizFlow(BfFlowInfo bizFlowTaskByBizSerial, BfProcessInfo bizFlowProcess, String nodeValue) {
        BfFlowInfo bfFlowInfo = new BfFlowInfo();
        bfFlowInfo.setId(bizFlowTaskByBizSerial.getId());
        bfFlowInfo.setExecStatus(BizFlowStatus.PAUSED.toString());
        bfFlowInfo.setNode(nodeValue);
        bfFlowInfoMapper.updateByPrimaryKeySelective(bfFlowInfo);
        BfProcessInfo bfProcessInfo = new BfProcessInfo();
        bfProcessInfo.setId(bizFlowProcess.getId());
        bfProcessInfo.setExecStatus(BizFlowStatus.PAUSED.toString());
        bfProcessInfo.setNode(nodeValue);
        bfProcessInfoMapper.updateByPrimaryKeySelective(bfProcessInfo);
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria().andBizSerialEqualTo(bizFlowProcess.getBizSerial()).andOrderNumberGreaterThan(bizFlowProcess.getOrderNumber());
        bfProcessInfoMapper.deleteByExample(bfProcessInfoExample);
    }

    private String nodeValue(BfProcessInfo bizFlowProcess) {
        JSONObject jsonObject = JSONObject.parseObject(bizFlowProcess.getNode());
        ProcessNode value = jsonObject.getObject("value", ProcessNode.class);
        value.setEnd(false);
        jsonObject.put("value", value);
        return jsonObject.toJSONString();
    }

    public BizInfoRecord queryBizInfo(String bizSerial) {

        BfFlowInfo bizFlowTaskByBizSerial = bizFlowEngineService.findBizFlowTaskByBizSerial(bizSerial);
        List<BfProcessInfo> bizFlowProcessList = bizFlowEngineService.findBizFlowProcessList(bizFlowTaskByBizSerial.getBizKey(), bizFlowTaskByBizSerial.getBizSerial());
        BizInfoRecord bizInfoRecord = new BizInfoRecord();
        bizInfoRecord.setBizKey(bizFlowTaskByBizSerial.getBizKey());
        bizInfoRecord.setBizSerial(bizFlowTaskByBizSerial.getBizSerial());
        bizInfoRecord.setStatus(bizFlowTaskByBizSerial.getExecStatus());
        bizInfoRecord.setNodes(bizFlowProcessList.stream().map(bfp -> {
            BizInfoNodeRecord bizInfoNodeRecord = new BizInfoNodeRecord();
            bizInfoNodeRecord.setName(bfp.getName());
            bizInfoNodeRecord.setOrder(bfp.getOrderNumber());
            bizInfoNodeRecord.setStatus(bfp.getExecStatus());
            bizInfoNodeRecord.setBizSerial(bfp.getBizSerial());
            return bizInfoNodeRecord;
        }).collect(Collectors.toList()));

        return bizInfoRecord;
    }

    public void endBizFlow(List<String> bizSerials) {

        BfFlowInfo bfFlowInfo = new BfFlowInfo();
        bfFlowInfo.setExecStatus(BizFlowStatus.SUCCESS.name());
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialIn(bizSerials);
        bfFlowInfoMapper.updateByExampleSelective(bfFlowInfo, bfFlowInfoExample);

        BfProcessInfo bfProcessInfo = new BfProcessInfo();
        bfProcessInfo.setExecStatus(BizFlowStatus.SUCCESS.name());
        BfProcessInfoExample bfProcessInfoExample = new BfProcessInfoExample();
        bfProcessInfoExample.createCriteria().andBizSerialIn(bizSerials).andExecStatusEqualTo(BizFlowStatus.PAUSED.name());
        bfProcessInfoMapper.updateByExampleSelective(bfProcessInfo, bfProcessInfoExample);
    }

    public List<BfFlowInfo> queryByBizSerial(String bizSerial) {
        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial);
        return bfFlowInfoMapper.selectByExample(bfFlowInfoExample);
    }

    @Transactional(propagation = Propagation.SUPPORTS)
    public void updateBizFlowByKeySelective(BfFlowInfo info) {
        try {
            bfFlowInfoMapper.updateByPrimaryKeySelective(info);
        } catch (Exception e) {
            log.warn("update bizFlow error.", e);
        }
    }
}
