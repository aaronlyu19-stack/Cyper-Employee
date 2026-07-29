package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.resp;

/**
 * @author liMingLiang
 * @date 2019/10/17
 */
public interface IBaoFooUserPayResp {

    String getRespCode();

    void setRespCode(String respCode);

    String getRespMsg();

    String getTransNo();

    String getOrderStatus();
}
