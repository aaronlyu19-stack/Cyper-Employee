package cn.caijiajia.hbloandeal.common.bo;

import cn.caijiajia.hbloandeal.common.enums.LightTrialActionTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轻资产试算异常结果
 *
 * @author: chenjingxuan
 * @date: 2025-11-04
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LightTrialErrorInfo {

    /**
     * 系统错误码
     */
    private String code;

    /**
     * 资方异常信息
     */
    private String message;

    /**
     * 标准异常码
     */
    private String standardErrorCode;

    /**
     * 借款流水号
     */
    private String loanLifeToken;


    /**
     * 动作类型
     */
    private LightTrialActionTypeEnum actionType;

    /**
     * Toast提示文案
     */
    private String toastMessage;

    /**
     * 错误弹框配置
     */
    private ErrorDialog errorDialog;

    /**
     * 下一个未试算的资方编码
     */
    private String nextAssetBank;

    /**
     * 下一个未试算的资方产品ID
     */
    private String nextBankAndAssetId;
}
