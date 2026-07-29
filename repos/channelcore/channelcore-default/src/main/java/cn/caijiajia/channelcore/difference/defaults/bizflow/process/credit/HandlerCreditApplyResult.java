package cn.caijiajia.channelcore.difference.defaults.bizflow.process.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.entity.mqdto.CreditAssetResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.SpringContextHelper;
import cn.caijiajia.channelcore.service.bo.account.UserApiAccountOutBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.card.IBindCardService;
import cn.caijiajia.channelcore.service.common.card.impl.BindCardServiceImpl;
import cn.caijiajia.channelcore.service.common.credit.ICreditResultService;
import cn.caijiajia.channelcore.service.common.degradation.impl.ApiDegradationServiceImpl;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.consts.CreditStatusEnum;
import cn.caijiajia.channelcore.service.difference.RestFulServiceContext;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;
import cn.caijiajia.channelcore.service.util.FactsUtils;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.google.gson.reflect.TypeToken;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;

import static cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum.CREDIT_HANDLER_CREDIT_APPLY_ERROR;

/**
 * <pre>
 * 授信结果处理
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/2
 */
@Slf4j
@Service("handlerCreditApplyResult")
public class HandlerCreditApplyResult extends BaseChannelProcess {

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Resource
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Resource
    private ICreditResultService creditResultService;
    @Autowired
    private RestFulServiceContext restFulServiceContext;
    @Autowired
    private ApiDegradationServiceImpl apiDegradationService;

    @Override
    @Transactional(transactionManager = "transactionManager")
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        CreditApplyRequest creditApplyRequest = bizContext.getCreditApplyRequest();
        String channel = creditApplyRequest.getChannel();
        PreconditionUtil.checkArgument(creditApplyRequest != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));
        String uid = FactsUtils.getFactsString(processContext.getFacts(), CommonConsts.UID);
        CreditAssetResultRabbitMqRequest request = FactsUtils.getFactsObj(processContext.getFacts(), BizFact.CREDIT_RESULT_REQUEST.getCode(), new TypeToken<CreditAssetResultRabbitMqRequest>() {
        });
        // 预借款场景更新绑卡记录
        IBindCardService bindCardService = (BindCardServiceImpl) SpringContextHelper.getBean("bindCardServiceImpl", BindCardServiceImpl.class);
        bindCardService.updateCardWithoutUid(channel, uid, creditApplyRequest.getCuid());
        // 处理授信结果
        UserApplyLog userApplylog = userApplyLogWrapMapper.getUserApplyLogByUidLatest(request.getUid(), channel);
        if (null == userApplylog) {
            log.warn("ualog数据不存在 uid:{}", request.getUid());
            return createSuccessProcessResult();
        }
        UserApply ua = userApplyWrapMapper.getUserApply(uid, channel);
        // 终态不回调
        if (CreditStatusEnum.ACCEPTED.name().equals(ua.getStatus()) || CreditStatusEnum.DENIED.name().equals(ua.getStatus())) {
            log.info("授信已终态,接收授信资方审核结果无需处理");
            return createSuccessProcessResult();
        }

        // 更新授信结果和额度auditResultMqProcess
        UserApiAccountOutBo userApiAccountOutBo = creditResultService.auditResultMqProcess(request, ua);
        apiDegradationService.notify(request.getResult(), userApiAccountOutBo, ua, userApplylog, channel, RestFulServices.CREDIT_APPLY_NOTIFY.getServiceId());
        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        log.error("handlerCreditApplyResult error", e);
        processContext.addFact(BizFact.CREDIT_SUBMIT_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.CREDIT_REFUSE_CODE.getCode(), CREDIT_HANDLER_CREDIT_APPLY_ERROR.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "授信结果处理";
    }
}
