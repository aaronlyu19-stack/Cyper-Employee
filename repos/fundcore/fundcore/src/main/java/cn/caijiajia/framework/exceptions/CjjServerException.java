/**
 * Caijiajia confidential
 * 
 * Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
 * 
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd. 
 */
package cn.caijiajia.framework.exceptions;

import cn.caijiajia.mvc.constants.GlobalErrorResponseConstants;
import org.springframework.http.HttpStatus;

/**
 * @author Administrator
 *
 */
public class CjjServerException extends CjjException {

	private static final long serialVersionUID = 9101707834968139310L;

	public CjjServerException() {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE,
				GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE);
	}

	public CjjServerException(Throwable cause) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), GlobalErrorResponseConstants.COMMON_SERVER_ERROR_CODE,
				GlobalErrorResponseConstants.COMMON_SERVER_ERROR_MESSAGE, cause);
	}

	public CjjServerException(int code, String message) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message);
	}

	public CjjServerException(int code, String message, ErrorLevel errorLevel) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, errorLevel);
	}

	public CjjServerException(int code, String message, String developerMessage) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage);
	}

	public CjjServerException(int code, String message, Throwable cause) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, cause);
	}

	public CjjServerException(int code, String message, ErrorLevel errorLevel, Throwable cause) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, errorLevel, cause);
	}

	public CjjServerException(int code, String message, String developerMessage, Throwable cause) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage, cause);
	}

	public CjjServerException(int code, String message, String developerMessage, ErrorLevel errorLevel) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage, errorLevel);
	}

	public CjjServerException(int code, String message, String developerMessage, ErrorLevel errorLevel, Throwable cause) {
		super(HttpStatus.INTERNAL_SERVER_ERROR.value(), code, message, developerMessage, errorLevel, cause);
	}
}
