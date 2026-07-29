package cn.caijiajia.fundcore.bo.customerinfo.aibank;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Map;

/**
 * 用户基本信息
 *
 * @author liuchenglong
 * @date 2021/07/30/3:00 下午
 */
@Data(staticConstructor = "build")
@Accessors(chain = true)
public class AiBankClientBasicInfo {

    /**
     * 婚姻状况
     * D	离婚
     * M	已婚
     * S	单身
     * W	丧偶
     * <p>
     * 示例值：M
     */
    private String maritalStatus;

    /**
     * 学历
     * 1	博士后
     * 2	博士
     * 3	硕士
     * 4	研究生
     * 5	大学本科
     * 6	大学专科
     * 7	高中/职中/大专
     * 8	初中
     * 9	小学
     * 99	未知
     * <p>
     * 示例值：3
     */
    private String highestEducation;

    /**
     * 居住地址
     */
    private String address;

    /**
     * 月均收入，单位：元
     */
    private String monSalary;

    /**
     * 公司名称
     */
    private String employerName;

    /**
     * 所属行业
     * 110	内资-国有全资
     * 120	内资-集体全资
     * 130	内资-股份合作
     * 141	内资-联营-国有联营
     * 142	内资-联营-集体联营
     * 143	内资-联营-国有与集体联营
     * 149	内资-联营-其他联营
     * 151	内资-有限责任（公司）-国有独资（公司）
     * 152	内资-有限责任（公司）-其他有限责任（公司）
     * 160	内资-股份有限（公司）
     * 171	内资-私有（私营）-独资
     * 172	内资-私有（私营）-合伙
     * 173	内资-私有（私营）-有限责任（公司）
     * 174	内资-私有（私营）-股份有限（公司）
     * 175	内资-个体经营
     * 176	内资-其他私有
     * 190	内资-其他内资
     * 210	港澳台投资-内地和港澳台合资
     * 220	港澳台投资-内地和港澳台合作
     * 230	港澳台投资-港澳台独资
     * 240	港澳台投资-港澳台投资股份有限（公司）
     * 250	港澳台投资-其他港澳台投资
     * 310	国外投资-中外合资
     * 320	国外投资-中外合作
     * 330	国外投资-外资独资
     * 340	国外投资-国外投资股份有限（公司）
     * 350	国外投资-其他国外投资
     * 400	个体经营
     * 410	个体经营－个体户
     * 420	个体经营－个人合伙
     * 500	国家党政机关
     * 510	事业单位
     * 600	军队
     * 700	社会团体
     * 810	境外公司-外资公司
     * 820	境外公司-中资公司
     * 830	境外公司-金融机构
     * 900	外国政府
     * <p>
     * 示例值：130
     */
    private String industryBelongType;

    /**
     * 公司联系信息
     * phone 公司电话
     * address 单位地址
     */
    private Map<String, String> companyContact;

    /**
     * 第一联系人
     * name  联系人姓名
     * phone 联系人手机号
     */
    private Map<String, String> firstContact;

    /**
     * 第二联系人
     * name  联系人姓名
     * phone 联系人手机号
     */
    private Map<String, String> secondContact;

    /**
     * 职业
     * 0	国家机关、党群组织、企业、事业单位负责人
     * 1	专业技术人员
     * ３	办事人员和有关人员
     * ４	商业、服务业人员
     * ５	农、林、牧、渔、水利业生产人员
     * 6	生产、运输设备操作人员及有关人员
     * X	军人
     * <p>
     * 示例值：0
     */
    private String occupationType;

    /**
     * 国籍
     * <p>
     * 示例值：CHN
     */
    private String nationality;

    /**
     * 本人手机号
     */
    private String phone;

}
