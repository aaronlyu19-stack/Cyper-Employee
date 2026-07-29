package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.*;

import java.io.Serializable;

/**
 * <pre>
 * 360数科智信授信地理位置信息
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkzxGeoInfo implements Serializable {

    private static final long serialVersionUID = -3337239508573878437L;
    /**
     * 纬度
     */
    private String latitude;
    /**
     * 经度
     */
    private String longitude;

}
