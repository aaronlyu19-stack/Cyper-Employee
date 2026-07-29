package cn.caijiajia.payment.service.paychannel.yqb.client.impl.retrofit.iaps;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

/**
 * 平安付互联网收单系统
 * 包含快捷支付签约及验动码
 *
 * @author liMingLiang
 * @date 2019-01-09
 */
public interface YqbIapsService {

    @POST("ffastpay")
    Call<String> signCard(@Body Object o);
}
