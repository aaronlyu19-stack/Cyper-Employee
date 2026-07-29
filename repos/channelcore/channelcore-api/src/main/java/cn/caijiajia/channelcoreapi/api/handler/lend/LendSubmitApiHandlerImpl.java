package cn.caijiajia.channelcoreapi.api.handler.lend;

import cn.caijiajia.bizflow.common.resp.BizflowResp;
import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendSubmitReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.lend.LendSubmitResp;
import cn.caijiajia.channelcoreapi.aspect.tracking.Tracking;
import cn.caijiajia.channelcoreapi.aspect.tracking.TrackingParam;
import cn.caijiajia.channelcoreapi.config.ChannelApiConfigs;
import cn.caijiajia.channelcoreapi.constants.*;
import cn.caijiajia.channelcoreapi.constants.card.SignStatus;
import cn.caijiajia.channelcoreapi.constants.lend.LendStatus;
import cn.caijiajia.channelcoreapi.constants.tracking.TrackingNode;
import cn.caijiajia.channelcoreapi.convertor.LendMapping;
import cn.caijiajia.channelcoreapi.domain.card.BindCardConfirmBO;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.processor.lend.LendSubmitContext;
import cn.caijiajia.channelcoreapi.repository.po.LendRecord;
import cn.caijiajia.channelcoreapi.repository.po.UserMapping;
import cn.caijiajia.channelcoreapi.service.common.BizFlowService;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.lend.LendRecordService;
import cn.caijiajia.channelcoreapi.service.lend.LendSubmitService;
import cn.caijiajia.channelcoreapi.service.user.UserService;
import cn.caijiajia.channelcoreapi.util.ThreadUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcoreapi.constants.Method.LEND_SUBMIT;

/**
 * 借款提交
 *
 * @author liuchenglong
 * @date 2025-02-14 16:31
 */
@Slf4j
@Service
public class LendSubmitApiHandlerImpl implements IApiHandler<LendSubmitReq, LendSubmitResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private BizFlowService bizFlowService;
    @Autowired
    private LendRecordService lendRecordService;
    @Autowired
    @Qualifier("lendApplySubmitExecutor")
    private ThreadPoolTaskExecutor lendApplySubmitExecutor;
    @Autowired
    protected UserService userService;
    @Autowired
    private LendSubmitService lendSubmitService;

    @Override
    public String method() {
        return LEND_SUBMIT.getMethod();
    }

    @Override
    public LendSubmitResp handle(LendSubmitReq lendSubmitReq) {
        if (StringUtils.isAllBlank(lendSubmitReq.getCuid(), lendSubmitReq.getChannelCreditSerial())) {
            return LendSubmitResp.createResp(ResponseEnum.PARAM_ERROR.getCode(), "渠道openId和渠道授信流水号不能同时为空", LendStatus.SUBMIT_FAIL);
        }
        return lockService.lock(String.format(LockKey.LEND_SUBMIT_LOCK_KEY, lendSubmitReq.getChannel(), lendSubmitReq.getChannelLoanId()), () -> {
            LendSubmitApiHandlerImpl proxy = (LendSubmitApiHandlerImpl) AopContext.currentProxy();
            if (StringUtils.isNotBlank(lendSubmitReq.getVerifyCode())) {
                String channel = lendSubmitReq.getChannel();
                String channelLendSerial = lendSubmitReq.getChannelLendSerial();
                String channelLoanId = lendSubmitReq.getChannelLoanId();
                // 校验借款记录是否存在
                LendRecord lendRecordBO = lendRecordService.queryByChannelParam(channel, channelLendSerial, channelLoanId);
                if (lendRecordBO == null) {
                    return LendSubmitResp.createResp(ResponseEnum.LEND_RECORD_NOT_EXIST, LendStatus.SUBMIT_FAIL).setChannelLendSerial(channelLendSerial);
                }
                // 借款验码
                return this.lendVerifyCodeRetry(lendSubmitReq, lendRecordBO);
            }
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

        String bizFlowKey = channelApiConfigs.getBizFlowKeyMapping().get(this.method());
        BizflowResp<LendSubmitContext> bizFlowResp = bizFlowService.runBizFlowV5(bizFlowKey, lendSerial, lendSubmitContext, Maps.newHashMap());
        // 处理借款提交业务流结果
        if (bizFlowResp == null || lendSubmitContext.getLendSubmitBO() == null) {
            lendSubmitBO.setCode(ResponseEnum.SYS_ERROR);
            lendSubmitBO.setMsg("业务流执行失败");
            lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
            return lendSubmitBO;
        }
        if (Objects.equals(LendStatus.PROCESSING, lendSubmitContext.getLendSubmitBO().getLendStatus())) {
            // callback 重拉业务流，达到先返回资方结果，再异步拉取借款提交流程的效果
            ThreadUtil.execute(lendApplySubmitExecutor,
                    () -> bizFlowService.callBackBizFlowV2(lendSubmitContext.getLendSerial(), bizFlowKey, bizFlowResp.getFacts()),
                    bizFlowKey);
        }
        return lendSubmitBO;
    }


    /**
     * 借款验码重拉流程
     *
     * @param lendSubmitReq 借款提交请求
     * @return 借款提交结果响应
     */
    @Tracking(trackingNode = TrackingNode.API_LEND_LEND_CARD_SIGN, respFunction = "fillTrackingByLendSubmitResp")
    public LendSubmitResp lendVerifyCodeRetry(LendSubmitReq lendSubmitReq, @TrackingParam(method = "fillTrackingByLendRecord") LendRecord lendRecordBO) {
        final String channel = lendRecordBO.getChannel();
        final String channelLendSerial = lendRecordBO.getChannelLendSerial();
        final String lendSerial = lendRecordBO.getLendSerial();
        LendSubmitBO lendSubmitBO = JSON.parseObject(lendRecordBO.getLendInfo(), LendSubmitBO.class);
        BindCardConfirmBO bindCardConfirmBO = new BindCardConfirmBO()
                .setChannel(channel)
                .setVerifyCode(lendSubmitReq.getVerifyCode())
                .setChannelLendSerial(channelLendSerial)
                .setChannelBindCardSerial(lendSubmitBO.getChannelBindCardSerial())
                .setTransSerial(lendSubmitBO.getTransSerial());

        // 拉起绑卡确认业务流，验卡
        String bindCardBizKey = channelApiConfigs.getBizFlowKeyMapping().get(Method.BIND_CARD.getMethod());
        Map<String, Object> facts = new HashMap<>(4);
        facts.put(BizFactConstant.BIND_CARD_CONFIRM.getCode(), Indicator.Y.name());
        facts.put(BizFactConstant.BIND_CARD_CONFIRM_IN_BO.getCode(), bindCardConfirmBO);
        BizflowResp bizflowResp = bizFlowService.callBackBizFlowV2(bindCardConfirmBO.getChannelBindCardSerial(), bindCardBizKey, facts);
        Object signStatus = Optional.ofNullable(bizflowResp)
                .map(BizflowResp::getFacts)
                .map(map -> map.get(BizFactConstant.BIND_CARD_CONFIRM_STATUS.getCode()))
                .orElse(null);
        if (Objects.equals(String.valueOf(signStatus), SignStatus.F.name())) {
            if (!Indicator.isTrue(lendSubmitReq.getVerifyCodeFailedRetry())) {
                lendSubmitBO.setLendStatus(LendStatus.SUBMIT_FAIL);
                lendSubmitBO.setCode(ResponseEnum.LEND_SMS_CHECK_ERROR);
                lendSubmitBO.setMsg(ResponseEnum.LEND_SMS_CHECK_ERROR.getMsg());
                lendRecordService.updateLendRecord(lendSubmitBO.getChannel(), lendSerial, lendSubmitBO);
            }
            // 验卡流程需要吐出验卡结果，验卡失败，需要立即返回
            return LendSubmitResp.createResp(ResponseEnum.BIND_CARD_SMS_CHECK_ERROR, LendStatus.SUBMIT_FAIL)
                    .setLendSerial(lendSerial)
                    .setChannelLendSerial(channelLendSerial)
                    .setOrderNo(lendSubmitBO.getOrderNo());
        }

        // 返回借款提交成功，等待绑卡流程重拉借款流程
        return LendSubmitResp.createResp(ResponseEnum.SUCCESS.getCode(), LendStatus.SUBMIT_SUCCESS.getMessage(), LendStatus.PROCESSING)
                .setLendSerial(lendSerial)
                .setChannelLendSerial(channelLendSerial)
                .setOrderNo(lendSubmitBO.getOrderNo());
    }

    @Override
    public Class<LendSubmitReq> requestClass() {
        return LendSubmitReq.class;
    }
}
