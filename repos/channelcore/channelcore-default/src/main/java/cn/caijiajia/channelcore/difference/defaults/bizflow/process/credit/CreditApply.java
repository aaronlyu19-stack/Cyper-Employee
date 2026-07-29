package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CHANNELCORE;
import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_ERROR;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.annotation.Resource;

import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import cn.caijiajia.applycenter.common.resp.api.ApplyResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.constants.FlowNodeConstants;
import cn.caijiajia.channelcore.dal.mybatis.dao.UserApplyLogMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.RabbitMqProcessRequest;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.mqdto.CreditResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.extendinfo.ExtendInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.PollingServiceException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.bo.credit.CreditRealNameMobileChanngeBO;
import cn.caijiajia.channelcore.service.bo.credit.CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum;
import cn.caijiajia.channelcore.service.common.credit.ICreditSubmitService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditApplyServiceImplV1;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditBeforeRealNameAuthenServiceImpl;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.ChannelExtend;
import cn.caijiajia.channelcore.service.consts.ChannelExtendScene;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.channelcore.service.defaults.IExtendInfoService;
import cn.caijiajia.channelcore.service.defaults.IUserApplyService;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.aspect.FlowTraceProxyUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;


/**
 * <pre>
 * 授信提交
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("creditApplyNew")
public class CreditApply extends BaseChannelProcess {
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private List<ICreditSubmitService> creditSubmitServiceList;
    @Autowired
    private UserApplyLogMapper userApplyLogMapper;
    @Autowired
    private ChannelcoreProductImpl channelcoreProductImpl;
    @Autowired
    private IExtendInfoService extendInfoService;
    @Autowired
    private IUserApplyService userApplyService;
    @Resource
    private ConfigsUtil configsUtil;
    @Autowired
	private CreditBeforeRealNameAuthenServiceImpl creditBeforeRealNameAuthenServiceImpl;
    @Autowired
    private FlowTraceProxyUtil flowTraceProxyUtil;

    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        String channel = creditApplyRequest.getChannel();
        String creditApplyTimes = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CREDIT_APPLY_TIMES.getCode());
        int applyTimes = (StringUtils.isNotBlank(creditApplyTimes) ? Integer.parseInt(creditApplyTimes) : 0) + 1;
        processContext.getFacts().put(BizFact.CREDIT_APPLY_TIMES.getCode(), String.valueOf(applyTimes));

        PreconditionUtil.checkArgument(creditApplyRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        String lawId = creditApplyRequest.getLawId();
        String uid = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.UID);
        String applyNo = creditApplyRequest.getApplyNo();

        UserApply ua = userApplyWrapMapper.getUserApply(uid, channel);
        if (null != ua) {
            log.warn(" 警告,授信用户在渠道:{}存在授信uid:{}", channel, uid);
            final boolean assetAccountExpired = userApplyService.checkUserApplyAssetAccountExpired(ua);
            final boolean supportDenied = userApplyService.checkUserApplyDenied(ua);
            if (assetAccountExpired || supportDenied) {
                log.warn("授信用户在渠道授信已过期或支持失败重复授信:{}存在授信uid:{}", channel, uid);
            } else {
                throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_EXIST.getCode());
            }
        }
        // 更新user_apply_log处理中
        userApplyLogMapper.upualogStatusAndMsgAndApplyInfoByChannelAndUidAndLawid(uid, channel, SubmitStatusEnum.SUBMITING.name(), null, lawId, null);
        creditApplyRequest.setUid(uid);
        try {
        	grayRealNameAuthe(processContext, creditApplyRequest, channel, lawId, uid, applyNo);
		} catch (PollingServiceException e) {
			log.warn("实名认证处理中",e);
			throw e; //不支持重试,授信提交节点设置重试完成状态“失败”
		} catch (TerminationException e) {
			this.handlerError(creditApplyRequest, channel, lawId, uid, applyNo, (String)e.getResponse());
            processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
            return createSuccessProcessResult();
		}
        // 授信提交
        try {
            CreditApplyServiceImplV1 creditApplyServiceImplV1 = (CreditApplyServiceImplV1) SpringContextHelper.getBean("creditApplyServiceImplV1", CreditApplyServiceImplV1.class);
            creditApplyServiceImplV1.creditApply(uid, lawId, channel, creditApplyRequest);
            // 保存扩展信息
            this.saveChannelExtend(creditApplyRequest, channel, uid);
        } catch (TerminationException e) {
            ApplyResp resp = (ApplyResp) e.getResponse();
            this.handlerError(creditApplyRequest, channel, lawId, uid, applyNo, resp.getReturnMessage());
            processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
        }
        return createSuccessProcessResult();
    }

    /**
     * <strong>灰度实名认证</strong>
     * @param processContext Bizflow上下文对象
     * @param creditApplyRequest 进件报文
     * @param channel 渠道
     * @param lawId 案件流水号
     * @param uid 还呗UID
     * @param applyNo 渠道流水号
     */
	public void grayRealNameAuthe(ProcessContext<BizContext> processContext, CreditApplyRequest creditApplyRequest,
			String channel, String lawId, String uid, String applyNo) {
        boolean isGray = configsUtil.commonInGray(CommonGraySwitch.ALREADY_REAL_NAME_MODIFY_MOBILE, channel, creditApplyRequest.getUserBaseInfoBO().getMobile());
        if (isGray) {
    		CreditRealNameMobileChanngeBO realName = this.newBuildCredirApply(channel, lawId, uid, creditApplyRequest);
    		//重试
    		if (realName.getResult() == RealNameMbileChanngeResultEnum.AUDIT 
    				|| realName.getResult() == RealNameMbileChanngeResultEnum.UNKNOWN) {
    			throw new PollingServiceException(ChannelBusinessErrorEnum.CREDIT_CREDIT_APPLY_REAL_NAME_RE_EXECUT.getCode(),realName.getMessage());
    		}
    		//失败中断提交AC
    		if (realName.getResult() == RealNameMbileChanngeResultEnum.FAIL) {
    			//实名实名，终止异常
                throw new TerminationException(realName.getMessage());
    		}
        // 渠道切换完成下面代码可删除
        } else {
        	// 授信ocr前置补充
            flowTraceProxyUtil.getBean(this.getClass()).fillCreditApplyRequest(channel, creditApplyRequest);
        }
	}

    @Override
    @SneakyThrows
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();

        String creditApplyTimes = FactsUtils.getFactsString(processContext.getFacts(), BizFact.CREDIT_APPLY_TIMES.getCode());
        int applyTimes = StringUtils.isNotBlank(creditApplyTimes) ? Integer.parseInt(creditApplyTimes) : 0;

        log.warn("applyNo:{},applyTimes:{},授信异步提交流程出错：{}", creditApplyRequest.getApplyNo(), applyTimes, e);

        ChannelConfig channelConfig = configsUtil.fetchChannelConfigGray(creditApplyRequest.getChannel());
        Integer creditApplyMaxTimes = channelConfig.getCreditConfig().getCreditApplyMaxTimes();

        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_CREDIT_APPLY_ERROR.getCode());

        if (applyTimes >= (Objects.nonNull(creditApplyMaxTimes) ? creditApplyMaxTimes : 3)) {
            log.warn("applyNo = {} 授信提交超过最大次数 creditApplyMaxTimes = {}", creditApplyRequest.getApplyNo(), (Objects.nonNull(creditApplyMaxTimes) ? creditApplyMaxTimes : 3));
            String channel = creditApplyRequest.getChannel();
            String lawId = creditApplyRequest.getLawId();
            String uid = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.UID);
            String applyNo = creditApplyRequest.getApplyNo();
            String errStr = StringUtils.substring(e.getMessage(), 0, 45);
            if (e instanceof BizException) errStr = ((BizException) e).getErrorMessage();
            if (e instanceof ServiceException) errStr = ((ServiceException) e).getErrorMessage();
            this.handlerError(null, channel, lawId, uid, applyNo, errStr);
            processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
            return super.exceptionCaught(processContext, bizContext, e);
        }
        throw e;
    }

    /**
     * 保存扩展信息
     *
     * @param creditApplyRequest 授信请求
     * @param channel            渠道
     * @param uid                用户ID
     */
    private void saveChannelExtend(CreditApplyRequest creditApplyRequest, String channel, String uid) {
        boolean needSaveChannelExtend = ChannelExtend.contain(channel);
        if (needSaveChannelExtend) {
            ExtendInfoReq extendInfoReq = creditApplyRequest.getExtendInfoReq();
            if (extendInfoReq != null) {
                Map<String, Object> extMap = extendInfoReq.convertMap();
                extendInfoService.saveExtendInfos(channel, uid, ChannelExtendScene.CREDIT.name(), extMap);
            }
        }
    }

    /**
     * 授信处理失败
     *
     * @param creditApplyRequest
     * @param channel
     * @param lawId
     * @param uid
     * @param applyNo
     * @param message
     */
    private void handlerError(CreditApplyRequest creditApplyRequest, String channel, String lawId, String uid, String applyNo, String message) {
        JSONObject messageHeader = new JSONObject();
        userApplyLogMapper.upualogStatusAndMsgAndApplyInfoByChannelAndUidAndLawid(uid, channel,
                SubmitStatusEnum.SUBMIT_FAIL.name(), StringUtils.substring(message, 0, 45), lawId, Optional.ofNullable(creditApplyRequest).map(JSONObject::toJSONString).orElse(null));
        messageHeader.put(RabbitMqProcessRequest.MSG_HED_INMSG_KEY, message);
        messageHeader.put(RabbitMqProcessRequest.MSG_HED_INCODE_KEY, "E_C_3");
        CreditResultRabbitMqRequest crrmqR = new CreditResultRabbitMqRequest();
        crrmqR.setChannel(channel);
        crrmqR.setUid(uid);
        crrmqR.setLawId(lawId);
        crrmqR.setSerial(applyNo);
        crrmqR.setSendSource(CHANNELCORE);
        channelcoreProductImpl.sendRouterEventExceedMsg(channel, "channelcore.queue.auditResultMsg",
                RabbitMqProcessRequest.builder()
                        .bodyData(JSON.toJSONString(crrmqR)).messageHeader(messageHeader)
                        .build());
    }

    /**
     * 授信ocr前置补充
     *
     * @param channel
     * @param creditApplyRequest
     * @return
     */
    @FlowNode(nodeId = FlowNodeConstants.CREDIT_ENHANCE_APPLY_INFO, contextSourceType = ContextSourceType.METHOD_PARAM)
    public CreditApplyRequest fillCreditApplyRequest(String channel, CreditApplyRequest creditApplyRequest) {
        creditApplyRequest.setChannel(channel);
        if (CollectionUtils.isNotEmpty(creditSubmitServiceList)) {
            Optional<ICreditSubmitService> submitServiceOptional = creditSubmitServiceList.stream()
                    .filter(iCreditSubmitService -> iCreditSubmitService.getCreditChannel().equals(channel))
                    .findFirst();

            submitServiceOptional.ifPresent(iCreditSubmitService -> {
                // 授信提交前处理，如 ocr 资料
                iCreditSubmitService.beforeCreditSubmit(creditApplyRequest);
            });
        }
        return creditApplyRequest;
    }
    
    public CreditRealNameMobileChanngeBO newBuildCredirApply(String channel, String lawId, String uid, CreditApplyRequest creditApplyRequest) {
		CreditRealNameMobileChanngeBO realName = creditBeforeRealNameAuthenServiceImpl.realNameMobileChannge(channel, lawId, uid, creditApplyRequest);
		if (realName.getResult()==CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.SUCCESS ||
				realName.getResult() == CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.NO_NEED) {
			//无需实名手机号修改
			if (realName.getResult() == CreditRealNameMobileChanngeBO.RealNameMbileChanngeResultEnum.NO_NEED) {
				// 走老逻辑
				// 授信ocr前置补充
	            flowTraceProxyUtil.getBean(this.getClass()).fillCreditApplyRequest(channel, creditApplyRequest);
			} else {
				creditSubmitServiceList.stream().filter(service -> service.getCreditChannel().equals(channel))
						.findFirst().orElseThrow( ()-> new BizException("授信提交未匹配实现类"))
						.beforeCreditSubmit(realName.getBuildCreditApplyRequest());
			}
		}
		return realName;
	}

    @Override
    public String getName() {
        return "授信提交";
    }
}
