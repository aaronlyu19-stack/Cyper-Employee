package cn.sunline.cls.own.service.tnm.cutDay;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import cn.caijiajia.cutdayengine.common.TaskStatusEnum;
import cn.caijiajia.cutdayengine.common.YNEnum;
import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;

/**
 * 台账日切P251交易
 * 
 * @author gaomeiling
 */
public class TNMCutDayForAcctP251ProcBizFilter
		extends AbstractProcessFilter<ClsTxnContext<TNMCutDayForAcctReq, TNMCutDayForAcctResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());


	@Override
	public ExecuteStatus process(ClsTxnContext<TNMCutDayForAcctReq, TNMCutDayForAcctResp> context) {
		// 调度系统调度接收时间
		Date sysReceivedStartTime = KC.date.now();
		CutDayRequest req = context.getReqInfo().getCutDayRequest();
		CutDayResponse resp = context.getRespInfo().getCutDayResponse();
		TNMCutDayForAcctResp respInfo = context.getRespInfo();
		logger.info("台账日切P210接口执行,日切交易类型:", req.getCutDayProcess());
		if ("P251".equals(req.getCutDayProcess())) {
			// 调度系统调度开始处理时间
			Date sysProcessedTime = KC.date.now();
			// 调度系统调度处理完成时间
			Date sysFinishedTime = KC.date.now();
			resp.setCutDayProcess(req.getCutDayProcess());
			resp.setAccepted(YNEnum.Y);
			resp.setPStatus(TaskStatusEnum.S);
			resp.setSysReceivedStartTime(sysReceivedStartTime);
			resp.setSysProcessedTime(sysProcessedTime);
			resp.setSysFinishedTime(sysFinishedTime);
			respInfo.setCutDayResponse(resp);
			context.setRespInfo(respInfo);
		}
		return ExecuteStatus.CONTINUE;
	}

}
