package cn.caijiajia.accountingoperation.bo.offlinerepay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * Date:2019/1/16
 * Time:下午1:39
 *
 * @author:lilongsheng
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OfflineRepayOrderInfoBo {
    private Long id;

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

    private Integer warrantyFee;
    private Integer amcFee;

    private Integer earlySettleDamages;

    private Integer earlySettleFee;

    private Boolean earlySettleFlag;

    private String message;

    private Date createdAt;

    private Date updatedAt;

    private String extend;

    private String assetId;

    private String exceedStatus;

    // 获取标类型
    private String obtainedLabel;

    //扩展字段
    private OfflineRepayOrderInfoExtentBo extentBo;

}
