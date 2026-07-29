package cn.caijiajia.channelcore.difference.hello.exception;

import cn.caijiajia.channelcore.difference.hello.constants.HelloContextConstantInfo;
import cn.caijiajia.channelcore.difference.hello.constants.HelloSystemConstant;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloOutDTO;
import cn.caijiajia.channelcore.difference.hello.entity.webvo.HelloResponseBody;
import cn.caijiajia.channelcore.difference.hello.enums.RespHelloSysCode;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.NoHandlerFoundException;

@HttpHandlerException(routeName = HelloSystemConstant.RouteName_Code)
public class HelloHttpExceptionHandlers implements HttpExceptionHandler {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	@Override
	public @ResponseBody ResponseEntity<Object> handleException(Throwable throwable) {
		HelloOutDTO.HelloOutDTOBuilder outDtoBuilder = HelloOutDTO.builder()
				.timestamp(System.currentTimeMillis());
		Object resBo = HttpReqContextLocal.getArgs().get(HelloContextConstantInfo.HttpException_Conver_Response);
		if (null != resBo) {
			outDtoBuilder.data(resBo);
			return new ResponseEntity<Object>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		
		ResponseEntity<Object> resp = null;
		                       resp = httpProtocolhandleError (throwable);
		if (resp == null) {
			resp = handleBusinessException (throwable);
		} ;
		/// 当获取不到异常结果 用默认的
		if (null == resp) {
			outDtoBuilder.code(RespHelloSysCode.ERROR_2.getCode())
		     .msg(RespHelloSysCode.ERROR_2.getMsg()) ;
			resp = new ResponseEntity<Object>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		return resp;
	} ;
	
	/**
	 * <strong> 业务异常 </strong>
	 * @param e
	 * @return
	 */
	private ResponseEntity<Object> handleBusinessException(Throwable e) {
		// HelloInDTO inDto = (HelloInDTO)HttpReqContextLocal.get().getRequest() ;
		HelloOutDTO.HelloOutDTOBuilder outDtoBuilder = HelloOutDTO.builder()
				.timestamp(System.currentTimeMillis());
		if (e instanceof BizException) {
			BizException error = (BizException)e;
			outDtoBuilder.code(RespHelloSysCode.SUCCESS.getCode())
		     .msg(RespHelloSysCode.SUCCESS.getMsg()).data(HelloResponseBody.builder()
		     .result(RespHelloSysCode.ERROR_1.getCode()).errMsg(error.getErrorMessage()).build()) ;
			return new ResponseEntity<Object>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		if (e instanceof TerminationException) {
			TerminationException error = (TerminationException)e;
			outDtoBuilder.code(RespHelloSysCode.SUCCESS.getCode())
		     .msg(RespHelloSysCode.SUCCESS.getMsg()).data(error.getResponse()) ;
			return new ResponseEntity<Object>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		if (e instanceof ServiceException) {
			ServiceException error = (ServiceException)e;
			if(StringUtils.isEmpty(error.getSt())){
				error.setSt(RespChannelCoreCode.STATUS_U.getCode());
			} ;
			outDtoBuilder.code(RespHelloSysCode.SUCCESS.getCode());
			outDtoBuilder.msg(error.getErrorMessage());
			return new ResponseEntity<Object>(outDtoBuilder.build(),
					HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		return null ;
	} ;	
	
	/**
	 * <strong>协议异常</strong>
	 * @param e
	 * @return
	 */
	private ResponseEntity<Object> httpProtocolhandleError (Throwable e) {
		logger.error( "接口服务异常!", e);
		// HelloInDTO inDto = (HelloInDTO)HttpReqContextLocal.get().getRequest() ;
		HelloOutDTO.HelloOutDTOBuilder outDtoBuilder = HelloOutDTO.builder()
				.timestamp(System.currentTimeMillis());
		//++++++ BindException
		if (e instanceof BindException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespHelloSysCode.ERROR_1.getCode())
	                .msg(((BindException)e).getBindingResult().toString())
	                .build() , HttpStatus.OK) ;
		} ;
		//++++++ HttpMediaTypeNotSupportedException
		if (e instanceof HttpMediaTypeNotSupportedException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespHelloSysCode.ERROR_1.getCode())
	                .msg(((HttpMediaTypeNotSupportedException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		} ;
		//+++++ HttpMediaTypeNotAcceptableException
		if (e instanceof HttpMediaTypeNotAcceptableException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespHelloSysCode.ERROR_1.getCode())
	                .msg(((HttpMediaTypeNotAcceptableException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		} ;
		//+++++ NoHandlerFoundException
		if (e instanceof NoHandlerFoundException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespHelloSysCode.ERROR_1.getCode())
	                .msg(((NoHandlerFoundException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		}
		return null ;
	} ;

}
