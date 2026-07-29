package cn.caijiajia.customercenter.customer.service.events;


import cn.caijiajia.customercenter.base.enums.*;
import cn.caijiajia.customercenter.base.req.customer.*;
import cn.caijiajia.customercenter.base.resp.CustomerEventDto;
import cn.caijiajia.customercenter.customer.producer.CustomerEventBuilder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class CustomerEventBuilderTest {

    @Test
    public void createCustomerEvent_AllFieldsSet_ShouldReturnCorrectEvent() {
        CustomerCreateReq req = CustomerCreateReq.builder()
                .bizSerial("bizSerial")
                .academic(AcademicEnum.BACHELOR)
                .degree(DegreeEnum.BACHELOR)
                .certificateType(CertificateType.ID_CARD)
                .address("address")
                .build();

        CustomerEventDto eventDto = CustomerEventBuilder.createCustomerEvent(req, null);

        assertEquals("bizSerial", eventDto.getEventSerial());
        assertEquals(CustomerEventType.CREATE, eventDto.getEventType());
        assertEquals("address", eventDto.getApplyDetailAddress());
        assertEquals(AcademicEnum.BACHELOR.getDesc(), eventDto.getAcademic());
        assertEquals(DegreeEnum.BACHELOR.getDesc(), eventDto.getDegree());
        assertEquals(CertificateType.ID_CARD.getDesc(), eventDto.getCertificateType());
    }

    @Test
    public void updateCustomerEvent_AllFieldsSet_ShouldReturnCorrectEvent() {
        CustomerUpdateReq req = CustomerUpdateReq.builder()
                .bizSerial("bizSerial")
                .academic(AcademicEnum.BACHELOR)
                .degree(DegreeEnum.BACHELOR)
                .build();

        CustomerEventDto eventDto = CustomerEventBuilder.updateCustomerEvent(req);

        assertEquals("bizSerial", eventDto.getEventSerial());
        assertEquals(CustomerEventType.CHANGE_INFO, eventDto.getEventType());
        assertEquals(AcademicEnum.BACHELOR.getDesc(), eventDto.getAcademic());
        assertEquals(DegreeEnum.BACHELOR.getDesc(), eventDto.getDegree());
    }

    @Test
    public void realNameEvent_RealnameStatusRealname_ShouldReturnCorrectEvent() {
        CustomerRealNameReq req = CustomerRealNameReq.builder()
                .bizSerial("bizSerial")
                .realnameStatus(CustomerRealnameStatus.REALNAME)
                .realnameTime(new Date())
                .build();

        CustomerEventDto eventDto = CustomerEventBuilder.realNameEvent(req);

        assertEquals("bizSerial", eventDto.getEventSerial());
        assertEquals(CustomerEventType.REALNAME, eventDto.getEventType());
        assertEquals(req.getRealnameTime(), eventDto.getEventTime());
    }

    @Test
    public void certificateUpdateEvent_CertificateTypeSet_ShouldReturnCorrectEvent() {
        CustomerCertificateUpdateReq req = CustomerCertificateUpdateReq.builder()
                .bizSerial("bizSerial")
                .certificateType(CertificateType.ID_CARD)
                .build();

        CustomerEventDto eventDto = CustomerEventBuilder.certificateUpdateEvent(req);

        assertEquals("bizSerial", eventDto.getEventSerial());
        assertEquals(CustomerEventType.CHANGE_CERTIFICATE, eventDto.getEventType());
        assertEquals(CertificateType.ID_CARD.getDesc(), eventDto.getCertificateType());
    }

    @Test
    public void statusUpdateEvent_StatusClosed_ShouldReturnCorrectEvent() {
        CustomerStatusReq req = CustomerStatusReq.builder()
                .bizSerial("bizSerial")
                .build();

        CustomerEventDto eventDto = CustomerEventBuilder.statusUpdateEvent(req, CustomerStatusEnum.CLOSED);

        assertEquals("bizSerial", eventDto.getEventSerial());
        assertEquals(CustomerEventType.CLOSE, eventDto.getEventType());
    }
}
