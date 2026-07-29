package cn.caijiajia.payment.innercommon.httpclientadapter;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/16
 */
public interface IPayGwLiteClient {

    String doPostAllInPayXmlGbk(String payGwApi, String req);

    String doPostFuiouPayForm(String payGwApi, Map<String, String> req);

    String doPostJdPayForm(String payGwApi, Map<String, String> req);

    String doPostChinaPayForm(String payGwApi, Map<String, String> params);

}
