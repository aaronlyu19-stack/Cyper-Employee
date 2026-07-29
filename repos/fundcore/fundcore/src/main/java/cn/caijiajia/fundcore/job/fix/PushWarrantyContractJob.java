//package cn.caijiajia.fundcore.job.fix;
//
//import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
//import cn.caijiajia.bankgateway.common.form.LendForm;
//import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
//import cn.caijiajia.fundcore.bo.fundcorebo.LendProcessParam;
//import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
//import cn.caijiajia.fundcore.configuration.Configs;
//import cn.caijiajia.fundcore.enums.BizSupportEnum;
//import cn.caijiajia.fundcore.domain.StageOrder;
//import cn.caijiajia.fundcore.domain.StageOrderExample;
//import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
//import cn.caijiajia.fundcore.mapper.StageOrderMapper;
//import cn.caijiajia.fundcore.support.BizFlowFactory;
//import cn.caijiajia.fundcore.util.DateUtils;
//import cn.caijiajia.schedulerplus.client.JobInfo;
//import com.google.common.collect.Lists;
//import com.google.common.collect.Maps;
//import org.apache.commons.collections4.MapUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.util.Date;
//import java.util.List;
//import java.util.Map;
//
///**
// * Created by huangshimin on 2019-09-02.
// */
//@JobInfo(jobName = "pushWarrantyContractJob")
//public class PushWarrantyContractJob extends FundcoreJobExecutor {
//
//    @Autowired
//    private BizFlowFactory bizFlowFactory;
//    @Autowired
//    private StageOrderMapper stageOrderMapper;
//    @Autowired
//    private Configs configs;
//
//    @Override
//    protected void executeInternal(String externalData) {
//        Date bizDate = new Date();
//        if (StringUtils.isNotBlank(externalData)) {
//            bizDate = DateUtils.stringToDate(externalData, "yyyyMMdd");
//        }
//
//        List<StageOrder> stageOrderList = getStageOrderByBizDate(bizDate);
//        Map<String, String> lendSuccessGenContractMap = configs.getLendSuccessGenContractMap();
//        for (StageOrder stageOrder : stageOrderList) {
//            if (!MapUtils.isEmpty(lendSuccessGenContractMap)
//                    && lendSuccessGenContractMap.containsKey(stageOrder.getFund() + "_V1")) {
//                String needBizFlow = lendSuccessGenContractMap.get(stageOrder.getFund() + "_V1");
//
//                if (!StringUtils.isBlank(needBizFlow)) {
//                    String bizSerial = externalData + "_" + stageOrder.getStageOrderNo() + "_" + needBizFlow;
//                    LendForm lendForm = new LendForm();
//                    lendForm.setBank(stageOrder.getFund());
//                    lendForm.setStageOrderNo(stageOrder.getStageOrderNo());
//                    bizFlowFactory.createBizFlow(needBizFlow, bizSerial, Maps.newHashMap(), LendTransBo.builder()
//                            .bizSupport(BizSupportEnum.LEND)
//                            .lendProcess(LendProcessParam.builder()
//                                    .creditResult(CreditApplyResult.builder().applyNo(stageOrder.getTransSerial()).build())
//                                    .build())
//                            .lendForm(lendForm)
//                            .build());
//                }
//
//            }
//        }
//
//    }
//
//    private List<StageOrder> getStageOrderByBizDate(Date bizDate) {
//        StageOrderExample stageOrderExample = new StageOrderExample();
//        stageOrderExample.createCriteria().andBizDateEqualTo(bizDate).andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
//                StageOrderStatus.PAY_OFF.toString()));
//        return stageOrderMapper.selectByExample(stageOrderExample);
//    }
//}
