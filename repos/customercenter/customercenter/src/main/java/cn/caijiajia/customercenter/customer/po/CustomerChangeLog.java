package cn.caijiajia.customercenter.customer.po;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * 客户信息变更记录
 *
 * @author 林选伟
 * @date 2024/4/24 15:36
 */
@Getter
@Setter
@Table(name = "customer_change_log")
public class CustomerChangeLog {
    /**
     * 主键自增ID
     */
    @Id
    private Long id;
    /**
     * 用户ID
     */
    private String uid;
    /**
     * 业务流水号
     */
    private String bizSerial;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 变更场景:进件、重申、捞回、贷中补件、通用补件、客服修改、人审、资信
     */
    private String scene;
    /**
     * 补身份证、补婚姻、补学历、补收入、补联系人、补地址、补房产、补车辆、补工作、补保险、补工作、补公司、补公积金、绑卡、解绑卡、更新卡、注销
     */
    private String reason;
    /**
     * 新建/更新/追加/删除
     */
    private String action;

    /**
     * 数据识别类型，json 格式
     *  证件信息维护方式：
     *      MANUAL：手填 | OCR：OCR识别 | NFC：NFC识别 | 无变更
     *  关联证件影像OCR识别记录流水
     *  号码信息维护方式：
     *      MANUAL | SIM，获取本机手机号 | 无变更
     *  地址信息维护方式：
     *      MANUAL | LBS，通过定位获取 | 无变更
     */
    private String dataRecognitionType;

    /**
     * 修改前数据
     */
    private String lastInfo;

    /**
     * 修改后数据
     */
    private String currInfo;

    /**
     * 修改系统，比如applycenter
     */
    private String modifyBy;

    /**
     * 操作人
     */
    private String operator;

    /**
     * 处理结果:SUCCESS|ERROR
     */
    private String processResult;

    /**
     * 异常信息
     */
    private String errorMsg;

    /**
     * 创建日期
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
}
