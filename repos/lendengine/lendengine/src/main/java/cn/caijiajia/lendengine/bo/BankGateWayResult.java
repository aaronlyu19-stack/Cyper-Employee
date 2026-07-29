package cn.caijiajia.lendengine.bo;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by roderickWang on 5/27/17.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankGateWayResult {
    private String merchSerial;
    private TransResultStatus stageOrderStatus;
    private TransResultStatus result;
    private String bindCardNo;
}
