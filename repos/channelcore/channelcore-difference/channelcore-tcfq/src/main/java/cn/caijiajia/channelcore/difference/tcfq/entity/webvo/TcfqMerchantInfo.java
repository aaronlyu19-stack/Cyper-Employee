package cn.caijiajia.channelcore.difference.tcfq.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;


/**
 * <pre>
 * 商户信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/11/24
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TcfqMerchantInfo extends RestFulRequestBody {
    private static final long serialVersionUID = 5973132907860736142L;

    /**
     * 商户ID
     */
    private String merchantId;
    /**
     * 商户名称
     */
    private String merchantName;
    /**
     * 商户地址-省
     */
    private String merchantAddressPro;
    /**
     * 商户地址-市
     */
    private String merchantAddressCity;
    /**
     * 商户地址-区
     */
    private String merchantAddressArea;
    /**
     * 商户地址-详细地址
     */
    private String merchantAddressDetail;
    /**
     * 商户GPS经度
     */
    private String merchantLat;
    /**
     * 商户GPS纬度
     */
    private String merchantLgt;
    /**
     * 商户最早营业日期
     */
    private Long businessEarliestDate;
    /**
     * 商户签约时间
     */
    private Long merchantSignDate;
    /**
     * 商户等级
     */
    private String merchantLevel;
    /**
     * 商户处罚次数
     */
    private Integer merchantPunishNumber;
    /**
     * 营业员ID
     */
    private String salesManId;
    /**
     * 营业员入职日期
     */
    private Long salesManEntryDate;
    /**
     * 营业员签约时间
     */
    private Long salesManSignDate;
    /**
     * 营业员等级
     */
    private String salesManLevel;
    /**
     * 营业员岗位名称
     */
    private String salesManPostName;
    /**
     * 营业员处罚次数
     */
    private Integer salesManPunishNumber;
}
