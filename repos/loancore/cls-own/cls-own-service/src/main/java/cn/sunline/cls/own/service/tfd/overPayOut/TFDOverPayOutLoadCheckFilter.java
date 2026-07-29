package cn.sunline.cls.own.service.tfd.overPayOut;

import java.math.BigDecimal;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.sunline.cls.base.facility.query.CustInquirer;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsAcct;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDOverPayOutResp;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 溢缴款转出 校验数据
 * @author gaomeiling
 *
 */
public class TFDOverPayOutLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TFDOverPayOutReq, TFDOverPayOutResp>> {
	public Logger logger = LoggerFactory.getLogger(getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Autowired
	private CustInquirer custInquirer;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TFDOverPayOutReq, TFDOverPayOutResp> context) {
		logger.info("溢缴款校验可用余额开始执行,uid:[{}]",context.getReqInfo().getUid());
		TFDOverPayOutReq req = context.getReqInfo();
		if(req.getDepositAmt().compareTo(BigDecimal.ZERO) <= 0) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"非法的金额");
		}
		
		ClsAcct acct = custInquirer.findAcctDByUid(req.getUid());
		//根据客户ID查询溢缴款账户是否存在
		if(acct == null) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"不存在该用户的溢缴款账户");
		}
		if(req.getDepositAmt().compareTo(acct.getCurrBal()) == 1) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"转出金额大于溢缴款余额!");
		}
		context.setClsAcct(acct);
		return ExecuteStatus.CONTINUE;
	}

}
