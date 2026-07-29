package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.OrderExtendBo;
import cn.caijiajia.fundcore.domain.ContractSignLog;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.ESignStateEnum;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.common.ContractSignLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 补推送合同
 * @author 黄士民
 * @date 2025/12/14 13:50
 */
@Slf4j
@JobInfo
public class JointLoanRechargeContractFixJob extends FundcoreJobExecutor {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private JointLoanService jointLoanService;

    @Autowired
    private ContractSignLogService contractSignLogService;

    @Override
    protected void executeInternal(String externalData) {
        JSONObject jsonObject = JSONObject.parseObject(externalData);
        if (jsonObject.containsKey("orderNoList")) {
            jsonObject.getJSONArray("orderNoList").toJavaList(String.class).forEach(orderNo -> {
                StageOrder order = stageOrderService.getStageOrderWithBLOBByStageOrderNo(orderNo);
                if (order != null) {
                    executeContractPush(order);
                }
            });
            return;
        }

        // 支持日期区间格式：20251023-20251112
        if (jsonObject.containsKey("dateRange")) {
            String dateRange = jsonObject.getString("dateRange");
            List<String> dateList = parseDateRange(dateRange);
            processByDateList(dateList);
            return;
        }

        if (jsonObject.containsKey("dateList")) {
            List<String> dateList = jsonObject.getJSONArray("dateList").toJavaList(String.class);
            processByDateList(dateList);
        }
    }

    /**
     * 解析日期区间，生成日期列表（包头包尾）
     * @param dateRange 日期区间，格式：20251023-20251112
     * @return 日期列表
     */
    private List<String> parseDateRange(String dateRange) {
        List<String> dateList = new ArrayList<>();
        if (StringUtils.isEmpty(dateRange) || !dateRange.contains("-")) {
            return dateList;
        }

        String[] dates = dateRange.split("-");
        if (dates.length != 2) {
            return dateList;
        }

        String startDateStr = dates[0].trim();
        String endDateStr = dates[1].trim();

        Date startDate = DateUtils.stringToDate(startDateStr, DateStyle.YYYYMMDD);
        Date endDate = DateUtils.stringToDate(endDateStr, DateStyle.YYYYMMDD);

        if (startDate == null || endDate == null || startDate.after(endDate)) {
            return dateList;
        }

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startDate);

        // 包头包尾，顺序生成日期列表
        while (!calendar.getTime().after(endDate)) {
            dateList.add(DateUtils.dateToString(calendar.getTime(), DateStyle.YYYYMMDD));
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        return dateList;
    }

    /**
     * 按日期列表顺序处理
     */
    private void processByDateList(List<String> dateList) {
        dateList.forEach(date -> {
            Date bizDate = DateUtils.stringToDate(date, DateStyle.YYYYMMDD);
            List<StageOrder> ordersByBizDate = stageOrderService.getOrdersByFundStatusAndBizDate(
                    Lists.newArrayList(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name()),
                    bizDate);
            ordersByBizDate.forEach(this::executeContractPush);
        });
    }

    private void executeContractPush(StageOrder stageOrder) {
        List<ContractSignLog> contractSignLogs = contractSignLogService.queryContractSignLogByStatus(stageOrder.getStageOrderNo(), ESignStateEnum.SUCCESS.name());
        if (CollectionUtils.isEmpty(contractSignLogs)) {
            log.info("stageOrderNo:{} 没有回灌的协议", stageOrder.getStageOrderNo());
            return;
        }
        if (StringUtils.isEmpty(stageOrder.getExtend())) {
            stageOrder = stageOrderService.getStageOrderWithBLOBByStageOrderNo(stageOrder.getStageOrderNo());
        }

        OrderExtendBo orderExtendBo = stageOrderService.parseExtendToObject(stageOrder.getId(), stageOrder.getExtend());
        if (jointLoanService.isJointLoan(orderExtendBo)) {
            jointLoanService.executeContractNotify(stageOrder, BizSupportEnum.LEND, "contract", null);
        }
    }
}
