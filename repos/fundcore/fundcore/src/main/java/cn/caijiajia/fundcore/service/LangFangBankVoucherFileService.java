package cn.caijiajia.fundcore.service;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2024/6/19
 * 廊坊银行
 * 代偿后还款文件
 */
@Service
public class LangFangBankVoucherFileService {
    public static final String FIELD_SEPERATOR = "|";
    public static final String COMPENSATORY_PATH = "Reconciliation_LANGFANGBANK/langfangbank/trans/payment/%s";



    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;


    /**
     * 生成代偿后还款文件
     * sea
     */
    public void createRecoveryFileToBank(Date generateDate) {
        String filePath = String.format(COMPENSATORY_PATH, DateUtils.dateToString(generateDate, DateStyle.YYYYMMDD));
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBsList = getRepayDetailLogWithBLOBsList(generateDate);
        List<RepayDetailLogWithBLOBs> compenstoryList = repayDetailLogWithBLOBsList.
                stream().filter(s -> getStagePlan(s.getStageOrderNo(), s.getStageNo())).collect(Collectors.toList());
        StringBuilder sb = new StringBuilder();
        if (CollectionUtils.isNotEmpty(compenstoryList)) {
            for (RepayDetailLogWithBLOBs repayDetailLogWithBLOBs : compenstoryList) {
                //订单号
                String stageOrderNo = repayDetailLogWithBLOBs.getStageOrderNo();
                //期次
                Integer stageNo = repayDetailLogWithBLOBs.getStageNo();
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

                //如果订单状态结清了,需要查出在回购前发生还款的数据补传输
                List<RepayDetailLogWithBLOBs> missRepayDetail=null;
                //这里判断pay_off需要用rsv_txt1中的status判断
                JSONObject jsonObject = JSONObject.parseObject(repayDetailLogWithBLOBs.getRsvTxt1());
                int sumPrinciple = 0;
                int sumInterest = 0;
                int sumFee = 0;
//                int sumWarrantyFee = 0;
//                int sumPrepaymentFee = 0;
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
//                        sumWarrantyFee = missRepayDetail.stream()
//                                .mapToInt(RepayDetailLogWithBLOBs::getWarrantyFee)
//                                .sum();
//                        sumPrepaymentFee = missRepayDetail.stream()
//                                .mapToInt(RepayDetailLogWithBLOBs::getPrepaymentFee)
//                                .sum();
                    }
                }


                if (Objects.isNull(stageOrder)) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单信息不存在:" + stageOrderNo);
                }
                IncomeNotify.NotifyPlan notifyPlan = JSON.parseObject(repayDetailLogWithBLOBs.getRsvTxt1(), IncomeNotify.NotifyPlan.class);
                //流水号
                String serialNo;
                if (repayDetailLogWithBLOBs.getIncomeSerial().length() > 36) {
                    serialNo =repayDetailLogWithBLOBs.getIncomeSerial().substring(0, Math.min(repayDetailLogWithBLOBs.getIncomeSerial().length(), 36));
                } else {
                    serialNo = repayDetailLogWithBLOBs.getIncomeSerial();
                }
                sb.append(serialNo).append(FIELD_SEPERATOR);
                //借据号
                sb.append(stageOrder.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                //还款期次
                sb.append(stageNo).append(FIELD_SEPERATOR);
                //还款模式(固定线下)
                sb.append("02").append(FIELD_SEPERATOR);
                //还款类型
                sb.append("PAY_OFF".equals(notifyPlan.getStatus()) ? "03" : "06").append(FIELD_SEPERATOR);
                //还款类别(固定02:回购后还款)
                sb.append("02").append(FIELD_SEPERATOR);
                //还款时间
                sb.append(new SimpleDateFormat("yyyyMMddHHmmss").format(repayDetailLogWithBLOBs.getCreatedAt())).append(FIELD_SEPERATOR);
                //还款总金额(本金+利息+罚息+担保费)
                sb.append(repayDetailLogWithBLOBs.getPrinciple()+sumPrinciple+
                        repayDetailLogWithBLOBs.getInterest()+sumInterest+
                        repayDetailLogWithBLOBs.getFee()+sumFee).append(FIELD_SEPERATOR);
                //本金
                sb.append(repayDetailLogWithBLOBs.getPrinciple()+sumPrinciple).append(FIELD_SEPERATOR);
                //利息
                sb.append(repayDetailLogWithBLOBs.getInterest()+sumInterest).append(FIELD_SEPERATOR);
                //罚息
                sb.append(repayDetailLogWithBLOBs.getFee()+sumFee).append(FIELD_SEPERATOR);
                //担保费
                sb.append(0).append(FIELD_SEPERATOR);
                //结清标识
                sb.append(getSettleFlag(stageOrder, notifyPlan)).append(FIELD_SEPERATOR);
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

    /**
     * 结清状态
     * 20240806
     * 廊坊银行
     */
    private static String getSettleFlag(StageOrder stageOrder, IncomeNotify.NotifyPlan notifyPlan) {
        if ("PAY_OFF".equals(notifyPlan.getStatus())) {
            return "01";
        }
        return "03";
    }


    /**
     * 根据订单号获取所有的创建时间在回购时间之前的repayDetail数据(回购前的还款数据)
     */
    Boolean filterRepayDetail(RepayDetailLog repayDetailLog){
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria()
                .andFundRepaidTimeGreaterThan(repayDetailLog.getCreatedAt())
                .andStageOrderNoEqualTo(repayDetailLog.getStageOrderNo())
                .andStageNoEqualTo(repayDetailLog.getStageNo())
                .andIsMarginEqualTo(true)
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        List<StagePlan> stagePlans = stagePlanMapper.selectByExample(stagePlanExample);
        return CollectionUtils.isNotEmpty(stagePlans);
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




