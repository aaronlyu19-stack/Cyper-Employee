package cn.caijiajia.payment.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.CharMatcher;
import org.apache.commons.lang3.StringUtils;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.StringReader;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
public class XmlUtils {

    private XmlUtils() {
    }

    /**
     * 将xml文档转换为JSONObject
     */
    public static JSONObject convertToJsonObject(String xmlStr) {
        String x = CharMatcher.javaIsoControl().removeFrom(xmlStr);
        JSONObject json = new JSONObject();
        XMLStreamReader reader;
        try {
            reader = XMLInputFactory.newInstance().createXMLStreamReader(new StringReader(x));
            reader.next();
            String rootName = reader.getName().getLocalPart();
            convertExec(json, rootName, reader);
        } catch (XMLStreamException e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR, xmlStr);
        }
        return json;
    }

    private static void convertExec(JSONObject grandNode, String parentName, XMLStreamReader reader) throws XMLStreamException {
        while (reader.hasNext()) {
            int type = reader.next();
            switch (type) {
                case XMLStreamConstants.START_ELEMENT:
                    String nodeName = reader.getName().getLocalPart();
                    JSONObject parentNode = (JSONObject) grandNode.computeIfAbsent(parentName, a -> new JSONObject());
                    convertExec(parentNode, nodeName, reader);
                    break;
                case XMLStreamConstants.CHARACTERS:
                    String content = StringUtils.trimToNull(reader.getText());
                    grandNode.putIfAbsent(parentName, content);
                    break;
                case XMLStreamConstants.END_ELEMENT:
                    String endNodeName = reader.getName().getLocalPart();
                    if (StringUtils.equals(endNodeName, parentName)) {
                        return;
                    } else {
                        throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR, "dom未闭合错误");
                    }
                default:
            }
        }
    }
}
