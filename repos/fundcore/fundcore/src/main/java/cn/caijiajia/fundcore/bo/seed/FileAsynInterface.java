package cn.caijiajia.fundcore.bo.seed;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;

import java.util.Date;
import java.util.List;

/**
 * Created by wangzhiwei on 2019/11/19.
 */
public interface FileAsynInterface<RequestParamT> {
    List<String> getFile(String bank, Date execDt);

    ProcessResult execute(ProcessContext<RequestParamT> processContext, Object o);
}
