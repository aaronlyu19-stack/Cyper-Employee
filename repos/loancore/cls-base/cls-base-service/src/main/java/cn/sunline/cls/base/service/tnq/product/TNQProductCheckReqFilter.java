/**
 * 
 */
package cn.sunline.cls.base.service.tnq.product;

import org.apache.commons.lang3.StringUtils;

import cn.sunline.cls.base.service.api.tnq.proto.TNQProductReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/** 
 * 产品查询-报文检查
 * 
 * @author Lisy
 * @date 2017年4月18日
 * @version 1.0 
 */
public class TNQProductCheckReqFilter extends AbstractProcessFilter<ClsTxnContext<TNQProductReq, TNQProductResp>>{

	@Override
	public ExecuteStatus process(ClsTxnContext<TNQProductReq, TNQProductResp> context){
		TNQProductReq req = (TNQProductReq) context.getReqInfo();
		if(!StringUtils.contains(TNQProductConstants.ALL_RANGE,req.getRange())){
			throw new ProcessException(RespCode.E_001.name(),"参数[range]不正确");
		}
		//查询子产品，需要提供子产品编号或金额+期数+标签
//		if(RANGE_S.equals(req.getRange())){
//			if(null==req.getProductSubCd()
//					&&(null==req.getLoanAmt()||null==req.getLoanTerm()||null==req.getTag())){
//				throw new ProcessException(RespCode.E_001.name(),RespCode.E_001.getDesc());
//			}
//		}
		return ExecuteStatus.CONTINUE;
	}
}
