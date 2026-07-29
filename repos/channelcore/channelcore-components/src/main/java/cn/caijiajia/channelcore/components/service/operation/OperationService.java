package cn.caijiajia.channelcore.components.service.operation;

import cn.caijiajia.channelcore.components.service.lend.LendDbService;
import cn.caijiajia.channelcore.components.service.user.UserDbService;
import cn.caijiajia.channelcore.constants.enums.Indicator;
import cn.caijiajia.channelcore.repository.entity.LendOrder;
import cn.caijiajia.channelcore.repository.entity.UserInfo;
import cn.caijiajia.channelcore.req.UserMappingQueryRequest;
import cn.caijiajia.channelcore.resp.OrderMappingInfo;
import cn.caijiajia.channelcore.resp.UserMappingQueryResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 运营相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/7/19
 */
@Service
public class OperationService {

    @Autowired
    private UserDbService userDbService;
    @Autowired
    private LendDbService lendDbService;

    /**
     * 查询用户映射关系
     *
     * @param request 查询参数
     * @return 用户映射关系
     */
    public UserMappingQueryResponse queryUserMapping(UserMappingQueryRequest request) {
        // 查询用户映射关系
        final UserInfo userInfo = userDbService.queryUserInfo(request.getChannel(), request.getCuid(), request.getUid());
        if (userInfo == null) {
            return null;
        }
        UserMappingQueryResponse response = new UserMappingQueryResponse();
        response.setCuid(userInfo.getCuid());
        response.setUid(userInfo.getUid());
        // 查询订单映射关系
        if (Indicator.Y.name().equals(request.getQueryOrderMapping())) {
            final List<LendOrder> lendOrderList = lendDbService.findAllByUid(request.getChannel(), userInfo.getUid());
            if (CollectionUtils.isNotEmpty(lendOrderList)) {
                final List<OrderMappingInfo> orderMappingInfoList = lendOrderList.stream().map(it -> {
                    OrderMappingInfo orderMappingInfo = new OrderMappingInfo();
                    orderMappingInfo.setOrderNo(it.getOrderNo());
                    orderMappingInfo.setChannelOrderNo(it.getChannelOrderNo());
                    return orderMappingInfo;
                }).collect(Collectors.toList());
                response.setOrderMappingInfoList(orderMappingInfoList);
            }
        }
        return response;
    }
}
