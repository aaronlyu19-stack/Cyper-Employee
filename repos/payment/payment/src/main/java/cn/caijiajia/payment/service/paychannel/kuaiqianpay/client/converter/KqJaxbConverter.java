package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.converter;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base.MasMessage;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractSignInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractUserPayInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractUserPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractVerifyInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.UserPayInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.UserPayResultInnerReq;
import cn.caijiajia.payment.util.XmlUtils;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.KqBizType;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.JAXBException;
import javax.xml.bind.Marshaller;
import java.io.StringWriter;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-05-21
 */
@Slf4j
@Service
public class KqJaxbConverter {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private final JAXBContext jaxbContext;

    private KqJaxbConverter() throws JAXBException {
        List<Class<?>> clzList = Lists.newArrayList(
                MasMessage.class,
                ContractSignInnerReq.class,
                ContractVerifyInnerReq.class,
                ContractUserPayInnerReq.class,
                ContractUserPayResultInnerReq.class,
                UserPayInnerReq.class,
                UserPayResultInnerReq.class
        );
        jaxbContext = JAXBContext.newInstance(clzList.toArray(new Class[0]));
    }

    public String marshal(MasMessage value) {
        StringWriter writer = new StringWriter();
        try {
            Marshaller marshaller = jaxbContext.createMarshaller();
            marshaller.marshal(value, writer);
        } catch (JAXBException e) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_XML_MARSHAL_ERROR, "object:" + JSON.toJSONString(value));
        }
        String request = writer.toString();
        return request;
    }

    public JSONObject unmarshal(KqBizType obtainKqBizType, String response) {
        PAY_LOG.info("快钱支付「" + obtainKqBizType.getApiDesc() + "」已编码响应：" + response);
        return XmlUtils.convertToJsonObject(response);
    }
}
