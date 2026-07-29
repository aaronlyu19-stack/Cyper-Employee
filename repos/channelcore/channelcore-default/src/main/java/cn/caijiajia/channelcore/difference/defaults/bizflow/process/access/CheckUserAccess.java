package cn.caijiajia.channelcore.difference.defaults.bizflow.process.access;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.SensitiveCusMobWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.SensitiveCusMob;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.bizflow.process.BaseChannelProcess;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.access.AccessInBo;
import cn.caijiajia.channelcore.service.bo.bizflow.BizContext;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.BizFact;
import cn.caijiajia.channelcore.service.consts.CommonConsts;
import cn.caijiajia.channelcore.service.defaults.IAccessLogService;
import cn.caijiajia.channelcore.service.defaults.IUserApplyService;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.flowNode.FlowNodeUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * <pre>
 * 撞库前置检查
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Slf4j
@Service("checkUserAccess")
public class CheckUserAccess extends BaseChannelProcess {

    @Autowired
    private ICreditQueryService creditQueryService;
    @Autowired
    private ConfigsUtil configsUtil;
    @Autowired
    private IAccessLogService accessLogService;
    @Autowired
    private IUserApplyService userApplyService;
    @Autowired
    private SensitiveCusMobWrapMapper sensitiveCusMobWrapMapper;
    @Autowired
    private FlowNodeUtils flowNodeUtils;
    @Override
    protected ProcessResult process(ProcessContext<BizContext> processContext, BizContext bizContext) {
        flowNodeUtils.accessCheck();
        AccessInBo accessInBo = bizContext.getAccessInBo();
        PreconditionUtil.checkArgument(accessInBo != null, () -> new ServiceException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode()));

        final String channel = accessInBo.getChannel();
        final String cuid = accessInBo.getUserId();
        // 检查用户是否已授信
        List<UserApply> userApplyList = creditQueryService.queryUserApplyByCuid(channel, cuid);
        if (CollectionUtils.isNotEmpty(userApplyList)) {
            final Optional<UserApply> optionalUserApply = userApplyList.stream()
                    .filter(userApply -> !userApplyService.checkUserApplyAssetAccountExpired(userApply))
                    .filter(userApply -> !userApplyService.checkUserApplyDenied(userApply))
                    .findFirst();
            optionalUserApply.ifPresent(userApply -> {
                processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
                processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
                processContext.addFact(BizFact.ACCESS_REFUSE_CODE.getCode(), ChannelBusinessErrorEnum.ACCESS_USER_EXIST.getCode());
                HttpReqContextLocal contextLocal = HttpReqContextLocal.get();
                if (contextLocal != null) {
                    contextLocal.refreshArgument(CommonConsts.ACCESS_REFUSED_MSG, ChannelBusinessErrorEnum.ACCESS_USER_EXIST.getMsg());
                    contextLocal.refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userApply.getUid());
                }
            });

        }
        // 检查重复撞库
        if(BooleanUtils.isTrue(accessLogService.judgeRejectAccessRepeat(accessInBo.getMd5(),accessInBo.getChannel()))){
            processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
            processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
            processContext.addFact(BizFact.ACCESS_REFUSE_CODE.getCode(), ChannelBusinessErrorEnum.ACCESS_REPEATED.getCode());
            HttpReqContextLocal contextLocal = HttpReqContextLocal.get();
            if (contextLocal != null) {
                contextLocal.refreshArgument(CommonConsts.ACCESS_REFUSED_MSG, ChannelBusinessErrorEnum.ACCESS_REPEATED.getMsg());
            }
        }

        if(StringUtils.isNotBlank(accessInBo.getMobileMd5()) && configsUtil.checkSensitive()){
            log.info("撞库->公检法名单前筛拦截校验 channel:{}，mobileMd5:{}",accessInBo.getChannel(),accessInBo.getMobileMd5());
            SensitiveCusMob sensitiveCusMob = sensitiveCusMobWrapMapper.queryByMobMd5(accessInBo.getMobileMd5());
            if(Objects.nonNull(sensitiveCusMob)){
                log.warn("撞库->公检法名单前筛拦截，channel:{}，mobileMd5:{}",accessInBo.getChannel(),accessInBo.getMobileMd5());
                processContext.addFact(BizFact.END_FLAG.getCode(), Indicator.Y.name());
                processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
            }
        }

        return createSuccessProcessResult();
    }

    @Override
    protected ProcessResult exceptionCaught(ProcessContext<BizContext> processContext, BizContext bizContext, Exception e) {
        processContext.addFact(BizFact.ACCESS_RESULT.getCode(), Indicator.N.name());
        processContext.addFact(BizFact.ACCESS_REFUSE_CODE.getCode(), ChannelBusinessErrorEnum.ACCESS_CHECK_USER_ACCESS.getCode());
        return super.exceptionCaught(processContext, bizContext, e);
    }

    @Override
    public String getName() {
        return "撞库前置检查";
    }
}
