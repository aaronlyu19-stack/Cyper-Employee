package cn.caijiajia.payment.service.merchpay.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.JointMerchPayPartyCodeEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.req.JointMerchPayConfigInfo;
import cn.caijiajia.payment.common.req.JointMerchPayDetail;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.merchpay.JointMerchPayDetailInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.JointMerchPayDetailInfoOutput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayApplyInput;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.repository.manager.master.impl.TransLogXdRepository;
import cn.caijiajia.payment.repository.manager.master.impl.TransShareLogXdRepository;
import cn.caijiajia.payment.service.base.BaseMockTest;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class MerchPayServiceImplTest  extends BaseMockTest {

    @InjectMocks
    private MerchPayServiceImpl merchPayServiceImpl;

    @Mock
    private BankInfoService bankInfoService;

    @Mock
    private TransShareLogXdRepository transShareLogXdRepository;

    @Mock
    private TransLogXdRepository transLogXdRepository;

    @Test
    public void testFullBankCardInfo() {
        MerchPayApplyInput merchPayApplyInput = new MerchPayApplyInput();
        MerchPayTransInfo merchPayTransInfo = new MerchPayTransInfo();
        merchPayTransInfo.setAccountTypeEnum(AccountTypeEnum.TO_P);
        merchPayApplyInput.setMerchPayTransInfo(merchPayTransInfo);

        MerchPayPayeeInfo merchPayPayeeInfo = new MerchPayPayeeInfo();
        merchPayPayeeInfo.setPayeeCardNo("6014800000000001");
        merchPayTransInfo.setPayToolEnum(PayToolEnum.DEBIT_CARD);
        merchPayApplyInput.setMerchPayPayeeInfo(merchPayPayeeInfo);

        when(bankInfoService.getCardInfo(Mockito.any(), Mockito.any(CardTypeEnum.class), Mockito.anyBoolean(), Mockito.anyBoolean())).thenThrow(new CjjClientException());

        merchPayServiceImpl.fullBankCardInfo(merchPayApplyInput);

        assertTrue(Objects.isNull(merchPayApplyInput.getMerchPayPayeeInfo().getCardBinBoFullParam()));
    }

    private MerchPayServiceImpl merchPayService2 = new MerchPayServiceImpl();

    @Test
    public void buildJointMerchPayDetail_EmptyInput_ReturnsEmptyList() {
        // Test empty input lists
        List<JointMerchPayDetail> result1 = merchPayService2.buildJointMerchPayDetail(null, null);
        assertTrue(CollectionUtils.isEmpty(result1));

        List<JointMerchPayDetail> result2 = merchPayService2.buildJointMerchPayDetail(Collections.emptyList(), Collections.emptyList());
        assertTrue(CollectionUtils.isEmpty(result2));

        List<JointMerchPayDetail> result3 = merchPayService2.buildJointMerchPayDetail(null, createConfigList());
        assertTrue(CollectionUtils.isEmpty(result3));

        List<JointMerchPayDetail> result4 = merchPayService2.buildJointMerchPayDetail(createDetailList(), null);
        assertTrue(CollectionUtils.isEmpty(result4));
    }

    @Test
    public void buildJointMerchPayDetail_ValidInput_UpdatesMerchantIds() {
        // Prepare test data
        List<JointMerchPayDetail> detailList = createDetailList();
        List<JointMerchPayConfigInfo> configList = createConfigList();

        // Execute
        List<JointMerchPayDetail> result = merchPayService2.buildJointMerchPayDetail(detailList, configList);

        // Verify
        assertFalse(CollectionUtils.isEmpty(result));
        assertEquals(2, result.size());

        // Check merchant IDs were updated correctly
        result.forEach(detail -> {
            if (detail.getMerchPayPartyCodeEnum() == JointMerchPayPartyCodeEnum.XD) {
                assertEquals("MERCHANT_XD", detail.getMerchantId());
            } else if (detail.getMerchPayPartyCodeEnum() == JointMerchPayPartyCodeEnum.BANK) {
                assertEquals("MERCHANT_BANK", detail.getMerchantId());
            }
        });
    }

    @Test
    public void buildJointMerchPayDetail_ConfigMissingForSomeParties_OnlyUpdatesAvailable() {
        // Prepare test data with one missing config
        List<JointMerchPayDetail> detailList = createDetailList();
        List<JointMerchPayConfigInfo> configList = new ArrayList<>();
        configList.add(new JointMerchPayConfigInfo(JointMerchPayPartyCodeEnum.XD, "XD"));

        // Execute
        List<JointMerchPayDetail> result = merchPayService2.buildJointMerchPayDetail(detailList, configList);

        // Verify
        assertFalse(CollectionUtils.isEmpty(result));
        assertEquals(2, result.size());

        // Check only PARTY_A was updated
        result.forEach(detail -> {
            if (detail.getMerchPayPartyCodeEnum() == JointMerchPayPartyCodeEnum.XD) {
                assertEquals("XD", detail.getMerchantId());
            }
        });
    }

    @Test
    public void saveJointPayDetail_WhenInputIsValidAndEntityTypeIsXD_ShouldSaveSuccessfully() {
        // Arrange
        JointMerchPayDetailInfoInput input = createValidInput(EntityTypeEnum.XD);
        when(transShareLogXdRepository.listByTransLogTransSerial(anyString(), anyString(), any(TransResultStatus.class))).thenReturn(Collections.emptyList());
        when(transLogXdRepository.getTransByTransSerial(anyString())).thenReturn(createFinalStatusTransLog());
        when(transShareLogXdRepository.batchInsert(any())).thenReturn(1);

        // Act
        JointMerchPayDetailInfoOutput output = merchPayServiceImpl.saveJointPayDetail(input);

        // Assert
        assertNotNull(output);
        verify(transShareLogXdRepository, times(1)).batchInsert(any());
    }

    @Test
    public void saveJointPayDetail_WhenEntityTypeIsNotXD_ShouldReturnNull() {
        // Arrange
        JointMerchPayDetailInfoInput input = createValidInput(EntityTypeEnum.SH);

        // Act
        JointMerchPayDetailInfoOutput output = merchPayServiceImpl.saveJointPayDetail(input);

        // Assert
        assertNull(output);
    }

    @Test
    public void saveJointPayDetail_WhenTransSerialAlreadyExists_ShouldReturnNull() {
        // Arrange
        JointMerchPayDetailInfoInput input = createValidInput(EntityTypeEnum.XD);
        when(transShareLogXdRepository.listByTransLogTransSerial(anyString(), anyString(), any(TransResultStatus.class)))
                .thenReturn(Collections.singletonList(new TransShareLogInfo()));

        // Act
        JointMerchPayDetailInfoOutput output = merchPayServiceImpl.saveJointPayDetail(input);

        // Assert
        assertNull(output);
    }

    @Test
    public void saveJointPayDetail_WhenTransLogNotExist_ShouldReturnNull() {
        // Arrange
        JointMerchPayDetailInfoInput input = createValidInput(EntityTypeEnum.XD);
        when(transShareLogXdRepository.listByTransLogTransSerial(anyString(), anyString(), any(TransResultStatus.class))).thenReturn(Collections.emptyList());
        when(transLogXdRepository.getTransByTransSerial(anyString())).thenReturn(null);

        // Act
        JointMerchPayDetailInfoOutput output = merchPayServiceImpl.saveJointPayDetail(input);

        // Assert
        assertNull(output);
    }

    @Test
    public void saveJointPayDetail_WhenTransLogNotFinalStatus_ShouldReturnNull() {
        // Arrange
        JointMerchPayDetailInfoInput input = createValidInput(EntityTypeEnum.XD);
        when(transShareLogXdRepository.listByTransLogTransSerial(anyString(), anyString(), any(TransResultStatus.class))).thenReturn(Collections.emptyList());
        when(transLogXdRepository.getTransByTransSerial(anyString())).thenReturn(createNonFinalStatusTransLog());

        // Act
        JointMerchPayDetailInfoOutput output = merchPayServiceImpl.saveJointPayDetail(input);

        // Assert
        assertNull(output);
    }

    @Test
    public void testAliPayRefundBizSerial() {
        List<PaymentTransInfo> paymentTransInfoDBMerchPayList = new ArrayList<>();
        PaymentTransInfo paymentTransInfoUserPayDB = new PaymentTransInfo();
        String bizSerialTest = "1234567890-test";
        paymentTransInfoUserPayDB.setBizSerial(bizSerialTest);
        String bizSerial = CollectionUtils.isEmpty(paymentTransInfoDBMerchPayList) ? StringUtils.join(paymentTransInfoUserPayDB.getBizSerial(), "-", 0) : StringUtils.join(paymentTransInfoUserPayDB.getBizSerial(), "-", paymentTransInfoDBMerchPayList.size());

        assertEquals(bizSerialTest + "-0", bizSerial);
    }

    private JointMerchPayDetailInfoInput createValidInput(EntityTypeEnum entityType) {
        JointMerchPayDetailInfoInput jointMerchPayDetailInfoInput = buildJointMerchPayDetailInfoInput();
        jointMerchPayDetailInfoInput.setEntityTypeEnum(entityType);
        return jointMerchPayDetailInfoInput;
    }

    private TransLogInfo createFinalStatusTransLog() {
        TransLogInfo transLog = new TransLogInfo();
        transLog.setResult(TransResultStatus.SUCCESS); // Assuming SUCCESS is a final status
        return transLog;
    }

    private TransLogInfo createNonFinalStatusTransLog() {
        TransLogInfo transLog = new TransLogInfo();
        transLog.setResult(TransResultStatus.UNKNOWN); // Assuming PROCESSING is not a final status
        return transLog;
    }

    private List<JointMerchPayDetail> createDetailList() {
        List<JointMerchPayDetail> list = new ArrayList<>();
        list.add(new JointMerchPayDetail(JointMerchPayPartyCodeEnum.XD, "", 1000));
        list.add(new JointMerchPayDetail(JointMerchPayPartyCodeEnum.BANK, "", 2000));
        return list;
    }

    private List<JointMerchPayConfigInfo> createConfigList() {
        List<JointMerchPayConfigInfo> list = new ArrayList<>();
        list.add(new JointMerchPayConfigInfo(JointMerchPayPartyCodeEnum.XD, "MERCHANT_XD"));
        list.add(new JointMerchPayConfigInfo(JointMerchPayPartyCodeEnum.BANK, "MERCHANT_BANK"));
        return list;
    }

    private JointMerchPayDetailInfoInput buildJointMerchPayDetailInfoInput() {
        String jsonString = toJsonString("mockData/merchpay/JointMerchInfoDetail.json");
        return JSONObject.parseObject(jsonString, JointMerchPayDetailInfoInput.class);
    }
}
