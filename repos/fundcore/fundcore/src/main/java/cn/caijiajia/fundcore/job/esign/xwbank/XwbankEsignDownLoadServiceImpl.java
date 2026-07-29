package cn.caijiajia.fundcore.job.esign.xwbank;

import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.common.ObtainContractIdResp;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.esign.IEsignDownLoadService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 新网协议下载
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.XWBANK)
public class XwbankEsignDownLoadServiceImpl implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;

    @Autowired
    private IFileTransferService fileTransferService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate,String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
//        // 根据资方判断需要回灌的内容
//        List<EsignConfig.BankEsignInfo> rechargedEsigns = eSignConfigAnalysisService.getRechargeInfo(stageOrder.getFund(), stageOrder.getAssetId());
//        if (CollectionUtils.isEmpty(rechargedEsigns)) {
//            log.info("根据配置，未获取到订单{}需要回灌的协议", orderNo);
//        }
//
//        // 执行文件传输
//        rechargedEsigns.stream().forEach(bankEsignInfo -> {
//            try {
//                // 执行文件传输
//                transfer(bankEsignInfo, stageOrder.getFund(), stageOrder, execDate);
//            } catch (Exception e) {
//                log.warn("执行文件传输失败", e);
//            }
//        });

        try {
            // 执行文件传输
            transfer(stageOrder.getFund(), stageOrder, execDate);
        } catch (Exception e) {
            log.warn("执行文件传输失败", e);
        }

    }

    /**
     * 执行文件传输
     *
     * @param bank
     * @param order
     * @return
     */
    protected FileTransferResultBo transfer(String bank, StageOrder order, Date execDate) {
        // 执行文件传输
        String applyNo = order.getTransSerial();

        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();

        exts.put("stageOrderNo", order.getStageOrderNo());
        exts.put("orderNo", order.getStageOrderNo());
        exts.put("applyNo", applyNo);
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
        exts.put("date", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYY_MM_DD));
        exts.put("loanNo", order.getLoanReceiptNo());
        exts.put("transSerial", order.getTransSerial());
        exts.put("loanBizNo", JSONObject.parseObject(order.getRespInfo()).getString("loanBizNo"));

        FileTransferNode node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .ext(exts)
                .build();
        String req = JSON.toJSONString(node);
        ObtainContractIdResp obtainContractIdResp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.OBTAIN_CONTRACT_FILEID,
                req, ObtainContractIdResp.class);
        String fileId = Optional.ofNullable(obtainContractIdResp.getRespJson()).map(v -> v.getString("fileId")).orElse(null);
        if (!Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS) || Objects.isNull(fileId)) {
            log.warn("{}执行文件传输失败，没有成功获取到资方合同的fileId,fundgw请求参数：{}，result:{}",
                    bank, req, JSON.toJSONString(obtainContractIdResp));
            return FileTransferResultBo.builder().status(obtainContractIdResp.getStatus()).bizSerial(node.getBizSerial()).build();
        }
        exts.put("fileId", fileId);
        node = FileTransferNode.builder()
                .bizSerial(UuidUtils.getUuid())
                .ext(exts)
                .build();
        req = JSON.toJSONString(node);
        obtainContractIdResp = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.CONTRACT_DOWN,
                req, ObtainContractIdResp.class);
        if (!Objects.equals(obtainContractIdResp.getStatus(), StatusEnum.SUCCESS)) {
            log.warn("{}执行文件传输失败,fundgw请求参数：{}", bank, req);
        }
        return FileTransferResultBo.builder().status(obtainContractIdResp.getStatus()).bizSerial(node.getBizSerial()).build();
    }
}
