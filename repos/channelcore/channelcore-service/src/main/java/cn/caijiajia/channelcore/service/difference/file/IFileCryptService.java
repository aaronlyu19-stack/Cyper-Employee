package cn.caijiajia.channelcore.service.difference.file;

import cn.caijiajia.channelcore.service.difference.BaseRestFulService;
import cn.caijiajia.channelcore.service.difference.constants.RestFulServices;


/**
 * <pre>
 * 文件加解密服务接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/18
 */
public interface IFileCryptService extends BaseRestFulService {

    /**
     * 参数转换
     *
     * @return
     */
    @Override
    default String serviceId() {
        return RestFulServices.FILE_CRYPT.getServiceId();
    }

    /**
     * 文件类型
     *
     * @return
     */
    String[] fileTypes();

    /**
     * 文件加密
     *
     * @param fileData 文件内容
     * @return 密文
     */
    String encrypt(String fileData);

    /**
     * 文件解密
     *
     * @param fileData 文件内容
     * @return 明文
     */
    String decrypt(String fileData);

}
