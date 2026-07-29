package cn.caijiajia.fundcore.service.standard.creditportrait.focusloan.handler;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.fundcore.bo.common.CommonResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;

/**
 * 文件同步处理器接口
 * 根据fileScene区分协议和凭证的不同处理逻辑
 *
 * @author huchen
 * @date 2025/11/24
 */
public interface IFileSyncHandler {

    /**
     * 是否支持该文件场景
     *
     * @param fileScene 文件场景标识
     * @return 是否支持
     */
    boolean support(String fileScene);

    /**
     * 处理文件同步
     *
     * @param processContext 流程上下文
     * @param lendTransBo    放款事务对象
     * @return 处理结果
     */
    CommonResult handle(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo);
}