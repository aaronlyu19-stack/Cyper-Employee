package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;

//一个标识接口用来表面预选push消息的结果如何处理
public interface PreInfoPushResultProcess<T extends CommonInfoPushBo,R> {

    R process(T commonInfoPushBo);


}
