package cn.caijiajia.channelcore.service.common.file;

import java.util.List;
import java.util.Map;

import cn.caijiajia.channelcore.constants.enums.PoUserApplyFileTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.service.bo.file.ImagewareBO;

public interface IFileTransferService{
	/**
	 * <strong>保存影像件信息</strong>
	 * 
	 * @param file
	 */
    void saveFile(UserApplyFile file);
    /**
     * <strong>查影像件信息</strong>
     * @param serial 一般渠道进件流水号
     * @param channel 渠道
     * @return
     */
    List<UserApplyFile>  findBySerialAndChannel(String serial,String channel);
    /**
     * <strong>查影像件信息</strong>
     * @param serial 一般渠道进件流水号
     * @param channel 渠道
     * @param type 图片类型
     * @return
     */
    List<UserApplyFile> findBySerialAndChannelAndType(String serial, String channel, String type);
    /**
     * <strong>查影像件信息</strong>
     * 注意：渠道可能存在多次进件
     * @param cuid 渠道用户ID
     * @param channel 渠道
     * @return
     */
    List<UserApplyFile>  findByCuidAndChannel(String cuid,String channel);
    /**
     * <strong> 查询影像件信息 </strong>
     * 
     * @param serial 
     * @param channel
     * @param isLoadImgBase64 加载图片(渠道如果是走接口保存设置false)
     * @return
     */
    Map<String , ImagewareBO> findImagewareConvBo(String serial,String channel,boolean isLoadImgBase64);
    
    /**
     * <strong>影像件信息保存服务（逻辑幂等）</strong>
     * ① serial+channel+type 逻辑幂等
     * ② Map的键枚举值请见 PoUserApplyFileTypeEnum
     * @param serial
     * @param cuid
     * @param channel
     * @param imagewares
     */
    void imagewareSaveIdempotence(String serial, String cuid , String channel, Map<String, ImagewareBO> imagewares);
}
