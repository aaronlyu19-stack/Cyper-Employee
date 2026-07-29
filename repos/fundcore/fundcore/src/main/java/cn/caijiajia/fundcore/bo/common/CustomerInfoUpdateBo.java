package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.feign.obtiandata.resp.user.UserApplyInfoResp;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 客户信息变更 BO
 *
 * @author liuchenglong
 * @date 2021/08/02/4:13 下午
 */
@Data(staticConstructor = "build")
@Accessors(chain = true)
public class CustomerInfoUpdateBo {

    /**
     * 用户 uid
     */
    private String uid;

    /**
     * 用户姓名
     */
    private String name;

    /**
     * 用户手机号
     */
    private String mobile;

    /**
     * 居住地址
     */
    private String address;

    /**
     * 身份证地址
     */
    private String identAddress;

    /**
     * 用户性别：男or女
     */
    private String sex;

    /**
     * 证件号码
     */
    private String identificationNo;

    /**
     * 证件类型
     */
    private String identificationType;

    /**
     * 证件有效期
     * 格式：yyyy.MM.dd-yyyy.MM.dd
     * yyyy.MM.dd-长期
     */
    private String cardValidDate;

    /**
     * 身份证有效期开始时间,格式yyyy.MM.dd
     */
    private String cardValidDateBegin;

    /**
     * 身份证有效期结束时间,格式yyyy.MM.dd 或长期
     */
    private String cardValidDateEnd;

    /**
     * 国籍
     */
    private String nationality;

    /**
     * 职业code
     */
    private String occupationCode;

    /**
     * 职业信息
     */
    private String occupationDesc;

    /**
     * 用户取数信息，需要自己手动查询放入，方可使用
     */
    private UserApplyInfoResp userObtainInfo;

    /**
     * 授信申请号
     */
    private String creditApplyNo;

    /**
     * 婚姻状况
     */
    private String marriage;

    /**
     * 学历
     */
    private String academic;

    /**
     * 工作单位
     */
    private String companyName;

    /**
     * 业务流水号
     */
    private String applyNo;

    /**
     * 签发单位
     */
    private String issueGroup;

    /**
     * 变更事件类型，可能是注销/手机号变更/信息变更
     * {@link cn.caijiajia.customercenter.base.enums.CustomerEventType}
     */
    private String eventType;
    /**
     * 学位信息:博士|硕士|学士
     */
    private String degree;

    /**
     *（进件或补件LBS地址）
     */
    private String applyDetailAddress;
    /**
     *（居住地址省市区）
     */
    private String residenceDetailAddress;
    /**
     *（借款居住地址）
     */
    private String lendResidenceDetailAddress;

    /**
     * 邮箱账号
     */
    private String email;

}
