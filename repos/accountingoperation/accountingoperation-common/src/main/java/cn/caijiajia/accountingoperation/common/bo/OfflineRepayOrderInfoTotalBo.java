package cn.caijiajia.accountingoperation.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * date 2020/1/19
 * time 上午11:05
 *
 * @author lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayOrderInfoTotalBo {
    private Long id;

    private String assetId;

    private String exceedStatus;

    // 获取标类型
    private String obtainedLabel;

    private String workOrderNo;

    private String orderNo;

    private String stagePlanNo;

    private String bank;

    private String uid;

    private Integer amount;

    private Integer principal;

    private Integer fee;

    private Integer interest;

    private Integer lateFee;
    private Integer amcFee;

    private Integer warrantyFee;

    private Integer earlySettleDamages;

    private Integer earlySettleFee;

    private Boolean earlySettleFlag;

    private String message;

    private Date createdAt;

    private Date updatedAt;

    private String extend;
}
