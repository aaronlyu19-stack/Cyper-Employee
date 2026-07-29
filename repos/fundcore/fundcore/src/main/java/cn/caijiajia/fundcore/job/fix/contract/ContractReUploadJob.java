package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;

/**
 * 针对放款后异步流程启用的修复协议的job
 * Created by huangshimin on 2021-12-02.
 */
@JobInfo
public class ContractReUploadJob extends BatchHandleTaskExecutor {


    @Autowired
    private ContractReUploadService contractReUploadService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private Configs configs;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Autowired
    private BfFlowService bfFlowService;


    @Override
    protected void handleTaskByDate(Date date) {
        contractReUploadService.execute(date);

    }

    @Override
    protected void handleTaskByOther(String str) {
        List<StageOrder> stageOrderList = stageOrderService.queryOrders(Splitter.on(",").splitToList(str));
        for (StageOrder stageOrder : stageOrderList) {
            LendTransBo lendTransBo;
            BfFlowInfo flowInfo = bfFlowService.queryBfFlow(stageOrder.getBizSerial(), BizFlowStatus.SUCCESS);
            if (flowInfo != null && StringUtils.isNotBlank(flowInfo.getRequestParam())) {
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

                LendProcessParam lendProcess = LendProcessParam.builder()
                        .stageOrder(lendForm.getStageOrderNo())
                        .applyNo(stageOrder.getTransSerial())
                        .lendResult(QuotaHandleResult.builder().status(StatusEnum.SUCCESS).build())
                        .build();
                lendTransBo = LendTransBo.builder()
                        .lendForm(lendForm)
                        .lendProcess(lendProcess)
                        .bank(stageOrder.getFund())
                        .dataJson(new JSONObject())
                        .bizSupport(BizSupportEnum.LEND)
                        .build();
            }

            bizFlowFactory.createBizFlow(configs.getLendSuccessGenContractMap().get(stageOrder.getFund()),
                    stageOrder.getStageOrderNo() + "_" + sequenceUtil.getSequenceValue(), Maps.newHashMap(), lendTransBo);

        }
    }
}
