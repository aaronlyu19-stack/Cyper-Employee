package cn.sunline.cls.base.service.api.tnq;

import cn.sunline.cls.base.service.api.tnq.proto.*;

public interface ClsBaseTNQService {

	/**
	 * 产品组查询
	 * @param req
	 * @return
	 */
	TNQProductGroupResp queryProductGroup(TNQProductGroupReq req);

	/**
	 * 产品查询
	 * @param req
	 * @return
	 */
	TNQProductResp queryProduct(TNQProductReq req);

	/**
	 * 合同状态查询
	 * @param req
	 * @return
	 */
	TNQContractStatusResp queryContractStatus(TNQContractStatusReq req);


	/**
	 * 自营合同详情查询
	 * @param req
	 * @return
	 */
	TNQContractResp queryContract(TNQContractReq req);

	/**
	 * 查询客户卡信息
	 * @param req
	 * @return
	 */
	TNQCustCardResp queryCustCard(TNQCustCardReq req);

	/**
	 * 客户信息查询请求
	 * @param req
	 * @return
	 */
	TNQCustInfoResp queryCustInfo(TNQCustInfoReq req);

	/**
	 * 查询额度
	 * @param req
	 * @return
	 */
	TNQLimitResp queryLimit(TNQLimitReq req);

	/**
	 * 查询订单
	 * @param req
	 * @return
	 */
	TNQOrderResp queryOrder(TNQOrderReq req);

}
