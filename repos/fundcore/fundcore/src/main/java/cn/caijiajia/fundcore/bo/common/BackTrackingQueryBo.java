package cn.caijiajia.fundcore.bo.common;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/**
 * @author liuchenglong
 * @date 2021/09/26 下午5:55
 */
@Accessors(chain = true)
@RequiredArgsConstructor(staticName = "build")
@Data
public class BackTrackingQueryBo {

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
     * 补录类型
     * 1:风险补录查询；
     * 2:再分发补录查询
     */
    private String inputType;

}
