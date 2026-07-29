package cn.caijiajia.fundcore.feign.obtiandata.resp.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author j_gong
 * @date 2018/11/20 3:35 PM
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserApplyInfoResp {
    //用户uid
    private String uid;
    //修改时间戳
    private Long modifyTimestamp;

    //身份证正面
    private String idCardFront;

    //身份证背面
    private String idCardBack;

    //姓名
    private String name;

    //学历
    private String academic;

    //邮箱号
    private String email;

    //婚姻状态
    private String marriage;

    //地址
    private String address;

    //亲密联系人电话
    private String closeMobile;

    //一般联系人
    private String commonMobile;

    //身份证号
    private String identificationNo;

    //信用卡号
    private String creditCardNo;

    //手机号
    private String mobile;

    //生日
    private Date birthday;

    //卡片有效期
    private String cardValidDate;

    //发证机关
    private String issueGroup;

    //身份证地址
    private String identAddress;

    //创建日期
    private Date createdAt;

    //亲密联系人
    private String closeName;

    //一边联系人名字
    private String commonName;

    //省
    private String province;

    //城市
    private String city;

    //地区
    private String countryTown;

    //经度
    private String meridian;

    //纬度
    private String parallel;

    //更新时间
    private Date updatedAt;

    //渠道
    private String channel;

    //资金来源
    private String fundSource;

    //第三方申请信息
    private String thirdApplyInfo;

    private String thirdAuditResultMemo;

    //公司名称
    private String companyName;

    private Integer creditLimit;

    //通讯录个数
    private Integer userContactCount;

    //通讯录中的敏感词个数
    private Integer sensitiveUserContactCount;

    private String product;

    //cjj_id
    private String cjjId;

    //申请手机号
    private String auditMobile;

    private String ip;

    private String bssi;

    private String decisionSetId;

    //性别
    private String sex;

    //民族
    private String nation;

    //申请业务类型
    private String bizType;

    //前后摄像头
    private String cameraMode;

    private String auditTime;

    //绑卡类型
    private String finallyBindCardType;

    //储蓄卡号
    private String debitCardNo;

    //身份证有效期开始时间
    private String cardValidDateBegin;

    //身份证有效期结束时间
    private String cardValidDateEnd;

    //收入
    private Long income;

    //修改人
    private String modifyBy;

    /**
     * 收入下限，单位元
     */
    private Integer incomeLowerLimit;

    /**
     * 收入上限，单位元
     */
    private Integer incomeUpperLimit;

    /**
     * 紧急联系人关系（灰度内使用）
     */
    private String closeRelation;

    /**
     * 一般联系人关系（灰度内使用）
     */
    private String commonRelation;

    /**
     * 收入区间，fundcore自定义
     */
    private String incomeRange;

    //工作/居住地址（借款、预借款的时候其他信息里面的地址）
    private String residence;

    //居住地址(省市区)（个人信息里填入的地址）
    private String residentialAddress;

    //居住详细地址(用户手填)（个人信息里填入的地址）
    private String residentialDetailAddress;

}