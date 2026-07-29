package cn.caijiajia.fundcore.service.fundcore.repay.message.srcb;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.SrcBankConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.AbstractRepaySuccessService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@SupportBank(BankEnum.SRCBANK)
public class SrcbRepaySuccessService extends AbstractRepaySuccessService {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private SrcBankConfigs srcBankConfigs;

    /**
     * 复写还款计划
     *
     * @param repaySuccessInfo
     */
    @Override
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {
        log.info("上海农商银行还款消息参数:{}", JSONObject.toJSONString(repaySuccessInfo));

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
        if (CollectionUtils.isEmpty(stagePlans) || StagePlanStatusEnum.PAY_OFF.name().equals(stagePlans.get(0).getFundStatus())) {
            return;
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlans.get(0).getStageOrderNo());
        if (!isNewAssetId(stageOrder.getAssetId())) {
            log.info("上海农商银行还款消息对应asset无需创建业务流");
            //之前的assetId订单通过job隔天创建业务流
            return;
        }
        newPipelineTask(stagePlans.get(0));

//        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());
//        String bizSerial = repaySuccessInfo.getOrderNo()+"_"+repaySuccessInfo.getStageList().get(0)+"_srcbRepay";
//        createRepayBizFlowTask(repaySuccessInfo, stagePlans, bizSerial, null, false);
    }

    public void newPipelineTask(StagePlan stagePlan) {
        StageOrder stageOrder=stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
        RepaySuccessInfo repaySuccessInfo=new RepaySuccessInfo();
        repaySuccessInfo.setBank(BankEnum.SRCBANK);
        repaySuccessInfo.setOrderNo(stagePlan.getStageOrderNo());
        repaySuccessInfo.setUid(stageOrder.getUid());
        repaySuccessInfo.setRepayTime(stagePlan.getHbRepaidTime());
        repaySuccessInfo.setStageList(Lists.newArrayList(stagePlan.getStageNo()));
        String bizSerial = UUID.randomUUID().toString();
        log.info("上海农商银行还款重推消息参数:{},{}", JSONObject.toJSONString(repaySuccessInfo),bizSerial);
        createRepayBizFlowTask(repaySuccessInfo, Lists.newArrayList(stagePlan), bizSerial, null, false);
    }

    public boolean isNewAssetId(String assetId) {
        return srcBankConfigs.getNewAssetId().contains(assetId);
    }
}
