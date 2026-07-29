package cn.caijiajia.channelcore.difference.ppd.exception;

import cn.caijiajia.channelcore.difference.ppd.constants.PPdSystemConstant;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdOutDTO;
import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.exception.TerminationException;
import cn.caijiajia.channelcore.module.remoting.HttpExceptionHandler;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerException;
import cn.caijiajia.channelcore.module.remoting.rpc.restful.RestFullHandlerService;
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

@HttpHandlerException(routeName = PPdSystemConstant.RouteName_Code)
public class PPdHttpExceptionHandlers implements HttpExceptionHandler {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	@Override
	public @ResponseBody ResponseEntity<Object> handleException(Throwable throwable) {
		PPdOutDTO.PPdOutDTOBuilder outDtoBuilder = PPdOutDTO.builder()
				;
		Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
		if (null != resBo) {
			if (resBo instanceof PPdOutDTO) {
				return new ResponseEntity<>(resBo,HttpReqContextLocal.get().getResponseHeaders(),
						HttpReqContextLocal.get().getResponseHttpStatus()) ;
			} else {
				outDtoBuilder.data(resBo).code(RespPPdSysCode.SUCCESS.getCode()).msg(RespPPdSysCode.SUCCESS.getMsg());
				return new ResponseEntity<>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
						HttpReqContextLocal.get().getResponseHttpStatus()) ;
			}
		}
		
		ResponseEntity<Object> resp = null;
		                       resp = httpProtocolhandleError (throwable);
		if (resp == null) {
			resp = handleBusinessException (throwable);
		} ;
		/// 当获取不到异常结果 用默认的
		if (null == resp) {
			outDtoBuilder.code(RespPPdSysCode.ERROR_500.getCode())
		     .msg(RespPPdSysCode.ERROR_500.getMsg()) ;
			resp = new ResponseEntity<>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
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
		logger.warn( "接口服务异常!", e);
		PPdOutDTO.PPdOutDTOBuilder outDtoBuilder = PPdOutDTO.builder() ;
		if (e instanceof BizException) {
			BizException error = (BizException)e;
			outDtoBuilder.code(Integer.parseInt(error.getErrorCode()) )
		     .msg(error.getErrorMessage())
		     .build() ;
			return new ResponseEntity<Object>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		if (e instanceof TerminationException) {
			TerminationException error = (TerminationException)e;
			return new ResponseEntity<Object>(error.getResponse(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		if (e instanceof ServiceException) {
			ServiceException error = (ServiceException)e;
			if(StringUtils.isEmpty(error.getSt())){
				error.setSt(RespChannelCoreCode.STATUS_U.getCode());
			} ;
			outDtoBuilder.code(Integer.parseInt(error.getErrorCode()) );
			outDtoBuilder.msg(error.getErrorMessage());
			if (null != error.getResponse()) outDtoBuilder
			.data(error.getResponse());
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
		PPdOutDTO.PPdOutDTOBuilder outDtoBuilder = PPdOutDTO.builder();
		//++++++ BindException
		if (e instanceof BindException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespPPdSysCode.ERROR_400.getCode())
	                .msg(((BindException)e).getBindingResult().toString())
	                .build() , HttpStatus.OK) ;
		} ;
		//++++++ HttpMediaTypeNotSupportedException
		if (e instanceof HttpMediaTypeNotSupportedException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespPPdSysCode.ERROR_400.getCode())
	                .msg(((HttpMediaTypeNotSupportedException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		} ;
		//+++++ HttpMediaTypeNotAcceptableException
		if (e instanceof HttpMediaTypeNotAcceptableException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespPPdSysCode.ERROR_400.getCode())
	                .msg(((HttpMediaTypeNotAcceptableException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		} ;
		//+++++ NoHandlerFoundException
		if (e instanceof NoHandlerFoundException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespPPdSysCode.ERROR_400.getCode())
	                .msg(((NoHandlerFoundException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		}
		return null ;
	} ;

}
