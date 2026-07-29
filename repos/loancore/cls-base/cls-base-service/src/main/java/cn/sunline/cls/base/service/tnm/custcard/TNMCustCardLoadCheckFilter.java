package cn.sunline.cls.base.service.tnm.custcard;

import static cn.sunline.cls.base.service.tnm.custcard.TNMCustCardConstants.OPT_B;
import static cn.sunline.cls.base.service.tnm.custcard.TNMCustCardConstants.OPT_D;
import static cn.sunline.cls.base.service.tnm.custcard.TNMCustCardConstants.OPT_L;

import org.apache.commons.lang3.StringUtils;

import cn.sunline.cls.base.service.api.tnm.proto.TNMCustCardReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMCustCardResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 客户银行卡维护接口
 * Part1 校验数据
 * @author chenpengyu 13526652680
 * 2017年4月19日 上午11:42:25
 */
public class TNMCustCardLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNMCustCardReq, TNMCustCardResp>> {
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNMCustCardReq, TNMCustCardResp> context) {
		TNMCustCardReq req = context.getReqInfo();

		if(OPT_B.equals(req.getOpt())){
			if(StringUtils.isBlank(req.getBankCode())){
				RespCode.E_001.exception("绑卡时, 银行代码[bankCode]不能为空");
			}
			if(StringUtils.isBlank(req.getBankName())){
				RespCode.E_001.exception("绑卡时, 银行名称[bankName]不能为空");
			}
		}
		
		if(!OPT_B.concat(OPT_L).concat(OPT_D).contains(req.getOpt())){
			RespCode.E_001.exception("不存在的操作码["+req.getOpt()+"]");
		}
		
		return ExecuteStatus.CONTINUE;
	}
}