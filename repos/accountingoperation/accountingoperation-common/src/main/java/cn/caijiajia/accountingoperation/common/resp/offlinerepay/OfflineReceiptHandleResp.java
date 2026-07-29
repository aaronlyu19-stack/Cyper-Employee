package cn.caijiajia.accountingoperation.common.resp.offlinerepay;

import cn.caijiajia.accountingoperation.common.dto.CustomerDto;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Date:2019/1/9
 * Time:下午4:17
 *
 * @author:lilongsheng
 */
@ApiModel("获取工单详情响应")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OfflineReceiptHandleResp {

    private List<OfflineChargeOffResp> transferList;

    private List<OfflineStagePlanResp> targetPlan;

    private List<OfflineStagePlanResp> sourcePlan;

    private List<OfflineStagePlanResp> summaryPlan;

    private Integer sumTransAmount;

    private CustomerDto customer;

    private Integer repayPlanAmount;

    private List<String> certificateList;

    private Boolean accountAdjust;

    private String operator;

    private String workOrderNo;
    // 对公账户设在挂账记录里
    private String collectionAccount;

    private String rejectReason;

    private String taskId;

    private String paymentType;

    private String repaymentStyle;

    /**
     * 线下还款说明
     */
    private String repayExplain;
}
