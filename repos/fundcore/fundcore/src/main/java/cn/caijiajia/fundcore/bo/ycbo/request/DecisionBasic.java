package cn.caijiajia.fundcore.bo.ycbo.request;

import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * 决策依据JSON
 */
@Getter
@Setter
@Builder
public class DecisionBasic {
    /**
     * 身份证-户籍地址
     */
    private String hbIDAddr;
    /**
     * 身份证-有效期限
     */
    private String hbIDValidDate;
    /**
     * 身份证-民族
     */
    private String hbIDNation;
    /**
     * 身份证-签发机关
     */
    private String hbIDOrgan;
    /**
     * 人脸识别-识别分数
     */
    private String faceRecogScore;
    /**
     * 人脸识别-识别结果
     */
    private String faceRecogResult;
    /**
     * 毕业年限
     */
    private String graduationYears;
    /**
     * 信用卡-卡号
     */
    private String creditNum;
    /**
     * 信用卡-还款日
     */
    private String creditRepayDate;
    /**
     * 信用卡-额度
     */
    private String creditQuota;
    /**
     * 手机品牌
     */
    private String phoneBrand;
    /**
     * 手机型号
     */
    private String phoneModel;
    /**
     * 设备类型
     */
    private String deviceType;
    /**
     * 手机imei
     */
    private String phoneIMEI;
    /**
     * 手机广告标识符IDFA
     */
    private String phoneIDFA;
    /**
     * 系统版本
     */
    private String phoneSysVersion;
    /**
     * IP所属地
     */
    private String IPTerritory;
    /**
     * 通讯录联系人数
     */
    private String phoneBookContactNums;
    /**
     * 近3个月总通话时长
     */
    private String phoneContact3MTotalMins;
    /**
     * 运营商归属地
     */
    private String operatorOwnership;
    /**
     * 运营商入网时间
     */
    private String phoneOnLineMins;
    /**
     * 近3个月的通话次数
     */
    private String phoneContact3MTotalCnt;

    @Override
    public String toString() {
        return JSONObject.toJSONString(this);
    }
}