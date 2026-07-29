package cn.caijiajia.payment.service.paychannel.cmbcpay.client.converter;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.req.DirectPayMessageReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpay.resp.DirectPayMessageResp;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.req.DirectPayResultMessageReq;
import cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.xml.directpayresult.resp.DirectPayResultMessageResp;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
@Slf4j
@Service
public class CmbcJaxbConverter {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private final JAXBContext jaxbContext;

    private CmbcJaxbConverter() throws JAXBException {
        List<Class<?>> clzList = Lists.newArrayList(
                DirectPayMessageReq.class,
                DirectPayMessageResp.class,
                DirectPayResultMessageReq.class,
                DirectPayResultMessageResp.class
        );
        jaxbContext = JAXBContext.newInstance(clzList.toArray(new Class[0]));
    }

    public String marshal(Object req, String bizDesc) {
        PAY_LOG.info(LogPayLoad.of("银企直联「" + bizDesc + "」编码前请求", req));
        StringWriter writer = new StringWriter();
        try {
            Marshaller marshaller = jaxbContext.createMarshaller();
            marshaller.marshal(req, writer);
        } catch (JAXBException e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.CMBC_XML_MARSHAL_ERROR, "object:" + JSON.toJSONString(req), e);
        }
        String request = writer.toString();
        PAY_LOG.info("银企直联「" + bizDesc + "」已编码请求：" + request);
        return request;
    }

    public <T> T unmarshal(String response, Class<T> clz, String bizDesc) {
        PAY_LOG.info("银企直联「" + bizDesc + "」已编码响应：" + response);
        try {
            XMLStreamReader reader = XMLInputFactory.newInstance().createXMLStreamReader(new StringReader(response));
            return jaxbContext.createUnmarshaller().unmarshal(reader, clz).getValue();
        } catch (XMLStreamException | JAXBException e) {
            PAY_LOG.error(e, ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR.getMsg());
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR, response, e);
        }
    }
}
