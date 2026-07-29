package cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @description: 还享花-人工扣款-bizflow节点枚举
 * @author: xiajiyun
 * @createDate: 2021-12-09 3:42 下午
 */
@Getter
@AllArgsConstructor
public enum EnjoyBizFlowNodeEnum {

    // 还享花-人工扣款-bizflow-试算-节点
    enjoyTrailPreCheckProcess("前置流程校验"),
    enjoyTrailProcess("试算"),
    enjoyCardProcess("卡信息查询"),
    enjoyTrailResultProcess("试算结果处理"),
    enjoyDataMaskingProcess("信息脱敏"),

    // 还享花-人工扣款-bizflow-提交扣款-节点
    enjoyCardNumCheckProcess("扣款卡次数校验"),
    enjoySubmitTrailProcess("试算"),
    enjoySubmitTrailCompareProcess("试算结果对比"),
    enjoySubmitDeductProcess("提交扣款"),
    enjoySubmitWaitResultProcess("等待扣款结果"),
    enjoySubmitUpdateResultProcess("更新扣款结果信息"),
    enjoySubmitSendMsgProcess("发送扣款消息"),
    ;

    private String desc;

}
