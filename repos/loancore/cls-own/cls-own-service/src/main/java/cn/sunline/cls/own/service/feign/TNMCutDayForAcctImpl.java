package cn.sunline.cls.own.service.feign;

import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.cutdayengine.common.CutDayProcessEnum;
import cn.caijiajia.cutdayengine.common.TaskStatusEnum;
import cn.caijiajia.cutdayengine.common.YNEnum;
import cn.caijiajia.cutdayengine.common.bo.req.CutDayRequest;
import cn.caijiajia.cutdayengine.common.bo.resp.CutDayResponse;
import cn.sunline.cls.base.facility.manager.AcctManager;
import cn.sunline.cls.infrastructure.shared.model.ClsCutdayRec;
import cn.sunline.common.DateUtils;
import cn.sunline.common.KC;
import cn.sunline.common.StringUtils;
import cn.sunline.web.service.CodeService;
import cn.sunline.yer.dictionary.enums.RespCode;

/**
 * 台账日切TCC模式
 * 
 * @author gaomeiling
 *
 */
@Service
public class TNMCutDayForAcctImpl implements TNMCutDayForAcct {
	private Logger logger = LoggerFactory.getLogger(getClass());
	@PersistenceContext(unitName = "default")
	private EntityManager em;
	@Autowired
	private AcctManager acctManager;
	@Autowired
	private CodeService codeService;

	@Override
	public CutDayResponse tryCutDay(String pId, CutDayRequest cutDayRequest) {
		CutDayResponse resp = new CutDayResponse();
		if (CutDayProcessEnum.P210.getPId().equals(pId)) {
			ClsCutdayRec cutdayByDate = new ClsCutdayRec();
			// 日切日期
			cutdayByDate.setCutDayDate(cutDayRequest.getCutDayDate());
			cutdayByDate.setNextCutdayDate(cutDayRequest.getNextCutDayDate());
			// 交易截止日期
			cutdayByDate.setTransDeadLine(cutDayRequest.getTransDeadLine());
			acctManager.saveCutdayRec(cutdayByDate);
			resp.setAccepted(YNEnum.Y);
			resp.setPStatus(TaskStatusEnum.S);
		} else if (CutDayProcessEnum.P220.getPId().equals(pId)) {
			resp.setAccepted(YNEnum.Y);
			resp.setPStatus(TaskStatusEnum.P);
		} else if (CutDayProcessEnum.P251.getPId().equals(pId)) {
			resp.setAccepted(YNEnum.Y);
			resp.setPStatus(TaskStatusEnum.S);
		}
		return resp;
	}

	@Override
	public CutDayResponse confirmCutDay(String cutDayDate, String pId) {
		CutDayResponse resp = new CutDayResponse();
		// 调度系统调度接收时间
		Date sysReceivedStartTime = KC.date.now();
		Date cutDay = KC.date.parse(cutDayDate, "yyyyMMdd");
		logger.info("台账日切接口执行,日切交易类型:{},日切交易时间为：{}", pId, cutDay);
		if (CutDayProcessEnum.P210.getPId().equals(pId)) {
			ClsCutdayRec cutdayByDate = acctManager.findCutdayByDate(DateUtils.parse(cutDayDate, "yyyyMMdd"));
			// 调度系统调度开始处理时间
			Date sysProcessedTime = KC.date.now();
			Date sysFinishedTime = KC.date.now();
			if (cutdayByDate == null) {
				resp.setCutDayProcess(CutDayProcessEnum.fromCode(pId));
				resp.setAccepted(YNEnum.N);
				resp.setPStatus(TaskStatusEnum.F);
				resp.setSysReceivedStartTime(sysReceivedStartTime);
				resp.setSysProcessedTime(sysProcessedTime);
				resp.setSysFinishedTime(sysFinishedTime);
				return resp;
			}
			try {
				sysFinishedTime = KC.date.now();
			} catch (Exception e) {
				RespCode.E_999.exception("台账日切P210业务执行失败");
				e.printStackTrace();
			}
			resp.setCutDayProcess(CutDayProcessEnum.fromCode(pId));
			resp.setAccepted(YNEnum.Y);
			resp.setPStatus(TaskStatusEnum.S);
			resp.setSysReceivedStartTime(sysReceivedStartTime);
			resp.setSysProcessedTime(sysProcessedTime);
			resp.setSysFinishedTime(sysFinishedTime);
		}
		if (CutDayProcessEnum.P220.getPId().equals(pId)) {
			// 调度系统调度开始处理时间
			Date sysProcessedTime = KC.date.now();
			resp.setSysProcessedTime(sysProcessedTime);
			// 初始化调度系统调度处理完成时间
			Date sysFinishedTime = KC.date.now();
			// 先查询核心日切表有没有保存对应的交易截止时间
			ClsCutdayRec cutdayByDate1 = acctManager.findCutdayByDate(DateUtils.parse(cutDayDate, "yyyyMMdd"));
			if (cutdayByDate1 == null || cutdayByDate1.getTransDeadLine() == null) {
				sysFinishedTime = KC.date.now();
				resp.setSysFinishedTime(sysFinishedTime);
				resp.setAccepted(YNEnum.N);
				resp.setPStatus(TaskStatusEnum.F);
				return resp;
			}
			List<String> adjustStatusList = acctManager.findLoanLog(cutdayByDate1.getTransDeadLine());
			if (adjustStatusList.size() == 0) {
				sysFinishedTime = KC.date.now();
				resp.setCutDayProcess(CutDayProcessEnum.fromCode(pId));
				resp.setAccepted(YNEnum.Y);
				resp.setPStatus(TaskStatusEnum.S);
				resp.setSysReceivedStartTime(sysReceivedStartTime);
				resp.setSysProcessedTime(sysProcessedTime);
				resp.setSysFinishedTime(sysFinishedTime);
				return resp;
			} else {
				int num = 0;
				for (String adjustStatus : adjustStatusList) {
					if (StringUtils.isBlank(adjustStatus)) {
						resp.setAccepted(YNEnum.Y);
						resp.setPStatus(TaskStatusEnum.P);
						return resp;
					}
					num += 1;
				}
				// TODO 还得补充 根据codeType查询数据字典
				Map<String, String> codeMap = codeService.getCodeMapByCodeType("failCount");
				// 运行失败条数
				int failCount = Integer.parseInt(codeMap.get("failCount"));
				if (num > failCount) {
					resp.setAccepted(YNEnum.Y);
					resp.setPStatus(TaskStatusEnum.P);
					return resp;
				}
				sysFinishedTime = KC.date.now();
				resp.setSysFinishedTime(sysFinishedTime);
			}
		}
		if (CutDayProcessEnum.P251.getPId().equals(pId)) {
			// 调度系统调度开始处理时间
			Date sysProcessedTime = KC.date.now();
			// 调度系统调度处理完成时间
			Date sysFinishedTime = KC.date.now();
			resp.setCutDayProcess(CutDayProcessEnum.fromCode(pId));
			resp.setAccepted(YNEnum.Y);
			resp.setPStatus(TaskStatusEnum.S);
			resp.setSysReceivedStartTime(sysReceivedStartTime);
			resp.setSysProcessedTime(sysProcessedTime);
			resp.setSysFinishedTime(sysFinishedTime);
		}
		return resp;
	}

	@Override
	public CutDayResponse cancelCutDay(String arg0, CutDayRequest arg1) {
		return null;
	}
}
