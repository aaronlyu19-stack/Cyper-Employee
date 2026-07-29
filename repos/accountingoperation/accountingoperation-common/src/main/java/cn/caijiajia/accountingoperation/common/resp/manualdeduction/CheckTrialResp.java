package cn.caijiajia.accountingoperation.common.resp.manualdeduction;

import lombok.*;

/**
 * date 2020/1/19
 * time 下午7:34
 *
 * @author lilongsheng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor

public class CheckTrialResp {
    private Integer deductAmount;

    private Integer deductAmt;

    private Integer leftPrincipal;

    private Integer leftFee;

    private Integer leftWarrantyFee;

    private Boolean isShowTrialFlag = false;


}
