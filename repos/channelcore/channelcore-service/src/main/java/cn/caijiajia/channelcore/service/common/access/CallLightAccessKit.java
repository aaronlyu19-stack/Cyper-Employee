package cn.caijiajia.channelcore.service.common.access;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.alibaba.fastjson.JSON;

import cn.caijiajia.bankgateway.rpc.bankproxy.BankGatewayProxyService;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.common.access.CallLightAccessKit.CallLightOutPut;

public class CallLightAccessKit implements Callable<CallLightOutPut>{
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	/** 任务栓子 **/
	private CountDownLatch cdl;
	/** 任务提交日期 **/
	private Date submitDate;
	/** 撞库输入 **/
	private AccessInBo accessInBo;
	/** 轻资产准入渠道 **/
	private String accessChannel;
	
	private BankGatewayProxyService bankGatewayProxyService;
	
	public CallLightAccessKit(String accessChannel, CountDownLatch cdl, Date submitDate, AccessInBo accessInBo, BankGatewayProxyService bankGatewayProxyService) {
		super();
		this.cdl = cdl;
		this.submitDate = submitDate;
		this.accessInBo = accessInBo;
		this.accessChannel = accessChannel;
		this.bankGatewayProxyService = bankGatewayProxyService;
	}

	@Override
	public CallLightOutPut call() throws Exception {
		Map<String,Object> costMapLog = new HashMap<>();
		costMapLog.put("asyncSubmitCost", System.currentTimeMillis() - submitDate.getTime());
		CallLightOutPut output = new CallLightOutPut();
		try {
			output.setLightBank(accessChannel);
			output.setAccessResult(invok());
		} catch (Exception e) {
			logger.error("调用轻资产准入接口异常" ,e);
			output.setIfCallErrorFlag(true);
		} finally {
			long totalCost = System.currentTimeMillis() - submitDate.getTime();
			output.setCostTime(totalCost);
			costMapLog.put("totalCost", totalCost);
			cdl.countDown();
		}
		String coslog = JSON.toJSONString(costMapLog);
		logger.info("轻资撞库 {} {}",accessInBo.getIdNoMd5() ,coslog);
		return output;
	}
	
	private Boolean invok () {
		String result = bankGatewayProxyService.queryCreditAccess(UUID.randomUUID().toString()
				, accessChannel, accessInBo.getIdNoMd5(), accessInBo.getMobileMd5(), null);
		return StringUtils.defaultIfBlank(result, "").equals("PASS")?true
				:false;
	}
	public CountDownLatch getCdl() {
		return cdl;
	}
	public void setCdl(CountDownLatch cdl) {
		this.cdl = cdl;
	}
	public Date getSubmitDate() {
		return submitDate;
	}
	public void setSubmitDate(Date submitDate) {
		this.submitDate = submitDate;
	}
	public AccessInBo getAccessInBo() {
		return accessInBo;
	}
	public void setAccessInBo(AccessInBo accessInBo) {
		this.accessInBo = accessInBo;
	}
	public String getAccessChannel() {
		return accessChannel;
	}
	public void setAccessChannel(String accessChannel) {
		this.accessChannel = accessChannel;
	}
	public BankGatewayProxyService getBankGatewayProxyService() {
		return bankGatewayProxyService;
	}
	public void setBankGatewayProxyService(BankGatewayProxyService bankGatewayProxyService) {
		this.bankGatewayProxyService = bankGatewayProxyService;
	}

	public static class CallLightOutPut {
		/** 撞库结果 **/
		private boolean accessResult = false;
		/** 轻资产资方 **/
		private String lightBank ;
		/** 请求耗时 **/
		private Long costTime = 0l;
		/** 调用接口异常 **/
		private boolean ifCallErrorFlag = false ;
		
		public boolean getAccessResult() {
			return accessResult;
		}
		public void setAccessResult(boolean accessResult) {
			this.accessResult = accessResult;
		}
		public String getLightBank() {
			return lightBank;
		}
		public void setLightBank(String lightBank) {
			this.lightBank = lightBank;
		}
		public Long getCostTime() {
			return costTime;
		}
		public void setCostTime(Long costTime) {
			this.costTime = costTime;
		}
		public boolean getIfCallErrorFlag() {
			return ifCallErrorFlag;
		}
		public void setIfCallErrorFlag(boolean ifCallErrorFlag) {
			this.ifCallErrorFlag = ifCallErrorFlag;
		}
	}
}
