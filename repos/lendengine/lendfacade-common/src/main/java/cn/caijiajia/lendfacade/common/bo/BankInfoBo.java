package cn.caijiajia.lendfacade.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BankInfoBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 资方资金包
     */
    private String assetId;

    private String bankName;

    private String assetName;

    /**
     * 可用额度
     */
    private Integer availableLimit;

    /**
     * 最小借款额
     */
    private Integer minLoanAmount;

    /**
     * 资方借款状态
     * @see cn.caijiajia.lendengine.common.constant.BankStatusEnum
     */
    private String status;

    /**
     * 还款类型
     */
    private String repayType;

    /**
     * 角标
     */
    private String cornerMark;

    /**
     * 期数信息
     */
    private List<StageBo> stageBos;

    /**
     * 拒绝原因
     */
    private String refuseReason;

    /**
     * 是否可用
     */
    private boolean enable;

    /**
     * 账户类型
     */
    private String accountType;
}
