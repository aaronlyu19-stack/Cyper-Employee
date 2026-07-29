package cn.caijiajia.payment.repository.manager.master;

import cn.caijiajia.payment.common.bo.mgr.operationlog.OperationLogDo;
import com.github.pagehelper.PageInfo;

import java.util.List;

public interface IUnifyOperationLogRepository {

    PageInfo<OperationLogDo> listByBankCodeOrRuleIdStatus(String bizType, String bizNo, Integer pageNum, Integer pageSize);

    void batchInsert(List<OperationLogDo> operationLogDoList);

}
