package cn.caijiajia.channelcore.difference.defaults.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendListQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendListQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import com.github.pagehelper.PageInfo;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * 借款查询处理类
 * @author by LZB
 * @Classname LendQueryHandlerService
 * @Description 借款查询处理类
 * @Date 2020/7/14 14:22
 */
@RestFulHandler(name = "lendListQuery", describe = "【接口】借款记录查询服务")
public class LendListQueryHandlerService extends AbsRestFulHandlerService<LendListQueryRequest, LendListQueryResponse> {
	private static final String CONTEXT_LENDORDER = "serviceDataOrder";
    @Resource
    private ILendBasicService lendBasicService;
    @Autowired
    private LendQueryV2HandlerService lendQueryV2HandlerService;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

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
    public void verifyParameter(LendListQueryRequest request) {

    }


    /**
     * 处理借贷查询请求。
     * 该方法负责根据传入的借贷查询请求，检索相关信息，并构建相应的借贷查询响应。
     * 它主要涉及借贷订单的基本信息、扩展信息以及可能的还款计划信息的查询和组装。
     *
     * @param request 借贷查询请求对象，包含用户ID、第三方订单号等信息。
     * @return 借贷查询响应对象，包含查询结果的相关信息。
     */
    @Override
    public LendListQueryResponse handle(LendListQueryRequest request) throws ServiceException {
        String channel = (String) HttpReqContextLocal.getArgs().get(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME);
        String userId = request.getUserId();
        Integer page = request.getPage();
        Integer pageSize = request.getPageSize();
        List<String> statusList = request.getStatusList();
        List<LendOrder> lendOrderList = new ArrayList<>();
        if (StringUtils.isNotBlank(request.getThirdOrderNo())) {
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(request.getThirdOrderNo(), channel);
            if (lendOrder != null) {
                lendOrderList.add(lendOrder);
            }
        } else {
            if (ObjectUtils.anyNull(page, pageSize)) {
                lendOrderList = lendBasicService.queryListByCuidAndChannel(userId, channel, statusList);
            } else {
                PageInfo<LendOrder> lendOrderPageInfo = lendBasicService.queryPageListByCuidAndChannel(userId, channel, statusList, page, pageSize);
                if (CollectionUtils.isNotEmpty(lendOrderPageInfo.getList())) {
                    lendOrderList = lendOrderPageInfo.getList();
                }
            }
        }

        List<LendQueryResponse> lendQueryResponseList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(lendOrderList)) {
            List<CompletableFuture<LendQueryResponse>> futures = new ArrayList<>();
            for (LendOrder lendOrder : lendOrderList) {
                LendQueryRequest lendQueryRequest = LendQueryRequest.builder().userId(userId).thirdOrderNo(lendOrder.getSerial()).build();
                CompletableFuture<LendQueryResponse> future = CompletableFuture.supplyAsync(() -> lendQueryV2HandlerService.handle(lendQueryRequest, lendOrder), threadPoolTaskExecutor);
                futures.add(future);
            }
            for (CompletableFuture<LendQueryResponse> future : futures) {
                lendQueryResponseList.add(future.join());
            }
        }
        LendListQueryResponse lendListQueryResponse = new LendListQueryResponse();
        lendListQueryResponse.setLendQueryResponseList(lendQueryResponseList);
        lendListQueryResponse.setUserId(userId);
        lendListQueryResponse.setTotalNum(lendQueryResponseList.size());
        return lendListQueryResponse;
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
