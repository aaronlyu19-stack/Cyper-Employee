package cn.caijiajia.channelcoreapi.api.handler.lend;

import java.util.Objects;

import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import com.google.common.collect.Maps;
import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendSubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendSubmitResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendSubmitBusinessType;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.ChannelConfigService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;

@Service
public class LendGuaranteeReviewApiHandlerImpl implements IApiHandler<LendSubmitReq, LendSubmitResp>{
	@Autowired
    private LockService lockService;
    @Autowired
    private ChannelConfigService channelConfigService;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    protected UserService userService;
    @Autowired
    private LendSubmitService lendSubmitService;
    @Autowired
    @Qualifier("lendApplySubmitExecutor")
    private ThreadPoolTaskExecutor lendApplySubmitExecutor;
	
	@Override
	public String method() {
		return Method.LEND_GUARANTEE_REVIEW.getMethod();
	}

	@Override
	public LendSubmitResp handle(LendSubmitReq lendSubmitReq) {
		if (StringUtils.isAllBlank(lendSubmitReq.getCuid(), lendSubmitReq.getChannelCreditSerial())) {
            return LendSubmitResp.createResp(ResponseEnum.PARAM_ERROR.getCode(), "渠道openId和渠道授信流水号不能同时为空", LendStatus.SUBMIT_FAIL);
        }
        return lockService.lock(String.format(LockKey.LEND_SUBMIT_LOCK_KEY, lendSubmitReq.getChannel(), lendSubmitReq.getChannelLoanId()), () -> {
        	LendGuaranteeReviewApiHandlerImpl proxy = (LendGuaranteeReviewApiHandlerImpl) AopContext.currentProxy();
            // 校验必填参数
            checkRequiredParam(lendSubmitReq);
            // 设置用户id
            final UserMapping userMapping = userService.getUserMapping(lendSubmitReq.getChannel(), lendSubmitReq.getCuid(), lendSubmitReq.getChannelCreditSerial());
            if (userMapping != null) {
                lendSubmitReq.setUid(userMapping.getUid());
                lendSubmitReq.setCuid(userMapping.getCuid());
            }
            // 参数转换
            LendSubmitContext lendSubmitContext = LendMapping.INSTANCE.convertToLendSubmitContext(lendSubmitReq);
            LendSubmitBO lendSubmitBO = lendSubmitContext.getLendSubmitBO();
            lendSubmitBO.setLendSerial(lendSubmitContext.getLendSerial());
            lendSubmitBO.setBank(lendSubmitReq.getAssetBank());
            lendSubmitBO.setGuaranteeOrderNo(lendSubmitReq.getChannelLoanId());
            // 借款提交
            return LendMapping.INSTANCE.convertToLendSubmitResp(proxy.lendSubmit(lendSubmitBO, lendSubmitContext));
        });
	}

	/**
     * 校验必填参数
     *
     * @param lendSubmitReq 借款提交请求
     */
    private void checkRequiredParam(LendSubmitReq lendSubmitReq) {
        ValidateUtil.checkArgument(lendSubmitReq.getAmount() != null, ResponseEnum.PARAM_ERROR, "借款金额不能为空");
        ValidateUtil.checkArgument(lendSubmitReq.getAmount() > 0, ResponseEnum.PARAM_ERROR, "借款金额必须大于0");
        ValidateUtil.checkArgument(lendSubmitReq.getStage() != null, ResponseEnum.PARAM_ERROR, "借款期数不能为空");
        ValidateUtil.checkArgument(lendSubmitReq.getStage() > 0, ResponseEnum.PARAM_ERROR, "借款期数必须大于0");
        ValidateUtil.checkArgument(StringUtils.isNotBlank(lendSubmitReq.getPurpose()), ResponseEnum.PARAM_ERROR, "借款用途不能为空");
        ValidateUtil.checkArgument(StringUtils.isNotBlank(lendSubmitReq.getBankCardNo()), ResponseEnum.PARAM_ERROR, "银行卡号不能为空");
        if (lendSubmitReq.getLendSubmitBusinessType() == LendSubmitBusinessType.LOAN_PLAN_PULLED) {
        	ValidateUtil.checkArgument(!StringUtils.isAnyBlank(lendSubmitReq.getAssetBank(),
        			lendSubmitReq.getAssetId(),lendSubmitReq.getCollaborativeEntity(),lendSubmitReq.getReverseGuaranteeEntity())
        			, ResponseEnum.PARAM_ERROR, "账务回灌模式下“资方”、“资金包”、“担保方”、“被担保方”参数必填");
        	ValidateUtil.checkArgument(lendSubmitReq.getFundInterestRate() !=null , ResponseEnum.PARAM_ERROR, "资方利率不能为空");
        	ValidateUtil.checkArgument(lendSubmitReq.getGuaranteeRatio() !=null , ResponseEnum.PARAM_ERROR, "担保比例不能为空");
        }
    }
	
    /**
     * 借款提交
     *
     * @param lendSubmitBO      借款业务对象
     * @param lendSubmitContext 借款请求上下文
     * @return 借款业务对象
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_APPLY, respFunction = "fillTrackingByLendSubmitBO")
    public LendSubmitBO lendSubmit(@TrackingParam(method = "fillTrackingByLendSubmitBO") LendSubmitBO lendSubmitBO, LendSubmitContext lendSubmitContext) {
        final String lendSerial = lendSubmitBO.getLendSerial();
        // 借款提交幂等性校验
        String channel = lendSubmitBO.getChannel();
        String channelLendSerial = lendSubmitBO.getChannelLendSerial();
        String channelLoanId = lendSubmitBO.getChannelLoanId();
        LendRecord lendRecordBO = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);
        if (lendRecordBO != null) {
            lendSubmitBO.setCode(lendRecordBO.getCode());
            lendSubmitBO.setMsg(lendRecordBO.getMessage());
            lendSubmitBO.setLendStatus(lendRecordBO.getLoanStatus());
            return lendSubmitBO;
        }
        // 校验卡信息
        lendSubmitService.lendSubmitCardCheck(lendSubmitBO);
        String bizFlowKey = channelConfigService.getBizFlowKeyMapping().get(Method.LEND_GUARANTEE_REVIEW.getMethod());
        BizflowResp<LendSubmitContext> bizFlowResp = bizFlowService.runBizFlowV5(bizFlowKey, lendSerial, lendSubmitContext, Maps.newHashMap());
        // 处理借款提交业务流结果
        if (bizFlowResp == null || lendSubmitContext.getLendSubmitBO() == null) {
            lendSubmitBO.setCode(ResponseEnum.SYS_ERROR);
            lendSubmitBO.setMsg("业务流执行失败");
            lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
            return lendSubmitBO;
        }
        if (Objects.equals(LendStatus.PROCESSING, lendSubmitContext.getLendSubmitBO().getLendStatus())) {
            // 异步拉起流程执行后续提交动作
            ThreadUtil.execute(lendApplySubmitExecutor,
                    () -> bizFlowService.callBackBizFlowV2(lendSubmitContext.getLendSerial(), bizFlowKey, bizFlowResp.getFacts()),
                    bizFlowKey);
        }
        return lendSubmitBO;
    }
	
	@Override
	public Class<LendSubmitReq> requestClass() {
		return LendSubmitReq.class;
	}

}
