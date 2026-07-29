package cn.caijiajia.fundcore.bo;

import lombok.*;

/**
 * @author ：liugaochao
 * @desc ：加载ip以及gps信息
 * @date ：2025/12/31
 *
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GpsRangeBo {

    /**
     * 城市
     */
    private String city;

    /**
     * 最小经度
     */
    private String longitudeMin;
    /**
     * 最大经度
     */
    private String longitudeMax;

    /**
     * 最小纬度
     */
    private String latitudeMin;
    /**
     * 最大纬度
     */
    private String latitudeMax;

}
