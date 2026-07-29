package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 外部参数格式为：资方,协议id|协议id,uid=uid|uid或者orderNo=订单号|订单号
 * Created by huangshimin on 2022-02-08.
 */
@JobInfo
public class RepairRebuildOrderEsignJob extends FundcoreJobExecutor {


    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Override
    protected void executeInternal(String externalData) {
        // 协议interfaceId
        List<String> interfaceIdList = Splitter.on("|").splitToList(externalData.substring(0, externalData.indexOf(",")));
        String externalData01 = externalData.substring(externalData.indexOf(",") + 1);
        // 协议code
        List<String> contractNameList = Splitter.on("|").splitToList(externalData01.substring(0, externalData01.indexOf(",")));
        String substring = externalData01.substring(externalData01.indexOf(",") + 1);
        List<String> stringList = Splitter.on("=").splitToList(substring);
        List<String> orderList = Splitter.on("|").splitToList(stringList.get(1));
        for (String item : orderList) {
            List<ContractLog> contractLogs = contractLogService.queryContractLogs(item, contractNameList);
            CreditInfo info;
            StageOrder order;
            if ("uid".equals(stringList.get(0))) {
                order = stageOrderService.getLeastOrderByUid(item);
                info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(order.getUid()).bank(order.getFund())
                        .assetId(order.getAssetId()).build());

            } else {
                order = stageOrderService.getStageOrderByStageOrderNo(item);
                info = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                        .uid(order.getUid()).bank(order.getFund())
                        .assetId(order.getAssetId()).build());
            }
            LendForm lendForm = new LendForm();
            lendForm.setAssetId(order.getAssetId());
            lendForm.setUid(order.getUid());
            lendForm.setBank(order.getFund());
            lendForm.setDebitCardNo(order.getLendCardNo());
            lendForm.setBizSerial(order.getBizSerial());
            lendForm.setStageOrderNo(order.getStageOrderNo());
            lendForm.setTotalStage(order.getTotalStage());
            lendForm.setAmount(order.getAmount());
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("repairRebuildOrder", true);
            LendTransBo lendTransBo = LendTransBo.builder()
                    .lendForm(lendForm)
                    .eSignInterfaceIds(interfaceIdList)
                    .bank(order.getFund())
                    .dataJson(jsonObject)
                    .lendProcess(LendProcessParam.builder()
                            .creditApplyNo(info.getRsv1())
                            .build())
                    .build();
            if (contractLogs == null || contractLogs.size() == 0) {
                eSignMsgSendService.pushESignMsg(interfaceIdList, lendTransBo);
            } else if (contractLogs.stream()
                    .anyMatch(contractLog -> !ESignStateEnum.SUCCESS.name().equals(contractLog.getState()))) {
                // 未完成合同
                List<ContractLog> unCreateGencontractLogs = contractLogs.stream()
                        .filter(contractLog -> !ESignStateEnum.SUCCESS.name().equals(contractLog.getState())).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(unCreateGencontractLogs)) {
                    eSignMsgSendService.pushESignMsgWithoutDb(interfaceIdList, lendTransBo, unCreateGencontractLogs);
                    contractLogService.updateContractLog(unCreateGencontractLogs);
                }
            }
        }
    }
}
