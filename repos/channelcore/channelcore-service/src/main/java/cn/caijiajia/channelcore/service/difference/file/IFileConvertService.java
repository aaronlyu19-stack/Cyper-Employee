package cn.caijiajia.channelcore.service.difference.file;

import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;

import java.util.Map;


/**
 * <pre>
 * 文件转换服务接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/18
 */
public interface IFileConvertService extends BaseRestFulService {

    /**
     * 参数转换
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.FILE_CONVERT.getServiceId();
    }

    /**
     * 文件类型
     *
     * @return
     */
    String fileType();

    /**
     * 文件每行每字段映射
     *
     * @param fileColumn      列名
     * @param fileColumnValue 列值
     * @return 转换后新值
     */
    String convert(String fileColumn, String fileColumnValue);

    /**
     * 文件每行映射
     *
     * @param filedMap 字段集合
     * @return 转换后新值
     */
    Map<String, Object> convert(Map<String, Object> filedMap);

    /**
     * 文件每行映射
     *
     * @param fileHeader 文件头
     * @return 转换后新值
     */
    String convertHeader(Map<String, Object> fileHeader);

}
