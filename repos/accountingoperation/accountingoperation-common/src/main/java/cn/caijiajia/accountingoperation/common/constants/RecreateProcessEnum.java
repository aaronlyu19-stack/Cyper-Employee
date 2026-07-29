package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.apache.commons.lang3.EnumUtils;

import java.util.List;

/**
 * @program accountingoperation
 * @description:
 * @author: moruihai
 * @create: 2020/03/13 23:14
 */

@Getter
@AllArgsConstructor
public enum RecreateProcessEnum {

    CheckAccountBalanceProcess("CheckAccountBalanceProcess","额度校验调整"),
    CheckTicketFinishProcess("CheckTicketFinishProcess","工单结束校验"),
    DockingRebuildProcess("DockingRebuildProcess","资金重建订单"),
    DockingResetStatusProcess("DockingResetStatusProcess","资金重置状态"),
    DockingWaitResetSuccessProcess("DockingWaitResetSuccessProcess","资金分期查询"),
    LeRebuildProcess("LeRebuildProcess","借款引擎重建订单"),
    LoanCancelOrderProcess("LoanCancelOrderProcess","核心撤销重建订单"),
    LoanConfirmOrderProcess("LoanConfirmOrderProcess","核心确认重建"),
    LoanDealRebuildProcess("LoanDealRebuildProcess","还呗APP重建订单"),
    LoanTryHoldOnProcess("LoanTryHoldOnProcess","核心创建失败等待人工处理"),
    LoanTryOrderProcess("LoanTryOrderProcess","核心尝试创建订单"),
    SettlementRebuildProcess("SettlementRebuildProcess","结算系统重建订单"),
    TerminalProcess("TerminalProcess","终止"),
    CheckAccountBalanceHoldOnProcess("CheckAccountBalanceHoldOnProcess","自动调额失败等待人工处理");

    private String code;
    private String bizName;

    public static RecreateProcessEnum getEnumByCode(String code) {
        List<RecreateProcessEnum> enumList = EnumUtils.getEnumList(RecreateProcessEnum.class);
        for (RecreateProcessEnum recreateProcessEnum : enumList) {
            if (recreateProcessEnum.getCode().equals(code)) {
                return recreateProcessEnum;
            }
        }

        return null;
    }



}
