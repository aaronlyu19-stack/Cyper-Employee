package cn.caijiajia.channelcore.difference.jingdong.conver.settlecert;

import cn.caijiajia.channelcore.constants.enums.SettleCertStatusEnum;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.conver.JingdongGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertApplyResponse;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.settlecert.JingdongSettleCertQueryRequest;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.settlecert.SettleCertQueryResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.service.config.Configs;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

/**
 * 京东结清证明申请结果查询参数转换器
 *
 * @author liuchenglong
 * @date 2025-09-03 11:00
 */
@HttpHandlerConvertor(routeName = JingdongSystemConstant.RouteName_Code, routeKey = "settleCertQuery")
public class JingdongSettleCertQueryConvertor extends JingdongGroovyHttpConvertor {

    @Resource
    private Configs configs;

    @Override
    public Request convertorToRequest(Object obj) {
        // 获取参数
        JingdongSettleCertQueryRequest jingdongSettleCertQueryRequest = JSON.parseObject(obj.toString(), JingdongSettleCertQueryRequest.class);
        String applyNo = jingdongSettleCertQueryRequest.getApplyNo();
        String cashId = jingdongSettleCertQueryRequest.getCashId();

        // 校验入参
        if (StringUtils.isAllBlank(applyNo, cashId)) {
            throw new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "申请单号和提现单号不能同时为空");
        }

        // 构建请求参数并返回
        return new SettleCertQueryRequest()
                .setApplySerial(applyNo)
                .setChannelLoanId(cashId);
    }

    @Override
    public Response convertToDto(Object obj) {
        if (!(obj instanceof SettleCertQueryResponse)) {
            logger.error("结清证明申请：非法的响应对象");
            throw new ServiceException("返回的格式非法.");
        }
        /*
         * 只有当我们把结清凭证回传到
         * 京东的sftp上之后，才返回00000，
         * 表示生成成功。
         * 否则如果是生成中就返回INV50002，
         * 生成失败就返回INV50001
         */
        SettleCertQueryResponse settleCertQueryResponse = (SettleCertQueryResponse) obj;
        JingdongBizInfo jingdongBizInfo = new JingdongBizInfo();
        SettleCertStatusEnum settleCertStatus = settleCertQueryResponse.getSettleCertStatus();
        if (SettleCertStatusEnum.ISSUED.equals(settleCertStatus)) {
            jingdongBizInfo.setBizCode(RespJingdongSysCode.SUCCESS.getCode());
            jingdongBizInfo.setBizMsg(RespJingdongSysCode.SUCCESS.getMsg());
            return jingdongBizInfo;
        }
        jingdongBizInfo.setBizCode(RespJingdongSysCode.INV50002.getCode());
        jingdongBizInfo.setBizMsg(RespJingdongSysCode.INV50002.getMsg());
        return jingdongBizInfo;
    }


    @Override
    public Response exceptionConvert(Throwable throwable) {
        // 异常捕捉
        if (throwable instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) throwable;
            int errorCode = apiBizException.getErrorCode();

            if (errorCode == ResponseEnum.SETTLE_CERT_APPLY_NOT_EXIST.getCode()) {
                JingdongSettleCertApplyResponse response = new JingdongSettleCertApplyResponse();
                response.setBizCode(RespJingdongSysCode.INV50001.getCode());
                response.setBizMsg(apiBizException.getErrorMsg());
                return response;
            }
        }
        return super.exceptionConvert(throwable);
    }
}
