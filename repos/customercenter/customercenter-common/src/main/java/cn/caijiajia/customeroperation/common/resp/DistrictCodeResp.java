package cn.caijiajia.customeroperation.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


/**
 * 区域编码响应对象
 * 用于封装省、市、区的编码及名称信息
 * 主要作用是简化数据传输和处理，将区域信息集中管理
 * @author zhangnenghua
 * @date  2025/3/5 18:04
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DistrictCodeResp {
    /**
     * 省份编码
     */
    private String provinceCode;
    /**
     * 城市编码
     */
    private String cityCode;
    /**
     * 地区编码
     */
    private String areaCode;
    /**
     * 省份名称
     */
    private String province;
    /**
     * 城市名称
     */
    private String city;
    /**
     * 地区名称
     */
    private String area;
}
