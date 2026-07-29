package cn.caijiajia.fundcore.service.standard.esign;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.FileTransferResultBo;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.config.EsignConfig;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.CreditInfoSnapshot;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.credit.handler.CreditInfoSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.esign.support.ESignConfigAnalysisService;
import cn.caijiajia.fundcore.service.fundcore.file.transfer.IFileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author wuhw
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZXBANK, supportBanks = {BankEnum.ZXXWDBANK})
public class ZxbankEsignDownLoadService implements IEsignDownLoadService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ESignConfigAnalysisService eSignConfigAnalysisService;

    @Autowired
    private IFileTransferService fileTransferService;

    @Autowired
    private FundStandardSpecialNotifyEsignService fundStandardSpecialNotifyEsignService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private CreditInfoSnapshotService creditInfoSnapshotService;

    private static final List<String> CREDIT_RECHARGE_LIST = Lists.newArrayList();

    private static final List<String> LEND_RECHARGE_LIST = Lists.newArrayList();

    static {
        //人贷款客户承诺确认书
        LEND_RECHARGE_LIST.add("351");
        //综合授权书（中关村版）
        LEND_RECHARGE_LIST.add("579");
        //个人征信查询授权书
        CREDIT_RECHARGE_LIST.add("320");
        //个人信息查询及使用授权书
        CREDIT_RECHARGE_LIST.add("343");
        //贷款债转确认协议
        LEND_RECHARGE_LIST.add("602");
        //放款凭证
        LEND_RECHARGE_LIST.add("962");
        //个人借款合同
        LEND_RECHARGE_LIST.add("111");
    }

    private static List<String> OrderStatusList = Lists.newArrayList(StageOrderStatus.LENDING.toString(), StageOrderStatus.PAY_OFF.toString());

    @Override
    public void rechargeEsignDownLoad(String orderNo, Date execDate,String type) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(orderNo);
        // 根据资方判断需要回灌的内容
        List<EsignConfig.BankEsignInfo> rechargedEsigns = eSignConfigAnalysisService.getRechargeInfo(stageOrder.getFund(), stageOrder.getAssetId());
        if (CollectionUtils.isEmpty(rechargedEsigns)) {
            log.info("根据配置，未获取到订单{}需要回灌的协议", orderNo);
        }
        //如果是非联合贷,移除联合贷综合授权书
        if (!getUniteFlag(stageOrder)) {
            rechargedEsigns = rechargedEsigns.stream().filter(bankEsignInfo -> !"zxbank.lhdzhsqs.contract".equals(bankEsignInfo.getInterfaceId())).collect(Collectors.toList());
        }

        // 执行文件传输
        rechargedEsigns.stream().forEach(bankEsignInfo -> {
            try {
                // 执行文件传输
                transfer(bankEsignInfo, stageOrder.getFund(), stageOrder, execDate);
            } catch (Exception e) {
                log.warn("执行文件传输失败", e);
            }
        });

        if (OrderStatusList.contains(stageOrder.getFundStatus())) {
            fundStandardSpecialNotifyEsignService.rechargeEsignDownLoad(orderNo, execDate,type);
        } else {
            log.info("ZxbankEsignDownLoadService订单放款失败无需回灌协议,{}", orderNo);
        }
    }

    /**
     * 执行文件传输
     *
     * @param bankEsignInfo
     * @param bank
     * @param order
     * @return
     */
    protected FileTransferResultBo transfer(EsignConfig.BankEsignInfo bankEsignInfo, String bank, StageOrder order, Date execDate) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(order.getUid()).bank(order.getFund())
                .assetId(order.getAssetId()).build());
        List<String> creditList=new ArrayList<>(CREDIT_RECHARGE_LIST);
        List<String> lendList=new ArrayList<>(LEND_RECHARGE_LIST);
        CreditInfoSnapshot creditInfoSnapshot = creditInfoSnapshotService.queryCreditInfoSnapshotByApplyNo(order.getCreditApplyNo());
        //如果判读是非联合贷,无需回灌中关村协议
        if (!getUniteFlag(order)) {
            lendList.remove("579");
        }
        // FileGW扩展字段
        Map<String, Object> exts = Maps.newHashMap();

//        exts.put("creditApplyId", creditInfo.getCreditNo());
        exts.put("creditApplyId", creditInfoSnapshot.getCreditNo());
        exts.put("lendApplyNo", order.getTransSerial());
//        exts.put("creditApplyNo", creditInfo.getRsv1());
        exts.put("creditApplyNo", order.getCreditApplyNo());
        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
        exts.put("execDate", DateUtils.dateToString(execDate, DateStyle.YYYYMMDD));
//        exts.put("creditData", DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD));
        exts.put("creditData", DateUtils.dateToString(creditInfoSnapshot.getCreditBeginDate(), DateStyle.YYYYMMDD));
        if (bankEsignInfo.getRechargeFileGwTransferId().contains("credit")) {
            for (String fileType : creditList) {
                exts.put("fileType", fileType);
//                exts.put("fileNamePrefix", creditInfo.getCreditNo() + "-" + fileType);
                exts.put("fileNamePrefix", creditInfoSnapshot.getCreditNo() + "-" + fileType);
                FileTransferNode node = FileTransferNode.builder()
                        .bizSerial(UuidUtils.getUuid())
                        .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                        .ext(exts)
                        .build();
                FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);
            }
        }
        if (bankEsignInfo.getRechargeFileGwTransferId().contains("lend")) {
            if (order.getFundStatus().equals(StageOrderStatus.LENDING.toString()) ||
                    order.getFundStatus().equals(StageOrderStatus.PAY_OFF.toString())) {
                for (String fileType : lendList) {
                    exts.put("fileType", fileType);
                    if ("111".equals(fileType)) {
                        exts.put("fileNamePrefix", order.getFundAccountNo());
                        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
                        exts.put("lendApplyNo", order.getTransSerial());
                    } else if ("579".equals(fileType)) {
//                        exts.put("fileNamePrefix", creditInfo.getCreditNo() + "-" + fileType);
//                        exts.put("bizDt", DateUtils.dateToString(creditInfo.getCreditAt(), DateStyle.YYYYMMDD));
//                        exts.put("lendApplyNo", creditInfo.getRsv1());
                        exts.put("fileNamePrefix", creditInfoSnapshot.getCreditNo() + "-" + fileType);
                        exts.put("bizDt", DateUtils.dateToString(creditInfoSnapshot.getCreditBeginDate(), DateStyle.YYYYMMDD));
                        exts.put("lendApplyNo", order.getCreditApplyNo());
                    } else {
                        exts.put("fileNamePrefix", order.getFundAccountNo() + "-" + fileType);
                        exts.put("bizDt", DateUtils.dateToString(order.getBizDate(), DateStyle.YYYYMMDD));
                        exts.put("lendApplyNo", order.getTransSerial());
                    }
                    FileTransferNode node = FileTransferNode.builder()
                            .bizSerial(UuidUtils.getUuid())
                            .interfaceId(bankEsignInfo.getRechargeFileGwTransferId())
                            .ext(exts)
                            .build();
                    FileTransferResultBo resultBo = fileTransferService.executeFileTransfer(node);

                }
            }
        }
        return null;
    }

    //根据返回判断是否为联合贷
    private  Boolean getUniteFlag(StageOrder stageOrder) {
        if (stageOrder.getRespInfo() != null) {
            JSONObject lendResponseJson = JSONObject.parseObject(stageOrder.getRespInfo());
            if (lendResponseJson.containsKey("uniteFlag")) {
                return (Boolean) lendResponseJson.get("uniteFlag");
            }
        }
        return false;
    }
}
