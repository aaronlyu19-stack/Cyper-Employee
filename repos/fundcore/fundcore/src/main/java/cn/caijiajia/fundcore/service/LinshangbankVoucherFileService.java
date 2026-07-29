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
import lombok.extern.slf4j.Slf4j;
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
 * @Date : 2025/2/24
 */
@Slf4j
@Service
public class LinshangbankVoucherFileService {
    public static final String FIELD_SEPERATOR = "|";
    public static final String COMPENSATORY_PATH = "Reconciliation_LINSHANGBANK/linshangbank/trans/payment/%s";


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
                if (Objects.isNull(stageOrder)) {
                    throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "订单信息不存在:" + stageOrderNo);
                }
                IncomeNotify.NotifyPlan notifyPlan = JSON.parseObject(repayDetailLogWithBLOBs.getRsvTxt1(), IncomeNotify.NotifyPlan.class);
                //借据号
                sb.append(stageOrder.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                //还款期次
                sb.append(stageNo).append(FIELD_SEPERATOR);
                //还款类型
                sb.append("PAY_OFF".equals(notifyPlan.getStatus()) ? "01" : "02").append(FIELD_SEPERATOR);
                //还款时间
                sb.append(new SimpleDateFormat("yyyy-MM-dd").format(repayDetailLogWithBLOBs.getCreatedAt())).append(FIELD_SEPERATOR);
                //还款总金额(本金+利息)
                sb.append(repayDetailLogWithBLOBs.getPrinciple()+
                        repayDetailLogWithBLOBs.getInterest()).append(FIELD_SEPERATOR);
                //本金
                sb.append(repayDetailLogWithBLOBs.getPrinciple()).append(FIELD_SEPERATOR);
                //利息
                sb.append(repayDetailLogWithBLOBs.getInterest()).append(FIELD_SEPERATOR);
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
