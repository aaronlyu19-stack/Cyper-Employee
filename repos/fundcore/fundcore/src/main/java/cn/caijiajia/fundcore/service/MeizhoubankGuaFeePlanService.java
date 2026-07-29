package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StageOrderExample;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.mapper.StageOrderMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.esign.push.impl.base.resource.ResourceMappingTool;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.sunline.feignclient.constants.BnpTypeEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanBnpNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.LoanTermNewItemFeignV2;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2022/12/26
 */
@Slf4j
@Service
public class MeizhoubankGuaFeePlanService {
    @Autowired
    private StageOrderMapper stageOrderMapper;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ResourceMappingTool resourceMappingTool;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private RepayPlanService repayPlanService;
    /**
     * 字分隔符
     */
    public static final String FIELD_SEPERATOR = "|";

    public static final String GUAFEEPLANFILE_PATH = "Reconciliation_MEIZHOUBANK/meizhoubank/guafeeFile/%s";


    public void createGuaFeeFileToBank(Date generateDate) {
        String filePath = String.format(GUAFEEPLANFILE_PATH, DateUtils.dateToString(generateDate, DateStyle.YYYYMMDD));
        List<StageOrder> stageOrdersLendList = getStageOrdersLend(generateDate);

        //获取小微贷数据
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MZXWDBANK.name());
        List<StageOrder> stageOrdersLendList1 = getStageOrdersLend(generateDate);

        stageOrdersLendList.addAll(stageOrdersLendList1);
        StringBuilder sb = new StringBuilder();
        Calendar calendar = new GregorianCalendar();
        calendar.setTime(generateDate);
        calendar.add(Calendar.DATE, 1);
        Date generateDateAddOne = calendar.getTime();
        for (StageOrder stageOrder : stageOrdersLendList) {
            List<StagePlan> stagePlanList = queryStagePlanList(stageOrder);
            for (StagePlan stagePlan : stagePlanList) {
                //放款申请号
                sb.append(stageOrder.getTransSerial()).append(FIELD_SEPERATOR);
                //期数
                sb.append(stageOrder.getTotalStage()).append(FIELD_SEPERATOR);
                boolean settleBoole = StageOrderStatus.PAY_OFF.name().equals(stageOrder.getHbStatus());
                Integer guaFee = resourceMappingTool.getWarrantyFeeNew(stageOrder.getUid(), stageOrder.getStageOrderNo());
                List<LoanTermNewItemFeignV2> LoanTermNewItemFeignV2List=resourceMappingTool.getTermList(stageOrder.getUid(), stageOrder.getStageOrderNo());
                LoanTermNewItemFeignV2 loanTermNewItemFeignV2= LoanTermNewItemFeignV2List.stream().filter(s->s.getTermNo().equals(stagePlan.getStageNo().toString())).collect(Collectors.toList()).get(0);
                LoanBnpNewItemFeignV2 loanBnpNewItemFeignV2= loanTermNewItemFeignV2.getBnpList().stream().filter(s->s.getBnpType().equals(BnpTypeEnum.GUARANTEE_FEE.getBnpType())).collect(Collectors.toList()).get(0);
                //担保费总金额
                sb.append(fen2yuan(guaFee)).append(FIELD_SEPERATOR);
                //待还担保费总金额
                if(settleBoole){
                    sb.append(new BigDecimal("0.00")).append(FIELD_SEPERATOR);
                }else{
                    sb.append(fen2yuan(guaFee)).append(FIELD_SEPERATOR);
                }
                //当前期数
                sb.append(stagePlan.getStageNo()).append(FIELD_SEPERATOR);
                //应还日期
                sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append(FIELD_SEPERATOR);
                //结清日期
                sb.append(settleBoole ? new SimpleDateFormat("yyyyMMdd").format(generateDateAddOne) : "").append(FIELD_SEPERATOR);
                //计划本期应还金额
                sb.append(fen2yuan(loanBnpNewItemFeignV2.getSchdAmt())).append(FIELD_SEPERATOR);
                //计划本期应还其他费用
                sb.append(0).append(FIELD_SEPERATOR);
                //贷款状态
                sb.append(settleBoole ? "2" : "0").append(FIELD_SEPERATOR);
                //还款状态
                sb.append(settleBoole ? "1" : "2");
                //换行
                sb.append(CommonConstant.LINE_SEPERATOR);
            }
        }
//        List<StagePlan> StagePlanList = getStagePlanOrders(generateDate);
//        if (CollectionUtils.isNotEmpty(StagePlanList)) {
//            for (StagePlan stagePlan : StagePlanList) {
//                // 订单号
//                String stageOrderNo = stagePlan.getStageOrderNo();
//                //期次
//                Integer stageNo = stagePlan.getStageNo();
//                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
//                boolean settleBoole = StageOrderStatus.PAY_OFF.name().equals(stageOrder.getHbStatus());
//                //放款申请号
//                sb.append(stageOrder.getTransSerial()).append(FIELD_SEPERATOR);
//                //期数
//                sb.append(stageOrder.getTotalStage()).append(FIELD_SEPERATOR);
//                Integer guaFee = resourceMappingTool.getWarrantyFeeNew(stageOrder.getUid(), stageOrder.getStageOrderNo());
//                //担保费总金额(借据维度)
//                sb.append(fen2yuan(guaFee)).append(FIELD_SEPERATOR);
//                //待还担保费总金额
//                sb.append(settleBoole ? 0 : "").append(FIELD_SEPERATOR);
//                //当前期数
//                sb.append(stageNo).append(FIELD_SEPERATOR);
//                //应还日期
//                sb.append(DateUtils.dateToString(stagePlan.getRepayDate(), DateStyle.YYYYMMDD)).append(FIELD_SEPERATOR);
//                //结清日期
//                sb.append(settleBoole ? new SimpleDateFormat("yyyyMMdd").format(generateDate) : "").append(FIELD_SEPERATOR);
//                //计划本期应还金额
//                sb.append(fen2yuan(stagePlan.getTotalAmount())).append(FIELD_SEPERATOR);
//                //计划本期应还其他费用
//                sb.append(0).append(FIELD_SEPERATOR);
//                //贷款状态
//                sb.append("").append(FIELD_SEPERATOR);
//                //还款状态
//                sb.append("1").append(FIELD_SEPERATOR);
//                //换行
//                sb.append(CommonConstant.LINE_SEPERATOR);
//            }
//        }
        // 上传文件流
        boolean uploadFlag = s3FileTransferService.uploadStrings(filePath, null, sb.toString());
        if (!uploadFlag) {
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }
    }

    public List<StageOrder> getStageOrdersLend(Date generateDate) {
        StageOrderExample stageOrderExample = new StageOrderExample();
        stageOrderExample.createCriteria()
                .andBizDateBetween(new DateTime(generateDate).withTimeAtStartOfDay().toDate(),
                        new DateTime(generateDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stageOrderMapper.selectByExample(stageOrderExample);
    }

//    public List<StageOrder> getStageOrdersRepay(Date generateDate) {
//        StageOrderExample stageOrderExample = new StageOrderExample();
//        stageOrderExample.createCriteria()
//                .andBizDateBetween(new DateTime(generateDate).withTimeAtStartOfDay().toDate(),
//                        new DateTime(generateDate).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
//                .andHbStatusIn(Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()))
//                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
//        return stageOrderMapper.selectByExample(stageOrderExample);
//    }

    public List<StagePlan> queryStagePlanList(StageOrder stageOrder) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andFundEqualTo(stageOrder.getFund());
        return stagePlanMapper.selectByExample(stagePlanExample);
    }

    private static BigDecimal fen2yuan(Integer amount) {
        if (amount == null) {
            return null;
        }
        return new BigDecimal(amount).movePointLeft(2);
    }

//    /**
//     * 获取前一天发生还款的repay_plan表的订单号和期数
//     */
//    public List<String> getRepayPlanOrders(Date execDt) {
//        RepayPlanExample repayPlanExample = new RepayPlanExample();
//        repayPlanExample.createCriteria()
//                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
//                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
//                .andHbStatusEqualTo(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode())
//                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
//        List<RepayPlan> repayPlans = repayPlanMapper.selectByExample(repayPlanExample);
//
//        return repayPlans.stream().map(repayPlan -> repayPlan.getStageOrderNo() + "&" + repayPlan.getStageNo())
//                .distinct()
//                .collect(Collectors.toList());
//    }

//    /**
//     * 获取前一天发生还款的repay_plan表的订单号和期数
//     */
//    public List<StagePlan> getStagePlanOrders(Date execDt) {
//        StagePlanExample stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria()
//                .andHbRepaidTimeBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
//                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
//                .andHbStatusEqualTo("PAY_OFF")
//                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
//        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
//        return stagePlans;
//    }

}
