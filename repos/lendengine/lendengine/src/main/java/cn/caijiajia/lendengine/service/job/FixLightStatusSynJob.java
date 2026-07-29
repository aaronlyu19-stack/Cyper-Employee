package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.lendengine.bo.BankGateWayResult;
import cn.caijiajia.lendengine.bo.UserInfo;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.strategy.LendBizCacheFetchStrategyEnum;
import cn.caijiajia.lendengine.lendcommonservice.service.common.FundConfigUtilService;
import cn.caijiajia.lendengine.service.lendapply.ILendApplyService;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.lendrecord.LendStatus;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Auther: handian
 * @Date: 2021/8/11 10:36 上午
 * @Description: 轻资产超放数据修复job
 */
@Slf4j
@JobInfo(jobName = "fixLightStatusSynJob")
public class FixLightStatusSynJob extends JobExecutor {

    @Autowired
    protected LendBizCacheProxyService lendBizCacheProxyService;
    @Autowired
    private ILendRecordService lendRecordService;
    @Autowired
    private ILendApplyService lendApplyService;
    @Autowired
    private BankGatewayProxyService bankGatewayProxyService;
    @Autowired
    private FundConfigUtilService fundConfigUtilService;


    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        List<String> orderNos = Lists.newArrayList(externalData.split(","));
        List<String> successList = new ArrayList<>(orderNos.size());
        log.info("本次处理订单数:{}", orderNos.size());
        for (String orderNo : orderNos) {
            try {
                LendApply lendApply = lendApplyService.getByOrderNo(orderNo, false);
                if (lendApply == null || !LendApplyStatus.isLendFailed(lendApply.getApplyStatus())) {
                    continue;
                }
                LendRecord record = lendRecordService.getRecentlyByOrderNo(orderNo);
                if (!fundConfigUtilService.isLightAssetBank(record.getAssetBank())) {
                    log.info("Bank:{}非轻资产订单,忽略", record.getAssetBank());
                    continue;
                }
                UserInfo userInfo = lendBizCacheProxyService.safetyUserInfoFromPersonas(lendApply.getBizSerial(), lendApply.getUid(), LendBizCacheFetchStrategyEnum.ONLY_FETCH_REMOTE_WITHOUT_CACHE);
                QueryTradeReq queryTradeReq = buildQueryTradeReq(record, userInfo);
                Map<String, Object> queryResult = bankGatewayProxyService.queryTradeStatus(queryTradeReq);
                log.info("请求参数queryTradeReq:{}, 返回参数queryResultStatus:{}", JSONObject.toJSONString(queryTradeReq), queryResult);
                BankGateWayResult bankGateWayResult = JSONObject.toJavaObject(new JSONObject(queryResult), BankGateWayResult.class);
                TransResultStatus stageOrderStatus = bankGateWayResult.getStageOrderStatus();
                if (stageOrderStatus == null) {
                    stageOrderStatus = bankGateWayResult.getResult();
                }
                if (stageOrderStatus != TransResultStatus.SUCCESS) {
                    log.info("bankGatewayProxyService stageOrderStatus:{},忽略", stageOrderStatus);
                    continue;
                }
                lendApplyService.updateStatus(lendApply.getOrderNo(), LendApplyStatus.lent, "手动修复为已放款", "lendengine");
                LendRecord updateLendRecord = new LendRecord();
                updateLendRecord.setBizSerial(record.getBizSerial());
                updateLendRecord.setLendStatus(LendStatus.lent);
                updateLendRecord.setStatusDesc("手动修复为已放款");
                updateLendRecord.setLendSnapshot(record.getLendSnapshot());
                lendRecordService.update(updateLendRecord);
                successList.add(orderNo);
            } catch (Exception e) {
                log.info("LightStatusSynFixJob error:{}", e);
            }
        }
        log.info("成功处理条数:{},订单:{}", successList.size(), successList);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private QueryTradeReq buildQueryTradeReq(LendRecord record, UserInfo userInfo) {
        QueryTradeReq queryTradeReq = new QueryTradeReq();
        queryTradeReq.setBizSerial(record.getBizSerial());
        queryTradeReq.setStageOrderNo(record.getOrderNo());
        queryTradeReq.setAccountNo(userInfo.getCustomerNo());
        queryTradeReq.setUid(record.getUid());
        queryTradeReq.setBank(record.getAssetBank());
        return queryTradeReq;
    }
}