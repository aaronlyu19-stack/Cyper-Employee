package cn.caijiajia.channelcore.difference.jingdong.conver.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertTransTypeEnum;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertApplyRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertApplyResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertApplyResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertExtendRequest;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.alibaba.fastjson.JSON;

import static cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertApplyResponse.APPLY_FAIL;
import static cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertApplyResponse.APPLY_SUCCESS;

/**
 * 京东结清证明申请参数转换器
 *
 * @author liuchenglong
 * @date 2025-09-02 18:07
 */
@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "settleCertApply")
public class JingdongSettleCertApplyConvertor extends JingdongGroovyHttpConvertor {
    @Override
    public Request convertorToRequest(Object obj) {
        // 获取参数
        JingdongSettleCertApplyRequest jingdongSettleCertApplyRequest = JSON.parseObject(obj.toString(), JingdongSettleCertApplyRequest.class);
        // 校验入参
        ValidateUtil.validate(jingdongSettleCertApplyRequest);
        // 构建请求拓展参数
        SettleCertExtendRequest extendInfo = new SettleCertExtendRequest()
                .setTransType(SettleCertTransTypeEnum.SFTP)
                .setApplyDate(jingdongSettleCertApplyRequest.getApplyDate());
        // 构建请求参数并返回
        return new SettleCertApplyRequest()
                .setApplySerial(jingdongSettleCertApplyRequest.getApplyNo())
                .setChannelLoanId(jingdongSettleCertApplyRequest.getCashId())
                .setExtendInfo(extendInfo);
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof SettleCertApplyResponse)) {
            logger.error("结清证明申请：非法的响应对象");
            throw new ServiceException("返回的格式非法.");
        }
        JingdongSettleCertApplyResponse jingdongSettleCertApplyResponse = new JingdongSettleCertApplyResponse();
        jingdongSettleCertApplyResponse.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
        jingdongSettleCertApplyResponse.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
        jingdongSettleCertApplyResponse.setResult(APPLY_SUCCESS);
        return jingdongSettleCertApplyResponse;
    }

    @Override
    public Response exceptionConvert(Throwable throwable) {
        // 异常捕捉
        if (throwable instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) throwable;
            int errorCode = apiBizException.getErrorCode();

            if (errorCode == ResponseEnum.SETTLE_CERT_APPLY_ERROR.getCode()) {
                JingdongSettleCertApplyResponse response = new JingdongSettleCertApplyResponse();
                response.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
                response.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
                response.setResult(APPLY_FAIL)
                        .setReason(apiBizException.getErrorMsg());
                return response;
            }
        }
        return super.exceptionConvert(throwable);
    }
}
