package cn.caijiajia.hbloandeal.bo;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import lombok.Data;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-09-10 15:24
 * @Description:
 */
@Data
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
