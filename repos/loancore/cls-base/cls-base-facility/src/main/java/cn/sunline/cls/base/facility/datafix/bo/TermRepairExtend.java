package cn.sunline.cls.base.facility.datafix.bo;

import cn.sunline.cls.base.facility.datafix.constants.AdjustStatus;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.infrastructure.shared.model.ClsTermExt;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * 分期数据修复扩展参数
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/2/21
 */
@Getter
@Setter
public class TermRepairExtend {

    /**
     * 分期前值
     */
    private ClsTerm preClsTerm;
    /**
     * 分期扩展前值
     */
    private ClsTermExt preClsTermExt;
    /**
     * 订单前值
     */
    private ClsLoan preClsLoan;
    /**
     * 分期扩展参数
     */
    private String termExtraContent;
    /**
     * 订单扩展参数
     */
    private String loanExtraContent;
    /**
     * 推送状态
     */
    private AdjustStatus adjustStatus;
    /**
     * 事件id
     */
    private String eventId;

}
