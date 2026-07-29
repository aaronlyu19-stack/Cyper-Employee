package cn.caijiajia.fundcore.bo.seed;


import cn.caijiajia.bizflow.decision.core.constant.PipelineExecStatus;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by wangzhiwei on 2019/5/14.
 */
@Getter
@Setter
public class DockingResponse extends CommonResult {
    private PipelineExecStatus execStatus;
    private Boolean canNext;
}
