package cn.sunline.cls.own.service.tnm.cutDay;

import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import cn.caijiajia.cutdayengine.common.TaskStatusEnum;
import cn.caijiajia.cutdayengine.common.YNEnum;
import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;
import cn.sunline.cls.base.facility.manager.AcctManager;
import cn.sunline.cls.base.service.context.ClsTxnContext;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.rpc.common.txn.process.AbstractProcessFilter;
import cn.sunline.web.service.CodeService;

/**
 * 台账日切P220交易
 * 
 * @author gaomeiling
 */
public class TNMCutDayForAcctP220ProcBizFilter
		extends AbstractProcessFilter<ClsTxnContext<TNMCutDayForAcctReq, TNMCutDayForAcctResp>> {
	private Logger logger = LoggerFactory.getLogger(getClass());

	@Autowired
	private AcctManager acctManager;
	@Autowired
	private CodeService codeService;

	@Override
	public ExecuteStatus process(ClsTxnContext<TNMCutDayForAcctReq, TNMCutDayForAcctResp> context) {
		// 调度系统调度接收时间
		Date sysReceivedStartTime = KC.date.now();
		CutDayRequest req = context.getReqInfo().getCutDayRequest();
		CutDayResponse resp = context.getRespInfo().getCutDayResponse();
		TNMCutDayForAcctResp respInfo = context.getRespInfo();
		logger.info("台账日切P210接口执行,日切交易类型:", req.getCutDayProcess());
		resp.setCutDayProcess(req.getCutDayProcess());
		resp.setAccepted(YNEnum.Y);
		resp.setPStatus(TaskStatusEnum.S);
		resp.setSysReceivedStartTime(sysReceivedStartTime);
		if ("P220".equals(req.getCutDayProcess())) {
			// 调度系统调度开始处理时间
			Date sysProcessedTime = KC.date.now();
			resp.setSysProcessedTime(sysProcessedTime);
			// 初始化调度系统调度处理完成时间
			Date sysFinishedTime = KC.date.now();
			List<String> adjustStatusList = acctManager.findLoanLog(req.getTransDeadLine());
			if (adjustStatusList.size() == 0) {
				sysFinishedTime = KC.date.now();
				resp.setSysFinishedTime(sysFinishedTime);
				respInfo.setCutDayResponse(resp);
				context.setRespInfo(respInfo);
				return ExecuteStatus.STOP;
			}
			int num = 0;
			for (String adjustStatus : adjustStatusList) {
				if (StringUtils.isBlank(adjustStatus)) {
					resp.setPStatus(TaskStatusEnum.P);
					respInfo.setCutDayResponse(resp);
					context.setRespInfo(respInfo);
					return ExecuteStatus.STOP;
				}
				num += 1;
			}
			// TODO 还得补充 根据codeType查询数据字典
			Map<String, String> codeMap = codeService.getCodeMapByCodeType("failCount");
			// 运行失败条数
			int failCount = Integer.parseInt(codeMap.get("failCount"));
			if (num > failCount) {
				resp.setPStatus(TaskStatusEnum.P);
				respInfo.setCutDayResponse(resp);
				context.setRespInfo(respInfo);
				return ExecuteStatus.STOP;
			}
			sysFinishedTime = KC.date.now();
			resp.setSysFinishedTime(sysFinishedTime);
			respInfo.setCutDayResponse(resp);
			context.setRespInfo(respInfo);
		}

		return ExecuteStatus.CONTINUE;
	}

}
