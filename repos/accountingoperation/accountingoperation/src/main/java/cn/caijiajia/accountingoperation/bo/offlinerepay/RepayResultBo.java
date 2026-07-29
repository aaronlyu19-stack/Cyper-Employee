package cn.caijiajia.accountingoperation.bo.offlinerepay;

import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Date:2019/1/22
 * Time:下午7:21
 *
 * @author:lilongsheng
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayResultBo {
    private String result;
    private Integer code;
    private String message;
    private String transSerial;
    private Integer successAmount;
    private Boolean useSuccessAmount;

    private String deductChannel;
    private Map<String, String> resultMap;//增加返回assetId
    private BankStageOrderBo bankStageOrderBo;
}
