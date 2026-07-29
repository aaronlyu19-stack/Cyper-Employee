package cn.caijiajia.accountingoperation.service.abs;

import cn.caijiajia.accountingoperation.bo.abs.LoadDataBo;

public interface IDataLoadingService {

    LoadDataBo dataLoading(Long lastId, int limit);

    Long selectTodayLastId(String businessType);

}
