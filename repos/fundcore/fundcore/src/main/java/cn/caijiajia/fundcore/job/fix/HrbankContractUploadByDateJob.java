package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.filegw.common.req.SubFileTransferReq;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.ContractLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.mapper.ContractLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * 已生成协议
 * 根据日期进行协议上传
 */
@Slf4j
@JobInfo(jobName = "hrbankContractUploadByDateJob")
public class HrbankContractUploadByDateJob extends BatchHandleTaskExecutor {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private ContractLogMapper contractLogMapper;
    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private Configs configs;

    /**
     * 参数形式：资方,20220801-20220812
     * by日期
     *
     * @param externalData
     */
    @Override
    protected void handleTaskByDate(Date externalData) {

        Map<String, Object> objectMap = configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal());
        String contractName = (String) objectMap.getOrDefault("uploadContractName", "hrbank.grwtdbht");

        List<ContractLog> contractLogs = contractLogMapper.selectContractByDateAndContractName(
                externalData,
                contractName, DbKeyThreadlocalStore.getBankThreadLocal());

        if (CollectionUtils.isEmpty(contractLogs)) {
            log.warn("HrbankContractUploadByDateJob-当日无放款成功订单,{}", externalData);
            return;
        }
        log.info("HrbankContractUploadByDateJob-handleTaskByDate,{},{}", DateUtils.dateToString(externalData, DateStyle.YYYYMMDD), contractLogs.size());

        for (ContractLog contractLog : contractLogs) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(contractLog.getContractSerial());
            if (Objects.isNull(stageOrder)) continue;
            contractPushFund(externalData, stageOrder, contractLog);
        }
    }

    /**
     * 参数形式：资方,订单号，订单号,
     * by订单同步
     */
    @Override
    protected void handleTaskByOther(String stageOderNo) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOderNo);
        if (Objects.isNull(stageOrder)) {
            log.warn("HrbankContractUploadByDateJob-订单号不存在,{}", stageOderNo);
            return;
        }

        Map<String, Object> objectMap = configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal());
        String contractName = (String) objectMap.getOrDefault("uploadContractName", "hrbank.grwtdbht");

        List<ContractLog> contractLogs = contractLogService.selectByOrderNoAndTemplateCodes(stageOrder.getStageOrderNo(), Lists.newArrayList(contractName));
        if (Objects.isNull(contractLogs)) {
            return;
        }
        contractPushFund(stageOrder.getBizDate(), stageOrder, contractLogs.get(0));
    }

    private void contractPushFund(Date externalData, StageOrder stageOrder, ContractLog contractLog) {
        try {
            LendForm lendForm = new LendForm();
            lendForm.setBank(stageOrder.getFund());
            lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
            lendForm.setAssetId(stageOrder.getAssetId());
            lendForm.setDebitCardNo(stageOrder.getLendCardNo());
            lendForm.setCreditCardNo(stageOrder.getLendCardNo());
            lendForm.setUid(stageOrder.getUid());
            lendForm.setBizSerial(stageOrder.getBizSerial());

            LendTransBo lendTransBo = LendTransBo.builder()
                    .lendBizDate(DateUtils.dateToString(externalData, DateStyle.YYYYMMDD))
                    .lendForm(lendForm)
                    .bank(stageOrder.getFund())
                    .bizSupport(BizSupportEnum.valueOf("LEND"))
                    .fixEsignFlag(true)
                    .build();

            FileGwTransferReq fileGwTransferReq = buildFileGwTransferReq(contractLog, lendTransBo, stageOrder);

            fileGwTransferAdapter.transfer(fileGwTransferReq);

        } catch (Exception e) {
            log.warn("HrbankContractUploadByDateJob-协议补传异常,{}", stageOrder.getStageOrderNo(), e);
        }
    }

    private FileGwTransferReq buildFileGwTransferReq(ContractLog contractLog, LendTransBo lendTransBo, StageOrder order) {
        List<SubFileTransferReq> subFileTransferReqs = new ArrayList<>();

        HashMap<String, Object> extFields = Maps.newHashMap();

        SubFileTransferReq subReq = subFileTransferReq(
                contractLog.getS3Bucket(),
                contractLog.getS3Path(),
                order.getTransSerial() + "_006.pdf",
                contractLog.getContractSerial());

        subFileTransferReqs.add(subReq);

        extFields.put("bizDate", lendTransBo.getLendBizDate());
        extFields.put("lendApplyNo", order.getTransSerial());


        return FileGwTransferReq.builder()
                .bizSerial(UUID.randomUUID().toString())
                .interfaceId("reupload.hrbank.lend.file")
                .subFileTransferReqs(subFileTransferReqs)
                .extField(extFields)
                .build();
    }

    protected SubFileTransferReq subFileTransferReq(String imageBucket, String fileId, String detFileName, String srcFileExt) {
        return SubFileTransferReq.builder()
                .s3Bucket(imageBucket)
                .srcFileId(fileId)
                .dstFileName(detFileName)
                .srcFileExt(srcFileExt)
                .build();
    }
}
