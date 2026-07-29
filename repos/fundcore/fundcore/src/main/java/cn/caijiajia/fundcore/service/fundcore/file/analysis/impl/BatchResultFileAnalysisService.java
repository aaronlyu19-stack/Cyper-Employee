package cn.caijiajia.fundcore.service.fundcore.file.analysis.impl;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.fundcore.annotation.FileGenType;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.FileGenTypeEnum;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.CITICCFC_APICHANNEL;

/**
 * 批扣结果文件
 * 中信消金专用
 * <p>
 * Created by huangshimin on 2019-06-27.
 */
@Slf4j
@Service
@FileGenType(value = FileGenTypeEnum.BATCHRESULTFILE)
public class BatchResultFileAnalysisService extends FileAnalysisService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogMapper transLogMapper;


    @Override
    public String analysis(String bank, String fileStr) {
        JSONObject fileBo = (JSONObject) JSONObject.parse(fileStr);
        StringBuilder sb = new StringBuilder();
        StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(fileBo.getString("loanNo"));
        if (StringUtils.isNotBlank(order.getStageOrderNo())) {
            StagePlan stagePlan = stagePlanService.getStagePlanByStage(order.getStageOrderNo(),fileBo.getInteger("stageNo"));
            if (stagePlan != null) {

                sb.append(fileBo.getString("payNo")).append("|");
                sb.append(fileBo.getString("serialNo")).append("|");
                sb.append(fileBo.getString("loanNo")).append("|");
                sb.append(fileBo.getInteger("stageNo")).append("|");
                sb.append(fileBo.getString("repayDate")).append("|");
                TransLogExample transLogExample = new TransLogExample();
                transLogExample.createCriteria().andStageOrderNoEqualTo(order.getStageOrderNo()).andTransTypeEqualTo(TranType.REPAY.toString())
                        .andResultNotEqualTo(StageOrderStatus.FAILED.toString());
                List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
                if (CollectionUtils.isNotEmpty(transLogs) && transLogs.get(0).getBeginStage() <= stagePlan.getStageNo() && transLogs.get(0).getEndStage() >= stagePlan.getStageNo()) {
                    sb.append(BigDecimal.ZERO).append("|");
                    sb.append("99999").append("|");
                    sb.append("未还款");
                } else {
                    boolean isPayoff = StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getHbStatus());
                    if (isPayoff) {
                        updateFundStatusToPayOff(stagePlan,order,fileBo);
                    }
                    BigDecimal repayAmount = isPayoff ? BigDecimal.valueOf(stagePlan.getTotalAmount()).divide(BigDecimal.valueOf(100), 2, BigDecimal.ROUND_HALF_UP) : BigDecimal.ZERO;
                    sb.append(repayAmount).append("|");
                    sb.append(isPayoff ? "00000" : "99999").append("|");
                    sb.append(isPayoff ? "还款成功" : "未还款");
                }
                // 新增贷款产品名称
                String productName = CITICCFC_APICHANNEL.equals(order.getAssetId()) ? "HBXA002" : "HBXA001";
                sb.append("|").append(productName);
                return sb.toString();
            }
        }
        return "";
    }

    private void updateFundStatusToPayOff(StagePlan stagePlan,StageOrder stageOrder,JSONObject fileBo) {
        StagePlan updatePlan = new StagePlan();
        updatePlan.setId(stagePlan.getId());
        updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updatePlan.setActualAmount(stagePlan.getTotalAmount());
        updatePlan.setFundRepaidTime(DateUtils.stringToDate(fileBo.getString("repayDate"),"yyyyMMdd"));
        stagePlanService.updateByPrimaryKeySelective(updatePlan);
        if (stageOrder.getTotalStage().equals(stagePlan.getStageNo())) {
            StageOrder order = new StageOrder();
            order.setId(stageOrder.getId());
            order.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            order.setSettleUpAt(new Date());
            stageOrderService.updateByPrimaryKeySelective(order);
        }
    }
}
