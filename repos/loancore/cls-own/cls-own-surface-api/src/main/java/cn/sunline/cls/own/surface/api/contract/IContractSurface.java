package cn.sunline.cls.own.surface.api.contract;

import java.util.List;

import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.own.surface.api.limit.protocol.ContractQueryReq;
import cn.sunline.dbs.PageInfo;


/**
 * 合同服务接口
 * @author wufy
 *
 */
public interface IContractSurface {

	/**
	 * 跟据合同号获取合同信息
	 */
	ClsLoanAcct getContract(String contrNo);
	/**
	 * 获取合同信息列表
	 * @param queryParam
	 * @param pageInfo
	 * @return
	 */
	PageInfo<ClsLoanAcct> findClsContractPaging(ContractQueryReq queryParam, PageInfo<ClsLoanAcct> pageInfo);
	/**
	 * 加载客户合同信息
	 * @param userId
	 * @return
	 */
	List<ClsLoanAcct> ClsContractByContrNo(long custId); 
}

