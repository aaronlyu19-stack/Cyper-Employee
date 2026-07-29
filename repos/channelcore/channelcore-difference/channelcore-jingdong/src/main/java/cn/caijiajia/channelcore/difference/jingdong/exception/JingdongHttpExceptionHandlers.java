package cn.caijiajia.channelcore.difference.jingdong.exception;

import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongBizInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongSysInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.*;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongOutDTO.JingdongOutDTOBuilder;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.hutool.core.lang.UUID;
import com.wangyin.aks.security.api.util.JSON;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Date;

@HttpHandlerException(group = JingdongSystemConstant.RouteName_Code)
public class JingdongHttpExceptionHandlers implements HttpExceptionHandler {
    protected final Logger logger = LoggerFactory.getLogger(getClass());

    @Override
    @ResponseBody
    public ResponseEntity<Object> handleException(Throwable throwable) {
        JingdongInDTO inDto = (JingdongInDTO) HttpReqContextLocal.get().getRequest();
        JingdongOutDTOBuilder outDtoBuilder = JingdongOutDTO.builder();
        Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
        if (null != resBo) {
        	String serialNo = null;
        	if(StringUtils.isNotBlank(inDto.getCommonMsg())) {
        		serialNo = JSON.parseObject(inDto.getCommonMsg(),JingdongCommonHeader.class).getSerialNo();
        	}
            if (resBo instanceof JingdongOutDTO) {
                return new ResponseEntity<>(resBo, HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            } else {
            	outDtoBuilder.interfaceId(inDto.getInterfaceId());
            	JingdongCommonMsg<JingdongResponseBody<?>> commonMsg = new JingdongCommonMsg<>();
            	if(resBo instanceof JingdongResponseBody){
                    commonMsg.setCommonBody((JingdongResponseBody<?>)resBo);
                }else{
                    JingdongResponseBody<JingdongBizInfo> jingdongResponseBody=new JingdongResponseBody();
                    jingdongResponseBody.setBizInfo((JingdongBizInfo)resBo);
                    jingdongResponseBody.setSysInfo(JingdongSysInfo.builder().build());
                    commonMsg.setCommonBody(jingdongResponseBody);
                }
            	commonMsg.setCommonHeader(JingdongCommonHeader.builder()
                    	.interfaceId(inDto.getInterfaceId())
            			.sendTime(DateUtil.convertSimpleTimeString(new Date()))
            			.serialNo(StringUtils.defaultIfBlank(serialNo, UUID.fastUUID().toString())).build());
            	outDtoBuilder.commonMsg(JSON.toJSONString(commonMsg));
                return new ResponseEntity<>(outDtoBuilder.build(), HttpReqContextLocal.get().getResponseHeaders(),
                        HttpReqContextLocal.get().getResponseHttpStatus());
            }

        }
        ResponseEntity<Object> resp = null;
        resp = httpProtocolhandleError(throwable);
        if (resp == null) {
            resp = handleBusinessException(throwable);
        }
        return resp;
    }

    /**
     * <strong> 业务异常 </strong>
     *
     * @param e
     * @return
     */
    @SuppressWarnings("unchecked")
	private ResponseEntity<Object> handleBusinessException(Throwable e) {
        JingdongInDTO inDto = (JingdongInDTO) HttpReqContextLocal.get().getRequest();
        JingdongOutDTOBuilder outDtoBuilder = JingdongOutDTO.builder();
        JingdongResponseBody<JingdongBizInfo> respbody = new JingdongResponseBody<>();
        respbody.setBizInfo(null);
        respbody.setSysInfo(JingdongSysInfo.builder().sysCode(RespJingdongSysCode.SYS00003.getCode())
        		.sysMsg(RespJingdongSysCode.SYS00003.getMsg())
        		.build());
        JingdongBizInfo bizinf = new JingdongBizInfo();
        String serialNo = null;
    	if(StringUtils.isNotBlank(inDto.getCommonMsg())) {
    		serialNo = JSON.parseObject(inDto.getCommonMsg(),JingdongCommonHeader.class).getSerialNo();
    	}
    	outDtoBuilder.interfaceId(inDto.getInterfaceId());
        if (e instanceof BizException) {
            BizException error = (BizException) e;
            respbody.setSysInfo(JingdongSysInfo.builder().build());
            bizinf.setBizCode(RespJingdongSysCode.INV40011.getCode());
            bizinf.setBizMsg(error.getErrorMessage());
            respbody.setBizInfo(bizinf);
        }
        if (e instanceof ServiceException) {
            ServiceException error = (ServiceException) e;
            respbody.setSysInfo(JingdongSysInfo.builder().build());
            bizinf.setBizCode(RespJingdongSysCode.INV40011.getCode());
            bizinf.setBizMsg(error.getErrorMessage());
            respbody.setBizInfo(bizinf);
        }
        if (e instanceof TerminationException) {
            TerminationException error = (TerminationException) e;
            Object reps = error.getResponse();
            if (reps instanceof JingdongResponseBody) {
            	respbody = (JingdongResponseBody<JingdongBizInfo>) reps;
            }
            else if (reps instanceof JingdongBizInfo) {
            	respbody.setSysInfo(JingdongSysInfo.builder().build());
            	respbody.setBizInfo((JingdongBizInfo)reps);
            	
            }
            else {
                logger.error("警告 TerminationException 对象 response 值只接受JingdongBizInfo类!"
                        , new RuntimeException("非法的参数"));
                return null;
            }
        }
        if (e instanceof Exception) {
        	logger.warn("京东接口异常",e);
        	respbody.getSysInfo().setSysMsg("未知异常");
        }
        JingdongCommonMsg<JingdongResponseBody<?>> commonMsg = new JingdongCommonMsg<>();
    	commonMsg.setCommonBody((JingdongResponseBody<?>)respbody);
    	commonMsg.setCommonHeader(JingdongCommonHeader.builder()
            	.interfaceId(inDto.getInterfaceId())
    			.sendTime(DateUtil.convertSimpleTimeString(new Date()))
    			.serialNo(StringUtils.defaultIfBlank(serialNo, UUID.fastUUID().toString())).build());
    	outDtoBuilder.commonMsg(JSON.toJSONString(commonMsg));
        return new ResponseEntity<>(outDtoBuilder.build(),
                HttpReqContextLocal.get().getResponseHeaders(),
                HttpReqContextLocal.get().getResponseHttpStatus());
    }

    /**
     * <strong>协议异常</strong>
     *
     * @param e
     * @return
     */
    private ResponseEntity<Object> httpProtocolhandleError(Throwable e) {
        logger.warn("接口服务异常!", e);
        JingdongInDTO inDto = (JingdongInDTO) HttpReqContextLocal.get().getRequest();
        JingdongOutDTOBuilder outDtoBuilder = JingdongOutDTO.builder();
        JingdongResponseBody<JingdongBizInfo> respbody = new JingdongResponseBody<>();
        respbody.setBizInfo(null);
        respbody.setSysInfo(JingdongSysInfo.builder().sysCode(RespJingdongSysCode.SYS00002.getCode())
        		.sysMsg(null)
        		.build());
        JingdongCommonMsg<JingdongResponseBody<?>> commonMsg = new JingdongCommonMsg<>();
        String serialNo = null;
    	if(StringUtils.isNotBlank(inDto.getCommonMsg())) {
    		serialNo = JSON.parseObject(inDto.getCommonMsg(),JingdongCommonHeader.class).getSerialNo();
    	}
    	String errMsg = null;
        //++++++ BindException
        if (e instanceof BindException) {
        	errMsg = ((BindException) e).getBindingResult().toString() ;
        }
        //++++++ HttpMediaTypeNotSupportedException
        if (e instanceof HttpMediaTypeNotSupportedException) {
        	errMsg = ((HttpMediaTypeNotSupportedException) e).getMessage() ;
        }
        //+++++ HttpMediaTypeNotAcceptableException
        if (e instanceof HttpMediaTypeNotAcceptableException) {
        	errMsg = ((HttpMediaTypeNotAcceptableException) e).getMessage() ;
        }
        //+++++ NoHandlerFoundException
        if (e instanceof NoHandlerFoundException) {
        	errMsg = ((NoHandlerFoundException) e).getMessage() ;
        }
        if (errMsg != null) {
        	respbody.getSysInfo().setSysMsg(StringUtils.defaultIfBlank(errMsg, RespJingdongSysCode.SYS00002.getMsg()));
            commonMsg.setCommonHeader(JingdongCommonHeader.builder()
                	.interfaceId(inDto.getInterfaceId())
        			.sendTime(DateUtil.convertSimpleTimeString(new Date()))
        			.serialNo(StringUtils.defaultIfBlank(serialNo, UUID.fastUUID().toString())).build());
            commonMsg.setCommonBody(respbody);
            outDtoBuilder.commonMsg(JSON.toJSONString(commonMsg));
            return new ResponseEntity<>(outDtoBuilder.build(), HttpStatus.OK);
        }
        return null;
    }


}
