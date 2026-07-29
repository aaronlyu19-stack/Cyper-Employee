package cn.caijiajia.channelcore.difference.vivo.conver.coupon;

import cn.caijiajia.channelcore.difference.vivo.conver.VivoGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.VivoResponseBody;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.coupon.VivoCouponQueryRequest;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.coupon.VivoCouponQueryResponse;
import cn.caijiajia.channelcore.difference.vivo.entity.webvo.coupon.VivoCouponQueryResponse.VivoCouponInfo;
import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.coupon.QueryCouponRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.coupon.QueryCouponResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.coupon.QueryCouponResponse.CouponInfo;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.coupon.commonv2.constants.CouponStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.difference.vivo.constants.VivoSystemConstant.RouteName_Code;

/**
 * vivo查询用户优惠券
 *
 * @author wangtaotao
 */
@HttpHandlerConvertor(routeName = RouteName_Code, routeKey = "queryCoupon")
public class VivoQueryCouponConvert extends VivoGroovyHttpConvertor {

    /**
     * 只返回未使用但在有效期内的或已使用的券
     */
    private static final List<CouponStatus> FILTER_COUPON_STATUS = Lists.newArrayList(CouponStatus.NEW,CouponStatus.ACTIVATED,CouponStatus.LOCKED,CouponStatus.USED);

    @Override
    public Request convertorToRequest(Object obj) {
        VivoCouponQueryRequest vivoAccessRequest = JSONObject.parseObject(obj.toString(), VivoCouponQueryRequest.class);
        ValidateUtil.validate(vivoAccessRequest);

        QueryCouponRequest qcr = new QueryCouponRequest();
        qcr.setUserId(vivoAccessRequest.getOpenId());
        return qcr;
    }

    @Override
    public Response convertToDto(Object obj) {
        QueryCouponResponse queryCouponResponse = (QueryCouponResponse) obj;
        VivoResponseBody response = VivoResponseBody.builder().build();
        VivoCouponQueryResponse data = new VivoCouponQueryResponse();
        response.setData(data);
        List<CouponInfo> couponInfos = queryCouponResponse.getCouponInfos();
        if (CollectionUtils.isNotEmpty(couponInfos)) {
            List<VivoCouponInfo> vivoCouponInfos = couponInfos.stream()
                    .filter(couponInfo -> FILTER_COUPON_STATUS.contains(couponInfo.getStatus()))
                    .map(this::convertCouponInfo).collect(Collectors.toList());
            data.setCoupons(vivoCouponInfos);
        }
        return response;
    }

    /**
     * vivo优惠券信息映射
     *
     * @param couponInfo
     * @return
     */
    private VivoCouponInfo convertCouponInfo(CouponInfo couponInfo) {
        VivoCouponInfo vivoCouponInfo = new VivoCouponInfo();
        vivoCouponInfo.setCouponNo(couponInfo.getCouponId());
        vivoCouponInfo.setCouponTemplateId(couponInfo.getTemplateCode());
        vivoCouponInfo.setGrantTime(DateUtil.convert2Str(couponInfo.getCreatedAt(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        vivoCouponInfo.setStartTime(DateUtil.convert2Str(couponInfo.getEffectiveFrom(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        vivoCouponInfo.setEndTime(DateUtil.convert2Str(couponInfo.getEffectiveTo(), DateUtil.SIMPLE_DATE_TIME_FORMAT));
        vivoCouponInfo.setStatus(this.convertCouponStatus(couponInfo.getStatus()));
        return vivoCouponInfo;
    }

    /**
     * vivo优惠券状态映射
     * 1: 未使用
     * 2: 锁定中（借款申请在途，失败释放）
     * 3: 已使用（借款申请成功，与借据绑定）
     * 4: 核销中（开始第一次核销时变更）
     * 5: 已核销
     * 6: 已过期
     */
    private Integer convertCouponStatus(CouponStatus status) {
        switch (status) {
            case NEW:
            case ACTIVATED:
                return 1;
            case USED:
                return 3;
            case LOCKED:
                return 2;
            case EXPIRED:
                return 6;
            default:
                return null;
        }
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("VIVO券查询异常", throwable);
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            if (ChannelBusinessErrorEnum.CREDIT_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.NO_ORDER_NO);
            } else if (ChannelBusinessErrorEnum.USER_NOT_EXIST.getCode().equals(se.getErrorCode())) {
                return VivoResponseBody.failure(RespVivoSysCode.USER_NOT_EXIST);
            } else {
                return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
            }
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), se.getErrorMessage());
        } else {
            return VivoResponseBody.failure(RespVivoSysCode.BIZ_ERROR.getCode(), throwable.toString());
        }
    }

}
