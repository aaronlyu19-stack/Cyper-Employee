package cn.caijiajia.customercenter.operation.service.maskRule;

import org.junit.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DataMaskUtilsTest {

    @Test
    public void maskBankCard_ValidInput_ReturnsMaskedBankCard() {
        String bankCard = "1234567890123456";
        String expectedMaskedBankCard = "1234***3456";

        String result = DataMaskUtils.maskBankCard(bankCard);

        assertEquals(expectedMaskedBankCard, result);
    }

    @Test
    public void maskCertificateNo_ValidInput_ReturnsMaskedCertificateNo() {
        String certificateNo = "123456789012345678";
        String expectedMaskedCertificateNo = "123456******5678";

        String result = DataMaskUtils.maskCertificateNo(certificateNo);

        assertEquals(expectedMaskedCertificateNo, result);
    }

    @Test
    public void maskPhone_ValidInput_ReturnsMaskedPhone() {
        String phone = "13800138000";
        String expectedMaskedPhone = "138****8000";

        String result = DataMaskUtils.maskPhone(phone);

        assertEquals(expectedMaskedPhone, result);
    }

    @Test
    public void maskEmail_ValidInput_ReturnsMaskedEmail() {
        String email = "example@example.com";
        String expectedMaskedEmail = "ex***e@example.com";

        String result = DataMaskUtils.maskEmail(email);

        assertEquals(expectedMaskedEmail, result);
    }

    @Test
    public void maskName_ValidInput_ReturnsMaskedName() {
        String name = "张三";
        String expectedMaskedName = "张*";
        String result = DataMaskUtils.maskName(name);

        assertEquals(expectedMaskedName, result);
    }

    @Test
    public void maskCompany_ValidInput_ReturnsMaskedCompany() {
        String company = "北京科技有限公司";
        String expectedMaskedCompany = "北***公司";

        String result = DataMaskUtils.maskCompany(company);

        assertEquals(expectedMaskedCompany, result);
    }

    @Test
    public void maskCompany_ExactlySixChars_ReturnsMaskedCompany() {
        String company = "字科技公司";
        String expectedMaskedCompany = "字*公司";

        String result = DataMaskUtils.maskCompany(company);

        assertEquals(expectedMaskedCompany, result);
    }

    @Test
    public void maskCompany_LessThanSixChars_ReturnsAllMask() {
        String company = "小公司";
        String expectedMaskedCompany = "***";

        String result = DataMaskUtils.maskCompany(company);

        assertEquals(expectedMaskedCompany, result);
    }

    @Test
    public void maskCompany_NullInput_ReturnsNull() {
        String result = DataMaskUtils.maskCompany(null);

        assertEquals(null, result);
    }

    @Test
    public void maskCompany_EmptyInput_ReturnsEmpty() {
        String company = "";
        String result = DataMaskUtils.maskCompany(company);

        assertEquals("", result);
    }

    @Test
    public void maskCompany_BlankInput_ReturnsBlank() {
        String company = "   ";
        String result = DataMaskUtils.maskCompany(company);

        assertEquals("   ", result);
    }

}