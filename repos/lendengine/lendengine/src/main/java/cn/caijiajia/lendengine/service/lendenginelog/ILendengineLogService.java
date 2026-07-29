package cn.caijiajia.lendengine.service.lendenginelog;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizActionEnum;
import cn.caijiajia.lendengine.service.lendenginelog.constants.LogBizEnum;

/**
 * 借款引擎日志服务接口
 */
public interface ILendengineLogService {

    LendengineLog buildLog(String bizNo, LogBizEnum logBiz, LogBizActionEnum action, String actionMsg, String extField);

    /**
     * add
     *
     * @param log
     * @param operators 默认系统名
     * @throws CjjServerException
     */
    void saveLog(LendengineLog log, String... operators) throws CjjServerException;

    /**
     * 快速构建
     *
     * @param bizNo
     * @param logBiz
     * @param action
     * @param actionMsg
     * @param extField
     * @return
     */
    LendengineLog buildLog(String bizNo, String logBiz, String action, String actionMsg, String extField);


}
