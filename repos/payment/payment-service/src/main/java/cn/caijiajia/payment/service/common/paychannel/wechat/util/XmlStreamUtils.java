package cn.caijiajia.payment.service.common.paychannel.wechat.util;

import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.DomDriver;
import com.thoughtworks.xstream.io.xml.XmlFriendlyNameCoder;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @author liMingLiang
 * @date 2019/10/29
 */
public class XmlStreamUtils {

    private static final ConcurrentHashMap<String, XStream> X_STREAM_OBJ = new ConcurrentHashMap<>();

    private XmlStreamUtils() {
    }

    public static String toXmlStr(Object reqObj) {
        XStream xStream = getXStreamObj(reqObj.getClass());
        xStream.processAnnotations(reqObj.getClass());
        return xStream.toXML(reqObj);
    }

    public static <T> T parseXmlStr(Class<T> clz, String result) {
        XStream xStream = getXStreamObj(clz);
        xStream.processAnnotations(clz);
        return (T) xStream.fromXML(result);
    }

    private static XStream getXStreamObj(Class<?> objName) {
        String key = objName.getName();
        return X_STREAM_OBJ.computeIfAbsent(key, currentKey -> new XStream(new DomDriver("UTF-8", new XmlFriendlyNameCoder("_-", "_"))));
    }
}
