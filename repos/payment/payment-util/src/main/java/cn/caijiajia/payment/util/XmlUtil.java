package cn.caijiajia.payment.util;

import cn.caijiajia.payment.domain.bo.common.wechat.WechatSandboxBo;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.XmlFriendlyNameCoder;
import com.thoughtworks.xstream.io.xml.XppDriver;

/**
 * Created by qmac on 17/4/7.
 * 生成解析xml工具类
 */
public class XmlUtil {

    public static <T> XStream buildWeChatRequestXml(Class<T> clz) {
        XStream xStream = new XStream(new XppDriver(new XmlFriendlyNameCoder("_-", "_")));
        xStream.processAnnotations(clz);
        xStream.aliasSystemAttribute(null, "class");
        xStream.registerConverter(new XmlConverter());
        return xStream;
    }

    public static <T> XStream genObjectFromXML(Class<T> clz) {
        XStream xStream = new XStream();
        xStream.processAnnotations(clz);
        xStream.ignoreUnknownElements();

        return xStream;
    }

    public static void main(String[] args) {
        String str = "<xml>\n" +
                "  <trade_type><![CDATA[APP]]></trade_type>\n" +
                "  <prepay_id><![CDATA[wx20170410140619982273]]></prepay_id>\n" +
                "  <nonce_str><![CDATA[HU2AND7KETUCAOHV]]></nonce_str>\n" +
                "  <return_code><![CDATA[SUCCESS]]></return_code>\n" +
                "  <err_code_des><![CDATA[ok]]></err_code_des>\n" +
                "  <sign><![CDATA[9112874BE9A9E854AE7C8050F148B9A7]]></sign>\n" +
                "  <mch_id><![CDATA[1432244702]]></mch_id>\n" +
                "  <return_msg><![CDATA[OK]]></return_msg>\n" +
                "  <appid><![CDATA[wx1d8cef8d079e06ce]]></appid>\n" +
                "  <device_info><![CDATA[sandbox]]></device_info>\n" +
                "  <result_code><![CDATA[SUCCESS]]></result_code>\n" +
                "  <err_code><![CDATA[SUCCESS]]></err_code>\n" +
                "</xml>";
        System.out.println(SignUtil.checkSign(str, "091af882242f670d882ffc51c4ed59de"));

        WechatSandboxBo wechatSandboxBo = new WechatSandboxBo();
        wechatSandboxBo.setMchId("1432244702");
        wechatSandboxBo.setNonceStr(RandomUtil.generateUpperString(10));
        wechatSandboxBo.setSign(SignUtil.getWeChatSign(wechatSandboxBo, "9jrq1axoLuRRrYP1nsA9xpn1RWSKSpD1"));
        System.out.println(XmlUtil.buildWeChatRequestXml(WechatSandboxBo.class).toXML(wechatSandboxBo));
    }

}
