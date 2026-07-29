package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.ContractLogService;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.ESignMsgSendCompositeService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Created by huangshimin on 2021-08-11.
 */
@Slf4j
@JobInfo
public class YillionFixWarrantContractJob extends BatchHandleTaskExecutor {

//    private static final List<String> CONTRACT_NAME = Lists.newArrayList("ylyh_wtdbht", "ylyh_wtdbht_ylc");

    @Autowired
    private YillionContractService yillionContractService;
    @Autowired
    private ESignMsgSendCompositeService eSignMsgSendCompositeService;

    @Autowired
    private ContractLogService contractLogService;
    @Autowired
    private CreditInfoService creditInfoService;

    @Autowired
    private BizFlowFactory bizFlowFactory;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    protected void handleTaskByDate(Date date) {
        yillionContractService.execute(date);
    }

    @Override
    protected void handleTaskByOther(String str) {
        List<StageOrder> stageOrderList = yillionContractService.queryOrderListByOrderNos(Splitter.on(",").splitToList(str));
        for (StageOrder stageOrder : stageOrderList) {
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
            LendTransBo lendTransBo = LendTransBo.builder()
                    .lendForm(lendForm)
                    .lendProcess(lendProcess)
                    .bank(stageOrder.getFund())
                    .bizSupport(BizSupportEnum.LEND)
                    .build();

            bizFlowFactory.createBizFlow("fundcore_file_collect_transfer",
                    stageOrder.getStageOrderNo() + "_" + sequenceUtil.getSequenceValue(), Maps.newHashMap(), lendTransBo);

        }


//        List<String> CONTRACT_NAME= Lists.newArrayList("ylyh_wtdbht", "ylyh_wtdbht_ylc");
//        List<String> interfaceId= Lists.newArrayList("yillion.grjkjj");
//        List<String> stringList = Splitter.on("=").splitToList(str);
//        Integer length=stringList.size();
//        if(length>2){
//            if(!interfaceId.contains(stringList.get(2))){
//                Optional.ofNullable(stringList.get(2)).ifPresent(o->interfaceId.addAll(Splitter.on(",").splitToList(stringList.get(2))));
//            }
//        }
//        List<StageOrder> stageOrderList = yillionContractService.queryOrderListByOrderNos(Splitter.on(",").splitToList(stringList.get(1)));
//        for (StageOrder stageOrder : stageOrderList) {
//            if ("sendEsign".equals(stringList.get(0))) {
//                CreditInfo creditInfo = creditInfoService.queryCreditInfoByUid(stageOrder.getUid());
//                LendForm lendForm = new LendForm();
//                lendForm.setBank(stageOrder.getFund());
//                lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
//                lendForm.setAssetId(stageOrder.getAssetId());
//                lendForm.setDebitCardNo(stageOrder.getLendCardNo());
//                lendForm.setUid(stageOrder.getUid());
//
//                LendProcessParam lendProcess = LendProcessParam.builder()
//                        .creditApplyNo(Optional.ofNullable(creditInfo).isPresent() ? creditInfo.getCreditNo() : null)
//                        .stageOrder(lendForm.getStageOrderNo())
//                        .build();
//                LendTransBo lendTransBo = LendTransBo.builder()
//                        .lendForm(lendForm)
//                        .lendProcess(lendProcess)
//                        .bank(stageOrder.getFund())
//                        .build();
//                log.info("handleTaskByOther,{}",stringList);
//                if(length<=2){
//                    List<ContractLog> contractLogs = contractLogService.selectByOrderNoAndTemplateCodes(stageOrder.getStageOrderNo(), CONTRACT_NAME);
//                    yillionContractService.sendEsign(Lists.newArrayList(stageOrder), contractLogs.get(0).getCreatedAt());
//                }else {
//                    contractLogService.deleteContractLogById(4320012);
//                    if(interfaceId.contains("yillion.wtdbht.ylc")){
//                        contractLogService.deleteContractLogById(4320013);
//                    }
//                    eSignMsgSendCompositeService.pushESignMsg(interfaceId, lendTransBo);
//                }
//            } else {
//                yillionContractService.rePushWarrantContract(Lists.newArrayList(stageOrder));
//            }
//        }
    }

    /**
     * 设置动态数据源
     *
     * @param externalData
     */
    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.YILLION.name());
        return externalData;
    }
}
