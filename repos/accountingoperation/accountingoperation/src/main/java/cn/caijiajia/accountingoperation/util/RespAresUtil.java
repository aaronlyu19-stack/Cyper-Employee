package cn.caijiajia.accountingoperation.util;


import cn.caijiajia.accountingoperation.common.constants.AresErrorCodeEnum;
import cn.caijiajia.accountingoperation.common.resp.ares.BaseResp;

/**
 * 响应处理
 *
 * @author: wuqingwu
 * @create: 2025/09/23 19:59
 */
public class RespAresUtil {

    public static BaseResp createBaseSuccessResp(){
        return BaseResp.builder().code(AresErrorCodeEnum.SUCCESS.getCode()).message(AresErrorCodeEnum.SUCCESS.getMsg()).build();
    }

    public static  <T extends BaseResp> T createSuccessResp(T resp){
        resp.setCode(AresErrorCodeEnum.SUCCESS.getCode());
        resp.setMessage(AresErrorCodeEnum.SUCCESS.getMsg());
        return resp;
    }

    public static  <T extends BaseResp> T createDefaultErrorResp(T resp){
        resp.setCode(AresErrorCodeEnum.DEFAULT_ERROR.getCode());
        resp.setMessage(AresErrorCodeEnum.DEFAULT_ERROR.getMsg());
        return resp;
    }

    public static BaseResp createErrorResp(String msg){
        return BaseResp.builder().code(AresErrorCodeEnum.DEFAULT_ERROR.getCode()).message(msg).build();
    }

    public static BaseResp createErrorResp(Integer code, String msg){
        return BaseResp.builder().code(code).message(msg).build();
    }


}
