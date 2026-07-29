
package cn.sunline.cls.own.batch.dataRecon.kafka;

import cn.caijiajia.fundconfig.common.constant.YesNoEnum;
import cn.caijiajia.kafka.api.MQAutoConsumer;
import cn.caijiajia.kafka.api.MQConsumerFactory;
import cn.caijiajia.kafka.api.Msg;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.own.batch.dataRecon.common.RepayPlanReconService;
import cn.sunline.cls.own.batch.dataRecon.kafka.bo.FilegwItemBo;
import cn.sunline.cls.own.batch.dataRecon.kafka.bo.FundRepayPlanLogBO;
import cn.sunline.cls.own.batch.dataRecon.kafka.sleep.KafkaSleepService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class FundCoreKafkaMessageConsumer {
    public Logger log = LoggerFactory.getLogger(getClass());
    private static final String Y = "Y";
    private static final String REPAY = "repay_plan_snapshot";
    private static final String RSV3_LEND  = "LEND";
    @Value("${kafka.init.flag}")
    private String kafkaInitFlag; // 初始化kafka的consumer，如果为N则不进行开机初始化，主环境为Y
    @Autowired
    private MQConsumerFactory factory;
    @Autowired
    private LoanCoreAppConfig configs;
    @Autowired
    private KafkaSleepService kafkaSleepService;

    @Autowired
    private RepayPlanReconService repayPlanReconService;

    private MQAutoConsumer consumer;

    @PostConstruct
    public void init() throws Exception {
        if (YesNoEnum.Y.name().equals(kafkaInitFlag)) {
            log.info("KAFKA-INIT-FLAG ON, ALLOWED TO CONSUME");
            String topic = configs.getKafkaFundWallCfg().getKafkaFundWallTopic();
            String groupId = configs.getKafkaFundWallCfg().getKafkaFundWallGroupId();
            String clusterName = configs.getKafkaFundWallCfg().getKafkaFundWallClusterName();
            consumer = factory.buildMQAutoConsumer(clusterName, topic, groupId, this::onKafkaMsg);
            if (YesNoEnum.Y.name().equals(configs.getKafkaFundWallCfg().getKafkaFundWallPauseOnStart())) {
                log.info("kafka paused on start");
                consumer.pause();
            }
        } else {
            log.info("KAFKA-INIT-FLAG OFF, NOT ALLOWED TO CONSUME");
        }
    }

    public void carryOn() {
        consumer.resume();
    }

    public void pause() {
        consumer.pause();
    }

    public boolean onKafkaMsg(Msg msg) {
        // 消费queue的数据，落地
        try {
            kafkaSleepService.waitForRandomMilliSecs();
            JSONObject jsonObject = JSONObject.parseObject(msg.getMsgBodyAsString());
            String newSource = jsonObject.getString("new_source");
            if (!REPAY.equals(newSource)) {
                log.debug("for settlement, toss"); // 只看new_source === repay的
                return true;
            }
            if(configs.getKafkaFundWallCfg().isFundCoreKafkaMessageConsumerSwitch()){
                log.info("接受binlog-->{}", jsonObject);
            }
            FundRepayPlanLogBO fundRepayPlanLogBO = FundRepayPlanLogBO.parseFromJsonObject(jsonObject);
            if(!judgeWhetherPersist(fundRepayPlanLogBO)){
                return true;
            }
            try {
                FilegwItemBo item = repayPlanReconService.convertFilegwItemBo(fundRepayPlanLogBO);
                return repayPlanReconService.save(item);
            } catch (Exception ex) {
                if ( ExceptionUtils.getMessage(ex).contains("Duplicate entry")){
                    log.warn("DUP-KEY encountered, fund={}, orderNo={}", fundRepayPlanLogBO.getFund(), fundRepayPlanLogBO.getStageOrderNo());
                } else {
                    log.error("kafka msg saving error", ex);
                }
                return Y.equals(configs.getKafkaFundWallCfg().getKafkaFundWallErrSwallow()); // swallow=Y则返回true, 示意消费成功; N则返回false, 示意扔回去,重新再消费
            }
        } catch (Exception e) {
            log.error("kafka msg parsed error", e);
            try {
                Thread.sleep(10000); // 遇错延迟10s，避免暴力刷日志
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            return Y.equals(configs.getKafkaFundWallCfg().getKafkaFundWallErrSwallow()); // swallow=Y则返回true, 示意消费成功; N则返回false, 示意扔回去,重新再消费
        }
    }

    private boolean judgeWhetherPersist(FundRepayPlanLogBO fundRepayPlanLogBO) {
        //只有指定的资方才落表
        if(CollectionUtils.isEmpty(configs.getKafkaFundWallCfg().getNewFlowBankList().keySet()) || !configs.getKafkaFundWallCfg().getNewFlowBankList().keySet().contains(fundRepayPlanLogBO.getFund())){
            return false;
        }

        if(RSV3_LEND.equals(fundRepayPlanLogBO.getRsv3())){
            return false;
        }

        //应还发生变更
        if(subtract(fundRepayPlanLogBO.getDuePrincipal(),fundRepayPlanLogBO.getPreDuePrincipal()) != 0
                || subtract(fundRepayPlanLogBO.getDueInterest(),fundRepayPlanLogBO.getPreDueInterest()) != 0
                || subtract(fundRepayPlanLogBO.getDueCharge(),fundRepayPlanLogBO.getPreDueCharge()) != 0
                || subtract(fundRepayPlanLogBO.getDuePenalty(),fundRepayPlanLogBO.getPreDuePenalty()) != 0
                || subtract(fundRepayPlanLogBO.getDueBreachOverdue(),fundRepayPlanLogBO.getPreDueBreachOverdue()) != 0

                || subtract(fundRepayPlanLogBO.getDueBreachEarlySettle(),fundRepayPlanLogBO.getPreDueBreachEarlySettle()) != 0
                ||subtract( fundRepayPlanLogBO.getDueFee(),fundRepayPlanLogBO.getPreDueFee()) != 0
                || subtract(fundRepayPlanLogBO.getDueReduAmount(),fundRepayPlanLogBO.getPreDueReduAmount()) != 0){
            return true;
        }
        return false;

    }
    private   int subtract(Integer before, Integer after) {
        return nullToZeroInt(after) - nullToZeroInt(before);
    }

    private int nullToZeroInt(Integer i) {
        return i != null ? i : 0;
    }

}