package cn.sunline.cls.base.facility.common;

import cn.sunline.rpc.common.txn.process.Context;
import cn.sunline.rpc.common.txn.process.ReqInfo;
import cn.sunline.rpc.common.txn.process.RespInfo;


/**
 * <pre>
 * 自定义处理Filter
 * 在事务前后的处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/3/3
 */
public interface CustomerProcessFilter {

    /**
     * 在事务Filter链执行之前处理
     *
     * @param context
     */
    void beforeProcess(Context<ReqInfo, RespInfo> context);

    /**
     * 在事务Filter链执行之后处理
     *
     * @param context
     */
    void afterProcess(Context<ReqInfo, RespInfo> context);

}
