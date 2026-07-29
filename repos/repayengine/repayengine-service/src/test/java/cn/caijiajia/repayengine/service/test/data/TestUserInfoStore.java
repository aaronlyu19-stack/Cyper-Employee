package cn.caijiajia.repayengine.service.test.data;

import cn.caijiajia.repayengine.service.test.entity.TestUserInfo;

/**
 * 测试用户数据
 *
 * @author liMingLiang
 * @date 2020/8/28
 */
public class TestUserInfoStore {

    public static final TestUserInfo USER_1 = TestUserInfo.builder()
            .uid("11111111-1111-1111-1111-111111111111")
            .name("测试姓名1")
            .idNo("100100191101019999")
            .cardId("cardId_test_1")
            .cardNo("6117111111111111111")
            .bankName("工商银行")
            .build();

    public static final TestUserInfo USER_2 = TestUserInfo.builder()
            .uid("22222222-2222-2222-2222-222222222222")
            .name("测试姓名2")
            .idNo("200200292202029999")
            .cardId("cardId_test_2")
            .cardNo("6227222222222222222")
            .bankName("工商银行")
            .build();

    public static final TestUserInfo USER_3 = TestUserInfo.builder()
            .uid("22222222-2222-2222-2222-222222111111")
            .name("测试姓名")
            .idNo("200200292202029999")
            .cardId("cardId_test_2")
            .cardNo("6227222222222222222")
            .bankName("工商银行")
            .build();

    public static final TestUserInfo USER_PSBCXJ = TestUserInfo.builder()
            .uid("PSBCXJ-2222-2222-2222-222222111111")
            .name("测试姓名")
            .idNo("200200292202029999")
            .cardId("cardId_test_2")
            .cardNo("6227222222222222222")
            .bankName("工商银行")
            .build();

    public static final TestUserInfo USER_DADI = TestUserInfo.builder()
            .uid("33333333-3333-3333-3333-333333333333")
            .name("测试姓名3")
            .idNo("300300393303039999")
            .cardId("cardId_test_3")
            .cardNo("6337333333333333333")
            .bankName("建设银行")
            .build();

    public static final TestUserInfo USER_YUECAI = TestUserInfo.builder()
            .uid("44444444-4444-4444-4444-444444444444")
            .name("测试姓名4")
            .idNo("400400494404049999")
            .cardId("cardId_test_4")
            .cardNo("6447444444444444444")
            .bankName("建设银行")
            .build();

    public static final TestUserInfo USER_FUQIHXB = TestUserInfo.builder()
            .uid("55555555-5555-5555-5555-555555555555")
            .name("测试姓名5")
            .idNo("500500595505059999")
            .cardId("cardId_test_5")
            .cardNo("6557555555555555555")
            .bankName("建设银行")
            .build();

    public static final TestUserInfo USER_FOCUS_LOAN_ZHX = TestUserInfo.builder()
            .uid("FOCUS_LOAN_ZHX_5555-5555-555555555555")
            .name("测试姓名5")
            .idNo("500500595505059999")
            .cardId("cardId_test_5")
            .cardNo("6557555555555555555")
            .bankName("建设银行")
            .build();

    public static final TestUserInfo USER_DCP = TestUserInfo.builder()
            .uid("DCP-2222-2222-2222-222222111111")
            .name("测试姓名")
            .idNo("200200292202029999")
            .cardId("cardId_test_2")
            .cardNo("6227222222222222222")
            .bankName("工商银行")
            .build();


    private TestUserInfoStore() {
    }
}
