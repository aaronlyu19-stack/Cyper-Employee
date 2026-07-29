package cn.caijiajia.channelcore.difference.defaults.handle.coupon;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.webvo.defaults.coupon.QueryCouponRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.coupon.QueryCouponResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.coupon.CouponDelegator;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.localized.UserApplyLocalService;
import cn.caijiajia.coupon.commonv2.domain.vo.CouponVo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 查询用户优惠券列表
 *
 * @author wangtaotao
 */
@RestFulHandler(name = "queryCoupon", describe = "【接口】查询用户优惠券列表")
public class QueryCouponHandlerService extends AbsRestFulHandlerService<QueryCouponRequest, QueryCouponResponse> {

    @Resource
    private UserApplyLocalService userApplyLocalService;
    @Autowired
    private CouponDelegator couponDelegator;

    @Override
    public void verifyParameter(QueryCouponRequest request) throws BizException {
    }

    @Override
    public QueryCouponResponse handle(QueryCouponRequest request) throws ServiceException {
        String cuid = request.getUserId();
        String channel = HttpReqContextLocal.getChannel();
        UserApply ua = userApplyLocalService.getUserApplyPassByCuid(cuid, channel);
        if (null == ua) {
            logger.warn("授信查询uid:{}  不存在..", cuid);
            throw new ServiceException(ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode(), ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getMsg());
        }
        QueryCouponResponse queryCreditResponse = new QueryCouponResponse();
        final List<CouponVo> couponVos = couponDelegator.queryCouponVO(ua.getUid());
        if (CollectionUtils.isNotEmpty(couponVos)) {
            queryCreditResponse.setCouponInfos(couponVos.stream().map(this::convertCouponInfo).collect(Collectors.toList()));
        }
        return queryCreditResponse;
    }

    /**
     * 优惠券对象映射
     *
     * @param couponVo
     * @return
     */
    private QueryCouponResponse.CouponInfo convertCouponInfo(CouponVo couponVo) {
        QueryCouponResponse.CouponInfo couponInfo = new QueryCouponResponse.CouponInfo();
        couponInfo.setCouponId(couponVo.getCouponId());
        couponInfo.setTemplateCode(couponVo.getTemplateCode());
        couponInfo.setType(couponVo.getType());
        couponInfo.setCreatedAt(couponVo.getCreatedAt());
        couponInfo.setEffectiveFrom(couponVo.getEffectiveFrom());
        couponInfo.setEffectiveTo(couponVo.getEffectiveTo());
        couponInfo.setStatus(couponVo.getStatus());
        couponInfo.setUsedAt(couponVo.getUsedAt());
        couponInfo.setOrderId(couponVo.getOrderId());
        return couponInfo;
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
