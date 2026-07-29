package cn.sunline.cls.own.batch.userstatus;

import cn.caijiajia.riskaccountengine.common.req.BatchSyncExceedStatusReq;
import cn.caijiajia.riskaccountengine.common.req.bo.BatchSyncExceedStatusBo;
import cn.caijiajia.riskaccountengine.common.resp.ResultResp;
import cn.caijiajia.riskaccountengine.feignclient.RiskAccountEngineJobFeignClient;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import cn.sunline.cls.base.facility.bo.UserStatusSendConfig;
import cn.sunline.cls.base.facility.query.UserStatusMsgInquirer;
import cn.sunline.cls.base.facility.util.FundProxyUtils;
import cn.sunline.cls.infrastructure.shared.model.ClsUserStatusMsg;
import cn.sunline.cls.param.enums.UserExceedStatusDeal;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

/**
 * @program loancore
 * @description:
 * @author: moruihai
 * @create: 2020/12/29 13:48
 */

@Service
public class UserStatusSendService {
    private Logger logger = LoggerFactory.getLogger(getClass());

    public static final int MAX_WAIT_TASK_COUNT = 500;

    @Autowired
    private UserStatusMsgInquirer userStatusMsgInquirer;

    @Autowired
    private FundProxyUtils fundProxyUtils;

    @Autowired
    private RiskAccountEngineJobFeignClient riskAccountEngineJobFeignClient;

    public void sendMsg() throws Exception{
        //首先查出数据
        UserStatusSendConfig config = fundProxyUtils.getLoanCoreExceedSend();
        int nThread = config.getnThreadPool();
        SchedulerExt scheduler = null;
        if (nThread > 1) {
            scheduler = new SchedulerExt(nThread, MAX_WAIT_TASK_COUNT);
        }
        try {
            int loopNum = config.getLoopSize();
            int count= 0;
            while(count< loopNum){
                count++;
                List<ClsUserStatusMsg> clsUserStatusMsgs =  userStatusMsgInquirer.getUserStatusMsg(config.getFetchCount().longValue());
                if(CollectionUtils.isNotEmpty(clsUserStatusMsgs) && CollectionUtils.isNotEmpty(config.getSkipUidList())){
                    logger.info("排除发送的uid列表:{}", JSON.toJSONString(config.getSkipUidList()));
                    clsUserStatusMsgs.removeIf(item -> config.getSkipUidList().contains(item.getUid()));
                }
                if(CollectionUtils.isEmpty(clsUserStatusMsgs)){
                    return;
                }
                List<String> uidList = clsUserStatusMsgs.stream().map(item -> item.getUid()).distinct().collect(Collectors.toList());
                List<ClsUserStatusMsg> sendList = null;
                Map<String, List <ClsUserStatusMsg>> uidIndexMap =clsUserStatusMsgs.stream().collect(Collectors.groupingBy(ClsUserStatusMsg::getUid));
                for (List<String> list :Lists.partition(uidList, config.getSendGroupSize())) {
                    sendList = getAllFormMap(list, uidIndexMap);
                    if (scheduler != null) {
                        addTaskToScheduler(scheduler, sendList);
                    } else {
                        handleProcessData(sendList);
                    }
                }

            }
        } finally {
            if (scheduler != null) {
                scheduler.shutdown();
                scheduler.awaitTermination();
            }
        }
    }

    private void addTaskToScheduler(final SchedulerExt scheduler, final List<ClsUserStatusMsg> list) throws Exception {
        scheduler.sched(() -> {
            try {
                handleProcessData(list);
            } catch (Exception e) {
                logger.error("处理发生错误:", e);
            }
        });
    }


    private void handleProcessData(List<ClsUserStatusMsg> list){
        List<BatchSyncExceedStatusBo> batchSyncExceedStatusBos = list.stream().map(item ->{
            BatchSyncExceedStatusBo bo = new BatchSyncExceedStatusBo();
            bo.setId(item.getId());
            bo.setUid(item.getUid());
            bo.setBusinessType(item.getBusinessType());
            bo.setExceedStatus(item.getExceedStatus());
            return bo;
        }).collect(toList());
        BatchSyncExceedStatusReq batchSyncExceedStatusReq = BatchSyncExceedStatusReq.builder().batchSyncExceedStatusBoList(batchSyncExceedStatusBos).build();
        ResultResp resultResp = riskAccountEngineJobFeignClient.batchSyncExceedStatus(batchSyncExceedStatusReq);
        if(resultResp != null && resultResp.getSuccess()){
            convertStatus(list);
            userStatusMsgInquirer.batchSave(list);
        }else {
            logger.error("调用riskaccountengine返回异常{}",resultResp == null? null: JSON.toJSONString(resultResp));
        }

    }

    private void convertStatus(List<ClsUserStatusMsg> list){
        for (ClsUserStatusMsg it : list) {
            it.setAdjustStatus(UserExceedStatusDeal.S.name());
        }
    }


    private  List <ClsUserStatusMsg> getAllFormMap(List<String> keys,Map<String, List <ClsUserStatusMsg>> source) {
        List<ClsUserStatusMsg> values = Collections.emptyList();
        if (keys != null && !keys.isEmpty() && source != null && !source.isEmpty()) {
            values = new ArrayList<ClsUserStatusMsg>();
            for (String k : keys) {
                values.addAll(source.get(k));
            }
        }
        return values;
    }

    }
