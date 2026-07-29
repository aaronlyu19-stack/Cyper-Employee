package cn.caijiajia.lendengine.lendfront.util;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;


public class LFExceptionUtils {

	public static CjjServerException newServerException(ErrorRspCode errorCode) {
		if (errorCode != null) {
			return new CjjServerException(errorCode.getCode(), errorCode.getMsg());
		}
		return new CjjServerException();
	}

	public static CjjServerException newServerException(ErrorRspCode errorCode, Throwable e) {

		if (errorCode != null) {
			return new CjjServerException(errorCode.getCode(), errorCode.getMsg(), e);
		}
		return new CjjServerException();
	}

	public static CjjServerException newServerException(ErrorRspCode errorCode, Object... arguments) {
		if (errorCode != null) {
			return new CjjServerException(errorCode.getCode(),
					String.format(errorCode.getMsg(), arguments));
		}
		return new CjjServerException();
	}

	public static CjjServerException newServerExceptionWithDevMsg(ErrorRspCode errorCode, String msg) {
		if (errorCode != null) {
			return new CjjServerException(errorCode.getCode(), errorCode.getMsg(), msg);
		}
		return new CjjServerException();
	}

	public static CjjServerException newServerExceptionWithDevMsg(ErrorRspCode errorCode, String msg, Throwable cause) {
		if (errorCode != null) {
			return new CjjServerException(errorCode.getCode(), errorCode.getMsg(), msg, cause);
		}
		return new CjjServerException();
	}

	public static CjjClientException newClientException(ErrorRspCode errorCode) {
		if (errorCode != null) {
			return new CjjClientException(errorCode.getCode(), errorCode.getMsg());
		}
		return new CjjClientException();
	}


	public static CjjClientException newClientExceptionWithDevMsg(ErrorRspCode errorCode, String msg) {
		if (errorCode != null) {
			return new CjjClientException(errorCode.getCode(), errorCode.getMsg(), msg);
		}
		return new CjjClientException();
	}


	public static CjjClientException newClientException(ErrorRspCode errorCode, Object... arguments) {
		if (errorCode != null) {
			return new CjjClientException(errorCode.getCode(), String.format(errorCode.getMsg(), arguments));
		}
		return new CjjClientException();
	}

	public static CjjClientException newClientExceptionWithDevMsg(ErrorRspCode errorCode, String msg, Throwable cause) {
		if (errorCode != null) {
			return new CjjClientException(errorCode.getCode(), errorCode.getMsg(), msg, cause);
		}
		return new CjjClientException();
	}

	public static CjjServerException innerError(String errorMsg) {
		return new CjjServerException(ErrorRspCode.INNER_ERROR.getCode(), errorMsg);
	}

	public static CjjClientException newClientException(int errorCode, String errorMsg, Throwable e) {
		return new CjjClientException(errorCode, errorMsg, e);
	}

	public static CjjClientException newClientException(int errorCode, String errorMsg) {
		return new CjjClientException(errorCode, errorMsg);
	}

}
