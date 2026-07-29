package cn.caijiajia.fundcore.infrustracture.mq.consumer;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.cardengine.common.msg.DefaultCardUpdatedMsg;
import cn.caijiajia.fundcore.bo.common.TradeMsgDto;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.bo.riskbizcore.RiskAuditStatusMsg;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.CreditPortraitWithBLOBs;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.focsuloanxd.SubjectCodeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.AibankRepayCardService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditPortraitService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.TradeMsgHandlerService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.RepaySuccessService;
import cn.caijiajia.fundcore.support.BankSupportCheckService;
import cn.caijiajia.fundcore.support.BfTaskThreadFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Created by heshuyuan on 2019/6/10.
 */
@Slf4j
@Component
public class FundCoreConsumer {
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BankSupportCheckService bankSupportCheckService;
    @Autowired
    private RepaySuccessService repaySuccessService;
    @Autowired
    private TradeMsgHandlerService tradeMsgHandlerService;
    @Autowired
    private AibankRepayCardService aibankRepayCardService;
    @Autowired
    private Configs configs;
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private BfTaskThreadFactory bfTaskThreadFactory;
    @Autowired
    private CreditPortraitService creditPortraitService;

    /**
     * 接收队列中payment还款成功消息
     *
     * @param message
     */
    public void receiveRepaySuccessInfo(@Payload Object message) {
        try {
            log.info("收到还款成功消息 message={}", JSONObject.toJSONString(message));
            RepaySuccessInfo e = JSONObject.parseObject(JSONObject.toJSONString(message), RepaySuccessInfo.class);
            Map<String, Map<String, String>> mqMaps = configs.getMqNoPerform();
            if (mqMaps != null && mqMaps.containsKey(e.getBank().name()) &&
                    "false".equalsIgnoreCase(mqMaps.get(e.getBank().name()).get("repaySuccessInfo"))) {
                log.info("当前资方{}取消获取还款消息", e.getBank().name());
                return;
            }
            if (bankSupportCheckService.isAppSupportBank(e.getBank().name())) {
                DbKeyThreadlocalStore.setBankThreadLocal(e.getBank().name());
                handleRepaySuccessInfo(e);
            }
        } catch (Exception ex) {
            log.warn("receiveRepaySuccessInfo error:" + JSONObject.toJSONString(message), ex);
            throw ex;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    public void handleRepaySuccessInfo(RepaySuccessInfo repaySuccessInfo) {
        try {
            distributedLock.lock("repaySuccessInfo:" + repaySuccessInfo.getOrderNo());
            if (!checkInfoFinished(repaySuccessInfo)) {
                repaySuccessService.handleRepaySuccessInfo(repaySuccessInfo);
            }
        } finally {
            distributedLock.unlock("repaySuccessInfo:" + repaySuccessInfo.getOrderNo());
        }
    }

    public boolean checkInfoFinished(RepaySuccessInfo repaySuccessInfo) {
        boolean flag = false;
        StagePlanCondition stagePlanCondition = new StagePlanCondition();
        stagePlanCondition.setStageOrderNo(repaySuccessInfo.getOrderNo());
        stagePlanCondition.setStageNoList(repaySuccessInfo.getStageList());
        stagePlanCondition.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
        List<StagePlan> stagePlanList = stagePlanService.listByCondition(stagePlanCondition);
        stagePlanList = stagePlanList.stream().filter(stagePlan -> stagePlan.getHbRepaidTime() != null).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(stagePlanList) && stagePlanList.size() == repaySuccessInfo.getStageList().size()) {
            log.warn("该消息已处理过:" + JSONObject.toJSONString(repaySuccessInfo));
            flag = true;
        }
        return flag;
    }

    /**
     * 接收队列中payment交易消息
     *
     * @param message
     */
    public void receiveTradeMsgInfo(@Payload Object message) {
        try {
            log.info("收到交易消息内容:{}", message instanceof String ? message : JSONObject.toJSONString(message));
            TradeMsgDto tradeMsgDto;
            if (message instanceof String) {
                tradeMsgDto = JSONObject.parseObject(String.valueOf(message), TradeMsgDto.class);
            } else {
                tradeMsgDto = JSONObject.parseObject(JSONObject.toJSONString(message), TradeMsgDto.class);
            }
            String bank = tradeMsgDto.getBank();
            Map<String, Map<String, String>> mqMaps = configs.getMqNoPerform();
            if (mqMaps != null && mqMaps.containsKey(bank) &&
                    "false".equalsIgnoreCase(mqMaps.get(bank).get("tradeMsg"))) {
                log.info("当前资方{}取消获取还款消息", bank);
                return;
            }
            try {
                DbKeyThreadlocalStore.setBankThreadLocal(bank);
                this.distributedLock.lock(bank + ":repayDetail" + tradeMsgDto.getIncomeSerial());
                tradeMsgHandlerService.handlerTrademsg(tradeMsgDto);
            } finally {
                DbKeyThreadlocalStore.clearBankThreadLocal();
                this.distributedLock.unlock(bank + ":repayDetail" + tradeMsgDto.getIncomeSerial());
            }
        } catch (Exception e) {
            log.warn("receiveTradeMsgInfo error:" + JSONObject.toJSONString(message), e);
            throw e;
        }
    }

    /**
     * 接收cardengine推送的客户更新还款卡信息的消息
     *
     * @param message
     */
    public void receiveCardEngineRepayCardInfo(@Payload Object message) {
        try {
            log.info("收到cardengine推送的客户更新还款卡信息的消息 message={}", JSONObject.toJSONString(message));
            DefaultCardUpdatedMsg e = JSONObject.parseObject(JSONObject.toJSONString(message), DefaultCardUpdatedMsg.class);
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.AIBANK.name());
            // 将客户更新的还款卡信息推送给百信
            aibankRepayCardService.pushRepayCardUpdInfoToAibank(e);

        } catch (Exception e) {
            log.warn("receiveCardEngineRepayCardInfo error:" + JSONObject.toJSONString(message), e);
            throw e;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }
}
