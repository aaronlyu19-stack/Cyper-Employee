package cn.caijiajia.fundcore.enums.flowtrace;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @desc ：神灯 埋点常量定义
 * @auth ：majc
 * @date ：2023/3/21
 **/
@Getter
@AllArgsConstructor
public enum FundCoreFlowTraceEnum {

    /**
     * 放款-开始
     */
    LEND_FIRST,
    /**
     * 放款-授信检查
     */
    LEND_CHECK,

    /**
     * 放款-授信取数
     */
    LEND_CREDIT_FETCH,
//    /**
//     * 放款-授信开始
//     */
//    LEND_CREDIT_START = "00004",
    /**
     * 放款-生成资方协议
     */
    LEND_CONTRACT,
    /**
     * 放款-上传资料
     */
    LEND_UPLOAD,
    /**
     * 放款-授信-黑暗期
     */
    LEND_DARK,
    /**
     * 放款-授信-申请
     */
    LEND_CREDIT_APPLY,
    /**
     * 放款-授信-查询
     */
    LEND_CREDIT_QUERY,
    /**
     * 放款-授信-失败
     */
    LEND_CREDIT_FAIL,
//    /**
//     * 放款- 执行放款
//     */
//    LEND_HAND,
//    /**
//     * 放款-放款开始
//     */
//    LEND_START = "00012",
    /**
     * 放款-放款申请
     */
    LEND_APPLY,
    /**
     * 放款-放款查询
     */
    LEND_QUERY,
    /**
     * 放款-查询还款计划
     */
    LEND_SYNC_PLAN,
    ;


}
