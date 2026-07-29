package cn.caijiajia.channelcore.openapi.convert.dxm.repay;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmRepayFailCode;
import cn.caijiajia.channelcore.openapi.constant.dxm.DxmResCode;
import cn.caijiajia.channelcore.openapi.convert.dxm.DxmBaseConvertService;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.repayengine.common.vo.StagePlanVo;
import com.alibaba.fastjson.JSON;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class DxmRepayQueryConvertServiceImpl extends DxmBaseConvertService implements IConvertService {

    @Autowired
    private DxmRepayService dxmRepayService;

    @Override
    public String scene() {
        return RouteKey.REPAY_QUERY;
    }

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        return requestBody;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepayQueryResponse repayQueryResponse = (RepayQueryResponse) responseBody;

        final Optional<RepayOrder> repayOrderOptional = Optional.ofNullable(HttpReqContextLocal.get().getArguments().get("serviceDataRepayOrder")).map(o -> (RepayOrder) o);
        final Optional<LendOrder> lendOrderOptional = Optional.ofNullable(HttpReqContextLocal.get().getArguments().get("serviceDataLendOrder")).map(o -> (LendOrder) o);

        Long realRepaymentAmount = 0L;
        Optional<RepaySubmitRequest> submitRequestOptional = repayOrderOptional.map(RepayOrder::getExtInfo).map(extInfo -> JSON.parseObject(extInfo, RepaySubmitRequest.class));
        if(submitRequestOptional.isPresent()){
            RepaySubmitRequest repaySubmitRequest = submitRequestOptional.get();
            realRepaymentAmount = Objects.nonNull(repaySubmitRequest.getRealRepaymentAmount()) ? repaySubmitRequest.getRealRepaymentAmount() : 0L ;
        }
        DxmRepayQueryResponse dxmRepayQueryResponse = DxmRepayQueryResponse.builder()
                .instLoanId(lendOrderOptional.map(LendOrder::getSerial).orElse(null))
                .customerId(repayOrderOptional.map(RepayOrder::getCuid).map(Long::valueOf).orElse(null))
                .repayOrderId(repayQueryResponse.getRepaymentId())
                .instRepayOrderId(repayQueryResponse.getRepaymentId())
                .repaymentWay(1)
                .status(dxmRepayService.convertRepayStatus(repayQueryResponse.getStatus(),realRepaymentAmount, repayQueryResponse.getRepayApplyResultResp()))
                .build();
        if (2 == dxmRepayQueryResponse.getStatus()) {
            dxmRepayQueryResponse.setReasonCode(DxmRepayFailCode.P0007.getCode());
            dxmRepayQueryResponse.setReasonMsg("还款失败");
        }
        Long repayPrincipal = 0L;
        Long repayAmount = 0L;
        // 增加部分还款成功场景映射
        if (1 == dxmRepayQueryResponse.getStatus() || 4 == dxmRepayQueryResponse.getStatus()) {
            dxmRepayQueryResponse.setRepaymentRealTime(0 < repayQueryResponse.getResultTime() ? DateUtil.convert2Str(new Date(repayQueryResponse.getResultTime()), DateUtil.STANDARD_DATE_TIME_FORMAT) : null);
            dxmRepayQueryResponse.setRepayDate(0 < repayQueryResponse.getCreateTime() ? DateUtil.convert2Str(new Date(repayQueryResponse.getCreateTime()), DateUtil.STANDARD_DATE_FORMAT) : null);
            // 还款金额从还款结果中获取
            if (repayQueryResponse.getRepayApplyResultResp() != null) {
                final List<StagePlanVo> repayDetailList = repayQueryResponse.getRepayApplyResultResp().getRepayDetailList();
                if (CollectionUtils.isNotEmpty(repayDetailList)) {
                    repayPrincipal = repayDetailList.stream().map(StagePlanVo::getPrinciple).reduce(Integer::sum).map(Integer::longValue).orElse(0L);
                    repayAmount = repayDetailList.stream().map(StagePlanVo::getRepayAmount).reduce(Integer::sum).map(Integer::longValue).orElse(0L);
                }
            }
        }
        dxmRepayQueryResponse.setRepaymentAmount(repayAmount);
        dxmRepayQueryResponse.setRepaymentPrincipalAmount(repayPrincipal);
        // 从还款请求中获取银行卡信息
        repayOrderOptional.map(RepayOrder::getExtInfo).map(extInfo -> JSON.parseObject(extInfo, RepaySubmitRequest.class))
                .ifPresent(repaySubmitRequest -> dxmRepayQueryResponse.setBankcardInfo(DxmRepayQueryResponse.BankcardInfo.builder()
                        .bankcard(repaySubmitRequest.getCardNo())
                        .bankName(repaySubmitRequest.getBankName())
                        .build()));

        return success(dxmRepayQueryResponse);
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        String errorCode = "";
        String errorMessage = throwable.getMessage();
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException ex = (BizException) throwable;
            errorCode = ex.getErrorCode();
            errorMessage = ex.getErrorMessage();
        }
        DxmResCode resCode = DxmResCode.WRONG_ERROR;
        if (ChannelBusinessErrorEnum.ORDER_NOT_EXIST.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30001;
        }
        if (ChannelBusinessErrorEnum.REPAY_ORDER_NOT_EXIST.getCode().equals(errorCode)) {
            resCode = DxmResCode.F30011;
        }
        if (throwable instanceof ParamCheckException) {
            resCode = DxmResCode.ARG_ERROR;
            errorMessage = StringUtils.replace(errorMessage, "必填！", "");
        }
        return super.error(resCode, errorMessage);
    }

    @Override
    public String channel() {
        return SystemConstant.DXM_ROUTENAME;
    }
}
