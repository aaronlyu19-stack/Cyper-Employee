package cn.caijiajia.accountingoperation.service.abs;

import cn.caijiajia.accountingoperation.bo.abs.ABSProcessDataBo;
import java.util.List;

/**
 * @program accountingoperation-parent
 * @description:
 * @author: moruihai
 * @create: 2019/11/28 11:10
 */
public interface IDataProcessService {
    void batchInsert(List<ABSProcessDataBo> batchProcessDataBos, Long lastId);

    void dealABSFileInfo(String dealDate, String bizType, int limit, String fileName, String okFileName);
}
