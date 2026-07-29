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
import cn.caijiajia.fundcore.service.fundcore.batch.AbstractLimitQueryService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2021-12-02.
 */
@Service
public class ContractReUploadService extends AbstractLimitQueryService {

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

    public void execute(Date date) {
        execute0(date);
    }

    @Override
    public Integer getCount(Date date) {
        return stageOrderService.countSuccessOrderByDate(date);
    }

    @Override
    public void handle(Date date, Integer begin, Integer limit) {
        List<StageOrder> successOrderByLimit = stageOrderService.getSuccessOrderByLimit(date, begin, limit);
        for (StageOrder stageOrder : successOrderByLimit) {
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

    @Override
    public Integer limit() {
        return 1000;
    }
}
