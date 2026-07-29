package cn.caijiajia.channelcoreapi.domain.card;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 更新协议签约响应业务对象
 *
 * @author liuchenglong
 * @date 2025-06-26 11:41
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class RefreshSignCardResultBO {

    /**
     * 响应码
     */
    private Integer hbCode;

    /**
     * 响应信息
     */
    private String message;

    /**
     * 签约卡信息
     */
    private List<SignCardBO> signCardBOList;

    /**
     * 签约卡信息
     */
    @Getter
    @Setter
    @ToString
    public static class SignCardBO {
        /**
         * 签约受理流水号
         */
        private String bizSerial;
        /**
         * "签约卡号
         */
        private String cardNo;
        /**
         * 签约卡ID
         */
        private String cardId;
    }
}
