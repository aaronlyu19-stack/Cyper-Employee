package cn.caijiajia.customeroperation.common.req;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * personas中请求参数
 *
 * @author 付晓飞
 * @date 2024/7/29 下午4:56
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PersonasUserApplyReq {

    //身份证正面
    private String idCardFront;

    //身份证背面
    private String idCardBack;

    // 收入枚举
    private String incomeEnum;

    //信用卡号
    private String creditCardNo;

    //资金来源
    private String fundSource;

    //第三方申请信息
    private String thirdApplyInfo;

    private String thirdAuditResultMemo;

    private Integer creditLimit;

    //通讯录个数
    private Integer userContactCount;

    //通讯录中的敏感词个数
    private Integer sensitiveUserContactCount;

    private String product;

    //cjj_id
    private String cjjId;

    private String ip;
    private String ipType;

    private String bssi;

    private String decisionSetId;

    //申请业务类型
    private String bizType;

    //前后摄像头
    private String cameraMode;

    private Date auditTime;

    //绑卡类型
    private String finallyBindCardType;

    //储蓄卡号
    private String debitCardNo;


    private String lastInfo;

    private String currentInfo;

    private Date operateAt;

    private String auditor;

    private Date auditAt;

    //客群编号
    private String customerGroupCode;

    //客群版本
    private String customerGroupVersion;

    //身份证照片来源
    private String idCardSupplier;

    //职业的code
    private String occupationCode;

    // 数据来源场景。
    private String scene;

    //亲密联系人电话
    private String closeMobile;

    //一般联系人
    private String commonMobile;

    //亲密联系人
    private String closeName;

    //一边联系人名字
    private String commonName;
}
