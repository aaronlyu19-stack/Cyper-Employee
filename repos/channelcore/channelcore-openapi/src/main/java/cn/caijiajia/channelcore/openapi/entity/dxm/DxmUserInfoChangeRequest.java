package cn.caijiajia.channelcore.openapi.entity.dxm;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

/**
 * @author wuxiaoxing
 * @date 2024/3/11 17:43
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmUserInfoChangeRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 9206686433500044757L;

    /**
     * 授信申请单号
     */
    private String applyNo;
    /**
     * 变更时间
     * yyyy-MM-dd HH:mm:ss
     */
    private String changeTime;
    /**
     * 身份证号
     */
    private String prcid;
    /**
     * 姓名
     */
    private String name;
    /**
     * 证件类型
     */
    private String cerType;
    /**
     * 证件有效期起始日期
     */
    private String certValidStartDate;
    /**
     * 证件有效期截止日期
     */
    private String certValidEndDate;
    /**
     * 国籍
     */
    private String nationality;
    /**
     * 性别: 01-男;02-女
     */
    private String sex;
    /**
     * 职业
     */
    private String occupation;
    /**
     * 联系地址
     */
    private String address;
    /**
     * 联系电话
     */
    private String phoneNumber;
    /**
     * 联系电话状态 1.正常，2.他人
     * 占用，3.二次放号
     */
    private String phoneStatus;
    /**
     * 扩展字段
     */
    private String expanding;

}
