package cn.caijiajia.fundcore.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客服工单处理状态
 * 对于工单表的处理状态，只有INIT，FINISHED
 * 工单操作记录表的处理状态，有INIT，PROCESSING，FINISHED
 */
@Getter
@AllArgsConstructor
public enum WorkOrderStatusEnum {

    INIT,  //新建
    PROCESSING,  //执行中
    COMPLETED,  //已完成
    FAILED  //失败（超过最大重试次数，进入人工补偿）
}
