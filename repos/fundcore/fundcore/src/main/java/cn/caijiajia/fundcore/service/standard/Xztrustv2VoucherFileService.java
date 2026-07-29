package cn.caijiajia.fundcore.service.standard;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.DebtTransferLabelEnum;
import cn.caijiajia.fundcore.mapper.RepayDetailLogMapper;
import cn.caijiajia.fundcore.mapper.StagePlanMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.s3.S3FileTransferService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author liuhai
 * @Date : 2024/5/28
 */
@Service
public class Xztrustv2VoucherFileService {
    public static final String FIELD_SEPERATOR = "|";
    public static final String COMPENSATORY_PATH = "Reconciliation_XZTRUSTV2/xztrustv2/%s/trans/payment/";


    @Autowired
    private StagePlanMapper stagePlanMapper;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private S3FileTransferService s3FileTransferService;
    @Autowired
    private RepayDetailLogMapper repayDetailLogMapper;
    @Autowired
    private Configs configs;


    /**
     * 生成代偿后还款文件
     */
    public void createRecoveryFileToBank(Date generateDate, String assetId) {
        String filePath = String.format(COMPENSATORY_PATH, assetId.substring(10)) + DateUtils.dateToString(generateDate, DateStyle.YYYYMMDD);
        String projNo = configs.getFundAssetId().get(assetId);
        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBsList = getRepayDetailLogWithBLOBsList(generateDate, assetId);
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
                //还款申请编号
                sb.append(repayDetailLogWithBLOBs.getIncomeSerial()).append(FIELD_SEPERATOR);
                //预审申请编号
                sb.append(stageOrder.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                //贷款合同编号
                sb.append(stageOrder.getLoanReceiptNo()).append(FIELD_SEPERATOR);
                //信托项目编号
                sb.append(projNo).append(FIELD_SEPERATOR);
                //还款期数
                sb.append(stageNo).append(FIELD_SEPERATOR);
                //还款日期
                sb.append(new SimpleDateFormat("yyyyMMdd").format(generateDate)).append(FIELD_SEPERATOR);
                //还款总金额(本金+利息+罚息+担保费)
                sb.append(fenToYuan(String.valueOf(repayDetailLogWithBLOBs.getPrinciple() +
                        repayDetailLogWithBLOBs.getInterest() +
                        repayDetailLogWithBLOBs.getFee()))).append(FIELD_SEPERATOR);

                //本金
                sb.append(fenToYuan(String.valueOf(repayDetailLogWithBLOBs.getPrinciple()))).append(FIELD_SEPERATOR);
                //利息
                sb.append(fenToYuan(String.valueOf(repayDetailLogWithBLOBs.getInterest()))).append(FIELD_SEPERATOR);
                //罚息
                sb.append(fenToYuan(String.valueOf(repayDetailLogWithBLOBs.getFee()))).append(FIELD_SEPERATOR);
                //违约金
                sb.append("0").append(FIELD_SEPERATOR);
                //减免本金
                sb.append("0").append(FIELD_SEPERATOR);
                //营销减免利息
                sb.append("0").append(FIELD_SEPERATOR);
                //非营销减免利息
                sb.append(fenToYuan(String.valueOf(notifyPlan.getFeeFree()))).append(FIELD_SEPERATOR);
                //减免罚息
                sb.append(fenToYuan(String.valueOf(notifyPlan.getInterestFree()))).append(FIELD_SEPERATOR);
                //减免违约金
                sb.append(fenToYuan(String.valueOf(notifyPlan.getPenaltyFree()))).append(FIELD_SEPERATOR);
                //还款管理服务费
                sb.append("0").append(FIELD_SEPERATOR);
                //扣款类型
                sb.append("2").append(FIELD_SEPERATOR);
                //还款类型
                sb.append("PAY_OFF".equals(notifyPlan.getStatus()) ? "3" : "5").append(FIELD_SEPERATOR);
                //还款结果
                sb.append("1").append(FIELD_SEPERATOR);
//                //还款渠道
//                sb.append("");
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
     * 获取代偿后的并且前一天发生还款的repayDetailLog表的订单号和期数,限定南航资本
     */
    public List<RepayDetailLogWithBLOBs> getRepayDetailLogWithBLOBsList(Date execDt, String assetId) {
        RepayDetailLogExample repayDetailLogExample = new RepayDetailLogExample();
        repayDetailLogExample.createCriteria()
                .andCreatedAtBetween(new DateTime(execDt).withTimeAtStartOfDay().toDate(),
                        new DateTime(execDt).plusDays(1).withTimeAtStartOfDay().plusSeconds(-1).toDate())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
                .andAssetIdEqualTo(assetId);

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

    String fenToYuan(String fen) {
        if (fen != null && !"null".equals(fen)) {
            return new BigDecimal(fen).divide(new BigDecimal("100"), 2, RoundingMode.HALF_DOWN).toString();
        }
        return "0";
    }
}
