package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertByInterfaceCodeService;
import cn.caijiajia.channelcore.config.vo.ConfigRespVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderPayVO;
import cn.caijiajia.channelcore.entity.entity.EquityOrderRefundVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryResponse;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.entity.lxj.PrivilegeOrder;
import cn.caijiajia.channelcore.openapi.entity.lxj.PrivilegeRepayPlan;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.sunline.common.StringUtils;
import com.alibaba.fastjson.JSONPath;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;


/**
 * 权益订单查询
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class LxjLendQueryConvertServiceByInterfaceCodeImpl implements IConvertByInterfaceCodeService {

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
            PrivilegeOrder privilegeOrder = convertBenefitOrderInfo(response.getEquityOrderInfo(), response.getApplyNo(), response.getThirdOrderNo());
            JSONPath.set(resp, "$.content.bizData", privilegeOrder);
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
    public PrivilegeOrder convertBenefitOrderInfo(EquityOrderInfoVO equityOrderInfo, String applyNo, String thirdOrderNo) {
        if (equityOrderInfo == null) {
            return null;
        }
        PrivilegeOrder lxjBenefitOrderInfo = new PrivilegeOrder();
        lxjBenefitOrderInfo.setFundPrivilegeOrderNo(equityOrderInfo.getChannelEquityOrderNo());
        lxjBenefitOrderInfo.setFundDrawNo(thirdOrderNo);
        lxjBenefitOrderInfo.setDrawReqNo(thirdOrderNo);
        EquityInfoVO equityInfo = equityOrderInfo.getEquityInfo();
        EquityOrderRefundVO refundInfo = equityOrderInfo.getRefundInfo();
        EquityOrderPayVO payInfo = equityOrderInfo.getPayInfo();
        String benefitOpenStatus = convertBenefitOpenStatus(equityOrderInfo.getEquityStatus(), equityOrderInfo.getChangeType());
        lxjBenefitOrderInfo.setPrivilegeStatus(benefitOpenStatus);
        if (equityInfo != null) {
            lxjBenefitOrderInfo.setPrivilegeName(equityInfo.getProductName());
            lxjBenefitOrderInfo.setPrivilegeAmt(NumberUtil.fen2Yuan(equityInfo.getAmount(),2));
            lxjBenefitOrderInfo.setPrivilegeTerm(1);
            if (equityOrderInfo.getLoanDate() != null) {
                String loanDateStr = DateUtil.convert2Str(equityOrderInfo.getLoanDate(), STANDARD_DATE_TIME_FORMAT);
                lxjBenefitOrderInfo.setPrivilegePurchaseTime(loanDateStr);
            }

            if (equityOrderInfo.getOpenAt() != null) {
                String openAt = DateUtil.convert2Str(equityOrderInfo.getOpenAt(), STANDARD_DATE_TIME_FORMAT);
                lxjBenefitOrderInfo.setPrivilegeActivateTime(openAt);
                String loanDateStr = DateUtil.convert2Str(equityOrderInfo.getOpenAt(), STANDARD_DATE_TIME_FORMAT);
                lxjBenefitOrderInfo.setPrivilegeSettleTime(loanDateStr);
            }
            if (payInfo != null) {
                lxjBenefitOrderInfo.setPaidAmount(NumberUtil.fen2Yuan(Math.toIntExact(payInfo.getAmount()),2));
            }

            if (refundInfo != null && refundInfo.getRefundAt() != null) {
                String refundAt = DateUtil.convert2Str(refundInfo.getRefundAt(), STANDARD_DATE_TIME_FORMAT);
                lxjBenefitOrderInfo.setPrivilegeCancelTime(refundAt);
                lxjBenefitOrderInfo.setRefundAmount(NumberUtil.fen2Yuan(Math.toIntExact(refundInfo.getAmount()),2));
            }
            if (equityOrderInfo.getExpireDate() != null) {
                String exprireAt = DateUtil.convert2Str(equityOrderInfo.getExpireDate(), STANDARD_DATE_TIME_FORMAT);
                lxjBenefitOrderInfo.setPrivilegeExpireTime(exprireAt);
            }

            List<PrivilegeRepayPlan> repayPlanBenefitList = getRepayPlanBenefit(equityOrderInfo, refundInfo, payInfo);
            lxjBenefitOrderInfo.setPrivilegeRepayPlanList(repayPlanBenefitList);

        }
        return lxjBenefitOrderInfo;
    }


    private List<PrivilegeRepayPlan> getRepayPlanBenefit(EquityOrderInfoVO equityOrderInfo, EquityOrderRefundVO refundInfo, EquityOrderPayVO payInfo) {
        EquityInfoVO equityInfo = equityOrderInfo.getEquityInfo();
        if (equityInfo != null) {
            PrivilegeRepayPlan repayPlanBenefit = new PrivilegeRepayPlan();
            repayPlanBenefit.setPeriodNo(1);
            repayPlanBenefit.setDeserveTotalAmt(NumberUtil.fen2Yuan(equityInfo.getAmount(),2));
            if (equityOrderInfo.getLoanDate() != null) {
                String loanDateStr = DateUtil.convert2Str(equityOrderInfo.getLoanDate(), STANDARD_DATE_TIME_FORMAT);
                repayPlanBenefit.setDateDue(loanDateStr);
            }
            int actTotalAmt = Optional.ofNullable(payInfo).map(EquityOrderPayVO::getAmount).orElse(0L).intValue();
            repayPlanBenefit.setActTotalAmt(NumberUtil.fen2Yuan(actTotalAmt,2));
            if (actTotalAmt == 0) {
                repayPlanBenefit.setStatus("01");
            } else {
                repayPlanBenefit.setStatus("03");
            }
            if (equityOrderInfo.getOpenAt() != null) {
                String openAt = DateUtil.convert2Str(equityOrderInfo.getOpenAt(), STANDARD_DATE_TIME_FORMAT);
                repayPlanBenefit.setSettleTime(openAt);
            }
            List<PrivilegeRepayPlan> repayPlanBenefitList = new ArrayList<>();
            repayPlanBenefitList.add(repayPlanBenefit);
            return repayPlanBenefitList;
        }

        return null;
    }

    private String convertBenefitOpenStatus(String equityStatus, String changeType) {
        switch (equityStatus) {
            case "INIT":
                return "01";
            case "OPEN":
                return "03";
            case "REFUND":
                return "04";
            case "CLOSED":
            case "EXPIRED":
                return "05";
            default:
                return "01";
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
        return SystemConstant.LXJ_ROUTENAME;
    }
}
