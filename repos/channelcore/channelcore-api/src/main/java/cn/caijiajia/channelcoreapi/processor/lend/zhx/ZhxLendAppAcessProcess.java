package cn.caijiajia.channelcoreapi.processor.lend.zhx;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.config.LendConfig;
import cn.caijiajia.channelcoreapi.constants.BizFactConstant;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.AuditStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.lend.BaseLendSubmitProcess;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

/**
 * 融担借款准入处理器
 * <p>负责融担渠道借款准入检查,包括冷静期验证、历史记录查询等</p>
 *
 * @author wangtaotao
 * @date 2025-11-27
 */
@Service
@Slf4j
public class ZhxLendAppAcessProcess extends BaseLendSubmitProcess {
	@Autowired
    private LendRecordService lendRecordService;
    @Autowired
    private ChannelConfigService channelConfigService;
	
	@Override
	public String getName() {
		return "借款准入";
	}

	@Override
	public ProcessResult process(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
	    loadIfAbsent(lendSubmitContext);
		LendConfig lendConfig = channelConfigService.getLendConfig(lendSubmitContext.getChannel());
		LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
		Integer nextApplyTime = lendConfig.getNextApplyTimeAfterReject();
		LendRecord record = lendRecordService.queryLatestByChannelAndUidAndAuditStatus(lendSubmitBO.getChannel()
				,lendSubmitBO.getUid(), AuditStatus.rejected);
		AuditStatus auditStatus = Optional.ofNullable(record).map(LendRecord::getAuditStatus)
				.orElse(null);
		//融担定制化-风险拒绝后冷近期
		boolean lendApplyAccess = rejectedAccess(lendSubmitBO, nextApplyTime, record, auditStatus);
		processContext.getFacts().put(BizFactConstant.RD_LEND_APPLY_ACCESS_STATUS.getCode(),
				lendApplyAccess? Indicator.Y : Indicator.N);
		//准入通过
		if (lendApplyAccess) {
		    lendSubmitBO.setCode(ResponseEnum.SUCCESS);
		    lendSubmitBO.setMsg("借款准入通过");
			lendSubmitBO.setLendStatus(LendStatus.PROCESSING);
			updateLendRecord(lendSubmitBO.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);
		}
		return lendApplyAccess?
				createPausedProcessResult(LendStatus.PROCESSING.getMessage()):
				createSuccessProcessResult();
	}

	@Override
	protected ProcessResult idempotent(ProcessContext<LendSubmitContext> processContext, LendSubmitContext lendSubmitContext) {
		loadIfAbsent(lendSubmitContext);
		LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
		final LendRecord lendRecord = lendRecordService.getLendRecord(lendSubmitBO.getChannel()
				, lendSubmitBO.getLendSerial());
        if (lendRecord != null && lendRecord.getLoanStatus().getOrder() >= LendStatus.PROCESSING.getOrder()) {
            return createSuccessProcessResult();
        }
        return null;
	}
	

	/**
	 * 检查被拒绝后的冷静期限制
	 * <p>融担业务规则：风险审核被拒后需要冷静期30天才能再次申请</p>
	 *
	 * @param lendSubmitBO 借款提交业务对象
	 * @param cooldownDays 冷静期天数，为空表示不限制
	 * @param latestRecord 最近的借款记录
	 * @param auditStatus 审核状态
	 * @return true-准入通过，false-冷静期限制
	 */
	private boolean rejectedAccess(LendSubmitBO lendSubmitBO, Integer cooldownDays, LendRecord latestRecord,
			AuditStatus auditStatus) {
		// 1. 无历史记录，直接通过
		if (latestRecord == null) {
			return true;
		}

		// 2. 非拒绝状态或未配置冷静期，直接通过
		if (auditStatus != AuditStatus.rejected || cooldownDays == null) {
			return true;
		}

		// 3. 检查冷静期
		return checkCooldownPeriod(lendSubmitBO, latestRecord, cooldownDays);
	}

	/**
	 * 检查是否在冷静期内
	 *
	 * @param lendSubmitBO 借款提交业务对象
	 * @param latestRecord 最近的借款记录
	 * @param cooldownDays 冷静期天数
	 * @return true-不在冷静期，false-在冷静期内
	 */
	private boolean checkCooldownPeriod(LendSubmitBO lendSubmitBO, LendRecord latestRecord, Integer cooldownDays) {
		// 获取上次更新时间
		LocalDateTime lastUpdateTime = latestRecord.getUpdatedAt();
		if (lastUpdateTime == null) {
			log.warn("借款记录更新时间为空, lendSerial={}", latestRecord.getLendSerial());
			return true; // 时间为空，放行
		}

		// 计算冷静期结束时间
		LocalDateTime cooldownEndTime = lastUpdateTime.plusDays(cooldownDays);
		LocalDateTime now = LocalDateTime.now();

		// 判断当前时间是否在冷静期内
		boolean inCooldownPeriod = now.isBefore(cooldownEndTime);

		if (inCooldownPeriod) {
			// 在冷静期内，拒绝申请
			lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
			lendSubmitBO.setCode(ResponseEnum.LEND_CHECK_ERROR);
			lendSubmitBO.setMsg(StrUtil.format("冷静期{}天规则拦截", cooldownDays));
			this.updateLendRecord(latestRecord.getChannel(), lendSubmitBO.getLendSerial(), lendSubmitBO);

			log.info("用户在冷静期内, uid={}, lendSerial={}, lastUpdateTime={}, cooldownEndTime={}",
					lendSubmitBO.getUid(), lendSubmitBO.getLendSerial(), lastUpdateTime, cooldownEndTime);
			return false;
		}

		return true;
	}

}
