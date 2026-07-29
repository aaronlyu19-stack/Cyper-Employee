package cn.caijiajia.fundcore.job.contract;


import cn.caijiajia.fundcore.bo.common.EsignSecondSign;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.redis.client.RedisClient;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

/**
 * 协议回灌Service
 *
 * @Author yuboyang
 * @Date 2022/8/30 下午
 **/
@Slf4j
@Service
public class DyccbRechargeFixService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;
    @Autowired
    private IFileTransferService fileTransferService;
    @Autowired
    private ESignProducer eSignProducer;
    @Value("${aws.s3.bucketName.bankgateway}")
    private String bucketName;


    /**
     * 协议回灌
     *
     * @param orderNos
     */
    public void transferFix(String interfaceId, String interfaceIdFix, List<String> orderNos, Date execDate) {
        for (String orderNo : orderNos) {
            recharge(interfaceId, interfaceIdFix, orderNo, execDate);
        }
    }

    /**
     * 协议回灌
     *
     * @param orderNo
     */
    public void recharge(String interfaceId, String interfaceIdFix, String orderNo, Date execDate) {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据资方判断需要回灌的内容
        List<EsignConfig.BankEsignInfo> bankEsignInfos = eSignConfigAnalysisService.getRechargeInfo(bank, stageOrder.getAssetId());
        if (bankEsignInfos == null || bankEsignInfos.size() == 0) {
            log.info("根据配置，未获取到订单{}需要回灌的协议", orderNo);
            return;
        }

        // 判断协议是否已回灌完成
        List<EsignConfig.BankEsignInfo> unRechargedEsigns = bankEsignInfos.stream()
                // 筛选未回灌的合同
                .filter(bankEsignInfo -> bankEsignInfo.getInterfaceId().equals(interfaceId))
                .collect(toList());
        if (CollectionUtils.isEmpty(unRechargedEsigns)) {
            log.info("订单{}协议已回灌完成，无需再次回灌", orderNo);
            return;
        }

        // 执行文件传输
        List<EsignSecondSign> rechargeMQParams = unRechargedEsigns.stream()
                .map(bankEsignInfo -> {
                    try {
                        // 执行文件传输，返回null则失败
                        FileTransferResultBo resultBo = transfer(interfaceIdFix, bank, orderNo, execDate);

                        // 封装回灌消息
                        return resultBo == null ? null : EsignSecondSign.builder()
                                .bizSerial(orderNo)
                                .templateCode(bankEsignInfo.getTemplateCode())
                                .borrowerUid(stageOrder.getUid())
                                .bucketName(bucketName)
                                .repair("true")
                                .filePath(resultBo.getDstPath())
                                .build();
                    } catch (Exception e) {
                        log.warn("执行文件传输失败", e);
                        return null;
                    }
                })
                .filter(x -> x != null && x.getFilePath() != null)
                .collect(toList());

        // 推送回灌消息
        rechargeMQParams.forEach(eSignProducer::sendEsignSecond);
    }

    /**
     * 执行文件传输
     *
     * @param bank
     * @param orderNo
     * @return
     */
    protected FileTransferResultBo transfer(String interfaceId, String bank, String orderNo, Date execDate) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        String applyNo = order.getTransSerial();
        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();

        // 授信申请号
        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("applyNo", applyNo);
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));

        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .interfaceId(interfaceId)
                .ext(exts)
                .build();
        FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);
        return resultBo;
    }
}