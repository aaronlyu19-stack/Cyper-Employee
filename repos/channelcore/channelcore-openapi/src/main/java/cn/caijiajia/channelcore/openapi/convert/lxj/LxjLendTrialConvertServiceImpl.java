package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.config.service.handle.NumberFieldHandleService;
import cn.caijiajia.channelcore.config.service.handle.item.NumberFieldHandleVo;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.entity.EquityInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquityLendTrialVO;
import cn.caijiajia.channelcore.entity.entity.LendTrialVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendTrialResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.Indicator;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjResponseCode;
import cn.caijiajia.channelcore.openapi.entity.lxj.LXJSubmitResponse;
import cn.caijiajia.channelcore.openapi.entity.lxj.LxjLoanCalculationResult;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdBenefitInfo;
import cn.caijiajia.channelcore.openapi.entity.nwd.NwdRepayPlanBenefit;
import cn.caijiajia.channelcore.service.common.equity.EquityServiceProxy;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.channelcore.utils.NumberUtil;
import cn.caijiajia.channelcoreapi.domain.equity.EquityInfoBO;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.utils.DateUtil.STANDARD_DATE_TIME_FORMAT;


/**
 * 乐享借借款试算
 *
 * @author wangtaotao
 * @date 2023/5/22
 */
@Service
public class LxjLendTrialConvertServiceImpl implements IConvertService {

    @Autowired
    private NumberFieldHandleService NumberFieldHandleService;

    @Autowired
    private EquityServiceProxy equityServiceProxy;



    @Override
    public String scene() {
        return RouteKey.LEND_TRIAL;
    }

    /**
     * 将请求对象转换为具体的请求格式。
     *
     * @param req 原始请求对象，需要进行转换和填充。
     * @param requestBody 提供额外请求数据的载体，用于提取特定的信息进行处理。
     * @return 转换后的请求对象，准备进行进一步的处理或发送。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        LendTrialRequest lendTrialRequest = (LendTrialRequest) requestBody;
        Indicator isPrivilegeTrial = JSONPath.read(req.toString(), "$.content.isPrivilegeTrial", Indicator.class);
        if (Indicator.isTrue(isPrivilegeTrial)) {
            lendTrialRequest.setChannelSupportEquityLend(Indicator.Y);
        }
        return lendTrialRequest;
    }

    /**
     * 将响应数据转换为DTO（数据传输对象）。
     * 此方法用于处理特定类型的响应转换，其中涉及到将第三方订单号赋值给响应数据的特定字段。
     *
     * @param responseBody 表示服务端返回的响应体，可能包含数据、状态码等信息。
     * @param resp 表示需要转换为DTO的原始响应对象。
     * @param request 表示客户端的请求对象，这里用于提取第三方订单号。
     * @return 返回转换后的响应对象，已根据需求进行了数据的赋值操作。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        LendTrialRequest lendTrialRequest = (LendTrialRequest) request;
        LendTrialResponse lendTrialResponse = (LendTrialResponse) responseBody;
        if (lendTrialResponse.getEquityLendTrialInfo() != null && lendTrialResponse.getEquityLendTrialInfo().getLendTrialInfo() != null
                && lendTrialResponse.getEquityLendTrialInfo().getEquityInfo() != null) {
            EquityLendTrialVO equityLendTrialInfo = lendTrialResponse.getEquityLendTrialInfo();
            EquityInfoVO equityInfo = equityLendTrialInfo.getEquityInfo();
            LendTrialVO lendTrialInfo = equityLendTrialInfo.getLendTrialInfo();
            LxjLoanCalculationResult lxjLoanCalculationResult = new LxjLoanCalculationResult();
            lxjLoanCalculationResult.setResult(1);
            lxjLoanCalculationResult.setLoanTerm(lendTrialInfo.getTotalStage());
            lxjLoanCalculationResult.setLoanAmt(NumberUtil.fen2Yuan(lendTrialInfo.getPrincipal(),2));
            NumberFieldHandleVo numberFieldHandleVo = new NumberFieldHandleVo();
            numberFieldHandleVo.setDividend(lendTrialInfo.getInterestRate());
            numberFieldHandleVo.setDivisor(BigDecimal.valueOf(100));
            numberFieldHandleVo.setReserve(4);
            BigDecimal loanYearRate = NumberFieldHandleService.division(numberFieldHandleVo);
            if (loanYearRate != null) {
                lxjLoanCalculationResult.setLoanYearRate(loanYearRate.toString());
            }
            lxjLoanCalculationResult.setInterestMethod(2);
            lxjLoanCalculationResult.setRepayMethod(2);
            lxjLoanCalculationResult.setTotalAmt(NumberUtil.fen2Yuan(lendTrialInfo.getAmount(),2));
            lxjLoanCalculationResult.setTotalPrinAmt(NumberUtil.fen2Yuan(lendTrialInfo.getPrincipal(),2));
            lxjLoanCalculationResult.setTotalIntAmt(NumberUtil.fen2Yuan(lendTrialInfo.getFee(),2));
            lxjLoanCalculationResult.setTotalFeeAmt(NumberUtil.fen2Yuan(lendTrialInfo.getWarrantyFee(),2));

            lxjLoanCalculationResult.setSupportPrivilege(Indicator.Y.name());

            List<LendTrialVO.RepayPlan> repayPlanList = lendTrialInfo.getRepayPlanList();
            if (CollectionUtils.isNotEmpty(repayPlanList)) {
                List<LxjLoanCalculationResult.LoanRepayPlan> loanRepayPlanList = repayPlanList.stream().map(this::convertPlan).collect(Collectors.toList());
                lxjLoanCalculationResult.setLoanRepayPlanList(loanRepayPlanList);
            }

            lxjLoanCalculationResult.setPrivilegeName(equityInfo.getProductName());
            lxjLoanCalculationResult.setPrivilegeTotalAmt(NumberUtil.fen2Yuan(equityInfo.getAmount(),2));
            lxjLoanCalculationResult.setPrivilegeTerm(1);
            if (CollectionUtils.isNotEmpty(equityInfo.getEquityUrlList())) {
                lxjLoanCalculationResult.setPrivilegeDetailUrl(equityInfo.getEquityUrlList().get(0));
            }

            JSONPath.set(resp, "$.content.bizData",lxjLoanCalculationResult);
        } else {
            EquityInfoBO equityInfo = equityServiceProxy.getEquityInfo(SystemConstant.LXJ_ROUTENAME, lendTrialResponse.getUid(), lendTrialRequest.getAmount());
            if (equityInfo != null && lendTrialRequest.getChannelSupportEquityLend() != Indicator.Y) {
                JSONPath.set(resp, "$.content.bizData.privilegeName",equityInfo.getProductName());
                JSONPath.set(resp, "$.content.bizData.privilegeTotalAmt",NumberUtil.fen2Yuan(equityInfo.getAmount(),2));
                JSONPath.set(resp, "$.content.bizData.privilegeTerm",1);
                if (CollectionUtils.isNotEmpty(equityInfo.getEquityUrlList())) {
                    JSONPath.set(resp, "$.content.bizData.privilegeDetailUrl",equityInfo.getEquityUrlList().get(0));
                }
                JSONPath.set(resp, "$.content.bizData.supportPrivilege","Y");
            } else {
                JSONPath.set(resp, "$.content.bizData.supportPrivilege","N");
            }
        }
        return resp;
    }

    private LxjLoanCalculationResult.LoanRepayPlan convertPlan(LendTrialVO.RepayPlan repayPlan) {
        LxjLoanCalculationResult.LoanRepayPlan loanRepayPlan = new LxjLoanCalculationResult.LoanRepayPlan();
        loanRepayPlan.setPeriodNo(repayPlan.getStageNo());
        Date repaymentDate = new Date(repayPlan.getDueDate());
        String repayDate = DateUtil.convert2Str(repaymentDate, DateUtil.STANDARD_DATE_FORMAT);
        loanRepayPlan.setRepayDate(repayDate);
        loanRepayPlan.setTotalAmt(NumberUtil.fen2Yuan(repayPlan.getAmount(),2));
        loanRepayPlan.setPrinAmt(NumberUtil.fen2Yuan(repayPlan.getPrincipal(),2));
        loanRepayPlan.setIntAmt(NumberUtil.fen2Yuan(repayPlan.getFee(),2));
        loanRepayPlan.setFeeAmt(NumberUtil.fen2Yuan(repayPlan.getWarrantyFee(),2));
        return loanRepayPlan;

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
