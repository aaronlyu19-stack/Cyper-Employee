package cn.caijiajia.channelcoreapi.domain.card;

import cn.caijiajia.channelcoreapi.constants.card.CardTypeEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 无码绑卡
 *
 * @author wuqingwu
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class SyncCardDataBO {
    /**
     * 申请流水号,每次请求唯一
     */
    private String bizSerial;
    /**
     * uid
     */
    private String uid;
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 手机号码
     */
    private String mobile;
    /**
     * 卡号
     */
    private String cardNo;
    /**
     * 卡类型
     */
    private CardTypeEnum cardType;
    /**
     * 身份证号
     */
    private String identificationNo;
    /**
     * 所属渠道
     */
    private String channel;
    /**
     * 协议信息
     */
    private List<ContractBO> contractBoList;



}
