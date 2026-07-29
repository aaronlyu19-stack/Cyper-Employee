package cn.caijiajia.channelcore.difference.yzf.exception;

import cn.caijiajia.channelcore.difference.yzf.constants.YzfSystemConstant;
import cn.caijiajia.channelcore.entity.InDTO;
import cn.caijiajia.channelcore.entity.OutDTO;
import cn.caijiajia.channelcore.entity.OutDTO.OutDTOBuilder;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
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

/**
 * <strong> ‘数禾标准文档’异常处理器 </strong>
 * @author shaowei.duan
 */
@HttpHandlerException(group = YzfSystemConstant.RouteName_Code)
public class YzfHttpExceptionHandlers implements HttpExceptionHandler {
	protected final Logger logger = LoggerFactory.getLogger(getClass());
	@Override
	@ResponseBody
	public ResponseEntity<Object> handleException(Throwable throwable) {
		InDTO inDto = (InDTO)HttpReqContextLocal.get().getRequest() ;
		OutDTOBuilder outDtoBuilder = OutDTO.builder().responseNo(inDto.getRequestNo())
				.partner(inDto.getPartner())
				.responseTime(String.valueOf(System.currentTimeMillis()));
		Object resBo = HttpReqContextLocal.getArgs().get(RestFullHandlerService.HttpException_Conver_Response);
		if (null != resBo) {
			outDtoBuilder.bizContent(resBo);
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
			outDtoBuilder.code(RespChannelCoreCode.STATUS_500.getCode())
		     .msg(RespChannelCoreCode.STATUS_500.getMsg()) ;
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
		InDTO inDto = (InDTO)HttpReqContextLocal.get().getRequest() ;
		OutDTOBuilder outDtoBuilder = OutDTO.builder().responseNo(inDto.getRequestNo())
				.partner(inDto.getPartner())
				.responseTime(String.valueOf(System.currentTimeMillis()));
		if (e instanceof BizException) {
			BizException error = (BizException)e;
			outDtoBuilder.code(RespChannelCoreCode.SUCCESS.getCode())
		     .msg(RespChannelCoreCode.SUCCESS.getMsg()).bizContent(DefaultResponseBody.builder()
			 .reasonCode(error.getErrorCode()).reasonMsg(error.getErrorMessage())
			 .result(error.getSt()).build()) ;
			return new ResponseEntity<Object>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		if (e instanceof TerminationException) {
			TerminationException error = (TerminationException)e;
			outDtoBuilder.code(RespChannelCoreCode.SUCCESS.getCode())
		     .msg(RespChannelCoreCode.SUCCESS.getMsg()).bizContent(error.getResponse()) ;
			return new ResponseEntity<Object>(outDtoBuilder.build(),HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		if (e instanceof ServiceException) {
			ServiceException error = (ServiceException)e;
			if(StringUtils.isEmpty(error.getSt())){
				error.setSt(RespChannelCoreCode.STATUS_F.getCode());
			}
			if (RespChannelCoreCode.SUCCESS.getCode().equals(error.getErrorCode())) {
				outDtoBuilder.code(RespChannelCoreCode.SUCCESS.getCode())
			     .msg(RespChannelCoreCode.SUCCESS.getMsg()).bizContent(error.getResponse()) ;
			} else {
				outDtoBuilder.code(RespChannelCoreCode.SUCCESS.getCode())
			     .msg(RespChannelCoreCode.SUCCESS.getMsg()).bizContent(DefaultResponseBody.builder()
				 .reasonCode(error.getErrorCode()).reasonMsg(error.getErrorMessage())
				 .result(error.getSt()) .build()) ;
			} ;
			return new ResponseEntity<Object>(outDtoBuilder.build(),
					HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		} ;
		
		if (e instanceof Exception) {
			outDtoBuilder.code(RespChannelCoreCode.SUCCESS.getCode())
		     .msg(RespChannelCoreCode.SUCCESS.getMsg()).bizContent(DefaultResponseBody.builder()
			 .reasonCode(RespChannelCoreCode.STATUS_500.getCode()).reasonMsg(RespChannelCoreCode.STATUS_500.getMsg())
			 .result(RespChannelCoreCode.STATUS_U.getCode()) .build()) ;
			return new ResponseEntity<Object>(outDtoBuilder.build(),
					HttpReqContextLocal.get().getResponseHeaders(),
					HttpReqContextLocal.get().getResponseHttpStatus()) ;
		}
		return null ;
	} ;	
	
	/**
	 * <strong>协议异常</strong>
	 * @param e
	 * @return
	 */
	private ResponseEntity<Object> httpProtocolhandleError (Throwable e) {
		logger.warn( "接口服务异常!", e);
		InDTO inDto = (InDTO)HttpReqContextLocal.get().getRequest() ;
		OutDTOBuilder outDtoBuilder = OutDTO.builder().responseTime(String.valueOf(System.currentTimeMillis()))
				.responseNo(inDto.getRequestNo()).partner(inDto.getPartner());
		//++++++ BindException
		if (e instanceof BindException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespChannelCoreCode.STATUS_400.getCode())
	                .msg(((BindException)e).getBindingResult().toString())
	                .build() , HttpStatus.OK) ;
		} ;
		//++++++ HttpMediaTypeNotSupportedException
		if (e instanceof HttpMediaTypeNotSupportedException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespChannelCoreCode.STATUS_400.getCode())
	                .msg(((HttpMediaTypeNotSupportedException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		} ;
		//+++++ HttpMediaTypeNotAcceptableException
		if (e instanceof HttpMediaTypeNotAcceptableException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespChannelCoreCode.STATUS_400.getCode())
	                .msg(((HttpMediaTypeNotAcceptableException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		} ;
		//+++++ NoHandlerFoundException
		if (e instanceof NoHandlerFoundException) {
			return new ResponseEntity<Object>(outDtoBuilder.code(RespChannelCoreCode.STATUS_400.getCode())
	                .msg(((NoHandlerFoundException)e).getMessage())
	                .build() , HttpStatus.OK) ;
		}
		return null ;
	}
	
	
}
