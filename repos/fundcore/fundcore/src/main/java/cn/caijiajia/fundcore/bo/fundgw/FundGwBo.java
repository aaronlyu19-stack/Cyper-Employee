package cn.caijiajia.fundcore.bo.fundgw;

import cn.caijiajia.fundcore.enums.TransCodeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 报文网关，interfaceId，适配Bo，根据bo的参数可以匹配不同的interfaceId
 * @author 黄士民
 * @date 2025/6/7 10:19
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FundGwBo {

    /**
     * 资方code
     * {@link cn.caijiajia.loanutil.enums.BankEnum}
     */
    private String bankCode;

    /**
     * 资产包
     */
    private String assetId;

    /**
     * 交易code
     */
    private TransCodeEnum businessType;

    /**
     * 是否联合贷
     */
    private boolean isJointLoan;

    /**
     * 联合贷当前处理的资方，联合行还是牵头行的流程
     * 当isJointLoan = true，必填
     */
    private String jointLoanCurBank;
}
