package cn.caijiajia.fundcore.job.ipGps;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.ProvinceDataLoadBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.applyprop.IpGpsService;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Set;

/**
 * @author ：liugaochao
 * @desc ：加载ip以及gps信息
 * @date ：2025/12/31
 *
 * 支持两种数据源：
 * 1. 从resources目录读取（默认）
 * 2. 从OSS读取（通过externalData配置）
 *
 * externalData参数示例（JSON格式）：
 * 1.默认传参 - 最简配置（使用默认值）：将使用默认配置：sourceType=resource, gpsFilePath=辽宁省-gps.xlsx, ipFilePath=辽宁省-ip.xlsx
 * {"province": "辽宁省"}
 * 2.从resources读取辽宁省数据（默认配置）：
 * {
 *   "province": "辽宁省",
 *   "sourceType": "resource",
 *   "gpsFilePath": "辽宁省-gps.xlsx",
 *   "ipFilePath": "辽宁省-ip.xlsx"
 * }
 * 3.从OSS读取广东省数据：
 * {
 *   "province": "guangdong",
 *   "sourceType": "oss",
 *   "bucketName": "my-data-bucket",
 *   "gpsFilePath": "data/辽宁省/辽宁省-gps.xlsx",
 *   "ipFilePath": "data/辽宁省/辽宁省-ip.xlsx"
 * }
 */
@Slf4j
@JobInfo(jobName = "provinceDataLoadJob")
public class ProvinceDataLoadJob extends FundcoreJobExecutor {

    @Autowired
    private IpGpsService ipGpsService;



    @Override
    public void executeInternal(String externalData) {
        log.info("开始加载省份GPS/IP数据到Redis，参数: {}", externalData);

        try {
            // 解析参数
            ProvinceDataLoadBo loadBo = parseExternalData(externalData);

            // 验证参数
            validateParameters(loadBo);

            // 加载GPS数据
            Set<String> gpsCitySet = ipGpsService.loadGpsData(loadBo);

            // 加载IP数据
            Set<String> ipCitySet = ipGpsService.loadIpData(loadBo);

            // 像辽宁省,经纬度有十几个城市,而ip的城市只有八个--取一下交集
            ipGpsService.loadCityData(loadBo.getProvince(), gpsCitySet, ipCitySet);

            log.info("省份{}的GPS/IP数据加载完成", loadBo.getProvince());

        } catch (Exception e) {
            log.error("加载省份GPS/IP数据失败", e);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "加载省份GPS/IP数据失败");
        }
    }

    /**
     * 解析外部参数
     * @param externalData 外部参数
     * @return 数据加载参数BO
     */
    private ProvinceDataLoadBo parseExternalData(String externalData) {
        ProvinceDataLoadBo loadBo = new ProvinceDataLoadBo();
        // 如果有外部参数，则解析
        if (StringUtils.isNotBlank(externalData)) {
            try {
                loadBo = JSONObject.parseObject(externalData, ProvinceDataLoadBo.class);
            } catch (Exception e) {
                log.warn("解析externalData失败: {}", e.getMessage());
                throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "解析externalData失败");
            }
        }

        // 设置默认值
        if (StringUtils.isBlank(loadBo.getProvince())) {
            loadBo.setProvince("辽宁省");
            log.info("未指定省份，使用默认值: 辽宁省");
        }

        if (StringUtils.isBlank(loadBo.getSourceType())) {
            loadBo.setSourceType("resource");
        }

        if (StringUtils.isBlank(loadBo.getGpsFilePath())) {
            loadBo.setGpsFilePath(loadBo.getProvince() + "-gps.xlsx");
            log.info("未指定GPS文件路径，使用默认值: {}", loadBo.getGpsFilePath());
        }

        if (StringUtils.isBlank(loadBo.getIpFilePath())) {
            loadBo.setIpFilePath(loadBo.getProvince() + "-ip.xlsx");
            log.info("未指定IP文件路径，使用默认值: {}", loadBo.getIpFilePath());
        }

        log.info("数据加载配置 - 省份: {}, 数据源类型: {}, GPS文件: {}, IP文件: {}, OSS桶: {}",
                loadBo.getProvince(), loadBo.getSourceType(), loadBo.getGpsFilePath(), loadBo.getIpFilePath(), loadBo.getBucketName());
        return loadBo;
    }

    /**
     * 验证参数
     * @param loadBo 数据加载参数
     */
    private void validateParameters(ProvinceDataLoadBo loadBo) {
        if (StringUtils.isBlank(loadBo.getProvince())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "省份名称不能为空");
        }
        if (loadBo.isFromOss() && StringUtils.isBlank(loadBo.getBucketName())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "从OSS读取时，bucketName不能为空");
        }
        if (StringUtils.isBlank(loadBo.getGpsFilePath())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "GPS文件路径不能为空");
        }
        if (StringUtils.isBlank(loadBo.getIpFilePath())) {
            throw new CjjServerException(ErrorResponse.REQ_PARAM_ERROR_CODE, "IP文件路径不能为空");
        }
    }
}
