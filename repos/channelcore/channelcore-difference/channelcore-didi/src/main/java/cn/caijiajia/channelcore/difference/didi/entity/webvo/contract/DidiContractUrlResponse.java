package cn.caijiajia.channelcore.difference.didi.entity.webvo.contract;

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
public class DidiContractUrlResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 2253948126009563617L;

    /**
     * 协议信息
     **/
    private List<ProtocolInfo> contractList;


    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProtocolInfo{

        /**协议名称 */
        private String contractLabel;

        /**协议内容
         * textType
         * URL:url
         * HTML:html
         *
         * */
        private String contractContent;

        /**协议类型
         * URL/HTML
         * */
        private String contractType;

        /**顺序
         * 不传默认按照list顺序展示
         *
         * */
        private int order;

        /**是否默认选择
         * 默认false
         * */
        private Boolean defaultChosen;

        /**是否强制阅读
         * 默认false
         * */
        private Boolean forceRead;



    }



}
