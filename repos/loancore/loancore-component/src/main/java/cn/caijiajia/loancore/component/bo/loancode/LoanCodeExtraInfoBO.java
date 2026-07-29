package cn.caijiajia.loancore.component.bo.loancode;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * desc: 账户码扩展字段
 *
 * @author 1+7
 * @date 2024/8/18 4:17 PM
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class LoanCodeExtraInfoBO {

    /**
     * 扣款方式
     */
    private String deductWayEnum;

    /**
     * 扣款渠道
     */
    private String deductChannel;

    /**
     * 扣款商户号
     */
    private String deductMerchantNo;

    /**
     * 扣款流水号
     */
    private String deductBizSerialNo;

    /**
     * 扣款分账方
     */
    @ApiModelProperty("扣款分账方")
    private String deductShareSubject;

    /**
     * 锁单流水号
     */
    private String repayApplySerial;

    /**
     * 结转前逾期状态
     */
    private String preCutDayOverdueStage;

    /**
     * 原业务流水号
     */
    private String oriBizSerial;

}
