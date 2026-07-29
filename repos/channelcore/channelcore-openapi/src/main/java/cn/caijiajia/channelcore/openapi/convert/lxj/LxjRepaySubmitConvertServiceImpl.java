package cn.caijiajia.channelcore.openapi.convert.lxj;

import cn.caijiajia.channelcore.config.constants.RouteKey;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendSubmitRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRepayState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRespCode;
import cn.caijiajia.channelcore.openapi.constant.lxj.LxjResponseCode;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbRepaySubmitResponse;
import cn.caijiajia.channelcore.openapi.entity.ksqb.KsqbResponse;
import cn.caijiajia.channelcore.openapi.entity.lxj.LXJSubmitResponse;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import com.alibaba.fastjson.JSONPath;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.Objects;

/**
 * 乐享借还款提交转换
 * @author xiayu
 */
@Service
public class LxjRepaySubmitConvertServiceImpl implements IConvertService {

    @Override
    public String scene() {
        return RouteKey.REPAY_SUBMIT;
    }

    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    @Resource
    private ILendBasicService lendBasicService;

    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) requestBody;
        if (StringUtils.isBlank(repaySubmitRequest.getCertificateNo())) {
            LendOrder lendOrder = lendBasicService.queryBySerialAndChannel(repaySubmitRequest.getThirdOrderNo(), channel());
            BindCard bindCard = bindCardWrapMapper.queryByCuidAndChannelAndCardNo(lendOrder.getCuid(), channel(), repaySubmitRequest.getCardNo());
            if (Objects.nonNull(bindCard)) {
                repaySubmitRequest.setCertificateNo(bindCard.getIdNo());
            }
        }

        return repaySubmitRequest;
    }

    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) request;
        JSONPath.set(resp, "$.content.bizData.fundRepayNo",repaySubmitRequest.getRepaymentId());
        return resp;
    }

    @Override
    public Response exceptionConvert(Throwable throwable, Request request) {
        if (throwable instanceof ServiceException) {
            RepaySubmitRequest repaySubmitRequest = (RepaySubmitRequest) request;
            ServiceException ex = (ServiceException) throwable;
            String errorCode = ex.getErrorCode();
            if (ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getCode().equals(errorCode)) {
                LXJSubmitResponse.RefuseInfo refuseInfo = LXJSubmitResponse.RefuseInfo.builder().
                        fundRepayNo(repaySubmitRequest.getRepaymentId())
                        .result(3)
                        .reasonDesc(ChannelBusinessErrorEnum.BIND_CARD_NEED_SIGN.getMsg())
                        .checkType(Collections.singletonList(2)).build();
                LXJSubmitResponse.Data data = LXJSubmitResponse.Data.builder().code(LxjResponseCode.OK.getCode()).bizData(refuseInfo).build();
                return LXJSubmitResponse.builder().timestamp((System.currentTimeMillis())).content(data).build();
            }
        }
        return null;
    }


    @Override
    public String channel() {
        return SystemConstant.LXJ_ROUTENAME;
    }
}
