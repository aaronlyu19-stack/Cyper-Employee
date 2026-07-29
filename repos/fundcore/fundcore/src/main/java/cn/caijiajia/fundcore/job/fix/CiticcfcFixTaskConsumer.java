package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.base.Splitter;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.List;
import java.util.concurrent.Callable;

@Slf4j
class CiticcfcFixTaskConsumer implements Callable {

    private static final String FIX_UPLOAD_DATA = "fundcore_file_collect_upload";

    private StageOrderMapper stageOrderMapper;

    private CreditInfoService creditInfoService;

    private BizFlowFactory bizFlowFactory;

    private String stageOrder;
    private String supportEnum;
    private String bank;
    public CiticcfcFixTaskConsumer(String stageOrder,String supportEnum,StageOrderMapper stageOrderMapper,CreditInfoService creditInfoService,BizFlowFactory bizFlowFactory,String bank){
        this.stageOrder=stageOrder;
        this.supportEnum=supportEnum;
        this.stageOrderMapper=stageOrderMapper;
        this.creditInfoService=creditInfoService;
        this.bizFlowFactory=bizFlowFactory;
        this.bank=bank;
    }

    @Override
    public Object call() throws Exception {
        try{
            DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.valueOf(bank).name());
//            if("CREDIT".equals(supportEnum)){
//                return generateCreditIamgeExtraParam(stageOrder,supportEnum);
//            }else{
                return updateStagePlanExtraParam(stageOrder,supportEnum);
//            }
        }catch(Exception e){
            log.warn("[updateStagePlanExtraParam] Exception={}", e);
        }
        return null;
    }
    private StageOrder getFixStageOrderList(String StageOderNo) {
        return stageOrderMapper.selectByOrderNo(StageOderNo);
    }
    private StageOrder getFixStageOrderByUid(String uid){
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria().andUidEqualTo(uid).andTransSerialIsNotNull();
        stageOrderExample.setOrderByClause(" updated_at desc limit 1");
        List<StageOrder> stageOrder=stageOrderMapper.selectByExample(stageOrderExample);
        if(stageOrder!=null&&!stageOrder.isEmpty()){
            return stageOrderMapper.selectByExample(stageOrderExample).get(0);
        }
        return null;
    }
    protected String updateStagePlanExtraParam(String line,String supportEnum) {
        // 订单号
        List<String> fileList = Splitter.on("|").splitToList(line);
        StageOrder order=getFixStageOrderList(fileList.get(0));
        if(order==null){
            log.warn("[updateStagePlanExtraParam]找不到订单号:{}", line);
            return null;
        }
        if("LEND".equals(supportEnum)
                &&!"LENDING".equals(order.getFundStatus())
                &&!"PAY_OFF".equals(order.getFundStatus())){
            log.warn("[updateStagePlanExtraParam]订单放款未成功，无需担保协议:{}", line);
            return null;
        }
        log.info("CiticcfcFixByS3FileDataService-updateStagePlanExtraParam={},fileList={}",order,fileList);
        if (null != order && StringUtils.isNotBlank(order.getTransSerial())){
            String bizSerial = String.join("_", BizSupportEnum.valueOf(supportEnum).toString(), order.getStageOrderNo(), String.valueOf(System.currentTimeMillis()));
            LendForm lendForm = new LendForm();
            lendForm.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
            lendForm.setAssetId(order.getAssetId());
            lendForm.setUid(order.getUid());
            lendForm.setStageOrderNo(order.getStageOrderNo());
            lendForm.setBizSerial(bizSerial);
            lendForm.setDebitCardNo(order.getLendCardNo());
            LendTransBo lendTransBo = LendTransBo.builder()
                    .bank(DbKeyThreadlocalStore.getBankThreadLocal())
                    .lendForm(lendForm)
                    .lendProcess(LendProcessParam.builder()
                            .creditApplyNo(order.getTransSerial())
                            .applyNo(order.getTransSerial())
                            .build())
                    .bizSupport(BizSupportEnum.valueOf(supportEnum))
                    .build();
            bizFlowFactory.createBizFlow(FIX_UPLOAD_DATA,bizSerial, Maps.newHashMap(),lendTransBo);
            return line;
        }else {
            log.warn("[updateStagePlanExtraParam] 找不到订单号:{}", line);
        }
        return null;
    }

}