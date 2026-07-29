package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.applycenter.common.req.collect.CustomerReq;
import cn.caijiajia.applycenter.feignclient.ApplycenterFeignClient;
import cn.caijiajia.channelcoreapi.domain.credit.IdentificationInfo;
import cn.caijiajia.channelcoreapi.domain.lend.LendSubmitBO;
import cn.caijiajia.channelcoreapi.integration.applycenter.impl.HbApplyCenterDelegator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * HbApplyCenterDelegator 单元测试
 *
 * @author liuchenglong
 * @date 2025-09-16 09:56
 */
@ExtendWith(MockitoExtension.class)
class HbApplyCenterDelegatorTest {

    @InjectMocks
    private HbApplyCenterDelegator delegator;

    @Mock
    private ApplycenterFeignClient applycenterFeignClient;


    /**
     * TC001: lendSubmitBO == null，应直接返回
     */
    @Test
    void supplementInfoV1_whenLendSubmitBOIsNull_shouldDoNothing() {
        // Act
        delegator.supplementInfoV1(null);

        // Verify
        verifyNoInteractions(applycenterFeignClient);
    }


    /**
     * TC002: identificationInfo 不为 null，name 非空，validDate 为 null，应调用远程接口但不设置有效期
     */
    @Test
    void supplementInfoV1_whenValidDateIsNull_shouldCallRemoteWithoutValidDate() {

        IdentificationInfo info = new IdentificationInfo();
        info.setName("张三");
        info.setValidDate(null);
        info.setIdentificationNo("110101199001011234");

        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setIdentificationInfo(info);
        lendSubmitBO.setUid("uid123");
        lendSubmitBO.setChannel("channel123");

        doNothing().when(applycenterFeignClient).supplementInfoV1(any(CustomerReq.class));

        // Act
        delegator.supplementInfoV1(lendSubmitBO);

        // Verify
        ArgumentCaptor<CustomerReq> captor = ArgumentCaptor.forClass(CustomerReq.class);
        verify(applycenterFeignClient).supplementInfoV1(captor.capture());

        CustomerReq req = captor.getValue();
        assert req.getUid().equals("uid123");
        assert req.getName().equals("张三");
        assert req.getCertificateNo().equals("110101199001011234");
        assert req.getCertificateValidFrom() == null;
        assert req.getCertificateValidTo() == null;
    }

    /**
     * TC003: identificationInfo 不为 null，name 非空，validDate 正常，应调用远程接口并设置有效期
     */
    @Test
    void supplementInfoV1_whenValidDateIsNormal_shouldCallRemoteWithValidDate() {
        // Arrange
        IdentificationInfo info = new IdentificationInfo();
        info.setName("张三");
        info.setValidDate("2020.01.01-2030.01.01");
        info.setIdentificationNo("110101199001011234");

        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setIdentificationInfo(info);
        lendSubmitBO.setUid("uid123");
        lendSubmitBO.setChannel("channel123");

        doNothing().when(applycenterFeignClient).supplementInfoV1(any(CustomerReq.class));

        // Act
        delegator.supplementInfoV1(lendSubmitBO);

        // Verify
        ArgumentCaptor<CustomerReq> captor = ArgumentCaptor.forClass(CustomerReq.class);
        verify(applycenterFeignClient).supplementInfoV1(captor.capture());

        CustomerReq req = captor.getValue();
        assert req.getUid().equals("uid123");
        assert req.getName().equals("张三");
        assert req.getCertificateNo().equals("110101199001011234");
        assert req.getCertificateValidFrom().equals("2020.01.01");
        assert req.getCertificateValidTo().equals("2030.01.01");
    }

    /**
     * TC004: identificationInfo 不为 null，name 非空，validDate 为长期，应调用远程接口并设置长期值
     */
    @Test
    void supplementInfoV1_whenValidDateIsLongTerm_shouldCallRemoteWithLongTermValue() {
        // Arrange
        IdentificationInfo info = new IdentificationInfo();
        info.setName("张三");
        info.setValidDate("2020.01.01-长期");
        info.setIdentificationNo("110101199001011234");

        LendSubmitBO lendSubmitBO = new LendSubmitBO();
        lendSubmitBO.setIdentificationInfo(info);
        lendSubmitBO.setUid("uid123");
        lendSubmitBO.setChannel("channel123");

        doNothing().when(applycenterFeignClient).supplementInfoV1(any(CustomerReq.class));

        // Act
        delegator.supplementInfoV1(lendSubmitBO);

        // Verify
        ArgumentCaptor<CustomerReq> captor = ArgumentCaptor.forClass(CustomerReq.class);
        verify(applycenterFeignClient).supplementInfoV1(captor.capture());

        CustomerReq req = captor.getValue();
        assert req.getUid().equals("uid123");
        assert req.getName().equals("张三");
        assert req.getCertificateNo().equals("110101199001011234");
        assert req.getCertificateValidFrom().equals("2020.01.01");
        assert req.getCertificateValidTo().equals("2999.12.31");
    }
}
