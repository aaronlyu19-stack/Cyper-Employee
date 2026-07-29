package cn.caijiajia.customercenter.migration.card.po;

import cn.caijiajia.customercenter.migration.job.datasyn.ISynData;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

/**
 * Title:
 * Description:
 * Copyright: 数禾科技 Copyright(c) 2024-06-24
 *
 * @author firekylin
 */
@Getter
@Setter
@Table(name = "pre_bind_card")
public class PreBindCard implements ISynData {

    /**
     * id
     */
    @Id
    private Integer id;
    /**
     * cardid
     */
    private String cardId;
    /**
     * CREDIT, DEBIT
     */
    private String cardType;
    /**
     * cardno
     */
    private String cardNo;
    /**
     * uid
     */
    private String uid;
    /**
     * mobile
     */
    private String mobile;
    /**
     * 1 - 绑定，0 - 未绑定／已解绑
     */
    private Boolean bindStatus;
    /**
     * 限额
     */
    private Integer creditcardLimit;
    /**
     * 过期日期
     */
    private String creditcardDueDate;
    /**
     * 卡bin
     */
    private String cardBin;
    /**
     * 所有者姓名
     */
    private String ownerName;
    /**
     * 所有者ID
     */
    private String ownerId;
    /**
     * 类型
     */
    private Integer ownerIdType;
    /**
     * app name
     */
    private String fromAppName;
    /**
     * 前端公共参数
     */
    private String commonParam;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 更新时间
     */
    private Date updatedAt;
    /**
     * 卡功能（BALANCE_TRANSFER：还呗PPD: 拍拍贷  TCJR: 甜橙金融  VIVO: VIVO钱包 MEITUAN: 美团 BRYC: 百融云创 WYD: 联通沃易贷 DDJR: 滴滴金融 ELMAPI: 饿了么API ZAXD: 众安小贷 DJQ: 京东借钱 TCKJ: 同城快借 TCFQ: 甜橙分期  SKZX: 360 AQY: 爱奇艺 FQL: 分期乐 YQG: 洋钱罐 XYKD: 小赢卡贷 DXM: 度小满 NWD: 你我）
     */
    private String function;

}
