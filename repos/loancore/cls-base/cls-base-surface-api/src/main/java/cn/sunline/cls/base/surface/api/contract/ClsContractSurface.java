package cn.sunline.cls.base.surface.api.contract;

import java.util.List;

import cn.sunline.cls.infrastructure.model.bo.BClsLoanAcct;
import cn.sunline.common.shared.query.FetchRequest;
import cn.sunline.common.shared.query.FetchResponse;

public interface ClsContractSurface {

	FetchResponse<?> queryClsContractList(FetchRequest request) throws Exception;

	List<BClsLoanAcct> findAllClsContract() throws Exception;

	BClsLoanAcct findClsContractByContrNo(String contrNo) throws Exception;

}
