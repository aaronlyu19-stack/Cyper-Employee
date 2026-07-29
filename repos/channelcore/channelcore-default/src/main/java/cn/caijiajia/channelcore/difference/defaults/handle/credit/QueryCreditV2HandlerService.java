package cn.caijiajia.channelcore.difference.defaults.handle.credit;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyLog;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.CreditAccountStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.integration.http.feign.user.UserFeignClient;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.credit.ICreditQueryService;
import cn.caijiajia.channelcore.service.common.user.UserInfoHelper;
import cn.caijiajia.channelcore.service.consts.SubmitStatusEnum;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.user.common.constant.Meta;
import cn.caijiajia.user.common.resp.UserVo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 查询授信v2
 */
@RestFulHandler(name = "queryCreditV2", describe = "【接口】查询授信v2")
public class QueryCreditV2HandlerService extends AbsRestFulHandlerService<QueryCreditRequest, QueryCreditResponse> {
    @Resource
    private ICreditQueryService creditQueryService;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private UserApplyLogWrapMapper userApplyLogWrapMapper;
    @Autowired
    private BlockCodeFeignClient blockCodeFeignClient;
    @Autowired
    private UserFeignClient userFeignClient;
    @Resource
    private LoanDelegator loanDelegator;
    @Autowired
    private UserInfoHelper userInfoHelper;

    /**
     * 校验借阅查询参数的合法性。
     * 该方法用于在进行借阅查询操作前，验证请求中所包含的参数是否有效，特别是是否存在对应的借阅订单。
     * 如果订单不存在，则抛出服务异常，提示订单不存在。
     * 同时，该方法还会更新本地上下文中的用户追踪信息和借阅订单信息，以便后续操作使用。
     *
     * @param request 借阅查询请求，包含需要验证的参数。
     * @throws ServiceException 如果订单不存在，则抛出服务异常。
     */
    @Override
    public void verifyParameter(QueryCreditRequest request) throws BizException {
    }

    /**
     * 授信信息查询
     * @param queryCreditRequest 查询请求
     * @return 返货响应对象
     * @throws ServiceException 抛出服务异常
     */
    @Override
    public QueryCreditResponse handle(QueryCreditRequest queryCreditRequest) throws ServiceException {
        // 获取请求渠道
        String channel= HttpReqContextLocal.getChannel();
        // 根据申请号和渠道获取最新的用户申请日志
        UserApplyLog userApplyLog = userApplyLogWrapMapper.getUserApplyLogBySerialAndChannelLatest(queryCreditRequest.getApplyNo(), channel);
        // 初始化查询信用额度的响应对象
        QueryCreditResponse creditResponse = new QueryCreditResponse();

        // 如果用户申请日志不存在，则设置信用账户状态为不存在，并返
        if(Objects.isNull(userApplyLog)){
            creditResponse.setCreditAccountStatus(CreditAccountStatusEnum.NO_EXIST.name());
            creditResponse.setMessage(CreditAccountStatusEnum.NO_EXIST.getDescribe());
            return  creditResponse;
        }

        // 如果用户申请状态为提交失败，则设置信用账户状态为提交失败，并返回
        if(SubmitStatusEnum.SUBMIT_FAIL.name().equals(userApplyLog.getStatus())){
            creditResponse.setCreditAccountStatus(CreditAccountStatusEnum.SUBMIT_FAIL.name());
            creditResponse.setMessage(CreditAccountStatusEnum.SUBMIT_FAIL.getDescribe());
            return  creditResponse;
        }

        // 如果用户申请状态为提交中或初始化状态，则设置信用账户状态为申请中，并返回
        if(SubmitStatusEnum.SUBMITING.name().equals(userApplyLog.getStatus()) || SubmitStatusEnum.INIT.name().equals(userApplyLog.getStatus())){
            creditResponse.setCreditAccountStatus(CreditAccountStatusEnum.APPLYING.name());
            creditResponse.setMessage(CreditAccountStatusEnum.APPLYING.getDescribe());
            return  creditResponse;
        }

        // 根据申请号和渠道获取用户申请信息
        UserApply ua = userApplyWrapMapper.getUserApplyBySerial(queryCreditRequest.getApplyNo(), channel);

        // 如果用户申请信息不存在，则设置信用账户状态为不存在，并返回
        if(Objects.isNull(ua)){
            creditResponse.setCreditAccountStatus(CreditAccountStatusEnum.NO_EXIST.name());
            creditResponse.setMessage(CreditAccountStatusEnum.NO_EXIST.getDescribe());
            return  creditResponse;
        }

        // 根据用户ID和渠道查询信用额度
        creditResponse = creditQueryService.creditQuery(ua.getUid(), channel);

        // 检查并处理信用账户状态
        creditAccountStatus(creditResponse);

        // 如果信用额度列表不为空，则设置最小和最大信用额度
        if(CollectionUtils.isNotEmpty(creditResponse.getLoanRate())){
            List<Float> loanRate = creditResponse.getLoanRate().stream().sorted().collect(Collectors.toList());
            creditResponse.setMinLoanRate(loanRate.get(0));
            creditResponse.setMaxLoanRate(loanRate.get(loanRate.size()-1));
        }

        return creditResponse;
    }

    /**
     * 根据信用评估结果更新信用账户状态
     *
     * @param creditResponse 信用评估响应对象，包含评估结果和账户状态等信息
     */
    private void creditAccountStatus(QueryCreditResponse creditResponse){
        // 初始化信用账户状态为“接受”
        CreditAccountStatusEnum creditAccountStatusEnum = CreditAccountStatusEnum.ACCEPTED;

        // 如果评估结果为“拒绝”，更新账户状态为“拒绝”
        if(RespChannelCoreCode.STATUS_F.getCode().equals(creditResponse.getResult())){
            creditAccountStatusEnum = CreditAccountStatusEnum.REJECT;
            creditResponse.setCreditAccountStatus(creditAccountStatusEnum.name());
            return;
        }

        // 如果评估结果为“申请中”，更新账户状态为“申请中”
        if(RespChannelCoreCode.STATUS_P.getCode().equals(creditResponse.getResult())){
            creditAccountStatusEnum = CreditAccountStatusEnum.APPLYING;
            creditResponse.setCreditAccountStatus(creditAccountStatusEnum.name());
            return;
        }

        // 如果信用账户已过期，更新账户状态为“过期”
        if(Objects.nonNull(creditResponse.getExpiryTime()) && creditResponse.getExpiryTime().before(new Date())){
            creditAccountStatusEnum = CreditAccountStatusEnum.EXPIRE;
        }

        // 查询用户是否存在阻塞状态，如果有，更新账户状态为“阻塞”
        List<BlockCodeQueryResp> blockCodeQueryResps = blockCodeFeignClient.listBlockCodes(creditResponse.getUid(), null, null);
        if(CollectionUtils.isNotEmpty(blockCodeQueryResps)){
            creditAccountStatusEnum = CreditAccountStatusEnum.BLOCKED;
        }

        // 查询用户信息，如果用户不存在或账户关闭，更新账户状态为“取消”
        UserVo userVo = userFeignClient.getUserInfo(creditResponse.getUid());
        if (Objects.isNull(userVo) || userInfoHelper.isUserCancelled(userVo)) {
            creditAccountStatusEnum = CreditAccountStatusEnum.CANCELLATION;
        }

        // 如果账户状态仍为“接受”，查询用户是否存在未还清的订单，如果有逾期订单，更新账户状态为“逾期”
        if(CreditAccountStatusEnum.ACCEPTED.equals(creditAccountStatusEnum)){
            StageOrdersResp stageOrderInfoResp = loanDelegator.getOrdersInfo(creditResponse.getUid(), null, null, false);
            if (stageOrderInfoResp != null && !org.springframework.util.CollectionUtils.isEmpty(stageOrderInfoResp.getOrdersInfoList())) {
                stageOrderInfoResp.getOrdersInfoList().sort((o1, o2) -> o1.getCreatedAt().before(o2.getCreatedAt()) ? -1 : 1);
                for (OrdersInfo orderInfoResp : stageOrderInfoResp.getOrdersInfoList()) {
                    String status = orderInfoResp.getLendStatus();
                    if (status.equalsIgnoreCase(StageOrderStatus.EXCEED.name())) {
                        creditAccountStatusEnum = CreditAccountStatusEnum.EXCEED;
                    }
                }
            }
        }
        // 更新信用评估响应对象的信用账户状态
        creditResponse.setCreditAccountStatus(creditAccountStatusEnum.name());
    }

    /**
     * 将请求转换为待办事项对象。
     *
     * 本方法旨在实现将一种特定的请求格式转换为应用程序内部使用的待办事项对象。
     * 由于当前实现返回null，这意味着要么该方法尚未完成实现，
     * 要么在实际应用中，待办事项的创建和处理逻辑被设计为在其他地方实现。
     *
     * @param request 表示待转换的请求对象。该参数的具体类型为Request，
     *                它应包含用于创建待办事项所需的所有信息。
     * @return 返回转换后的待办事项对象。当前实现中，由于某些原因（可能是未完成的实现），
     *         总是返回null。
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 将给定的值转换为DTO（数据传输对象）。
     * 此方法旨在将业务逻辑层或数据访问层的对象转换为前端可以使用的格式。
     * <p>
     * 该方法目前未实现，返回null。在实际应用中，根据需要实现此方法，将业务对象转换为相应的DTO。
     * 转换过程可能包括数据的筛选、格式化或加密等操作。
     *
     * @param value 需要转换的对象，可以是任何类型的对象。
     * @return 转换后的DTO对象。当前实现中，由于方法未具体实现，返回null。
     */
    @Override
    public Response convertToDto(Object value) {
        return null;
    }
}
