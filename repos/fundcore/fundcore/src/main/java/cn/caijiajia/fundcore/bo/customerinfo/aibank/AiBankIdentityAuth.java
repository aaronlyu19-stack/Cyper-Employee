package cn.caijiajia.fundcore.bo.customerinfo.aibank;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 身份认证信息
 *
 * @author liuchenglong
 * @date 2021/07/30/2:59 下午
 */
@Data(staticConstructor = "build")
@Accessors(chain = true)
public class AiBankIdentityAuth {

    /**
     * 客户姓名
     */
    private String name;

    /**
     * 证件类型
     * 101-身份证
     */
    private String certType;

    /**
     * 证件号码
     */
    private String certNo;

    /**
     * 签发日期
     * <p>
     * 示例值：20230521
     */
    private String issueDate;

    /**
     * 到期日期
     * <p>
     * 居民身份证的有效期限分为5年、10年、20年、长期四种。
     * 	16岁以下的，发给有效期为5年的居民身份证；
     * 	16周岁至25周岁的，发给有效期为10年的居民身份证；
     * 	26周岁至45周岁的，发给有效期为20年的居民身份证；
     * 	46周岁以上的，发给长期有效的居民身份证。
     * 	如证件未记录有效期则设定为21000101，当证件长期有效时为99991231
     * <p>
     * 例如：20180102，
     */
    private String expiredDate;


}
