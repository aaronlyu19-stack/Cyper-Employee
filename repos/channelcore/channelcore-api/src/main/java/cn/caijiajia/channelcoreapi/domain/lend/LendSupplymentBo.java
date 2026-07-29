package cn.caijiajia.channelcoreapi.domain.lend;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 贷中补件业务对象
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class LendSupplymentBo {
    /**
     * 省
     */
    private String province;
    /**
     * 市
     */
    private String city;
    /**
     * 区
     */
    private String countryTown;
    /**
     * 详细地址
     */
    private String address;
    /**
     * 婚姻状况
     */
    private String marriage;
    /**
     * 学历
     */
    private String academic;
    /**
     * 职业
     */
    private String workType;
    /**
     * 月收入
     */
    private String monthlyIncome;
    /***
     * 公司地址
     */
    private String companyAddress;
    /**
     * 亲密联系人电话
     */
    private String closeMobile;
    /**
     * 亲密联系人姓名
     */
    private String closeName;
    /**
     * 一般联系人电话
     */
    private String commonMobile;
    /**
     * 一般联系人姓名
     */
    private String commonName;
}
