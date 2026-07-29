package cn.caijiajia.fundcore.bo;

import lombok.Data;

/**
 * 省份GPS/IP数据加载参数BO
 * 支持多省份的GPS和IP数据加载
 *
 * @author ：liugaochao
 * @desc ：重资产时效性中位数数据拉取Job
 * @date ：2025/12/31
 */
@Data
public class ProvinceDataLoadBo {

    /**
     * 省份名称（必填）
     * 示例：辽宁省, 广东省
     */
    private String province;

    /**
     * 数据源类型：resource-从资源目录读取，oss-从OSS读取
     * 默认：resource
     */
    private String sourceType = "resource";

    /**
     * OSS桶名（当sourceType为oss时必填）
     */
    private String bucketName;

    /**
     * GPS文件路径
     * - 当sourceType为resource时：resources下的文件名，如 "辽宁省-gps.xlsx"
     * - 当sourceType为oss时：OSS文件路径，如 "data/辽宁省/辽宁省-gps.xlsx"
     */
    private String gpsFilePath;

    /**
     * IP文件路径
     * - 当sourceType为resource时：resources下的文件名，如 "辽宁省-ip.xlsx"
     * - 当sourceType为oss时：OSS文件路径，如 "data/辽宁省/辽宁省-ip.xlsx"
     */
    private String ipFilePath;

    /**
     * Cities文件路径
     * - 当sourceType为resource时：resources下的文件名，如 "辽宁省-cities.xlsx"
     * - 当sourceType为oss时：OSS文件路径，如 "data/辽宁省/辽宁省-cities.xlsx"
     */
    private String citiesFilePath;

    /**
     * 是否从OSS读取
     *
     * @return true-从OSS读取，false-从resources读取
     */
    public boolean isFromOss() {
        return "oss".equalsIgnoreCase(sourceType);
    }
}
