package cn.sunline.cls.base.service.tnm.mobileadj;

import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.sunline.cls.base.service.api.tnm.proto.TNMMobileAdjReq;
import cn.sunline.cls.base.service.api.tnm.proto.TNMMobileAdjResp;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 手机号修改参数校验
 * 
 * @author chenyy
 */
public class TNMMobileAdjLoadCheckFilter extends AbstractProcessFilter<ClsTxnContext<TNMMobileAdjReq, TNMMobileAdjResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());
	
	@Override
	public ExecuteStatus process(ClsTxnContext<TNMMobileAdjReq, TNMMobileAdjResp> context) {
		logger.debug("手机号修改数据校验");
		TNMMobileAdjReq req = context.getReqInfo();
		//"客户编号"和"外部客户编号","证件类型和号码"必须得有一个不为空
		if(req.getCustId() == null && (StringUtils.isBlank(req.getCertNo()) || req.getCertType() == null)){
			RespCode.E_001.exception("客户编号，外部客户编号，证件类型和号码不能同时为空");
		}
		// 校验手机号
		String regexMobile = "^(13[0-9]|15[012356789]|17[013678]|18[0-9]|14[57])[0-9]{8}$";
		
		if (!Pattern.matches(regexMobile, req.getMobile())) {
		    RespCode.E_001.exception("传入手机号不正确！");
		}
		
		return ExecuteStatus.CONTINUE;
	}
}