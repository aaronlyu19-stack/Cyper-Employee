package cn.caijiajia.payment.service.common.paygw;


import cn.caijiajia.payment.domain.bo.common.paygw.FundGwSendReq;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInChinaPayPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.AllInPayPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.BaiduDxmPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.BaoFooPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.ChinaPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.CmbcPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.FuiouPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.JdPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.LianLianPayGwApi;
import cn.caijiajia.payment.service.common.paygw.paychannelapi.NowPayGwApi;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019/9/9
 */
public interface IPayGwClient {

    String doPostAllInChinaPayForm(AllInChinaPayPayGwApi api, Map<String, String> req);

    String doPostPingAnYqbForm(Map<String, String> req);

    String doPostBaiduDxmPayFormGbk(BaiduDxmPayGwApi api, Map<String, String> req);

    String doPostPingAnYqbJson(String req);

    String doPostLianLianPayJson(LianLianPayGwApi api, String req);

    String doPostNowPayForm(NowPayGwApi api, Map<String, String> req);

    String doPostAllInPayXmlGbk(AllInPayPayGwApi api, String req);

    String doPostJdPayForm(JdPayGwApi api, Map<String, String> req);

    String doPostFuiouPayForm(FuiouPayGwApi convert, Map<String, String> req);

    String doPostChinaPayForm(ChinaPayGwApi convert, Map<String, String> req);

    String doPostBaoFooPayForm(BaoFooPayGwApi convert, Map<String, String> req);

    String doPostCmbcPayXml(CmbcPayGwApi api, String req);

    String fundGwSend(FundGwSendReq req);
}
