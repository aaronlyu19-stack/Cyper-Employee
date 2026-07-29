package cn.caijiajia.accountingoperation.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * date 2019/9/23
 * time 下午4:12
 *
 * @author lilongsheng
 */
@Getter
@AllArgsConstructor
public enum RemittanceOrderStatusEnum {
    INIT("001", "INIT", "退汇初始化"),// 工单没有走完
    EXCEPTION("002", "EXCEPTION", "退汇失效"),// 工单开始到工单结束期间出现的任务报错及异常
    SUCCESS("003", "SUCCESS", "退汇工单结束"),// 工单走完
    FINISHED("004", "FINISHED", "退汇成功"),// 工单走完->调用loan->调用docking 成功处理
    PART_SUCCESS("005", "PART_SUCCESS", "部分退汇成功"),// 工单走完->调用loan->调用docking 失败
    FAIL("006", "FAIL", "退汇失败"),// 工单走完->调用loan 失败
    REJECTED("007", "REJECTED", "退汇工单踢退"),// 工单踢退
    EXPIRED("008", "EXPIRED", "退汇工单过期"),// 工单过期
    LOAN_SUCCESS("009", "LOAN_SUCCESS", "退汇loan成功");// 工单走完->调用loan->不调用docking（配置）

    private String code;
    private String bizName;
    private String desc;

}
