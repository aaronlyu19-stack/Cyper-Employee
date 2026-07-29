package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.condition.CreditInfoCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.*;

@Slf4j
@JobInfo(jobName = "commonContractReuploadOtherJob")
public class CommonContractReuploadOtherJob extends FundcoreJobExecutor {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private SequenceUtil sequenceUtil;

    private static String biz_key_push ="fundcore_esign_push";
    private static String biz_key_upload ="fundcore_syxj_upload_image_esign";

    @Override
    protected void executeInternal(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            log.warn("commonContractReuploadJob-param参数为空");
            return;
        }
        List<String> paramList = Splitter.on(",").splitToList(externalData);
        List<StageOrder> stageOrderList = stageOrderService.queryOrders(paramList);
        if(CollectionUtils.isEmpty(stageOrderList)){
            log.warn("commonContractReuploadJob-param订单号获取失败,{}",externalData);
            return;
        }
        if("LEND".equals(paramList.get(0))){
            stageOrderList  = stageOrderList.stream().filter(o-> Lists.newArrayList(LENDING.name(), PAY_OFF.name(), FAILED.name()).contains(o.getFundStatus())).collect(Collectors.toList());
        }else{
            stageOrderList  = stageOrderList.stream().filter(o-> Lists.newArrayList(LENDING.name(), PAY_OFF.name()).contains(o.getFundStatus())).collect(Collectors.toList());
        }
        if(CollectionUtils.isEmpty(stageOrderList)){
            log.warn("commonContractReuploadJob-param无放款成功订单,{}",externalData);
            return;
        }
        log.info("commonContractReuploadJob-param订单信息,{}",externalData);
        for (StageOrder stageOrder : stageOrderList) {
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
                    .creditApplyNo(creditInfo == null ?null:creditInfo.getRsv1())
                    .lendResult(QuotaHandleResult.builder().status(StatusEnum.SUCCESS).loanNo(stageOrder.getLoanReceiptNo())
                            .actualLendDt(stageOrder.getBizDate()).contractNo(stageOrder.getStageOrderNo()).build())
                    .build();
            LendTransBo lendTransBo = LendTransBo.builder()
                    .lendForm(lendForm)
                    .lendProcess(lendProcess)
                    .bank(stageOrder.getFund())
                    .bizSupport(BizSupportEnum.valueOf(paramList.get(0)))// LEND/CREDIT
                    .fixEsignFlag(true)
                    .build();
            // 拼参数，发消息
            bizFlowFactory.createBizFlow(biz_key_push,
                    stageOrder.getStageOrderNo() +"_"+"pu"+ "_" + sequenceUtil.getSequenceValue(), Maps.newHashMap(), lendTransBo);
            // 上传
            bizFlowFactory.createBizFlow(biz_key_upload,
                    stageOrder.getStageOrderNo() +"_"+"up"+ "_" + sequenceUtil.getSequenceValue(), Maps.newHashMap(), lendTransBo);
            log.info("commonContractReuploadJob-param业务流信息,{}",stageOrder.getStageOrderNo());
        }
    }
}
