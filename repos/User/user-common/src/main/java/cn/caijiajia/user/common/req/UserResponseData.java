package cn.caijiajia.user.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 *  ResponseData
 * @param <T> t
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseData<T> {
	private int code;
	private String message;
	private T data;
	private String extData;

	/**
	 * success
	 *
	 * @param <T> data
	 * @return UserAuthResponseData
	 */
	public static <T> UserResponseData<T> success() {
		return new UserResponseData<>(200, "业务处理成功", null, null);
	}

	/**
	 * success
	 *
	 * @param data data
	 * @param <T>  data
	 * @return UserAuthResponseData
	 */
	public static <T> UserResponseData<T> success(T data) {
		return new UserResponseData<>(200, "业务处理成功", data, null);
	}

	/**
	 * fail
	 *
	 * @param code    code
	 * @param message message
	 * @param <T>     data
	 * @return UserAuthResponseData
	 */
	public static <T> UserResponseData<T> fail(int code, String message) {
		if (code == 200) {
			throw new RuntimeException();
		}
		return new UserResponseData<>(code, message, null, null);
	}

	/**
	 * isSuccess
	 *
	 * @return 是否成功
	 */
	public boolean isSuccess() {
		return 200 == this.code;
	}

	/**
	 * isFail
	 *
	 * @return 是否失败
	 */
	public boolean isFail() {
		return !this.isSuccess();
	}
}
