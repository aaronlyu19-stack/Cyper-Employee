package cn.sunline.cls.base.service.tnq.productgroup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.context.LoanInfo;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductGroupReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQProductGroupResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 产品组查询接口
 * Part1 校验数据
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午7:29:12
 */
public class TNQProductGroupLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNQProductGroupReq, TNQProductGroupResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNQProductGroupReq, TNQProductGroupResp> context) {
		logger.debug("开始执行产品组查询接口TNQProductGroup,[{}]",context.getReqInfo().getProductGroupCd());
		
		try {
			ProductGroup pd;
			try{
				pd = unifiedParameterFacility.retrieveParameterObject(context.getReqInfo().getProductGroupCd(), ProductGroup.class);
				if(pd == null) {
					throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc()+",找不到参数");
				}
			}catch(Exception e){
				throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc()+",找不到贷款产品组");
			}
			
			LoanInfo loanInfo = new LoanInfo();
			loanInfo.setProductGroup(pd);
			context.setLoanInfo(loanInfo);
			
		} catch (ProcessException pe){
			if (logger.isErrorEnabled())
				logger.error("获取产品组参数异常,产品组编号:[{}]", context.getReqInfo().getProductGroupCd(), pe);
			throw pe;
		} catch (Exception e) {
			if (logger.isErrorEnabled())
				logger.error("获取产品组参数异常,产品组编号:[{}]", context.getReqInfo().getProductGroupCd(), e);
			throw new ProcessException(RespCode.E_999.name(), RespCode.E_999.getDesc()+",获取产品组参数异常");
		}
	
		return ExecuteStatus.CONTINUE;
	}

}
