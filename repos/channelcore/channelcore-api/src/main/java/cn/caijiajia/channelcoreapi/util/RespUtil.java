package cn.caijiajia.channelcoreapi.util;


import cn.caijiajia.channelcoreapi.api.handler.bean.BaseResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;

/**
 * 响应工具
 *
 * @author: wuqingwu
 * @create: 2025/02/12 18:55
 */
public class RespUtil {


    public static  <T extends BaseResp> T createSuccessResp(T resp){
        resp.setCode(ResponseEnum.SUCCESS.getCode());
        resp.setMsg(ResponseEnum.SUCCESS.getMsg());
        return resp;
    }

    public static  <T extends BaseResp> T createSysErrorResp(T resp){
        resp.setCode(ResponseEnum.SYS_ERROR.getCode());
        resp.setMsg(ResponseEnum.SYS_ERROR.getMsg());
        return resp;
    }

    public static  <T extends BaseResp> T createResp(ResponseEnum responseEnum, T resp){
        if(responseEnum != null){
            resp.setCode(responseEnum.getCode());
            resp.setMsg(responseEnum.getMsg());
            return resp;
        }
        return createSysErrorResp(resp);
    }

    public static  <T extends BaseResp> T createResp(Integer code,String msg, T resp){
        resp.setCode(code);
        resp.setMsg(msg);
        return resp;
    }

}
