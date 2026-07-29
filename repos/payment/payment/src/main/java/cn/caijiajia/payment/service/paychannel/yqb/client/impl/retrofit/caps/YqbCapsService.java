package cn.caijiajia.payment.service.paychannel.yqb.client.impl.retrofit.caps;

import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.req.CapsReq;
import cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp.CapsResp;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * 平安付合作商接入平台
 * 包含域账号注册，信用卡还款，还款交易查询，垫资余额查询等
 *
 * @author liMingLiang
 * @date 2019-01-09
 */
public interface YqbCapsService {

    /**
     * @param req
     * @return
     */
    @POST("caps/request.do")
    Call<CapsResp> creditCard(@Body CapsReq req);
}
