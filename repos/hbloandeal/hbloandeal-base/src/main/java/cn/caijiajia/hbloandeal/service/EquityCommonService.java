package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.feignclient.LendViewFeignClient;
import cn.caijiajia.vipship.common.constant.VipProductClassEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Objects;

/**
 * 权益处理通用service
 *
 * @author: 黄昊
 * @date: 2025/7/16 8:28 PM
 */
@Service
public class EquityCommonService {

    @Resource
    private LendViewFeignClient lendViewFeignClient;

    public static final String EQUITY_HOLD = "equityHold";

    /**
     * 获取用户hold单订单信息
     *
     * @return hold单订单信息
     */
    public OrderInfoBo getOrderInfo() {
        QueryOrderInfoReq req = QueryOrderInfoReq.builder()
                .uid(ParameterThreadLocal.getUid())
                .lendStatues(Collections.singletonList(EQUITY_HOLD))
                .queryExposeEquity(true)
                .build();
        QueryOrderInfoResp resp = lendViewFeignClient.orderInfoQuery(req);
        if (Objects.isNull(resp) || CollectionUtils.isEmpty(resp.getOrderInfoBos())) {
            return null;
        }
        return resp.getOrderInfoBos().get(0);
    }

    /**
     * 是否权益产品
     * @param vipProductClass   vip产品类型
     * @return  true:是权益产品 | false：非权益产品
     */
    public static boolean isEquityProduct(String vipProductClass) {
        return VipProductClassEnum.FEE_PACKAGE.name().equals(vipProductClass);
    }

}
