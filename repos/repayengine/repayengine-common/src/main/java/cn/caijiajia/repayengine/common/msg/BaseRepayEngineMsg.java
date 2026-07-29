package cn.caijiajia.repayengine.common.msg;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * @author houjun
 * @date 2018/12/8 07:33
 */
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
class BaseRepayEngineMsg {

    private String uid;

    /**
     * 提交流⽔号「还款申请传入」
     */
    private String bizSerial;

    /**
     * 流水号「repayEngine生成」
     */
    private String repayApplyNo;

    /**
     * 还款类型
     */
    private RepayType repayType;

    /**
     * 还款类型
     */
    private RepayCategory repayCategory;

    /**
     * 还款方式
     */
    private RepayWay repayWay;

    /**
     * repayTag
     */
    private String repayTag;

    /**
     * 请求来源
     */
    private String requestSource;
}
