package cn.caijiajia.channelcore.entity.webvo.defaults;

import cn.caijiajia.channelcore.entity.entity.ContractInfoVO;
import cn.caijiajia.channelcore.entity.entity.EquitySubItemVO;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;
/**
 * 权益信息
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityInfoQueryResponse extends DefaultResponseBody {

    /**
     * 权益产品名称
     */
    private String productName;

    /**
     * 权益包描述
     */
    private List<String> equityDesc;

    /**
     * 权益介绍详情
     */
    private List<String> equityUrlList;

    /**
     * 权益流水
     */
    private String equityToken;


    /**
     * 权益产品code
     */
    private String productCode;

    /**
     * 权益包票面价格
     */
    private Integer productValue;

    /**
     * 权益包价格
     */
    private Integer amount;

    /**
     * 权益包原始价格
     */
    private Integer originalAmount;

    /**
     * 权益可省金额
     */
    private Integer savingAmount;


    /**
     * 权益特权数量
     */
    private Integer equityNum;


    /**
     * 权益卡有效天数
     */
    private Integer equityValidDays;


    /**
     * 权益包提供主体
     */
    private String equityProvider;

    /**
     * 权益提供主体联系方式
     */
    private String equityProviderContact;

    /**
     * 协议列表
     */
    private List<ContractInfoVO> contractList;

    /**
     * 权益子项列表
     */
    private List<EquitySubItemVO> equitySubItemList;

    /**
     * 对外权益
     */
    private EquitySubItemVO channelEquitySubItem;
}
