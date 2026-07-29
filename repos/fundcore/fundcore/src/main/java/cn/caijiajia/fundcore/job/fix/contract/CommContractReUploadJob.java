package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.job.CommContractReUploadBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
@JobInfo(jobName = "commContractReUploadJob")
public class CommContractReUploadJob extends JobExecutor {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private BfFlowService bfFlowService;


    @Override
    public JobResult execute(String externalData) {

        try {
            CommContractReUploadBo commContractReUploadBo = JSONObject.parseObject(externalData, CommContractReUploadBo.class);
            DbKeyThreadlocalStore.setBankThreadLocal(commContractReUploadBo.getBank());

            List<StageOrder> stageOrderList = stageOrderService.queryOrders(commContractReUploadBo.getOrderNos());
            for (StageOrder stageOrder : stageOrderList) {
                LendTransBo lendTransBo;
                BfFlowInfo flowInfo = bfFlowService.queryBfFlow(stageOrder.getBizSerial(), BizFlowStatus.SUCCESS);
                if (flowInfo != null && org.apache.commons.lang3.StringUtils.isNotBlank(flowInfo.getRequestParam())) {
                    String value = JSONObject.parseObject(flowInfo.getRequestParam()).getString("value");
                    lendTransBo = JSONObject.parseObject(value, LendTransBo.class);
                } else {
                    LendForm lendForm = new LendForm();
                    lendForm.setBank(stageOrder.getFund());
                    lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
                    lendForm.setAssetId(stageOrder.getAssetId());
                    lendForm.setDebitCardNo(stageOrder.getLendCardNo());
                    lendForm.setCreditCardNo(stageOrder.getLendCardNo());
                    lendForm.setUid(stageOrder.getUid());
                    lendForm.setBizSerial(stageOrder.getBizSerial());
                    lendForm.setAmount(stageOrder.getAmount());
                    lendForm.setTotalStage(stageOrder.getTotalStage());

                    LendProcessParam lendProcess = LendProcessParam.builder()
                            .stageOrder(lendForm.getStageOrderNo())
                            .applyNo(stageOrder.getTransSerial())
                            .lendApplyTime(stageOrder.getBizDate())
                            .lendResult(QuotaHandleResult.builder().status(StatusEnum.SUCCESS).build())
                            .build();

                    if (MapUtils.isNotEmpty(commContractReUploadBo.getHandleResultMap()) && commContractReUploadBo.getHandleResultMap().containsKey(stageOrder.getStageOrderNo())) {
                        lendProcess.setLendResult(commContractReUploadBo.getHandleResultMap().get(stageOrder.getStageOrderNo()));

                    }
                    lendTransBo = LendTransBo.builder()
                            .lendForm(lendForm)
                            .lendProcess(lendProcess)
                            .bank(stageOrder.getFund())
                            .dataJson(new JSONObject())
                            .bizSupport(BizSupportEnum.valueOf(commContractReUploadBo.getBizSupport()))
                            .build();
                }

                bizFlowFactory.createBizFlow(commContractReUploadBo.getBsKey(),
                        stageOrder.getStageOrderNo() + "_" + sequenceUtil.getSequenceValue(), Maps.newHashMap(), lendTransBo);

            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);

        } catch (Exception e) {
            log.warn("JOB执行异常",e);
            throw e;
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }

    }
}
