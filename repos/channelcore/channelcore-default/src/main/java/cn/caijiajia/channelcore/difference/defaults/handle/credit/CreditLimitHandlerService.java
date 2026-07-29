package cn.caijiajia.channelcore.difference.defaults.handle.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoClosedWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.ICreditLimitService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import org.apache.commons.lang3.BooleanUtils;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CLOSED_USER_INFO;

/**
 * @author xyq
 * @description CreditLimitHandlerService
 * @date 20220411
 */
@RestFulHandler(name = "creditLimit", describe = "【接口】授信额度查询")
public class CreditLimitHandlerService extends AbsRestFulHandlerService<CreditLimitRequest, CreditLimitResponse> {
	private static final String CONTEXT_USERINFO = "creditLimitHandlerService_request_context_userinfo";
    @Resource
    private ICreditLimitService creditLimitService;
    @Resource
    private UserApplyLocalService userApplyLocalService;
    @Resource
    private UserInfoClosedWrapMapper userInfoClosedWrapMapper;
    @Resource
    private ConfigsUtil configsUtil;
    @Override
    public void verifyParameter(CreditLimitRequest request) {
    	String cuid = request.getUserId();
    	UserApply ua = userApplyLocalService.getUserApply(cuid,HttpReqContextLocal.getChannel(),request.getApplyNo());
        if( null == ua ){
             logger.warn("授信查询uid:{} serial:{} 不存在..",cuid , request.getApplyNo());
             throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(),
             		ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
         		Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));
        HttpReqContextLocal.get().refreshArgument(CONTEXT_USERINFO, ua);

        // 检查是否启用了账户注销处理的配置
        boolean closeAccountDeal = configsUtil.commonInGray(CommonGraySwitch.CLOSE_ACCOUNT_DEAL, ua.getChannel(), ua.getUid());
        if(BooleanUtils.isTrue(closeAccountDeal)){
            // 查询用户是否已经注销
            UserInfoClosed userInfoClosed = userInfoClosedWrapMapper.queryByUidAndChannel(ua.getUid(), ua.getChannel());
            if(Objects.nonNull(userInfoClosed)){
                // 如果用户已注销，更新上下文信息并抛出异常
                HttpReqContextLocal.get().refreshArgument(CLOSED_USER_INFO, userInfoClosed);
                logger.warn("授信查询 cuid:{} serial:{} 用户已注销..",cuid , request.getApplyNo());
                throw new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode(),
                        ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getMsg());
            }
        }

    }

    @Override
    public CreditLimitResponse handle(CreditLimitRequest creditLimitRequest) {
    	UserApply ua = (UserApply) HttpReqContextLocal.getArgs().get(CONTEXT_USERINFO);
        return creditLimitService.creditLimitQuery(ua.getUid(),ua.getChannel());
    }

    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
