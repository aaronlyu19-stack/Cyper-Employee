package cn.caijiajia.fundcore.service.fundcore.file.analysis.loanafter.zrtrust;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.afterloan.StandRepayDetailLogBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.FileTransferBo;
import cn.caijiajia.fundcore.bo.common.SingleAssembleResult;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.RepayDetailLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.repayplan.AbstractRepayPlanAnalysisService;
import cn.caijiajia.fundcore.service.standard.afterloan.FundStandRepayDetailLogService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @desc ：FileGenTypeEnum.REPAYPLAN
 * @auth ：mickey
 * @date ：2023/2/13
 **/
@Slf4j
@Service
@SupportBank(value = BankEnum.ZRTRUST)
public class ZrtrustRepayPlanAnalysisService extends AbstractRepayPlanAnalysisService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private FundStandRepayDetailLogService fundStandRepayDetailLogService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private Configs configs;

    @Override
    public String analysis(String bank, String evidence) {
        String separator = ZrTrustConst.SEPARATOR;
        String[] orderNo2ExecDate = evidence.split(Pattern.quote(ZrTrustConst.SEPARATOR));
        String orderNo = orderNo2ExecDate[0];
        String execDate = orderNo2ExecDate[1];
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(orderNo, bank);
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            log.warn("获取不到对应的还款计划:{}", evidence);
            return null;
        }

        // 回购不通知
        repayPlanItemBos = repayPlanItemBos.stream().filter(repayPlanItemBo -> !ClearingRepayLabelEnum.BUYBACK.getCode().equals(repayPlanItemBo.getActualLabel())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            log.warn("获取不到对应的还款计划:{}", evidence);
            return null;
        }
        List<Integer> stageNos = repayPlanItemBos.stream().map(RepayPlanItemBo::getStageNo).collect(Collectors.toList());
        Map<Integer, StandRepayDetailLogBo> repayDetailLogBoMap = fundStandRepayDetailLogService.repayDetailLogBoList(orderNo, stageNos);

        Map<String, String> fundAssetId = configs.getFundAssetId();

        List<String> list = repayPlanItemBos.stream().map(repayPlanItemBo -> {
            StandRepayDetailLogBo standRepayDetailLogBo = repayDetailLogBoMap.get(repayPlanItemBo.getStageNo());
            StringBuilder content = new StringBuilder();
            // 业务日期
            content.append(execDate).append(separator);
            // 信托计划编号
            content.append(fundAssetId.get(repayPlanItemBo.getAssetId())).append(separator);
            // 资方借据号
            content.append(repayPlanItemBo.getLoanReceiptNo()).append(separator);
            content.append(repayPlanItemBo.getStageNo()).append(separator);
            content.append(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode() == repayPlanItemBo.getFundStatus() ? "Y" : "N").append(separator);
            content.append(repayPlanItemBo.getDuePrincipal()).append(separator);
            content.append(repayPlanItemBo.getDueInterest()).append(separator);
            // 利息减免金额
            content.append(standRepayDetailLogBo == null ? 0 : standRepayDetailLogBo.getFreeInterest()).append(separator);
            // 应还罚息
            content.append(Optional.ofNullable(repayPlanItemBo.getDuePenalty()).orElse(0)).append(separator);
            // 罚息减免金额
            content.append(standRepayDetailLogBo == null ? 0 : standRepayDetailLogBo.getFreePenalty()).append(separator);
            // 应还借款服务费
            content.append(Optional.ofNullable(repayPlanItemBo.getDueFee()).orElse(0)).append(separator);
            // 隐患分期手续费
            content.append("0").append(separator);
            // 应还提前还款违约金
            content.append(standRepayDetailLogBo == null ? 0 : (Optional.ofNullable(standRepayDetailLogBo.getActualRepaidBreachEarlySettle()).orElse(0)).intValue()).append(separator);
            // 其他减免金额
            content.append(standRepayDetailLogBo == null ? 0 : (standRepayDetailLogBo.getFreeWarrantyFee() + standRepayDetailLogBo.getFreePrepaymentFee())).append(separator);
            // 当期应还款日
            content.append(convertDate(repayPlanItemBo.getAgreedRepayDate(), ZrTrustConst.DATE_STYLE)).append(separator);
            // 当期结清日
            content.append(convertDate(repayPlanItemBo.getHbRepaidTime(), ZrTrustConst.DATE_STYLE));
            return content.toString();
        }).collect(Collectors.toList());

        SingleAssembleResult singleAssembleResult = SingleAssembleResult.builder().contentList(list).build();
        return JSONObject.toJSONString(singleAssembleResult);
    }


    @Override
    public List<String> getSourceData(String bank, Date executeDate) {
        List<StageOrder> stageOrderList = stageOrderService.getOrdersByFundStatusAndBizDate(Lists.newArrayList(StageOrderStatus.LENDING.toString(),
                StageOrderStatus.PAY_OFF.toString()), new DateTime(executeDate).withTimeAtStartOfDay().toDate());
        List<String> hbRepaidList = listSourceData(executeDate);

        List<String> orderByBizDateList = stageOrderList == null ? new ArrayList<>() : stageOrderList.stream()
                .map(stageOrder -> stageOrder.getStageOrderNo())
                .collect(Collectors.toList());
        orderByBizDateList.addAll(hbRepaidList);
        return orderByBizDateList.stream()
                .distinct()
                .map(s -> Joiner.on(ZrTrustConst.SEPARATOR).join(Arrays.asList(s, convertDate(executeDate, ZrTrustConst.DATE_STYLE))))
                .collect(Collectors.toList());
    }

    public List<String> listSourceData(Date generateDate) {
        List<RepayDetailLog> repayDetailLogs = repayDetailLogService.queryRepayDetailByCreatedAt(generateDate);
        return repayDetailLogs.stream().map(RepayDetailLog::getStageOrderNo).distinct().collect(Collectors.toList());

    }

    @Override
    public String assembleFileHead(FileTransferBo fileTransferBo) {
        return super.assembleFileHead(fileTransferBo);
    }

    @Override
    public String assembleFileTail(FileTransferBo fileTransferBo) {
        return super.assembleFileTail(fileTransferBo);
    }
}
