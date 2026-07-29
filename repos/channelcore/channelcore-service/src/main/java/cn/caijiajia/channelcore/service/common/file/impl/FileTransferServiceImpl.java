package cn.caijiajia.channelcore.service.common.file.impl;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.IOUtils;
import com.google.common.collect.Maps;

import cn.caijiajia.channelcore.constants.enums.PoUserApplyFileTypeEnum;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyFileWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApplyFile;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.service.bo.file.ImagewareBO;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.common.file.IFileTransferService;
import cn.hutool.core.util.StrUtil;

@Service
public class FileTransferServiceImpl implements IFileTransferService {
    protected final Logger logger = LoggerFactory.getLogger(getClass());
    @Resource
    private UserApplyFileWrapMapper userApplyFileWrapMapper;
    @Autowired
    private FileService fileService;
    
    @Override
    public void saveFile(UserApplyFile file) {
        userApplyFileWrapMapper.insertSelective(file);
    }

    @Override
    public List<UserApplyFile> findBySerialAndChannel(String serial, String channel) {
        return userApplyFileWrapMapper.findBySerialAndChannel(serial, channel);
    }
	@Override
	public List<UserApplyFile> findBySerialAndChannelAndType(String serial, String channel, String type) {
		return userApplyFileWrapMapper.findBySerialAndChannelAndType(serial, channel, type);
	}
    @Override
    public List<UserApplyFile> findByCuidAndChannel(String cuid, String channel) {
        return userApplyFileWrapMapper.findByCuidAndChannel(cuid, channel);
    }
    
    @Override
    public Map<String, ImagewareBO> findImagewareConvBo(String serial, String channel, boolean isLoadImgBase64) {
    	List<UserApplyFile> uaFile = this.findBySerialAndChannel(serial, channel);
    	if (uaFile == null || uaFile.isEmpty()) return Maps.newHashMap(); 
        Assert.isTrue(uaFile.size() < 10, StrUtil.format("数据存的异常!请检查表数据,进件流水号:{}", serial));
    	return uaFile.stream().collect(
    			Collectors.toMap(p -> PoUserApplyFileTypeEnum.valueOfType(p.getType()).getImagedata(),
      					 p -> {
      						 JSONObject extJson = new JSONObject();
      						 try {
      							extJson = JSON.parseObject(p.getExtInfo());
      							return ImagewareBO.builder()
     					                  .filePath(extJson.getString("filePath"))
     					                  .fileName(extJson.getString("fileName"))
     					                  .bucketName(extJson.getString("bucketName"))
     					                  .imgBase64(isLoadImgBase64?fileService.downloanOssImgFileToBase64(extJson.getString("bucketName"), extJson.getString("filePath"), extJson.getString("fileName")):null)
     					            .build();
							 } catch (Exception e) {
								 logger.error(StrUtil.format("流水号:{} 渠道:{} ext_info字段落数格式有误!请检查", serial,channel),e);
								 return ImagewareBO.builder().build();
							 }
      					 }
      					 ));
    }
    
    @Override
    public void imagewareSaveIdempotence(String serial, String cuid, String channel, Map<String, ImagewareBO> imagewares) {
    	Set<String> imagewaresKeys = imagewares.keySet();
    	Iterator<String> it = imagewaresKeys.iterator();
    	while (it.hasNext()) {
    		String key = it.next();
    		PoUserApplyFileTypeEnum typeEnum = PoUserApplyFileTypeEnum.valueOf(key);
    		Assert.isTrue(typeEnum!=null, StrUtil.format("传参有误! key:{} 参数非法", key));
    		List<UserApplyFile> uaFile = this.findBySerialAndChannelAndType(serial, channel, typeEnum.getValue());
    		ImagewareBO imagewareBo = imagewares.get(key);
    		if (!uaFile.isEmpty()) {
    			logger.info("serial:{} channel:{} type:{} 已存在!忽略",serial,channel,typeEnum.getValue());
    			uaFile.stream().findFirst().ifPresent( p -> {
    				 JSONObject extJson = new JSONObject();
					 try {
							extJson = JSON.parseObject(p.getExtInfo());
							imagewareBo.setImgBase64(null);
					    	imagewareBo.setBucketName(extJson.getString("bucketName"));
					    	imagewareBo.setFilePath(extJson.getString("filePath"));
					    	imagewareBo.setFileName(extJson.getString("fileName"));
					 } catch (Exception e) {
						 logger.error(StrUtil.format("流水号:{} 渠道:{} ext_info字段落数格式有误!请检查", serial,channel),e);
					 }
    			});
    			continue;
    		}
    		if (imagewareBo.getImgBase64()==null || imagewareBo.getImgBase64().isEmpty()) {
    			logger.info("serial:{} channel:{} type:{} Base64图片为空!!",serial,channel,typeEnum.getValue());
    			continue;
    		}
    		InputStream inputStream = null;
    		try {
    			//注意存到OSS一定是图片
    			byte[] img = Base64.decodeBase64(imagewareBo.getImgBase64());
    			inputStream = new ByteArrayInputStream(img);
    			ImageInfoReq imageInfo = fileService.uploadTransferFile(inputStream, channel, StringUtils.defaultString(imagewareBo.getFileName(), 
        				UUID.randomUUID().toString()), StrUtil.format("/creditapply/imageware/{}", typeEnum.getImagedata()));
    			imageInfo.setTag(typeEnum.getValue());
    			UserApplyFile uaFileP = new UserApplyFile();
    			uaFileP.setSerial(serial);
    			uaFileP.setChannel(channel);
    			uaFileP.setType(typeEnum.getValue());
    			uaFileP.setCuid(cuid);
    			uaFileP.setAddress(StrUtil.format("{}/{}", imageInfo.getFilePath(),imageInfo.getFileName()));
    			uaFileP.setExtInfo(JSON.toJSONString(imageInfo));
    			this.saveFile(uaFileP);
    			imagewareBo.setImgBase64(null);
    			imagewareBo.setBucketName(imageInfo.getBucketName());
    			imagewareBo.setFilePath(imageInfo.getFilePath());
    			imagewareBo.setFileName(imageInfo.getFileName());
			} catch (Exception e) {
				logger.error("影像件上传失败",e);
			} finally {
			    IOUtils.close(inputStream);
			}
    		
		}
    }
}
