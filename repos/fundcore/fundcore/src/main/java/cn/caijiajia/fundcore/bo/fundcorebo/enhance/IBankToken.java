package cn.caijiajia.fundcore.bo.fundcorebo.enhance;

/**
 * Created by huangshimin on 2019-10-14.
 */
public interface IBankToken extends IBankAware{

    String getAccessToken();

    void setAccessToken(String token);
}
