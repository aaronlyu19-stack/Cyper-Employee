package cn.caijiajia.customercenter.customer.producer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 身份证照片事件消息
 *
 * @author 付晓飞
 * @date 2024/10/31 20:07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IDCardPhotoEventMsg {

    private String uid;
    private String idCardFront;
    private String idCardBack;
    private String idCardFrontCutting;
    private String idCardBackCutting;
    private String event;
    private String channel;
    private Date uploadTime;
    private String idCardSupplier;

}
