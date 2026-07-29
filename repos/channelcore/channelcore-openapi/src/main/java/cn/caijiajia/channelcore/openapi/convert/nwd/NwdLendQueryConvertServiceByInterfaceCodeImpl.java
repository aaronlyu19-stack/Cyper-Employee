package cn.caijiajia.channelcore.openapi.convert.nwd;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertByInterfaceCodeService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.*;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBenefitOrderInfo;
import cn.caijiajia.channelcore.openapi.entity.nwd.RepayPlanBenefit;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;


/**
 * 用户进件结果查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class NwdLendQueryConvertServiceByInterfaceCodeImpl implements IConvertByInterfaceCodeService {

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
        if (response != null && response.getEquityOrderInfo() != null) {
            NwdBenefitOrderInfo nwdBenefitOrderInfo = convertNwdBenefitOrderInfo(response.getEquityOrderInfo(), response.getApplyNo(), response.getThirdOrderNo());
            JSONPath.set(resp, "$.payload", nwdBenefitOrderInfo);
        }
        //授信利率
        return resp;
    }

    /**
     * 转换NWD的权益订单信息
     *
     * @param equityOrderInfo 权益订单信息
     * @param applyNo         授信申请号
     * @param thirdOrderNo    三方订单号
     * @return NWD的权益订单信息
     */
    public NwdBenefitOrderInfo convertNwdBenefitOrderInfo(EquityOrderInfoVO equityOrderInfo, String applyNo, String thirdOrderNo) {
        if (equityOrderInfo == null) {
            return null;
        }
        NwdBenefitOrderInfo nwdBenefitOrderInfo = new NwdBenefitOrderInfo();
        nwdBenefitOrderInfo.setOrderId(applyNo);
        nwdBenefitOrderInfo.setLoanId(thirdOrderNo);
        EquityInfoVO equityInfo = equityOrderInfo.getEquityInfo();
        EquityOrderRefundVO refundInfo = equityOrderInfo.getRefundInfo();
        EquityOrderPayVO payInfo = equityOrderInfo.getPayInfo();
        if (equityInfo != null) {
            nwdBenefitOrderInfo.setBenefitOrderId(equityOrderInfo.getChannelEquityOrderNo());
            String benefitName = Optional.ofNullable(equityInfo.getProductName()).map(productName -> productName.length() > 4 ? productName.substring(0, 4) : productName).orElse(null);
            nwdBenefitOrderInfo.setBenefitName(benefitName);
            String benefitOpenStatus = convertBenefitOpenStatus(equityOrderInfo.getEquityStatus(), equityOrderInfo.getChangeType());
            nwdBenefitOrderInfo.setBenefitOpenStatus(benefitOpenStatus);
            Integer orderState = convertOrderState(benefitOpenStatus, equityOrderInfo.getChangeType(), equityOrderInfo.getEquityStatus());
            nwdBenefitOrderInfo.setOrderState(orderState);
            nwdBenefitOrderInfo.setBenefitAmount(Math.toIntExact(equityInfo.getAmount()));
            if (equityOrderInfo.getOpenAt() != null) {
                String openAt = DateUtil.convert2Str(equityOrderInfo.getOpenAt(), STANDARD_DATE_TIME_FORMAT);
                nwdBenefitOrderInfo.setOpenTime(openAt);
            }

            if (equityOrderInfo.getExpireDate() != null) {
                String exprireAt = DateUtil.convert2Str(equityOrderInfo.getExpireDate(), STANDARD_DATE_TIME_FORMAT);
                nwdBenefitOrderInfo.setExpireTime(exprireAt);
            }

            nwdBenefitOrderInfo.setBenefitProviderName(equityInfo.getEquityProvider());
            nwdBenefitOrderInfo.setBenefitProviderPhone(equityInfo.getEquityProviderContact());
            nwdBenefitOrderInfo.setBenefitServiceTime("9:00-18:00");
            nwdBenefitOrderInfo.setOrderPeriods(1);

            List<RepayPlanBenefit> repayPlanBenefitList = getRepayPlanBenefit(equityOrderInfo, refundInfo, payInfo);
            nwdBenefitOrderInfo.setOrderRepayPlan(repayPlanBenefitList);

            if (equityOrderInfo.getRefundInfo() != null) {
                if (refundInfo.getRefundAt() != null) {
                    String refundAt = DateUtil.convert2Str(refundInfo.getRefundAt(), STANDARD_DATE_TIME_FORMAT);
                    nwdBenefitOrderInfo.setRefundTime(refundAt);
                }
                nwdBenefitOrderInfo.setRefundAmount(Math.toIntExact(refundInfo.getAmount()));
            }
        }
        return nwdBenefitOrderInfo;
    }

    private Integer convertOrderState(String equityStatus, String changeType, String status) {
        if (StringUtils.equals(status, "CLOSED")) {
            if (StringUtils.equals(changeType, "CLOSED")) {
                return 0;
            }
            return 1;
        }
        switch (equityStatus) {
            case "1":
            case "3":
            case "4":
            case "7":
                return 0;
            case "5":
            case "6":
            case "8":
                return 2;
            default:
                    return null;
            
        }
    }

    private List<RepayPlanBenefit> getRepayPlanBenefit(EquityOrderInfoVO equityOrderInfo, EquityOrderRefundVO refundInfo, EquityOrderPayVO payInfo) {
        EquityInfoVO equityInfo = equityOrderInfo.getEquityInfo();
        if (equityInfo != null) {
            RepayPlanBenefit repayPlanBenefit = new RepayPlanBenefit();
            repayPlanBenefit.setState(0);
            Integer amount = equityInfo.getAmount();
            repayPlanBenefit.setIndex(1);
            repayPlanBenefit.setTotalAmount(amount);
            repayPlanBenefit.setRemainAmount(0);
            if (equityOrderInfo.getRefundInfo() != null) {
                if (refundInfo.getRefundAt() != null) {
                    String s = DateUtil.convert2Str(refundInfo.getRefundAt(), STANDARD_DATE_TIME_FORMAT);
                    repayPlanBenefit.setRefundDate(s);
                }
                repayPlanBenefit.setRefundAmount(Math.toIntExact(refundInfo.getAmount()));
            }
            if (equityOrderInfo.getLoanDate() != null) {
                String autoPayTime = DateUtil.convert2Str(equityOrderInfo.getLoanDate(), STANDARD_DATE_TIME_FORMAT);
                repayPlanBenefit.setAutoPayTime(autoPayTime);
                // 放款时间 放款成功后+7自然日的9:00
                Date loanDate = DateUtil.plusDay(equityOrderInfo.getLoanDate(), 31);
                loanDate = DateUtil.setTime(loanDate, 9, 0, 0);
                String loanDateStr = DateUtil.convert2Str(loanDate, STANDARD_DATE_TIME_FORMAT);
                repayPlanBenefit.setPlanRepayTime(loanDateStr);
            }
            if (payInfo != null) {
                if (payInfo.getPayAt() != null) {
                    String payAtStr = DateUtil.convert2Str(payInfo.getPayAt(), STANDARD_DATE_TIME_FORMAT);
                    repayPlanBenefit.setRepayTime(payAtStr);
                }
                repayPlanBenefit.setRepayAmount(Math.toIntExact(payInfo.getAmount()));
                repayPlanBenefit.setRemainAmount(0);
                if (payInfo.getAmount() > 0) {
                    repayPlanBenefit.setState(1);
                }
            }
            List<RepayPlanBenefit> repayPlanBenefitList = new ArrayList<>();
            repayPlanBenefitList.add(repayPlanBenefit);
            return repayPlanBenefitList;
        }

        return null;
    }

    private String convertBenefitOpenStatus(String equityStatus, String changeType) {
        if (StringUtils.isBlank(equityStatus)) {
            return "9";
        }
        if (StringUtils.equals(equityStatus, "CLOSED")) {
            if (StringUtils.equals(changeType, "CLOSED")) {
                return "8";
            }
            return "2";
        }
        switch (equityStatus) {
            case "INIT":
                return "1";
            case "OPEN":
                return "5";
            case "REFUNDING":
                return "5";
            case "REFUND":
                return "6";
            case "CLOSED":
                return "8";
            case "EXPIRED":
                return "8";
            case "CANCEL":
                return "8";
            default:
                return "1";
        }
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
        return SystemConstant.NWD_ROUTENAME;
    }
}
