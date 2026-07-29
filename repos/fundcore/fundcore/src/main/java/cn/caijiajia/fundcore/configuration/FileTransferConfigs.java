package cn.caijiajia.fundcore.configuration;

import cn.caijiajia.confplus.starter.annotation.AppConf;
import cn.caijiajia.confplus.starter.annotation.ConfElement;
import cn.caijiajia.fundcore.bo.config.FileTransferConfig;
import lombok.Getter;

import java.util.Map;

/**
 * 文件传输配置
 *
 * @Author wangjingyuan
 * @Date 2019-06-22 13:56
 * @Version 1.0
 **/
@Getter
@AppConf
public class FileTransferConfigs {

    /**
     * 文件流传输配置
     */
    @ConfElement(name = "fundcore_file_gen_and_transfer_config")
    private Map<String, FileTransferConfig.GenAndTransferConfig> genAndTransferConfig;

    /**
     * 中信文件传输时间配置，默认当前，当需要补传时改动
     */
    @ConfElement(name = "fundcore_afresh_date")
    private Map<String, String> citiccfcAfreshDate;


    @ConfElement(name = "fundcore_file_transfer_split")
    private Map<String, Integer> splitNum;

    /**
     * 文件流传输配置
     * 结构：资方:{"交易类型":{配置}}
     * {
     *    "AIBANK":{
     *        "lend":{
     *            "bucket":"aa",
     *            "ossPath":"11"
     *        }
     *    }
     * }
     */
    @ConfElement(name = "fundcore_oss_file_config")
    private Map<String, Map<String, FileTransferConfig.OssFileConfig>> ossFileConfig;

}
