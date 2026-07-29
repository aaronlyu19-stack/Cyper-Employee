package cn.sunline.cls.own.batch.dataphin.enums;


/**
 * 请求结果响应枚举
 *
 * @author moruihai
 */
public enum DPResultCodeEnum {
    SUCCESS(10000, "请求成功"),
    DATA_PROJECT_QUERY_ERROR(20001, "数仓项目列表查询dp调用异常,projectType:%s"),
    TEMPORARY_TASK_ERROR(20002, "调用dp提交临时任务异常"),
    TEMPORARY_TASK_ID_NULL_ERROR(20003, "dp提交临时任务异常,返回taskId为null"),
    KILL_TASK_ERROR(20004, "调用dp杀死任务失败,projectId:%s,taskId:%s"),
    ILLEGAL_OPERATE(20005, "非法操作")

    ;


    private Integer code;
    private String msg;

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }

    DPResultCodeEnum(Integer code, String msg) {
    }
}
