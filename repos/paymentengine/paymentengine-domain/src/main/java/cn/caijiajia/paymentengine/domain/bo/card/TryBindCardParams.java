package cn.caijiajia.paymentengine.domain.bo.card;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.paymentengine.common.enums.SceneCodeEnum;
import lombok.*;

import java.util.List;
import java.util.Map;


/**
 * @description: 渠道绑卡参数
 * @author: wuqingwu
 * @create: 2021/12/02 13:52
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TryBindCardParams {


    private String verifySerial;

    private String uid;

    private String cardNo;

    private CardTypeEnum cardType;

    private String certificateNo;

    private CertificateType certificateType;

    private String userName;

    private String bankMobile;

    private String bankName;

    /**
     * 场景码
     */
    private SceneCodeEnum sceneCode;
    /**
     * 子场景类型 默认为DEFAULT
     */
    private String subSceneCode;
    /**
     * 资金方
     */
    private BankEnum assetBank;

    /**
     * 资金包
     */
    private String assetId;

    /**
     * 请求来源
     */
    private String requestSource;

    private Map<String,Object> extInfo;

    /**
     * 验证值
     */
    private String verifyValue;

    private String verifyToken;

    /**
     * 指定签约通道   来自资金配置中心
     */
    private List<String> paymentSignChannelList;


    private String loanLifeToken;

    /**
     * 卡所属渠道
     */
    private String cardChannel;
}
