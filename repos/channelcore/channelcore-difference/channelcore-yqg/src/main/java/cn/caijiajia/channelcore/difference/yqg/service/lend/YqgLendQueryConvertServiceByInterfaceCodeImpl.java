package cn.caijiajia.channelcore.difference.yqg.service.lend;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertByInterfaceCodeService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.difference.yqg.entity.Lend.YqgRightInfoResponse;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import cn.sunline.common.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


/**
 * 权益订单查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class YqgLendQueryConvertServiceByInterfaceCodeImpl implements IConvertByInterfaceCodeService {
    @Autowired
    private EquityServiceProxy equityServiceProxy;
    @Override
    public String scene() {
        return RouteKey.LEND_QUERY_V2;
    }

    @Override
    public String interfaceCode() {
        return "queryEquityOrder";
    }

    /**
     * 将给定的对象转换为请求对象。
     * 此方法重写了父类方法，以实现特定的转换逻辑。
     *
     * @param req         入参对象，该方法中未使用，保留以符合接口约定。
     * @param requestBody 一个包含请求数据的对象，将被直接转换为请求。
     * @return 返回RestFulRequestBody对象，即转换后的请求对象。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    /**
     * 将业务对象转换为DTO（数据传输对象）的工具方法。
     * 主要用于将信用限制的响应数据格式化为前端需要的格式。
     *
     * @param responseBody 原始的响应体对象，类型为DefaultResponseBody。
     * @param resp         响应数据，待格式化的对象。
     * @param request      请求对象，用于获取用户信息。
     * @return 格式化后的响应数据。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendQueryResponse response = (LendQueryResponse) responseBody;
        YqgRightInfoResponse privilegeOrder;
        if (response != null && response.getEquityOrderInfo() != null) {
            privilegeOrder = convertBenefitOrderInfo(response.getEquityOrderInfo(), response.getApplyNo(), response.getThirdOrderNo(), response.getAmount(), response.getUid());
            return privilegeOrder;
        } else {
            privilegeOrder = new YqgRightInfoResponse();
            privilegeOrder.setStatus(8);
        }
        //授信利率
        return privilegeOrder;
    }

    /**
     * 转换NWD的权益订单信息
     *
     * @param equityOrderInfo 权益订单信息
     * @param applyNo         授信申请号
     * @param thirdOrderNo    三方订单号
     * @param amount
     * @param uid
     * @return NWD的权益订单信息
     */
    public YqgRightInfoResponse convertBenefitOrderInfo(EquityOrderInfoVO equityOrderInfo, String applyNo, String thirdOrderNo, Integer amount, String uid) {
        if (equityOrderInfo == null) {
            return null;
        }
        EquityInfoVO equityInfo = equityOrderInfo.getEquityInfo();
        EquityOrderRefundVO refundInfo = equityOrderInfo.getRefundInfo();
        EquityOrderPayVO payInfo = equityOrderInfo.getPayInfo();
        YqgRightInfoResponse yqgRightInfoResponse = new YqgRightInfoResponse();
        yqgRightInfoResponse.setOrderNo(thirdOrderNo);
        yqgRightInfoResponse.setRightNo(equityOrderInfo.getChannelEquityOrderNo());
        int benefitOpenStatus = convertBenefitOpenStatus(equityOrderInfo.getEquityStatus(), equityOrderInfo.getChangeType());
        yqgRightInfoResponse.setStatus(benefitOpenStatus);
        if (equityInfo != null) {
            yqgRightInfoResponse.setAmount(equityInfo.getAmount());
            yqgRightInfoResponse.setName(equityInfo.getProductName());
        } else {
            EquityInfoBO curEquityInfo = equityServiceProxy.getEquityInfo(SystemConstant.YQG_ROUTENAME, uid, amount);
            if (curEquityInfo != null) {
                yqgRightInfoResponse.setAmount(curEquityInfo.getAmount());
            }
        }
        yqgRightInfoResponse.setTerm(1);
        if (equityOrderInfo.getExpireDate() != null) {
            yqgRightInfoResponse.setExpireTime(equityOrderInfo.getExpireDate().getTime());
        }
        if (equityOrderInfo.getOpenAt() != null) {
            yqgRightInfoResponse.setStartTime(equityOrderInfo.getOpenAt().getTime());
        }
        List<YqgRightInfoResponse.Term> repayPlanBenefitList = getRepayPlanBenefit(equityOrderInfo, refundInfo, payInfo, benefitOpenStatus);
        yqgRightInfoResponse.setTerms(repayPlanBenefitList);
        yqgRightInfoResponse.setUrl(equityOrderInfo.getEquityUserUrl());


        return yqgRightInfoResponse;
    }


    private List<YqgRightInfoResponse.Term> getRepayPlanBenefit(EquityOrderInfoVO equityOrderInfo, EquityOrderRefundVO refundInfo, EquityOrderPayVO payInfo, int benefitStatus) {
        if (isBenefitOpenFailed(benefitStatus)){
            return null;
        }
        EquityInfoVO equityInfo = equityOrderInfo.getEquityInfo();
        if (equityInfo != null) {
            YqgRightInfoResponse.Term repayPlanBenefit = new YqgRightInfoResponse.Term();
            repayPlanBenefit.setTerm(1);
            int benefitOpenStatus = convertTermStatus(equityOrderInfo.getEquityStatus(), equityOrderInfo.getChangeType());
            repayPlanBenefit.setTermStatus(benefitOpenStatus);
            repayPlanBenefit.setAmount(equityInfo.getAmount());
            if (equityOrderInfo.getRefundInfo() != null) {
                if (refundInfo.getRefundAt() != null) {
                    repayPlanBenefit.setRefundTime(refundInfo.getRefundAt().getTime());
                }
                repayPlanBenefit.setRefundAmount(Math.toIntExact(refundInfo.getAmount()));
            }
            if (payInfo != null) {
                if (payInfo.getPayAt() != null) {
                    repayPlanBenefit.setPaymentTime(payInfo.getPayAt().getTime());
                }
                repayPlanBenefit.setPaidAmount(Math.toIntExact(payInfo.getAmount()));
            }
            if (equityOrderInfo.getLoanDate() != null) {
                repayPlanBenefit.setCanPayTime(equityOrderInfo.getLoanDate().getTime());
                repayPlanBenefit.setBillingTime(equityOrderInfo.getLoanDate().getTime());
            }

            List<YqgRightInfoResponse.Term> repayPlanBenefitList = new ArrayList<>();
            repayPlanBenefitList.add(repayPlanBenefit);
            return repayPlanBenefitList;
        }

        return null;
    }

    private int convertBenefitOpenStatus(String equityStatus, String changeType) {
        if (StringUtils.isBlank(equityStatus)) {
            return 8;
        }
        if (StringUtils.equals(equityStatus, "CLOSED")) {
            if (StringUtils.equals(changeType, "CLOSED")) {
                return 5;
            }
            return 5;
        }
        switch (equityStatus) {
            case "INIT":
                return 4;
            case "OPEN":
                return 2;
            case "REFUNDING":
                return 2;
            case "REFUND":
                return 7;
            case "EXPIRED":
                return 3;
            default:
                return 4;
        }
    }

    private int convertTermStatus(String equityStatus, String changeType) {
        if (StringUtils.equals(equityStatus, "CLOSED")) {
            if (StringUtils.equals(changeType, "CLOSED")) {
                return 5;
            }
            return 5;
        }
        switch (equityStatus) {
            case "INIT":
                return 1;
            case "OPEN":
                return 2;
            case "REFUNDING":
                return 2;
            case "REFUND":
                return 4;
            case "EXPIRED":
                return 5;
            default:
                return 1;
        }
    }

    /**
     * 判断权益订单是否开通失败
     *
     * @param benefitOpenStatus 权益订单状态
     * @return 是否失败
     */
    public boolean isBenefitOpenFailed(int benefitOpenStatus) {
        return benefitOpenStatus == 5;
    }



    /**
     * 根据配置响应对象和请求对象，转换为DTO V2版本的对象。
     * 主要用于处理信用额度响应的转换，包括计算和设置各种费用率、待还金额等相关信息。
     *
     * @param configRespVo 配置响应对象，包含信用额度响应信息。
     * @param resp         原始响应对象，需要根据配置响应信息进行转换和填充。
     * @param request      请求对象，用于辅助响应转换（本方法中未直接使用，但保留以备后续扩展）。
     * @return 转换后的DTO对象。
     */
    @Override
    public Object convertToDtoV2(ConfigRespVo configRespVo, Object resp, Request request) {
        return resp;
    }

    /**
     * 获取渠道名称
     *
     * @return String 返回渠道名称
     */
    @Override
    public String channel() {
        return SystemConstant.YQG_ROUTENAME;
    }
}
