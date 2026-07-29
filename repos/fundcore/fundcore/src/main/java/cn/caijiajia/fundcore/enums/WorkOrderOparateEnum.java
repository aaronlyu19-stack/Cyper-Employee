package cn.caijiajia.fundcore.enums;

/**
 * 客服工单操作类型
 */
public enum WorkOrderOparateEnum {
    INIT,  //新建
    SUPPLEMENT,  //追加
    FINISHED,  //办结
    ROLLBACK,  //资方回退
    CALLBACK  //回传资方
}
