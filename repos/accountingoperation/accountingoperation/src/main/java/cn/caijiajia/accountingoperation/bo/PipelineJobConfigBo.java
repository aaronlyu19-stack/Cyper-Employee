package cn.caijiajia.accountingoperation.bo;

import lombok.Data;

/**
 * Created by chenjiongqiang on 2017/8/10.
 */
@Data
public class PipelineJobConfigBo {

    //pipeline任务重试最大条数
    private Integer pipelineRetryMax;

    //pipeline任务重试跑批线程数量
    private Integer pipelineThreadNum;
}
