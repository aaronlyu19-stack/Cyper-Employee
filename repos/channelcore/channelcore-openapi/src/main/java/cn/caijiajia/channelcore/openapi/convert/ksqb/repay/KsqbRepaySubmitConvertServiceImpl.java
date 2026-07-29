package cn.caijiajia.channelcore.openapi.convert.ksqb.repay;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRepayState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRespCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbRepaySubmitResponse;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbResponse;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 快手还款提交转换
 * @author wuxiaoxing
 * @date 2023/6/14 14:58
 */
@Service
public class KsqbRepaySubmitConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.REPAY_SUBMIT;
    }

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;
    @Resource
    private UserApplyWrapMapper userApplyWrapMapper;

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) requestBody;
        if(StringUtils.isBlank(repaySubmitRequest.getCertificateNo())){
            UserApply userApply = userApplyWrapMapper.getUserApplyBySerial(repaySubmitRequest.getApplyNo(), channel());
            if(Objects.nonNull(userApply)){
                BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(userApply.getCuid(), channel(), repaySubmitRequest.getCardNo());
                if(Objects.nonNull(bindCard)){
                    repaySubmitRequest.setCertificateNo(bindCard.getIdNo());
                }
            }
        }
        return repaySubmitRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) request;
        JSONPath.set(resp, "$.data.institution_repay_apply_no", repaySubmitRequest.getRepaymentId());
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) request;
        if (throwable instanceof ServiceException) {
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode().equals(errorCode)) {
                String seqNo = (String) HttpReqContextLocal.get().getArguments().get("seqNo");
                return KsqbResponse.builder()
                        .data(KsqbRepaySubmitResponse.builder()
                                .code(KsqbRespCode.NEED_VERIFY_INSTITUTION_SMS.name())
                                .msg(KsqbRespCode.NEED_VERIFY_INSTITUTION_SMS.getDesc())
                                .institutionRepayApplyNo(repaySubmitRequest.getRepaymentId())
                                .repayApplyState(KsqbRepayState.FAIL.name())
                                .repayApplyResultRemark(KsqbRespCode.NEED_VERIFY_INSTITUTION_SMS.getDesc())
                                .institutionSmsSessionId(seqNo)
                                .build())
                        .build();
            }
        }
        return null;
    }


    @Override
    public String channel() {
        return SystemConstant.KSQB_ROUTENAME;
    }
}
