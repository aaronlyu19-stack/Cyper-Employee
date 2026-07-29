package cn.caijiajia.accountingoperation.constant.manualdeduct;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @program: accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2021-08-02 16:34
 **/

@Getter
@AllArgsConstructor
public enum BizFlowNodeEnum {

    manualDeductTrailPreCheckProcess("前置流程校验"),

    manualDeductTrailFlowDecideProcess("试算分支流程判断"),
    manualDeductMeiTuanTrailProcess("美团试算"),
    manualDeductCardProcess("试算卡信息查询"),
    manualDeductOrderInfoQueryProcess("订单查询"),
    manualDeductTrailProcess("人工扣款调算费试算"),
    manualDeductTrailSpitProcess("人工扣款试算拆分"),
    manualDeductResultProcess("人工扣款试算结果处理"),
    manualDeductDataMaskingProcess("数据脱敏"),
    manualDeductQueryOverDueTrailProcess("查询逾期试算"),
    manualDeductQueryAllTrailProcess("查询结清试算"),

    manualDeductCardNumCheckProcess("扣款卡次数校验"),
    manualDeductSubmitFlowDecideProcess("提交流程分支判断"),
    manualDeductSubmitMeiTuanProcess("美团提交流程"),
    manualDeductSubmitTCJRProcess("甜橙提交流程"),
    manualDeductSubmitTrailCompareProcess("试算结果比对"),
    manualDeductSubmitDeductProcess("提交扣款"),
    manualDeductSubmitWaitResultProcess("等待扣款结果"),
    manualDeductSubmitUpdateResultProcess("更新扣款结果信息"),
    manualDeductSubmitSendMsgProcess("发送扣款消息"),
    manualDeductSubmitSpitDeductProcess("拆分扣款"),
    manualDeductSubmitUndueCheckProcess("非逾期订单校验节点"),
    manualDeductOverDueTrailProcess("逾期试算"),
    manualDeductAllTrailProcess("结清试算"),
    manualDeductUnDueTrailProcess("未到期提交试算"),
    manualDeductUnDueContinueProcess("结清扣款继续执行判断"),
    manualDeductSubmitPreCheckProcess("扣款前置检查"),
    manualDeductTCJRWaitResultProcess("甜橙等待扣款结果"),
    trialDeductDetailProcess("试算"),
    checkTrailResultProcess("校验"),
    splitOrderProcess("拆单"),
    updateDeductTagProcess("设置当前扣款阶段"),
    submitDeductTaskProcess("发起扣款"),
    handleCurrentDeductTaskResultProcess("处理扣款结果"),
    handleDeductFinalResultProcess("处理最终扣款结果"),
    getTaskDetailProcess("扣款任务试算"),
    getTaskDetailProcessV2("扣款任务试算V2"),
    getCardInfoProcess("获取卡信息"),
    buildCardStrategyBoProcess("构建卡策略信息"),
    saveDeductTaskDetailProcess("保存试算结果和卡策略信息"),
    setCardGroupProcess("设置扣款组"),
    getCurrentDeductDetailProcess("获取本轮扣款明细"),
    submitOrderDeductProcess("发起订单扣款"),
    submitBillDeductProcess("发起账期制扣款"),
    queryDeductResultProcess("等待扣款结果"),
    handleDeductResultProcess("扣款结果处理"),
    handleCardStopProcess("卡订单全部失败"),
    getOrderLoopStatusProcess("获取当前卡订单轮询状态"),
    getCardLoopStatusProcess("获取卡轮询状态"),
    handleResultProcess("处理结果");

    private String desc;
}
