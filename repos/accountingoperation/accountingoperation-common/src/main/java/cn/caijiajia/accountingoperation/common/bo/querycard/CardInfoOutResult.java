package cn.caijiajia.accountingoperation.common.bo.querycard;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/4/9 10:33
 */
@Getter
@Setter
public class CardInfoOutResult {

    /**
     * 用户ID
     */
    private String uid;

    /**
     * 人工扣款标识
     * Y/N
     * messageCode为0000才是Y，其余都会输出N
     */
    private String manualDeductFlag;

    /**
     * 0000：成功
     * 0001：无可扣卡列表
     * 0002：参数异常
     */
    private String messageCode;

    /**
     * 失败原因
     * 成功/无可扣卡列表/参数异常
     */
    private String message;

    /**
     * 扣款组列表
     */
    private List<ManualDeductGroup> manualDeductList;

    @Getter
    @Setter
    public static class ManualDeductGroup {
        /**
         * 银行卡d
         */
        private String cardId;

        /**
         * 扣款组
         */
        private String deductGroup;

        /**
         * 扣款类型
         */
        private String deductExeType;


        /**
         * 扣款组列表
         */
        private List<BizSerialInfo> bizserialList;


    }

    /**
     * 扣款信息
     */
    @Getter
    @Setter
    public static class BizSerialInfo {

        /**
         * 扣款编号
         */
        private String bizserial;

        /**
         * 扣款金额
         */
        private Integer payAmount;

        /**
         * 扣款序号
         */
        private String serialNo;
    }
}
