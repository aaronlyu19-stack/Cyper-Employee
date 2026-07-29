package cn.caijiajia.paymentengine.util;

import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.response.base.BaseResp;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/04 14:11
 */
public class RespUtil {

    public static  <T extends BaseResp> T createSuccessResp(T resp){
        resp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
        resp.setMessage(HBCode.HBCODE_SUCCESS_CODE.getMsg());
        return resp;
    }

    public static  <T extends BaseResp> T createDefalutErrorResp(T resp){
        resp.setHbCode(HBCode.HBCODE_DEFAULT_CODE.getCode());
        resp.setMessage(HBCode.HBCODE_DEFAULT_CODE.getMsg());
        return resp;
    }

    public static  <T extends BaseResp> T createDefalutErrorResp(String msg,T resp){
        resp.setHbCode(HBCode.HBCODE_DEFAULT_CODE.getCode());
        resp.setMessage(msg);
        return resp;
    }

    public static  <T extends BaseResp> T createResp(HBCode hbCode, T resp){
        resp.setHbCode(hbCode.getCode());
        resp.setMessage(hbCode.getMsg());
        return resp;
    }

    public static  <T extends BaseResp> T createResp(Integer code,String msg, T resp){
        resp.setHbCode(code);
        resp.setMessage(msg);
        return resp;
    }

    public static BaseResp createBaseResp(Integer code,String msg){
        BaseResp resp = new BaseResp();
        resp.setHbCode(code);
        resp.setMessage(msg);
        return resp;
    }

    public static BaseResp createSuccessResp(){
        BaseResp resp = new BaseResp();
        resp.setHbCode(HBCode.HBCODE_SUCCESS_CODE.getCode());
        resp.setMessage(HBCode.HBCODE_SUCCESS_CODE.getMsg());
        return resp;
    }
}
