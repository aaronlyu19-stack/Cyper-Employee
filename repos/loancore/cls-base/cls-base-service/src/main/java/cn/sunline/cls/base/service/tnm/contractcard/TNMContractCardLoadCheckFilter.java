package cn.sunline.cls.base.service.tnm.contractcard;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.ContrInquirer;
import cn.sunline.cls.base.service.api.tnm.proto.TNMContractCardReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMContractCardResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsLoanAcct;
import cn.sunline.cls.param.sdk.UnifiedParameterFacility;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 合同银行卡维护接口
 * Part1 校验数据
 * @author chenpengyu 13526652680
 * 2017年4月19日 上午11:38:32
 */
public class TNMContractCardLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNMContractCardReq, TNMContractCardResp>> {
//	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Autowired
	private UnifiedParameterFacility unifiedParameterFacility;
	@Autowired
	private ContrInquirer contrInquirer;
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNMContractCardReq, TNMContractCardResp> context) {
		TNMContractCardReq req = context.getReqInfo();
		
		ClsLoanAcct contr = contrInquirer.findContrByContrNo(req.getContrNo());
		if(contr == null) {
			RespCode.E_001.exception("不存在的合同编号["+req.getContrNo()+"]");
		}
		
		if(StringUtils.isBlank(req.getCustId())){
			RespCode.E_001.exception("客户编号[custId]不能为空");
		}
		
		if(StringUtils.isBlank(req.getContrNo())){
			RespCode.E_001.exception("合同号[contrNo]不能为空");
		}
		
		if(!req.getCustId().equals(contr.getCustId())){
			RespCode.E_001.exception("上送的客户编号与合同不符, 上送值["+req.getCustId()+"], 合同为["+contr.getCustId()+"]");
		}
		
//		Product product = unifiedParameterFacility.retrieveParameterObject(contr.getProductCd(), Product.class);
//		if(product.cardPlace != CardPlace.C) {
//			RespCode.E_999.exception("该产品["+product.productName+"]不支持此交易");
//		}
		
		context.getLoanInfo().setContr(contr);
//		context.getLoanInfo().setProduct(product);
	
		return ExecuteStatus.CONTINUE;
	}
	
	
}
