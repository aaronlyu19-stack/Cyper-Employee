package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.EsignMsg;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.events.ContractReconEvent;
import cn.caijiajia.fundcore.infrustracture.mq.producer.ESignProducer;
import cn.caijiajia.fundcore.job.esign.zjrcbank.ContractReUploadDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author liuhai
 * @Date : 2023/6/16
 */
@Slf4j
@JobInfo(jobName = "commonContractRepairAndUploadJob")
public class CommonContractRepairAndUploadJob extends JobExecutor {
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendCompositeService;

    @Autowired
    private ESignProducer eSignProducer;

    @Autowired
    private ApplicationContext applicationContext;

    @Override
    public JobResult execute(String json) {
        try {
            List<StageOrder> stageOrderList = new ArrayList<>();
            ContractReUploadDto reUploadDto = JSONObject.toJavaObject(JSONObject.parseObject(json), ContractReUploadDto.class);
            DbKeyThreadlocalStore.setBankThreadLocal(reUploadDto.getBank());
            switch (reUploadDto.getModel()) {
                case "1":
                    Date startDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getStartDate());
                    Date endDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getEndDate());
                    stageOrderList = stageOrderService.querySuccessStageOrderByScope(startDate, endDate);
                    break;
                case "2":
                    Date reallyDate = new SimpleDateFormat("yyyy-MM-dd").parse(reUploadDto.getReallyDate());
                    stageOrderList = stageOrderService.querySuccessStageOrder(reallyDate);
                    break;
                case "3":
                    stageOrderList = stageOrderService.queryOrders(reUploadDto.getStageOrderNoList());
                    break;
            }
            for (StageOrder stageOrder : stageOrderList) {
                LendTransBo lendTransBo = builedLendTransBo(stageOrder);
                List<String> interfaceIds = new ArrayList<>();
                interfaceIds.add(reUploadDto.getInterfaceId());
                //这里需要改造
                List<EsignMsg> esignMsgs = eSignMsgSendCompositeService.buildEsignMsgRepair(interfaceIds, lendTransBo);
                // 推送Esign队列
               if (esignMsgs==null){
                   log.info("协议参数构建有误!");
                   stageOrderList.remove(stageOrder);
               }
                log.info("协议重新生成订单号为"+stageOrder.getStageOrderNo());
                eSignProducer.sendESignMessage(esignMsgs);
                log.info("协议重传场景开始发送协议对账事件");
                applicationContext.publishEvent(new ContractReconEvent<>(lendTransBo.getBank(), lendTransBo.getLendForm().getAssetId(), esignMsgs));
            } //推完了协议后需要查询协议是否生成成功,如果成功后执行上传逻辑
            log.info("协议重传消息已经推送完毕,条数为 "+stageOrderList.size());
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("平安合同文件上传异常" + e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    public LendTransBo builedLendTransBo(StageOrder stageOrder) {
        CreditInfo creditInfo = creditInfoService.queryCreditInfo(CreditInfoCondition.builder()
                .uid(stageOrder.getUid()).bank(stageOrder.getFund())
                .assetId(stageOrder.getAssetId()).build());
        LendForm lendForm = new LendForm();
        lendForm.setBank(stageOrder.getFund());
        lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
        lendForm.setAssetId(stageOrder.getAssetId());
        lendForm.setDebitCardNo(stageOrder.getLendCardNo());
        lendForm.setCreditCardNo(stageOrder.getLendCardNo());
        lendForm.setUid(stageOrder.getUid());
        lendForm.setBizSerial(stageOrder.getBizSerial());
        LendProcessParam lendProcess = LendProcessParam.builder()
                .stageOrder(lendForm.getStageOrderNo())
                .applyNo(stageOrder.getTransSerial())
                .creditApplyNo(creditInfo == null ? null : creditInfo.getRsv1())
                .lendResult(QuotaHandleResult.builder().status(StatusEnum.SUCCESS).loanNo(stageOrder.getLoanReceiptNo())
                        .actualLendDt(stageOrder.getBizDate()).contractNo(stageOrder.getStageOrderNo()).build())
                .build();
        LendTransBo lendTransBo = LendTransBo.builder()
                .lendForm(lendForm)
                .lendProcess(lendProcess)
                .bank(stageOrder.getFund())
                .fixEsignFlag(true)
                .build();
        return lendTransBo;
    }


}
