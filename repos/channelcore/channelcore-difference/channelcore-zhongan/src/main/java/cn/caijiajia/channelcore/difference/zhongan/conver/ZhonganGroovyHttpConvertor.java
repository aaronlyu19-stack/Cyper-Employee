package cn.caijiajia.channelcore.difference.zhongan.conver;

import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganOutDTO;
import cn.caijiajia.channelcore.difference.zhongan.entity.webvo.ZhonganResponseBody;
import cn.caijiajia.channelcore.difference.zhongan.enums.RespZhonganSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;

public abstract class ZhonganGroovyHttpConvertor extends GroovyHttpConvertor {
    @Override
    public Response exceptionConvert(Throwable throwable) {
        logger.warn("异常", throwable);
        String erroCode = "";
        String errMsg = "服务异常";
        if (throwable instanceof ServiceException) {
            ServiceException se = (ServiceException) throwable;
            erroCode=se.getErrorCode();
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof BizException) {
            BizException se = (BizException) throwable;
            erroCode=se.getErrorCode();
            errMsg = se.getErrorMessage();
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof ZhonganResponseBody){
                return ZhonganOutDTO.builder()
                        .errorCode(RespZhonganSysCode.SUCCESS.getCode())
                        .errorMsg(RespZhonganSysCode.SUCCESS.getMsg())
                        //业务异常封装
                        .bizContent(JSON.toJSONString(reps))
                        .build();
            }
            else {
                logger.error("警告 TerminationException 对象 response 值只接受ZhonganOutDTO类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }

        //异常业务都是通讯正常的
        ZhonganResponseBody body = new ZhonganResponseBody();
        body.setRespCode(erroCode);
        body.setRespMsg(StringUtils.isBlank(errMsg)?throwable.getMessage():errMsg);
        ZhonganOutDTO responseBody = ZhonganOutDTO.builder()
                .errorCode(RespZhonganSysCode.SUCCESS.getCode())
                .errorMsg(RespZhonganSysCode.SUCCESS.getMsg())
                //业务异常封装
                .bizContent(JSON.toJSONString(body))
                .build();
        return responseBody;
    }
}
