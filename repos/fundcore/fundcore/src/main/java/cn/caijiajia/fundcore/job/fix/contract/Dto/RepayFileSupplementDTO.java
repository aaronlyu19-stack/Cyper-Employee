package cn.caijiajia.fundcore.job.fix.contract.Dto;

import cn.caijiajia.fundcore.enums.BizSupportEnum;
import lombok.*;

import java.util.Date;

/**
 * @author huchen
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class RepayFileSupplementDTO {


    private String uid;

    private String repayApplyNo;

    private String orderNo;

    private String syncContractNoApplyNo;

    private String bank;

    private Date applyDate;

    private BizSupportEnum bizSupport = BizSupportEnum.REPAY;


}
