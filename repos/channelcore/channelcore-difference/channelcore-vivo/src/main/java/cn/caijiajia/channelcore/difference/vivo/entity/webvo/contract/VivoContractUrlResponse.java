package cn.caijiajia.channelcore.difference.vivo.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoContractUrlResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 1253948126009563617L;

    /**
     * vivo用户ID
     **/
    private String openId;

    /**
     * vivo用户的授信申请案件编号（授信场景为空）
     **/
    private String creditRefNo;

    /**
     * 协议信息
     **/
    private List<ProtocolInfo> protocolInfo;


    /**
     * 协议获取完成时间
     **/
    private Date partnerBusinessTime;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProtocolInfo{
        /**
         * 对应入参的协议类型
         * 060001: 用户服务协议
         * 060002: 个人综合信息授权书
         * 060003: 个人征信查询授权书
         * 060004：委托保证合同
         * 060005：综合授信合同
         * 060006：苏宁消费贷个人借款合同
         * 060007：易付宝服务协议
         * 060008：易付宝快捷支付服务及关联服务协议
         * 060009：易付宝隐私政策
         * 060010：易购会员章程
         **/
        private String protocolType;

        /**
         * 协议名称
         **/
        private String protocolName;

        /**
         * 协议链接
         **/
        private String protocolUrl;

        /**
         * 00：正常
         * 01：已过期
         **/
        private String status;


        /**
         * 协议展示方式
         *
         **/
        private Integer displayMode;


        /** 合同code  */
        private String templateCode;


    }



}
