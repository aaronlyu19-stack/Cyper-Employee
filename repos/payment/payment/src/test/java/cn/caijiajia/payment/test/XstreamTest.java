package cn.caijiajia.payment.test;


import cn.caijiajia.payment.bo.baifubao.PayQueryResultBo;
import com.thoughtworks.xstream.XStream;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;

@Ignore
public class XstreamTest {

    private XStream xStream;

    @Before
    public void before() {
        xStream = new XStream();
        xStream.processAnnotations(PayQueryResultBo.class);
    }

    @Test
    public void fromXmlTest() {
        String str = "<?xmlversion=\"1.0\"encoding=\"GBK\"?><response><query_status>0</query_status><sign>7D6C167DCE83AD23AD22851792D77F65</sign><sign_method>1</sign_method><sp_no>1234567890</sp_no><order_no>20080808123456123456</order_no><bfb_order_no>20080808BFB20080808123456123456</bfb_order_no><bfb_order_create_time>20080808080808</bfb_order_create_time><pay_time>20080808090909</pay_time><pay_type>3</pay_type><bank_no>201</bank_no><goods_name>使用百度钱包支付的商品</goods_name><unit_amount>1000</unit_amount><unit_count>2</unit_count><transport_amount>500</transport_amount><total_amount>2500</total_amount><fee_amount>0</fee_amount><currency>1</currency><buyer_sp_username>jarfield</buyer_sp_username><pay_result>1</pay_result></response>";
        Object o = (PayQueryResultBo)xStream.fromXML(str);

    }
}
