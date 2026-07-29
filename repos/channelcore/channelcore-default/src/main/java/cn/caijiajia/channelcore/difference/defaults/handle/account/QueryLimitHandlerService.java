package cn.caijiajia.channelcore.difference.defaults.handle.account;

import javax.annotation.Resource;

import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.account.QueryLimitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.account.QueryLimitResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.account.AccountsResp;
import cn.caijiajia.channelcore.service.common.account.IAccountService;
import cn.caijiajia.channelcore.service.localized.UserInfoLocalService;

/**
 * @author xun.wang
 * @description QueryLimitHandlerService
 * @date 2020/7/17 5:56 下午
 */
@RestFulHandler(name = "queryLimit", describe = "【接口】账户状态变更查询")
public class QueryLimitHandlerService extends AbsRestFulHandlerService<QueryLimitRequest, QueryLimitResponse> {

    @Resource
    private UserInfoLocalService userInfoLocalService;
    @Resource
    private IAccountService accountService;
    @Override
    public void verifyParameter(QueryLimitRequest request) throws BizException {

    }

    @Override
    public QueryLimitResponse handle(QueryLimitRequest limitRequest) throws ServiceException {
        String cuid=limitRequest.getUserId(),
                channel= HttpReqContextLocal.getChannel();
        UserInfo userInfo=userInfoLocalService.getUserByCuidAndChannel(cuid,channel);
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER, userInfo.getUid());
        AccountsResp accountResp=accountService.getAccount(userInfo.getUid(),channel);
        if(null==accountResp){
            throw new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getCode(),
            		ChannelBusinessErrorEnum.ACCOUNT_NOT_EXIST.getMsg());
        }
        QueryLimitResponse limitResponse=new QueryLimitResponse();
        limitResponse.setUserId(cuid);
        limitResponse.setAvailableAmount(accountResp.getAvailableLimit());
        limitResponse.setAccountStatus("ACTIVE");
        limitResponse.setResult(RespChannelCoreCode.STATUS_S.getCode());
        return limitResponse;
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
