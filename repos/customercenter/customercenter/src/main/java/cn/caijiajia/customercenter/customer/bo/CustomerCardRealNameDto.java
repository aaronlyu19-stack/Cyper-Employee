package cn.caijiajia.customercenter.customer.bo;

import lombok.Data;

/**
 * 功能: 客户中心卡实名修数DTO
 *
 * @author 刘豪
 * @date 2025/9/23
 */
@Data
public class CustomerCardRealNameDto {

    /**
     * 客户号
     */
    private String customerNo;

    /**
     * 客户uid
     */
    private String uid;

    /**
     * 姓名
     */
    private String name;

    /**
     * 身份证号码
     */
    private String certificateNo;

    /**
     * 卡号
     */
    private String cardId;



}
