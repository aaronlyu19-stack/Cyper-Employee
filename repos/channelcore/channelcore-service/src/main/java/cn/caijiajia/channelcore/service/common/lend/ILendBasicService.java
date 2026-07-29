package cn.caijiajia.channelcore.service.common.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderRebuildBO;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.service.Lend;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteOutBo;
import cn.caijiajia.channelcore.service.bo.lend.LendRouteV3BO;
import cn.caijiajia.lendengine.common.resp.LendRouteV3Resp;
import com.github.pagehelper.PageInfo;

import java.util.Date;
import java.util.List;

public interface ILendBasicService extends Lend {

    LendOrder queryBySerialAndChannel(String serial, String channel);

    LendOrder queryByOrderNoAndChannel(String orderNo, String channel);

    LendOrder queryByOrderNo(String orderNo);

    List<LendOrder> queryLendingOrdersByUid(String uid);

    List<LendOrder> findProcessingOrder(String uid, String channel);

    LendOrderExt queryExtBySerialAndChannel(String serial, String channel);

    /**
     * <strong>根据渠道权益订单号查询渠道权益订单</strong>
     *
     * @param channelEquityOrderNo 渠道权益订单号
     * @param channel              渠道
     * @return 渠道权益订单
     */
    LendOrderExt queryExtByChannelEquityOrderNoAndChannel(String channelEquityOrderNo, String channel);

    /**
     * <strong>根据内部权益订单号查询渠道权益订单</strong>
     *
     * @param equityOrderNo 权益订单号
     * @return 渠道权益订单
     */
    LendOrderExt queryExtByEquityOrderNo(String equityOrderNo) ;

    void saveLendOrder(LendOrder lendOrder);

    /**
     * <strong>借款订单更新</strong>
     * </br>
     * * 根据借款订单id主键来判定是否更新
     * </br>
     *
     * @param lendOrder 借款订单
     */
    public void saveOrUpdateById(LendOrder lendOrder);

    void updateOrderNoAndStatusBySerialAndChannel(String serial, String channel, String orderNo, String status);

    void updateOrderNoAndStatusBySerialAndChannel(String serial, String channel, String orderNo, String status, String auditStatus);

    void updateStatusAndMessageBySerialAndChannel(String serial, String channel, String status, String message);

    void updateStatusAndMessageBySerialAndChannel(String serial, String channel, String status, String auditStatus, String message);

    void updateStatusAndMessageByOrderNo(String orderNo, String status, String message);

    void payOffByOrderNo(String orderNo, Date payOffTime);

    /**
     * 订单逾期
     *
     * @param orderNo
     */
    void overdueOrder(String orderNo);

    /**
     * <strong>获取借款路由</strong>
     *
     * @param lendRouteV3BO 借款路由参数
     * @return 借款路由信息
     */
    LendRouteV3Resp getLendRoute(LendRouteV3BO lendRouteV3BO);


    /**
     * <strong> 借款路由 </strong>
     *
     * @param uid              还呗用户ID （必填）
     * @param channel          API资产渠道 （必填）
     * @param lendAmount       借款金额 （非必填）
     * @param stage            借款期数 （非必填）
     * @param busType          借款业务类型（非必填） 为空默认 ’API_ASSET‘
     * @param leafNodeChannel  轻资产渠道 （选填） 【借款业务类型  = API_LIGHT 必填】
     * @param couponId         优惠券ID （非必填）
     * @param chooseEquityLend 是否可以使用权益借款
     * @return 路由结果
     */
    LendRouteOutBo getLendRoute(String uid, String channel, Integer lendAmount, Integer stage, String busType, String leafNodeChannel, String couponId, Indicator chooseEquityLend);

    LendOrder dealLendResult(LendResultRabbitMqRequest result);

    List<LendOrder> findAllByLendingOrderASC(String uid, String channel);

    /**
     * <strong>刷新借款业务序列号</strong>
     *
     * @param channel API渠道
     * @param uid     还呗用户ID
     * @param isDel   是否删除
     * @return
     */
    String refreshLendBizSerial(String channel, String uid, boolean isDel);

    void lendRouteCheckStage(LendRouteV3Resp lendRouteV3Resp, Integer stage, String channel);

    void lendRouteCheckStageV2(LendRouteOutBo lendRouteOutBo, Integer stage, String channel);

    void saveOrUpdateExtById(LendOrderExt lendOrderExt);

    List<LendOrderExt> queryLendOrderExtsByOrderNos(List<String> orderNos);

    List<LendOrderExt> queryLendOrderExts(String channel, String status, Date startTime, Date endTime, Long startId, Integer limits);

    PageInfo<LendOrder> queryPageListByCuidAndChannel(String cuid, String channel, List<String> statusList, Integer page, Integer pageSize);

    /**
     * 根据用户ID、渠道、状态和序列号查询借款订单的分页列表。
     *
     * @param serials    序列号列表，用于精确查询借款订单。
     * @param cuid       用户ID，用于查询指定用户的借款订单。
     * @param channel    渠道标识，用于查询指定渠道的借款订单。
     * @param statusList 借款订单的状态列表，用于查询指定状态的借款订单。
     * @param page       当前页码，用于分页查询。
     * @param pageSize   每页显示的记录数，用于分页查询。
     * @return 返回借款订单的分页信息。
     */
    PageInfo<LendOrder> queryPageListByCuidAndChannel(List<String> serials, String cuid, String channel, List<String> statusList, Integer page, Integer pageSize);

    /**
     * 根据用户ID、渠道和状态查询借书订单列表。
     *
     * 本方法通过调用lendOrderWrapMapper的queryListByCuidAndChannelAndStatus方法，
     * 来查询指定用户ID、渠道和状态下的借书订单列表。如果状态列表为空，
     * 则会查询所有状态的订单。这种方法的设计允许灵活地根据不同的条件组合来查询订单，
     * 以便提供更个性化的服务或进行特定的订单管理操作。
     *
     * @param cuid 用户ID，用于指定查询哪个用户的借书订单。
     * @param channel 渠道标识，用于指定订单来源的渠道，例如网页、APP等。
     * @param statusList 订单的状态列表，用于筛选特定状态的订单。如果为空，则查询所有状态的订单。
     * @return 返回一个借书订单列表，这些订单符合指定的用户ID、渠道和状态条件。
     */
    List<LendOrder> queryListByCuidAndChannel(String cuid, String channel, List<String> statusList);

    List<LendOrder> queryUnPayOffOrdersByCuidAndChannel(String cuid, String channel);

    List<LendOrder> queryLendSuccessOrdersByCuidAndChannel(String cuid, String channel);

    void handleLendOrderAndExtSubmitFail(String serial, String channel, String message, String innerSerial, String extInfo);

    void lendAuditResultNotify(String serial, String channel);

    /**
     * 根据用户ID、序列号、状态列表和渠道查询借款订单。
     *
     * 此方法旨在通过用户的唯一标识符、一系列序列号、订单状态和渠道信息，
     * 来精确查询用户的借款订单。它允许不传入序列号或状态列表，
     * 在这种情况下，查询将不基于这些参数进行过滤。
     *
     * @param cuid 用户的唯一标识符，用于定位订单的归属。
     * @param serials 序列号列表，用于进一步筛选订单。
     *                如果为空或null，则不基于序列号进行筛选。
     * @param statusList 订单状态列表，用于筛选特定状态的订单。
     *                   如果为空或null，则不基于状态进行筛选。
     * @param channel 渠道标识，用于区分不同来源的订单。
     * @return 返回匹配查询条件的借款订单列表。
     */
    List<LendOrder> queryBySerialsAndStatusAndChannel(String cuid, List<String> serials, List<String> statusList, String channel);

    /**
     * 重建订单
     *
     * @param orderRebuildBO 重建订单对象
     */
    void rebuildOrder(OrderRebuildBO orderRebuildBO);
}
