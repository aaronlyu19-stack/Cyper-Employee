package cn.caijiajia.fundcore.bo.common;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 补录申请参数
 *
 * @author liuchenglong
 * @date 2021/09/26 下午5:55
 */
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "build")
@Data
public class BackTrackingApplyBo {

    /**
     * 资方
     */
    private String bank;

    /**
     * 用户Id
     */
    private String uid;

    /**
     * 资方返回借据号
     */
    private String loanNo;

    /**
     * 补录类型
     * 1:风险补录查询；
     * 2:再分发补录查询
     */
    private String inputType;

    /**
     * 再分发标识
     * <p>
     * 无再分发 -- NO_REDISTRIBUTE
     * <p>
     * 非静默再分发；（非静默表示需要补录征信协议） -- UN_SILENT_REDISTRIBUTE
     * <p>
     * （静默表示不需要征信协议） -- SILENT_REDISTRIBUTE
     */
    private String redistributeFlag;


    /**
     * 风控补录 list JSON字符串
     */
    private String iskInput;

    /**
     * 马上征信授权
     */
    private String agreement;

    /**
     * 通用征信授权
     */
    private String agreementCommon;

    /**
     * 借款协议
     */
    private String agreementLoan;


    private UploadFaceImageInfoBo uploadFaceImageInfoBo;
}
