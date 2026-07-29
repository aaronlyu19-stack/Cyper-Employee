package cn.sunline.cls.base.service.tnq.custinfo;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.sunline.cls.base.service.api.tnq.proto.TNQCustInfoReq;
import cn.sunline.cls.base.service.api.tnq.proto.TNQCustInfoResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.exception.ProcessException;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 客户信息查询接口
 * Part1 校验数据
 * @author chenpengyu 13526652680
 * 2017年4月18日 下午7:46:30
 */
public class TNQCustInfoLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNQCustInfoReq, TNQCustInfoResp>> {
	private Logger logger = LoggerFactory.getLogger(this.getClass());
	
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNQCustInfoReq, TNQCustInfoResp> context) {
		
		logger.debug("客户信息查询接口开始执行");
		TNQCustInfoReq req = context.getReqInfo();
		String attachment = req.getAttachment();
		
		String custId = req.getCustId();
		String certType = req.getCertType();
		String certNo = req.getCertNo();
		
		if(StringUtils.isBlank(custId) && (StringUtils.isBlank(certType) || StringUtils.isBlank(certNo))) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"客户编号/外部客户编号/证件类型和证件号码 至少填写一项");
		}
		
		if(attachment.contains("N") && attachment.length() > 1) {
			throw new ProcessException(RespCode.E_999.name(),RespCode.E_999.getDesc()+"非法的附件类型:ATTACHMENT的N值不允许和其它值一起请求");
		}
		
		return ExecuteStatus.CONTINUE;
	}
	
}
