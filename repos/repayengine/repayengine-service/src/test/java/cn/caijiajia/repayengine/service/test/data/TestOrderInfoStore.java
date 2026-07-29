package cn.caijiajia.repayengine.service.test.data;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.service.test.entity.TestStageOrderInfo;

/**
 * 测试订单信息
 *
 * @author liMingLiang
 * @date 2020/8/28
 */
public class TestOrderInfoStore {

    public static final TestStageOrderInfo ORDER_1 = TestStageOrderInfo.builder()
            .assetBank(BankEnum.TBJ)
            .assetId(BankEnum.TBJ.name())
            .totalStage(6)
            .excludeWarrantyFee(false)
            .build();

    public static final TestStageOrderInfo ORDER_2 = TestStageOrderInfo.builder()
            .assetBank(BankEnum.FOCUS_LOAN)
            .assetId(BankEnum.FOCUS_LOAN.name())
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();

    public static final TestStageOrderInfo ORDER_3 = TestStageOrderInfo.builder()
            .assetBank(BankEnum.FOCUS_LOAN)
            .assetId(BankEnum.FOCUS_LOAN.name())
            .totalStage(6)
            .excludeWarrantyFee(false)
            .build();

    public static final TestStageOrderInfo ORDER_DADI = TestStageOrderInfo.builder()
            .assetBank(BankEnum.CCICBANK)
            .assetId("FBBANK")
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();

    public static final TestStageOrderInfo ORDER_YUECAI = TestStageOrderInfo.builder()
            .assetBank(BankEnum.YUECAI)
            .assetId("YUECAI")
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();

    public static final TestStageOrderInfo ORDER_FUQIHXB = TestStageOrderInfo.builder()
            .assetBank(BankEnum.FUQIHXB)
            .assetId("FUQIHXB")
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();


    public static final TestStageOrderInfo ORDER_PSBCXJ = TestStageOrderInfo.builder()
            .assetBank(BankEnum.PSBCXJ)
            .assetId("PSBCXJ")
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();

    /**
     * 百信DCP
     */
    public static final TestStageOrderInfo ORDER_DCP_AIBANKDCP = TestStageOrderInfo.builder()
            .assetBank(BankEnum.AIBANKDCP)
            .assetId("AIBANKDCP")
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();
    public static final TestStageOrderInfo ORDER_DCP_FOCUS_LOAN = TestStageOrderInfo.builder()
            .assetBank(BankEnum.FOCUS_LOAN)
            .assetId("FOCUS_LOAN_ZHX")
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();
    public static final TestStageOrderInfo ORDER_DCP_FOCUS_LOAN_ZHX = TestStageOrderInfo.builder()
            .assetBank(BankEnum.FOCUS_LOAN)
            .assetId("FOCUS_LOAN")
            .totalStage(6)
            .excludeWarrantyFee(true)
            .build();

    /**
     * 小贷+担保
     */
    public static final TestStageOrderInfo ORDER_FOCUS_LOAN_ZHX = TestStageOrderInfo.builder()
            .assetBank(BankEnum.FOCUS_LOAN)
            .assetId("FOCUS_LOAN_ZHX")
            .totalStage(6)
            .excludeWarrantyFee(false)
            .build();

    private TestOrderInfoStore() {
    }
}
