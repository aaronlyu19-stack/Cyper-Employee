package cn.caijiajia.customercenter.customer.service;

import cn.caijiajia.customercenter.base.resp.CheckAddressInfoResp;
import cn.caijiajia.customercenter.base.resp.CheckIdCardValidDateResp;
import cn.caijiajia.customercenter.base.resp.customer.CustomerMainDto;
import cn.caijiajia.personas.common.req.UserApplyInfoReq;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;

import java.util.List;
import java.util.Map;

/**
 * 客户信息OpenApi接口
 *
 * @author 付晓飞
 * @date 2024/5/29 3:53 下午
 */
public interface ICustomerOpenApiService {

    /**
     * 是否为内部员工
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return Y: 是 N: 不是
     */
    String isInternalStaff(String uid, String customerNo);

    /**
     * 根据身份证，计算年龄
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 返回计算后的年龄
     */
    String getAgeByCertificateNo(String uid, String customerNo);

    /**
     * 获取用户身份证有效天数
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 返回具体有效天数
     */
    int getIdNoValidityDay(String uid, String customerNo);

    /**
     * 判断客户姓名是否包含敏感词
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 1 包含 0 不包含 D#999 未知
     */
    String userNameIsExistSensitiveWord(String uid, String customerNo);

    /**
     * 检验身份证有效期
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 验证结果与相关原因
     */
    CheckIdCardValidDateResp checkIdCardInvalidDate(String uid, String customerNo);

    /**
     * 查找审核手机号重复数量
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 还呗和京东审核手机号重复数量
     */
    Map<String, Integer> getSameAuditMobileCount(String uid, String customerNo);

    /**
     * 校验LBS定位是否在国外
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 字符串值为true: 在国外 false: 在国内
     */
    String checkLbsIsAbroad(String uid, String customerNo);

    /**
     * 校验地址是否同时含有乡镇村庄中的两个字及以上
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 身份证地址和LBS地址中的乡镇村庄的校验结果
     */
    CheckAddressInfoResp checkAddressInfoVillage(String uid, String customerNo);

    /**
     * 校验公司名称敏感字段
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 1：存在 0：不存在，作为准入输入项使用
     */
    Integer checkCompanyName(String uid, String customerNo);

    /**
     * 根据当前uid使用的身份证查询未注销的uid个数
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 未注销uid个数
     */
    Integer getActiveCount(String uid, String customerNo);

    /**
     * 根据身份证号查询uid状态
     *
     * @param idCardNumber 身份证号
     * @return key:uid value:客户状态
     * 状态解释：
     *  NO_PASSWORD      ： 正常状态
     *  空字符 “”         ： 正常状态
     *  CLOSED          ： 已注销
     *  CHANGE_MOBILE   ： 被修改手机号
     */
    Map<String,String> getUserStatus(String idCardNumber);


    /**
     * 查询用户实名信息
     *
     * @param uid 用户uid
     * @return 实名信息
     */
    CustomerMainDto getUserInfo(String uid, String customerNo);

    /**
     * 查询用户实名信息
     *
     * @param certificateNo 证件号
     * @param certificateType 证件类型
     * @return 实名信息
     */
    CustomerMainDto getUserInfo(String certificateNo, Integer certificateType);

    /**
     * 校验姓是否合法
     *
     * @param name 姓名
     * @return true:合法 false:不合法
     */
    Boolean isValidLastName(String name);

    /**
     * 校验邮箱格式是否正确
     *
     * @param mail 邮箱
     * @param scene 场景
     * @return true:格式正确 false:格式错误
     */
    void checkMailBox(String mail, String scene);

    /**
     * 查询职业信息枚举列表
     *
     * @return 职业信息枚举
     */
    Map<String,String> getOccupationInfoList();

    /**
     * 调用新客户中心获取客户信息并转换为老客户中心响应(仅输入项使用)
     *
     * @param req 客户信息查询参数
     * @return 客户信息
     */
    List<UserApplyInfoResp> getCustomer(UserApplyInfoReq req);
}
