package cn.caijiajia.fundcore.job.esign.common;

import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.EsignRechargeServiceNoTransferService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.pipeline.v2.esign.EsignHelperService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Strings;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.PropertyPlaceholderHelper;
import org.springframework.util.SystemPropertyUtils;

import java.util.List;
import java.util.Properties;
import java.util.Queue;
import java.util.concurrent.CountDownLatch;

import static java.util.stream.Collectors.toList;

/**
 * 协议回灌异步组件
 *
 * @Author wangjingyuan
 * @Date 2020/6/8 4:12 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class ContractSignLogAsyncHandler {

    @Autowired
    private ContractSignLogService contractSignLogService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private EsignHelperService esignHelperService;
    @Autowired
    private ObtainDataFlowService obtainDataFlowService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private EsignRechargeServiceNoTransferService eSignRechargeService;

    private static final PropertyPlaceholderHelper helper = new PropertyPlaceholderHelper(SystemPropertyUtils.PLACEHOLDER_PREFIX,
            SystemPropertyUtils.PLACEHOLDER_SUFFIX);

    /**
     * 异步执行协议查询
     *
     * @param countDownLatch
     * @param bank
     * @param assetId
     * @param queue
     */
    @Async
    public void batchInsert(CountDownLatch countDownLatch, String bank, String assetId, Queue<String> queue) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            // 需回灌协议code
            List<EsignConfig.BankEsignInfo> esignInfos = esignHelperService.getNeedRechargeInfo(bank, assetId);
            String orderNo = null;
            // 循环读取并插入
            while (!Strings.isNullOrEmpty(orderNo = queue.poll())) {
                try {
                    List<ContractSignLog> contractSignLogs = contractSignLogService.selectByStageOrderNo(orderNo);
                    if (CollectionUtils.isEmpty(contractSignLogs)) {
                        JSONObject obtainData = obtainDataFlowService.obtainDate(bank, ObtainTypeEnum.RECHARGE_ESIGN, orderNo);
                        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
                        String transSerial = stageOrder.getTransSerial();
                        String creditApplyNo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                                .assetId(stageOrder.getAssetId()).build()).getRsv1();
                        Properties properties = new Properties();
                        properties.setProperty("creditApplyNo", creditApplyNo);
                        properties.setProperty("lendApplyNo", transSerial);
                        properties.setProperty("bizDate", DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD));
                        List<ContractSignLog> newContractSignLogs = esignInfos.stream()
                                .map(esignInfo -> {
                                    ContractSignLog contractSignLog = new ContractSignLog();
                                    contractSignLog.setStageOrderNo(stageOrder.getStageOrderNo());
                                    contractSignLog.setContractType(esignInfo.getTemplateCode());
                                    contractSignLog.setContractStatus(ESignStateEnum.INIT.name());
                                    contractSignLog.setContractPath(
                                            helper.replacePlaceholders(obtainData.getString(esignInfo.getTemplateCode()), properties));
                                    contractSignLog.setFund(bank);
                                    return contractSignLog;
                                })
                                .collect(toList());
                        contractSignLogService.batchInsertContractSignLog(newContractSignLogs);
                    }
                } catch (Exception e) {
                    log.warn("订单{}创建回灌记录异常", orderNo, e);
                }
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
            countDownLatch.countDown();
        }
    }

    /**
     * 异步传输回灌结果
     *
     * @param signQueue
     * @param bank
     */
    @Async
    public void transferRecharge(Queue<ContractSignLog> signQueue, String bank) {
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(bank);
            ContractSignLog contractSignLog;
            while ((contractSignLog = signQueue.poll()) != null) {
                try {
                    eSignRechargeService.recharge(contractSignLog.getStageOrderNo(), bank, null);
                } catch (Exception e) {
                    log.warn("订单{}回灌协议传输失败", contractSignLog.getStageOrderNo(), e);
                }
            }
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
