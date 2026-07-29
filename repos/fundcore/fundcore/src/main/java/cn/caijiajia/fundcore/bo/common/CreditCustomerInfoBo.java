package cn.caijiajia.fundcore.bo.common;

import com.alibaba.fastjson.JSONObject;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCustomerInfoBo {

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 用户手机号
     */
    private String mobile;

    /**
     * 通讯地址
     */
    private String address;
    /**
     * 通讯地址邮编
     */
    private String postCode;
    /**
     * 户籍地址
     */
    private String idAddress;

    /**
     * 用户性别：男or女
     */
    private String sex;

    /**
     * 证件号码
     */
    private String idNo;

    /**
     * 证件类型
     */
    private String idType;


    /**
     * 绑定银行卡行名
     */
    private String bankName;

    /**
     * 绑定银行卡卡号
     */
    private String bankCard;

    /**
     * 国籍
     */
    private String nationality;

    /**
     * 就业状况
     */
    private String occupationDesc;
    /**
     * 职业
     */
    private String occupation;

    /**
     * 单位所属行业
     */
    private String industry;
    /**
     * 学位
     */
    private String degree;

    /**
     * 学历
     */
    private String education;
    /**
     * 利率
     */
    private String rate;

    /**
     * 借款用途
     */
    private String comUseType;


    /**
     * 婚姻状况
     */
    private String mariSts;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}
