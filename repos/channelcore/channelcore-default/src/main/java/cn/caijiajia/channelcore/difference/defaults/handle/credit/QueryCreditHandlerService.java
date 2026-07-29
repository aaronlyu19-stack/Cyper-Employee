package cn.caijiajia.channelcore.difference.defaults.handle.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserInfoClosedWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfoClosed;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.AccountStatusEnum;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import cn.caijiajia.channelcore.service.consts.CommonGraySwitch;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountBlockCodeBO;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountService;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static cn.caijiajia.channelcore.constants.ChannelParamConstants.CLOSED_USER_INFO;

/**
 * 查询授信
 *
 * @author xun.wang
 * @description QueryCreditHandlerService
 * @date 2020/7/17 3:11 下午
 */
@RestFulHandler(name = "queryCredit", describe = "【接口】查询授信")
public class QueryCreditHandlerService extends AbsRestFulHandlerService<QueryCreditRequest, QueryCreditResponse> {
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private UserApplyLocalService userApplyLocalService;
    @Resource
    private UserInfoClosedWrapMapper userInfoClosedWrapMapper;
    @Autowired
    private RiskAccountService riskAccountService;
    @Resource
    private ConfigsUtil configsUtil;

    @Override
    public void verifyParameter(QueryCreditRequest request) throws BizException {
    }

    @Override
    public QueryCreditResponse handle(QueryCreditRequest queryCreditRequest) throws ServiceException {
        String cuid=queryCreditRequest.getUserId();
        String channel= HttpReqContextLocal.getChannel();
        UserApply ua=userApplyLocalService.getUserApply(cuid,channel,queryCreditRequest.getApplyNo());
        if(null==ua){
            logger.warn("授信查询uid:{} serial:{} 不存在..",cuid,queryCreditRequest.getApplyNo());
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(),
            		ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        ////埋点 traceUser
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUEST_TRACE_USER,
        		Optional.ofNullable(ua).map(UserApply::getUid).orElse(""));

        // 检查是否启用了账户注销处理的配置
        boolean closeAccountDeal = configsUtil.commonInGray(CommonGraySwitch.CLOSE_ACCOUNT_DEAL, ua.getChannel(), ua.getUid());
        if(BooleanUtils.isTrue(closeAccountDeal)){
            // 查询用户是否已经注销
            UserInfoClosed userInfoClosed = userInfoClosedWrapMapper.queryByUidAndChannel(ua.getUid(), ua.getChannel());
            if(Objects.nonNull(userInfoClosed)){
                // 如果用户已注销，更新上下文信息并抛出异常
                HttpReqContextLocal.get().refreshArgument(CLOSED_USER_INFO, userInfoClosed);
                logger.warn("授信查询 cuid:{} serial:{} 用户已注销..",cuid , queryCreditRequest.getApplyNo());
                throw new ServiceException(ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getCode(),
                        ChannelBusinessErrorEnum.ACCOUNT_CLOSED.getMsg());
            }
        }


        QueryCreditResponse queryCreditResponse=creditQueryService.creditQuery(ua.getUid(),channel);

        // 检查是否启用了查询用户管制状态的配置
        boolean userBlock = configsUtil.commonInGray(CommonGraySwitch.USER_BLOCK_CHECK, ua.getChannel(), ua.getUid());
        if(BooleanUtils.isTrue(userBlock)){
            AccountStatusEnum accountStatus = AccountStatusEnum.NORMAL;
            // 判断是否有管制码
            try {
                List<RiskAccountBlockCodeBO> blockCodeBOList = riskAccountService.queryRiskAccountBlockCodeList(ua.getUid());
                if (!CollectionUtils.isEmpty(blockCodeBOList)) {
                    //被管制
                    accountStatus = AccountStatusEnum.BLOCKED;
                }
            } catch (Exception e) {
                logger.warn("授信查询 查询管制码异常 cuid:{} serial:{}",cuid,queryCreditRequest.getApplyNo(),e);
            }
            queryCreditResponse.setAccountStatus(accountStatus.name());
        }
        return queryCreditResponse;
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
