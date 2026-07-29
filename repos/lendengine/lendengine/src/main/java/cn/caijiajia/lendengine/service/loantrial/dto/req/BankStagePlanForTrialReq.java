package cn.caijiajia.lendengine.service.loantrial.dto.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author limingliang
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankStagePlanForTrialReq {

    private Integer stageNo;

    private Date repaymentDate;

    private Integer principal;

    private Integer interest;

    private Integer warrantyFee;
}
