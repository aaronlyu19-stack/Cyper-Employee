package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import lombok.*;

import java.io.Serializable;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 18:23
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GeoInfo implements Serializable {
    private static final long serialVersionUID = 7289089946822356168L;
    /**
     * 纬度
     */
    private String latitude;

    /**
     * 经度
     */
    private String longitude;
}
