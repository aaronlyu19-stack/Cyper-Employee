package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.filegw.common.req.FileGwTransferReq;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.service.gateway.filegw.FileGwTransferAdapter;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.UuidUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2023/1/3
 */
@Slf4j
@Service
public class MeizhoubankVoucherFileService {
    public static final String DATE = "bizDt";
    public static final String LendVoucherInterfaceId = "d.meizhoubank.fkpz.file";
    public static final String compensatoryVoucherInterfaceId = "d.meizhoubank.dczm.file";
    public static final String lendApplyNo = "lendApplyNo";
    public static final String orderNo = "orderNo";
    public static final String dateStyle = "yyyyMMdd";
    public static final String sourceCode = "HBXFD";
    public static final String sourceCodeXWD = "HBJYD";
    public static final String FIELD_SEPERATOR = "|";
    public static final String COMPENSATORY_PATH = "Reconciliation_MEIZHOUBANK/meizhoubank/trans/payment/%s";

    @Autowired
    private FileGwTransferAdapter fileGwTransferAdapter;
    @Autowired
    private MeizhoubankGuaFeePlanService meizhoubankGuaFeePlanService;
    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;


    public void downVoucherFile(Date generateDate) {
        //放款凭证
        List<StageOrder> stageOrdersLendList = meizhoubankGuaFeePlanService.getStageOrdersLend(generateDate);
        //获取小微贷数据
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MZXWDBANK.name());
        List<StageOrder> stageOrdersLendList1 = meizhoubankGuaFeePlanService.getStageOrdersLend(generateDate);
        stageOrdersLendList.addAll(stageOrdersLendList1);

        FileGwTransferReq lendReq = new FileGwTransferReq();
        lendReq.setInterfaceId(LendVoucherInterfaceId);
        Map<String, Object> lendMap = new HashMap();
        lendMap.put(DATE, new SimpleDateFormat(dateStyle).format(generateDate));
        for (StageOrder stageOrder : stageOrdersLendList) {
            lendReq.setBizSerial(UuidUtils.getUuid());
            lendMap.put(lendApplyNo, stageOrder.getTransSerial());
            lendMap.put(orderNo, stageOrder.getStageOrderNo());
            lendReq.setExtField(lendMap);
            fileGwTransferAdapter.transfer(lendReq);
        }

        //代偿凭证
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MEIZHOUBANK.name());
        List<String> stageOrderNos = getMarginOrders(generateDate);
        //获取小微贷数据
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MZXWDBANK.name());
        List<String> stageOrderNos1 = getMarginOrders(generateDate);

        FileGwTransferReq compensatoryReq = new FileGwTransferReq();
        compensatoryReq.setInterfaceId(compensatoryVoucherInterfaceId);
        Map<String, Object> compensatoryMap = new HashMap();
        compensatoryMap.put(DATE, new SimpleDateFormat(dateStyle).format(generateDate));
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MEIZHOUBANK.name());
        for (String stageOrderNo : stageOrderNos) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            compensatoryReq.setBizSerial(UuidUtils.getUuid());
            compensatoryMap.put(lendApplyNo, stageOrder.getTransSerial());
            compensatoryMap.put(orderNo, stageOrderNo);
            compensatoryReq.setExtField(compensatoryMap);
            fileGwTransferAdapter.transfer(compensatoryReq);
        }
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MZXWDBANK.name());
        for (String stageOrderNo : stageOrderNos1) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
            compensatoryReq.setBizSerial(UuidUtils.getUuid());
            compensatoryMap.put(lendApplyNo, stageOrder.getTransSerial());
            compensatoryMap.put(orderNo, stageOrderNo);
            compensatoryReq.setExtField(compensatoryMap);
            fileGwTransferAdapter.transfer(compensatoryReq);
        }
    }


    /**
     * 生成代偿后还款文件
     */
    public void createRecoveryFileToBank(Date generateDate) {
        String filePath = String.format(COMPENSATORY_PATH, DateUtils.dateToString(generateDate, DateStyle.YYYYMMDD));
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBsList1 = getRepayDetailLogWithBLOBsList(generateDate);
        List<RepayDetailLogWithBLOBs> compenstoryList1 = repayDetailLogWithBLOBsList1.
                stream().filter(s -> getStagePlan(s.getStageOrderNo(), s.getStageNo())).collect(Collectors.toList());
        //获取小微贷数据
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MZXWDBANK.name());
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBsList2 = getRepayDetailLogWithBLOBsList(generateDate);
        List<RepayDetailLogWithBLOBs> compenstoryList2 = repayDetailLogWithBLOBsList2.
                stream().filter(s -> getStagePlan(s.getStageOrderNo(), s.getStageNo())).collect(Collectors.toList());

        compenstoryList1.addAll(compenstoryList2);
        StringBuilder sb = new StringBuilder();

        if (CollectionUtils.isNotEmpty(compenstoryList1)) {
            for (RepayDetailLogWithBLOBs repayDetailLogWithBLOBs : compenstoryList1) {
                //切换数据源
                if (BankEnum.MEIZHOUBANK.name().equals(repayDetailLogWithBLOBs.getFund())) {
                    DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MEIZHOUBANK.name());
                } else {
                    DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MZXWDBANK.name());
                }
                //期次
                Integer stageNo = repayDetailLogWithBLOBs.getStageNo();
                //订单号
                String stageOrderNo = repayDetailLogWithBLOBs.getStageOrderNo();
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
                //如果订单状态结清了,需要查出在代偿前发生还款的数据补传输
                List<RepayDetailLogWithBLOBs> missRepayDetail=null;
                //这里判断pay_off需要用rsv_txt1中的status判断
                JSONObject jsonObject = JSONObject.parseObject(repayDetailLogWithBLOBs.getRsvTxt1());
                int sumPrinciple = 0;
                int sumInterest = 0;
                int sumFee = 0;
                int sumWarrantyFee = 0;
                int sumPrepaymentFee = 0;
                if (jsonObject != null && "PAY_OFF".equals(jsonObject.get("status"))) {
                    List<RepayDetailLogWithBLOBs> missRepayDetailList = getRepayDetailLogWithBLOBsList(stageOrderNo,stageNo);
                    missRepayDetail = missRepayDetailList.stream().filter(this::filterRepayDetail).collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(missRepayDetail)) {
                        sumPrinciple = missRepayDetail.stream()
                                .mapToInt(RepayDetailLogWithBLOBs::getPrinciple)
                                .sum();
                        sumInterest = missRepayDetail.stream()
                                .mapToInt(RepayDetailLogWithBLOBs::getInterest)
                                .sum();
                        sumFee = missRepayDetail.stream()
                                .mapToInt(RepayDetailLogWithBLOBs::getFee)
                                .sum();
                        sumWarrantyFee = missRepayDetail.stream()
                                .mapToInt(RepayDetailLogWithBLOBs::getWarrantyFee)
                                .sum();
                        sumPrepaymentFee = missRepayDetail.stream()
                                .mapToInt(RepayDetailLogWithBLOBs::getPrepaymentFee)
                                .sum();
                    }
                }
                if (Objects.isNull(stageOrder)) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单信息不存在:" + stageOrderNo);
                }
                IncomeNotify.NotifyPlan notifyPlan = JSON.parseObject(repayDetailLogWithBLOBs.getRsvTxt1(), IncomeNotify.NotifyPlan.class);
                //还呗放款流水号
                sb.append(stageOrder.getTransSerial()).append(FIELD_SEPERATOR);
                //请求方代码
                if (BankEnum.MZXWDBANK.name().equals(stageOrder.getFund())) {
                    sb.append(sourceCodeXWD).append(FIELD_SEPERATOR);
                } else {
                    sb.append(sourceCode).append(FIELD_SEPERATOR);
                }
                //还呗流水号
                sb.append(repayDetailLogWithBLOBs.getStagePlanNo()).append(FIELD_SEPERATOR);
                //还款期次
                sb.append(stageNo).append(FIELD_SEPERATOR);
                //还款模式(固定线下)
                sb.append("02").append(FIELD_SEPERATOR);
                //还款类型
                sb.append("PAY_OFF".equals(notifyPlan.getStatus()) ? "04" : "05").append(FIELD_SEPERATOR);
                //还款类别(固定01:代偿后还款)
                sb.append("01").append(FIELD_SEPERATOR);
                //还款时间
                sb.append(new SimpleDateFormat("yyyyMMddHHmmss").format(repayDetailLogWithBLOBs.getCreatedAt())).append(FIELD_SEPERATOR);
                //还款总金额(本金+利息+罚息)
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getPrinciple()+sumPrinciple)
                        .add(fen2yuan(repayDetailLogWithBLOBs.getInterest()+sumInterest))
                        .add(fen2yuan(repayDetailLogWithBLOBs.getFee()+sumFee))).append(FIELD_SEPERATOR);
                //本金
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getPrinciple()+sumPrinciple)).append(FIELD_SEPERATOR);
                //利息
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getInterest()+sumInterest)).append(FIELD_SEPERATOR);
                //罚息
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getFee()+sumFee)).append(FIELD_SEPERATOR);
                //担保费
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getWarrantyFee()+sumWarrantyFee)).append(FIELD_SEPERATOR);
                //其他费用:提前结清手续费
                sb.append(fen2yuan(repayDetailLogWithBLOBs.getPrepaymentFee()+sumPrepaymentFee)).append(FIELD_SEPERATOR);
                //渠道扣款流水号(线下不传)
                sb.append(FIELD_SEPERATOR);
                //结清标识
                sb.append(getSettleFlag(stageOrder, notifyPlan)).append(FIELD_SEPERATOR);
                //减免费用
                sb.append(fen2yuan(getReliefAmt(notifyPlan)));
                //换行符号
                sb.append(CommonConstant.LINE_SEPERATOR);
            }

        }
        // 上传文件流
        boolean uploadFlag = s3FileTransferService.uploadStrings(filePath, null, sb.toString());
        if (!uploadFlag) {
            throw new CjjClientException(ErrorResponse.FILE_ERR_CODE, ErrorResponse.FILE_ERR_MSG);
        }

    }

    private static String getSettleFlag(StageOrder stageOrder, IncomeNotify.NotifyPlan notifyPlan) {
        if ("PAY_OFF".equals(stageOrder.getHbStatus())) {
            return "02";
        }
        if ("PAY_OFF".equals(notifyPlan.getStatus())) {
            return "01";
        }
        return "";
    }

    private static Integer getReliefAmt(IncomeNotify.NotifyPlan notifyPlan) {
        Integer feeFree = notifyPlan.getFeeFree() != null ? notifyPlan.getFeeFree() : 0;
        Integer warrantyFeeFree = notifyPlan.getWarrantyFeeFree() != null ? notifyPlan.getWarrantyFeeFree() : 0;
        Integer interestFree = notifyPlan.getInterestFree() != null ? notifyPlan.getInterestFree() : 0;
        Integer penaltyFree = notifyPlan.getPenaltyFree() != null ? notifyPlan.getPenaltyFree() : 0;
        Integer serviceChargeFree = notifyPlan.getServiceChargeFree() != null ? notifyPlan.getServiceChargeFree() : 0;
        Integer prepaymentFeeFree = notifyPlan.getPrepaymentFeeFree() != null ? notifyPlan.getPrepaymentFeeFree() : 0;
        Integer otherFree = notifyPlan.getOtherFree() != null ? notifyPlan.getOtherFree() : 0;
        return feeFree + warrantyFeeFree + interestFree + penaltyFree + serviceChargeFree + prepaymentFeeFree + otherFree;
    }


    private static BigDecimal fen2yuan(Integer amount) {
        if (amount == null) {
            return new BigDecimal(0);
        }
        return new BigDecimal(amount).movePointLeft(2);
    }

    /**
     * 获取前一天发生代偿的stage_plan表的订单号
     */
    public List<String> getMarginOrders(Date execDt) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andIsMarginEqualTo(true)
                .andFundRepaidTimeEqualTo(execDt)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        return stagePlans.stream().map(StagePlan::getStageOrderNo)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 获取代偿后的并且前一天发生还款的repayDetailLog表的订单号和期数
     */
    public List<RepayDetailLogWithBLOBs> getRepayDetailLogWithBLOBsList(Date execDt) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        repayDetailLogExample.createCriteria()
                .andCreatedAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<RepayDetailLogWithBLOBs> list = repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
        return list;
    }

    /**
     * 根据订单号和期数获取所有的repayDetail数据
     */
    public List<RepayDetailLogWithBLOBs> getRepayDetailLogWithBLOBsList(String stageOrderNo,Integer stageNo) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        repayDetailLogExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrderNo)
                .andStageNoEqualTo(stageNo)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<RepayDetailLogWithBLOBs> list = repayDetailLogMapper.selectByExampleWithBLOBs(repayDetailLogExample);
        return list;
    }

    /**
     * 根据订单号获取所有的创建时间在对应还款计划应还日+4天之前的repayDetail数据(代偿前的部分还款数据)
     */
    Boolean filterRepayDetail(RepayDetailLog repayDetailLog){
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(repayDetailLog.getCreatedAt());
        calendar.add(Calendar.DAY_OF_MONTH, -3);
        Date futureDate = calendar.getTime();
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andRepayDateGreaterThan(futureDate)
                .andStageOrderNoEqualTo(repayDetailLog.getStageOrderNo())
                .andStageNoEqualTo(repayDetailLog.getStageNo())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        return CollectionUtils.isNotEmpty(stagePlans);
    }



    /**
     * 查询订单号和期数对应的还款是否已代偿/回购
     */
    public Boolean getStagePlan(String orderNo, Integer stageNo) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andStageOrderNoEqualTo(orderNo)
                .andStageNoEqualTo(stageNo)
                .andIsMarginEqualTo(true)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        return CollectionUtils.isNotEmpty(stagePlans);
    }

}
