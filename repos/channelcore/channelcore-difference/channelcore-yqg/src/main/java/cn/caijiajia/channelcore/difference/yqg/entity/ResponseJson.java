package cn.caijiajia.channelcore.difference.yqg.entity;

import cn.caijiajia.channelcore.difference.yqg.constants.YqgResponseEnum;

import java.util.HashMap;

/**
 * 返回体封装，以json格式返回，包括 code msg data等信息
 *
 * @author wangtaotao
 * @date 2023/3/18
 */
public final class ResponseJson extends HashMap<String, Object> {
    private static final long serialVersionUID = 8228855120231075016L;

    /**
     * 默认构造函数私有化
     */
    private ResponseJson() {
        put("code", YqgResponseEnum.SUCCESS.getCode());
        put("message", YqgResponseEnum.SUCCESS.getMessage());
    }

    /**
     * 重新设置提示信息
     *
     * @param msg 提示信息
     * @return this object
     */
    public ResponseJson setMsg(String msg) {
        this.put("message", msg);
        return this;
    }

    /**
     * 错误-消息返回体设置
     *
     * @param code 错误状态码
     * @param msg  错误提示信息
     * @return this object
     */
    public static ResponseJson error(Integer code, String msg) {
        ResponseJson ans = new ResponseJson();
        ans.put("code", code);
        ans.put("message", msg);
        return ans;
    }

    /**
     * 错误-消息返回体设置
     *
     * @param msg 错误提示信息
     * @return this object
     */
    public static ResponseJson error(String msg) {
        return error(YqgResponseEnum.SYSTEM_ERROR.getCode(), msg);
    }

    /**
     * 错误-信息返回体设置，默认错误码和错误提示
     *
     * @return this object
     */
    public static ResponseJson error() {
        return error(YqgResponseEnum.SYSTEM_ERROR.getCode(), YqgResponseEnum.SYSTEM_ERROR.getMessage());
    }

    /**
     * 错误-信息返回体设置，返回信息状态定义
     *
     * @return this object
     */
    public static ResponseJson error(YqgResponseEnum responseEnum) {
        return error(responseEnum.getCode(), responseEnum.getMessage());
    }

    /**
     * 成功-信息返回体设置
     *
     * @param data 响应数据
     * @return the object with response data
     */

    public static ResponseJson ok(Object data) {
        ResponseJson ans = new ResponseJson();
        if (data != null) {
            ans.put("data", data);
        }
        return ans;
    }

    /**
     * 成功-信息返回体设置 （无响应数据）
     *
     * @return this object without response data
     */
    public static ResponseJson ok() {
        return new ResponseJson();
    }

}