package cn.caijiajia.channelcore.openapi.entity.dxm;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2023/8/18 10:09
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DxmCreditExpanding implements Serializable {
    private static final long serialVersionUID = 7441644908951764765L;
    /**
     * 身份证照片正面
     * 0d352ebb0bece51df700d376d32b5281
     * boskey
     * 授信/用信
     */
    private String idpicture0;
    /**
     * 身份证照片反面
     * 授信/用信
     */
    private String idpicture1;
    /**
     * 活体照片
     * 授信
     */
    private String livingPhoto;
    /**
     * 税后月收入（区间）
     * 01
     * 授信
     *
     * @see cn.caijiajia.channelcore.openapi.constant.dxm.DxmMonthlyIncomeLever
     */
    private String taxMonthlyIncomeSection;
    /**
     * 职业类型（采集客户手填信息）
     * 02
     * 授信
     *
     * @see cn.caijiajia.channelcore.openapi.constant.dxm.DxmCareerType
     */
    private String careerType;
    /**
     * 证件种类
     * 身份证
     * 授信/用信
     */
    private String certTypeF;
    /**
     * ocr识别失效日期
     * 20360401
     * 身份证反面有效期识别，可能存在值是“长期”
     * 授信/用信
     */
    private String ocrExpdate;
    /**
     * ocr识别签发日期
     * 20360401
     * 授信/用信
     */
    private String userOcrSignDateNew;
    /**
     * ocr识别地址
     * 广州市增城区荔城街88号
     * 授信/用信
     */
    private String userOcrAddressNew;
    /**
     * ocr识别签证机关
     * 北京市公安局
     * 授信/用信
     */
    private String userOcrSignOrgNew;
    /**
     * ocr识别民族
     * 汉
     * 授信/用信
     */
    private String dcOCREthnicity;
    /**
     * 性别
     * 授信/用信
     */
    private String sexF;
    /**
     * 国籍
     * CHN-中国
     * 授信/用信
     */
    private String nationalityF;
    /**
     * 贷款用途（循环产品）
     * 01-个人日常消费；
     * 02-房屋装修；
     * 03-旅游出行；
     * 04-在职深造；
     * 05-其他消费
     * 用信
     */
    private String unionLoanUsed;
    /**
     * 紧急联系人电话
     * 用信
     */
    private String contactPhone;
    /**
     * 紧急联系人名称
     * 用信
     */
    private String contactName;
    /**
     * 紧急联系人关系
     * 配偶
     * 父亲
     * 母亲
     * 兄弟姐妹
     * 其他亲属
     * 子女
     * 父母
     * 亲戚
     * 朋友
     * 同事
     * <p>
     * 用信
     */
    private String contactRalation;
    /**
     * 次要紧急联系人电话
     * 用信
     */
    private String userSecondContactPhone;
    /**
     * 次要紧急联系人名称
     * 用信
     */
    private String userSecondContactName;
    /**
     * 次要紧急联系人关系
     * 01：父，02：母，03：兄弟姐妹，04：子女，05：配偶，06：亲戚，07：同事，08：同学，09：朋友
     * 用信
     */
    private String userSecondContactRelation;
    /**
     * 家庭地址（采集客户手填信息）
     * 用信
     */
    private String userHomeAddress;
    /**
     * 单位名称
     * 用信
     */
    private String customerCompanyName;
    /**
     * 单位地址
     * 用信
     */
    private String companyDetailAddress;
    /**
     * 婚姻状态
     * 授信
     *
     * @see cn.caijiajia.channelcore.openapi.constant.dxm.DxmMarriage
     */
    private String userMarriageStatus;
    /**
     * 学历信息
     * 授信
     *
     * @see cn.caijiajia.channelcore.openapi.constant.dxm.DxmEducation
     */
    private String userHighestEducation;
    /**
     * 移动设备识别码
     * 授信
     */
    private String imei;
    /**
     * 移动用户识别码
     * 授信
     */
    private String imsi;
    /**
     * 是否破解
     * 授信
     */
    private String isBreak;
    /**
     * 本地ip
     * 授信
     */
    private String localIp;
    /**
     * 经度
     * 授信
     */
    private String longitude;
    /**
     * 纬度
     * 授信
     */
    private String latitude;
    /**
     * 完整设备信息
     * 手机型号：PBCM30;系统版本：Android 10;宿主app：BaiduWallet
     * 授信
     */
    private String walletUserAgent;
    /**
     * wifi指纹
     * 授信
     */
    private String wifiFinger;
    /**
     * 是否廊桥环境
     * 0: 否，1: 是
     * 授信
     */
    private String ifInLangQiao;
    /**
     * 当前wifi指纹
     * 授信
     */
    private String currWifiFinger;

}

