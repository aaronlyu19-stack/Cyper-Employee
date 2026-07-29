package cn.caijiajia.channelcore.difference.bairong.entity.webvo.contract;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class BaiRongSignResponse extends RestFulResponseBody {
    private static final long serialVersionUID = 18501538437814269L;

    private List<SignVo> list;

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    @Builder
    public static class SignVo {

        // 合同名称
        private String title;

        //是否强展示 1-是；2-否
        private int isShow;

        //协议链接
        private String url;

        //协议code
        private String templateCode;
    }

}
