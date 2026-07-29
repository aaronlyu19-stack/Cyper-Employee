package cn.sunline.cls.own.service.tnm.cutDay;

import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.caijiajia.cutdayengine.common.TaskStatusEnum;
import cn.caijiajia.cutdayengine.common.YNEnum;
import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;
import cn.sunline.cls.base.facility.manager.AcctManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.cls.infrastructure.shared.model.ClsCutdayRec;
import cn.sunline.common.KC;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 台账日切P210交易
 * 
 * @author gaomeiling
 */
public class TNMCutDayForAcctP210ProcBizFilter
		extends AbstractProcessFilter<ClsTxnContext<TNMCutDayForAcctReq, TNMCutDayForAcctResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private AcctManager acctManager;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNMCutDayForAcctReq, TNMCutDayForAcctResp> context) {
		// 调度系统调度接收时间
		Date sysReceivedStartTime = KC.date.now();
		CutDayRequest req = context.getReqInfo().getCutDayRequest();
		CutDayResponse resp = context.getRespInfo().getCutDayResponse();
		TNMCutDayForAcctResp respInfo = context.getRespInfo();
		logger.info("台账日切P210接口执行,日切交易类型:", req.getCutDayProcess());
		if ("P210".equals(req.getCutDayProcess())) {
			// 调度系统调度开始处理时间
			Date sysProcessedTime = KC.date.now();
			Date sysFinishedTime=KC.date.now();
			ClsCutdayRec cutdayByDate = acctManager.findCutdayByDate(req.getCutDayDate());
			// 如果不为空更新否则新增
			if (null != cutdayByDate) {
				// 下次日切日期
				cutdayByDate.setNextCutdayDate(req.getNextCutDayDate());
				// 交易截止日期
				cutdayByDate.setTransDeadLine(req.getTransDeadLine());
			} else {
				cutdayByDate = new ClsCutdayRec();
				// 日切日期
				cutdayByDate.setCutDayDate(req.getCutDayDate());
				// 下次日切日期
				cutdayByDate.setNextCutdayDate(req.getNextCutDayDate());
				// 交易截止日期
				cutdayByDate.setTransDeadLine(req.getTransDeadLine());
			}
			try {
				acctManager.saveCutdayRec(cutdayByDate);
				// 调度系统调度处理完成时间
				sysFinishedTime = KC.date.now();
			} catch (Exception e) {
				RespCode.E_999.exception("台账日切P210业务执行失败");
				e.printStackTrace();
			}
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
