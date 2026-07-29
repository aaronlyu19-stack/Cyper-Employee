package cn.caijiajia.accountingoperation.common.resp;

import com.google.common.collect.Maps;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
public class BaseResponse {

    private static final String MSG_SUCCESS = "Request success";
    private static final String MSG_FAILED = "Request failed";

    private int code;
    private boolean success;
    private String msg;
    private Map<String, Object> data;

    public BaseResponse(boolean success, String msg) {
        this.success = success;
        this.msg = msg;
    }

    public BaseResponse(int code, boolean success, String msg) {
        this.code = code;
        this.success = success;
        this.msg = msg;
    }

    public BaseResponse() {
    }

    public BaseResponse addParam(String key, Object value) {

        if (data == null) {
            data = Maps.newHashMap();
        }

        data.put(key, value);
        return this;
    }

    /**
     * <p>Create a JSON format response object with
     * success status and default message.</p>
     *
     * @return The JSON format response object with success status.
     */
    public static BaseResponse ok() {

        return BaseResponse.ok(MSG_SUCCESS);
    }

    /**
     * <p>Create a JSON format response object with
     * success status and use the given message.</p>
     *
     * @param msg User friendly message to client
     * @return The JSON format response object with success status.
     */
    public static BaseResponse ok(String msg) {

        return new BaseResponse(1, true, msg);
    }

    /**
     * <p>Create a JSON format response object with
     * failed status and default message.</p>
     *
     * @return The JSON format response object with failed status.
     */
    public static BaseResponse no() {
        return BaseResponse.no(MSG_FAILED);
    }

    /**
     * <p>Create a JSON format response string with
     * failed status and use the given message.</p>
     *
     * @param msg User friendly message to client
     * @return The JSON format response object with failed status.
     */
    public static BaseResponse no(String msg) {

        return new BaseResponse(0, false, msg);
    }
}