package cn.caijiajia.lendengine.bo;

import cn.caijiajia.bankgateway.common.resp.GetAvailableStagesResp;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LightAllBankParamBo {
    // 资金包
    private String assetId;

    // 可用额度
    private String creditAvailAmount;

    // 授信额度
    private String creditLimit;

    // 资方的年化利率
    private String loanInterestRate;

    // 资方的期数
    private String supportStageList;

    // 资方撞库结果
    private String creditAccess;

    // 资方的账户状态
    private String creditAccountStatus;

    // 资方的授信日期
    private String creditStartTime;

    // 资方的授信到期日
    private String creditEndDate;

    // 资方借款状态
    private String loanStatus;

    // 头寸借款状态
    private String tcStatus;

    // 调用资方获取的分期上下限信息
    private List<GetAvailableStagesResp> periodAmountMappingFromBg;
}
