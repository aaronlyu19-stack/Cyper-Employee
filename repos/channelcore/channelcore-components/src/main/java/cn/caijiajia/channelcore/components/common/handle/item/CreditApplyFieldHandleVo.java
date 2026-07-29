package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.*;

import java.util.Date;
import java.util.List;

/**
 * 授信申请字段映射
 * @author wangtaotao
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditApplyFieldHandleVo {

    /**
     * 月收入
     */
    private String monthlyIncome;
    /**
     * 职业
     */
    private String workType;
    /**
     * 用户学历
     */
    private String education;
    /**
     * 婚姻状况
     */
    private String marriage;
    /**
     * 身份证ocr信息
     */
    private String identityInfo;
    /**
     * 地址信息
     */
    private String addressInfo;
    /**
     * 联系人关系
     */
    private String contactRel;

    /**
     * 性别
     */
    private String gender;

    /**
     * 开始日期
     */
    private String startDate;

    /**
     * 结束日期
     */
    private String endDate;

    /**
     * 设备明细
     */
    private String deviceDetail;

    /**
     * 人脸供应商
     */
    private String supplier;

    /**
     * 年费率(%)
     */
    private List<Float> loanRate;

    /**
     * 民族
     */
    private String nation;

    /**
     * 授信申请结果
     * @see cn.caijiajia.channelcore.enums.RespChannelCoreCode
     */
    private String result;

    /**
     * 用户id
     */
    private String uid;

    /**
     * 外部用户id
     */
    private String userId;

    /**
     * 授信通过时间戳
     */
    private Long approvalTime;

    //授信申请时间
    private Long applyTime;

    /**失效日期 YYYY-MM-DD*/
    private String expireDate;

    private String businessType;

    /**
     * 到期时间
     */
    private Date expiryTime;

    //账户状态
    private String accountStatus;

    //身份证有效期
    private String validDate;

}
