package cn.caijiajia.channelcore.difference.jingdong.conver;

import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongSysInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.GroovyHttpConvertor;

public abstract class JingdongGroovyHttpConvertor extends GroovyHttpConvertor {
    @Override
    public Response exceptionConvert(Throwable throwable) {
        JingdongResponseBody<JingdongBizInfo> respbody = new JingdongResponseBody<>();
        respbody.setBizInfo(null);
        respbody.setSysInfo(JingdongSysInfo.builder().sysCode(RespJingdongSysCode.SYS00003.getCode())
        		.sysMsg(RespJingdongSysCode.SYS00003.getMsg())
        		.build());
        JingdongBizInfo bizinf = new JingdongBizInfo();
        if (throwable instanceof ServiceException) {
            logger.warn("业务异常", throwable);
            ServiceException se = (ServiceException) throwable;
            respbody.setSysInfo(JingdongSysInfo.builder().build());
            bizinf.setBizCode(RespJingdongSysCode.INV40011.getCode());
            bizinf.setBizMsg(se.getErrorMessage());
            respbody.setBizInfo(bizinf);
        } else if (throwable instanceof BizException) {
            logger.warn("参数异常", throwable);
            BizException se = (BizException) throwable;
            respbody.setSysInfo(JingdongSysInfo.builder().sysCode(RespJingdongSysCode.SYS00001.getCode())
                    .sysMsg(se.getErrorMessage())
                    .build());
            respbody.setBizInfo(null);
        } else if (throwable instanceof TerminationException) {
            TerminationException se = (TerminationException) throwable;
            Object reps = se.getResponse();
            if (reps instanceof JingdongResponseBody) return (JingdongResponseBody<?>) reps;
            else if (reps instanceof JingdongBizInfo) {
            	respbody.setSysInfo(JingdongSysInfo.builder().build());
            	respbody.setBizInfo((JingdongBizInfo)reps);
            	return respbody;
            }
            else {
                logger.error("警告 TerminationException 对象 response 值只接受JingdongBizInfo类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        return respbody;
    }
}
