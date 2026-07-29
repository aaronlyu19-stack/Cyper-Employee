package cn.caijiajia.channelcore.openapi.constant.xykd;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * @author wuxiaoxing
 * @date 2024/9/26 15:28
 */
public class XykdBankCodeTest {

    @Test
    public void codeConvert() {
        String code = XykdBankCode.codeConvert(XykdBankCode.PINGAN.name());
        assertEquals(code,XykdBankCode.PINGAN.getCode());
        code = XykdBankCode.codeConvert(XykdBankCode.SZPAB.name());
        assertEquals(code,XykdBankCode.PINGAN.getCode());
        code = XykdBankCode.codeConvert("1111");
        assertEquals(code,"1111");
    }

    @Test
    public void nameConvert() {
        String name = XykdBankCode.nameConvert(XykdBankCode.PINGAN.getName(),XykdBankCode.PINGAN.name());
        assertEquals(name,XykdBankCode.PINGAN.getName());
        name = XykdBankCode.nameConvert(XykdBankCode.PINGAN.getName(),XykdBankCode.PINGAN.name());
        assertEquals(name,XykdBankCode.PINGAN.getName());
        name = XykdBankCode.nameConvert("1111",XykdBankCode.PINGAN.name());
        assertEquals(name,"1111");
        name = XykdBankCode.nameConvert("",XykdBankCode.PINGAN.name());
        assertEquals(name,XykdBankCode.PINGAN.getName());

    }
}