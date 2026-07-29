package cn.sunline.cls.own.batch.dataphin.enums;

public enum ComputeTaskExecuteStatusEnum {

    /**
     * 初始化
     */
    INIT("初始化"),
    /**
     * 运行中
     */
    RUNNING("运行中"),
    /**
     * 执行成功且有结果
     */
    SUCCESS("执行成功且有结果"),
    /**
     * 异常
     */
    ERROR("异常");

    public String getDesc() {
        return desc;
    }


    private String desc;

    ComputeTaskExecuteStatusEnum(String desc) {
    }
}
