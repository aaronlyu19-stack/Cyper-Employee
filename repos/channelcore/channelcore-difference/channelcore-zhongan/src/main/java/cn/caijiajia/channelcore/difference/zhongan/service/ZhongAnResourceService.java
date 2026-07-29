package cn.caijiajia.channelcore.difference.zhongan.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.text.ParseException;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.util.IOUtils;
import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.OSSObject;
import com.xiaoleilu.hutool.util.StrUtil;

import cn.caijiajia.channelcore.difference.zhongan.config.ZhonganOSSPropertiesConfig;
import cn.caijiajia.channelcore.difference.zhongan.constants.ZhonganSystemConstant;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganStsNotifyRequest;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganStsNotifyResponse;
import cn.caijiajia.channelcore.difference.zhongan.entity.mqdto.ZhonganStsNotifyResponse.Credentials;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.ImageInfoReq;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.FileService;
import cn.caijiajia.channelcore.service.consts.PhotoTypeEnum;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.redis.client.impl.DefaultStringRedisTemplate;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Assert;

@Service
public class ZhongAnResourceService {
    protected final Logger logger = LoggerFactory
            .getLogger(getClass());
    private static final String REDIS_ZHONGAN_OSS_TOKEN = "channelcore:zhongan:oss:token";
    private volatile String  currZAtokenOss = StringUtils.EMPTY ; //当前众安最新accessKeySecret
    @Autowired
    private ZhonganOSSPropertiesConfig zhonganOSSPropertiesConfig;
    @Resource
    private CommonService commonService;
    @Autowired(required = false)
    @Qualifier("redisClientService")
    private RedisClient redisClientService;
    @Autowired
    private FileService fileService;

    private OSS ossClient = null;

    public OSS getOSSObject() {
    	DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)
                redisClientService.getRedisOps();
    	String value = redisTemp.opsForValue().get(REDIS_ZHONGAN_OSS_TOKEN);
        String jsonObject = null;
        if (StringUtils.isNotBlank(value) 
        		&& !currZAtokenOss.equals(value)) {//当前最新accessKeySecret不是最新
        	ossClient = null ;
        	jsonObject = redisTemp.opsForValue().get(value);
        } 
        if (StringUtils.isBlank(jsonObject) 
        		&& StringUtils.isBlank(value)) {//当前Redis缓存accessKeySecret为空
            ossClient = null;
            reloadZhonganToken();
        } else {//当前ossClient对象为空
        	reloadOssClient(jsonObject);
        }
        return ossClient;
    }

    public ImageInfoReq conventPhoto(String zhonganImgObjName, PhotoTypeEnum photoTypeEnum) {
        InputStream is = null;
        ByteArrayInputStream byteArrayIs = null;
        String baseimg = null;
        String fileName = UUID.randomUUID().toString();
        OSS ossC = null;
        try {
            ossC = this.getOSSObject();
        } catch (Exception e) {
            logger.error("获取不到OSS对象,再试一次", e);
            try {
                ossC = this.getOSSObject();
            } catch (Exception e2) {
                logger.error("还是获取不到OSS对象", e);
            }
        }
        Assert.notNull(ossC, "OSS参数未获取到 {}", zhonganImgObjName);
        if (ossC == null) return null;
        ///////// 获取众安OSS对象
        OSSObject objectOss = null ;
        try {
        	objectOss = ossC.getObject(zhonganOSSPropertiesConfig.getBucketName(), zhonganImgObjName);
		} catch (com.aliyun.oss.OSSException e) {
			if ("InvalidAccessKeyId".equals(e.getErrorCode())) {
				logger.warn("获取众安OSS权限token失效,再次获取图片对象" , e);
				currZAtokenOss = StringUtils.EMPTY ;
				objectOss = this.getOSSObject().getObject(zhonganOSSPropertiesConfig.getBucketName(), zhonganImgObjName);
			}
			//// 兜底 为空直接抛异常出去
			if(objectOss == null) {
				logger.error("无法获取众安OSS图片对象" ,e);
				throw e ;
			}
		}
        try {
            is = objectOss.getObjectContent();
            baseimg = org.apache.commons.io.IOUtils.toString(is, "UTF-8");
            byteArrayIs = new ByteArrayInputStream(org.apache.commons.codec.binary.Base64.decodeBase64(baseimg));
            return fileService.uploadFile(byteArrayIs, ZhonganSystemConstant.RouteName_Code, fileName, photoTypeEnum);
        } catch (Exception e) {
            logger.error(StrUtil.format("众安图片无法下载 imgObj:{}", zhonganImgObjName), e);
            throw new ServiceException(ChannelBusinessErrorEnum.UNKONW_PHOTO);
        } finally {
            IOUtils.close(is);
            IOUtils.close(byteArrayIs);
        }
    }

    public void uploadFile(String key, InputStream input) {
        OSS ossC = null;
        try {
            ossC = this.getOSSObject();
        } catch (Exception e) {
            logger.error("获取不到OSS对象,再试一次", e);
            try {
                ossC = this.getOSSObject();
            } catch (Exception e2) {
                logger.error("还是获取不到OSS对象", e);
            }
        }
        Assert.notNull(ossC, "OSS参数未获取到 {}", key);
        if (ossC == null) return;
        try {
        	ossC.putObject(zhonganOSSPropertiesConfig.getBucketName(), key, input);
		} catch (com.aliyun.oss.OSSException e) {
			if ("InvalidAccessKeyId".equals(e.getErrorCode())) {
				logger.warn("获取众安OSS权限token失效,再次上传对账文件" , e);
				currZAtokenOss = StringUtils.EMPTY ;
				this.getOSSObject().putObject(zhonganOSSPropertiesConfig.getBucketName(), key, input);
			}
		}
        
    }
	
	/*public static void main(String[] args) {
		ClientBuilderConfiguration configuration = new ClientBuilderConfiguration();
        configuration.setSupportCname(true);
		OSS ossClient = new OSSClientBuilder().build("oss-cn-hzfinance.aliyuncs.com",
				"STS.NTyF9qwpNJbDdrZqaxbe5tcuG", 
				"3jSHLgoYeKsm6ZHz8NQ3DHEqudFtgQpwJtP92h6jZy6q", 
				"CAIS2QJ1q6Ft5B2yfSjIr5fMDYPFmq9v/aCvZlTrlWEtbuoZm6bepTz2IHxNeXZqA+oet/sznWBW6vcelrF/VphBTE2BZNFs445S8BjkZovKoImt97BcBztglovLWXDBx8b3T7jTq7q/E67fijmm+wZ3xbzlD3HAO3WuLZyOj7N+c90TRXPWRDFaBdBQVHcAyMgBLin+OOrvUH7tmXGCNFd0+HBG6wVF5L+439eX5zfHkVT+0ZV1nYnqJYW+ZMQeYvUjWtyujuttbfiDgmwC5wVN8K53yaVe5Trdu9CGRlxQ6A7DK/DYtfFLaT1QVoRiQ/cDjNK7198A47yPzdiolEsVZ7gMA3mGGLrNmpWURLmbUf8ibqv+Nnj31dSCC4L4qQtMYwhAaFoXJIB7cCcpVkB1Gm+Ge/O9jFzXZQOqSu2Myr07y5901BDt/NGRYkCVT/CCzT0IoAPAz7i3/XUagAFg+GpoTE8j6anHQ7HtoJKWjwFmvpQMbYEkb6OwjubX8hrskKl3dMIRm8oGm9r6tqz4ReiTOa9KuEgPb92NQ9N363dRaqMpeO/uboMSwSTrl4w9wvBuPiS4s+VLleZjXecsyMI/9MYIQGoqWsWZPWa6qGgIh67MhrePCtZJ1rcMbQ==",
				configuration);
		OSSObject objectOss = 
					ossClient.getObject("duolai-artermis-mics-prd","DL-ZAXD001/HB/idimg/20220513/face_picture_202205131726330680664996");
		String baseimg = org.apache.commons.io.IOUtils.toString(objectOss.getObjectContent(),"UTF-8");
		System.out.println(baseimg);
		FileUtil.writeBytes(org.apache.commons.codec.binary.Base64.decodeBase64(baseimg)
				, new File("D://xxx"));
	}*/

    private synchronized void reloadOssClient(String jsonObject) {
        if (ossClient != null) return;
        ZhonganStsNotifyResponse zhongan = JSON
                .parseObject(jsonObject, ZhonganStsNotifyResponse.class);
        Credentials credentials = zhongan.getCredentials();
        currZAtokenOss = credentials.getAccessKeySecret() ;
        ClientBuilderConfiguration configuration = new ClientBuilderConfiguration();
        configuration.setSupportCname(true);
        ossClient = new OSSClientBuilder().build(zhonganOSSPropertiesConfig.getEndpoint(),
                credentials.getAccessKeyId(), credentials.getAccessKeySecret(), credentials.getSecurityToken(),configuration);
    }

    private synchronized void reloadZhonganToken() {
        if (ossClient != null) return;
        logger.info("开始 刷新众安OSS token令牌");
        ZhonganStsNotifyRequest zhonganstsNotify = ZhonganStsNotifyRequest.builder()
                .channelNo("DL-ZAXD001").supplierNo("HB")
                .build();
        ZhonganStsNotifyResponse outDto = commonService.egressPost
                (ZhonganSystemConstant.RouteName_Code, "stsNotify", zhonganstsNotify, ZhonganStsNotifyResponse.class);
        DefaultStringRedisTemplate redisTemp = (DefaultStringRedisTemplate)
                redisClientService.getRedisOps();
        Credentials credentials = outDto.getCredentials();
        String accessKeySecret = credentials.getAccessKeySecret();
        String expiratUTC = credentials.getExpiration();
        Date dateTime = null;
        try {
            dateTime = DatePattern.UTC_FORMAT.parse(expiratUTC);
        } catch (ParseException e) {
            String errStr = StrUtil.format("参数非法, Expiration:{}", expiratUTC);
            logger.error(errStr, e);
            return;
        }
        long differ = DateUtil.betweenMs(DateUtil.date(), dateTime) / 1000;//秒
        differ = differ - (60 * 5); // 5分钟
        if (differ < 1) {
            String errStr = StrUtil.format("参数非法, 当前时间 {} Expiration:{}", DateUtil.now(), expiratUTC);
            logger.error(errStr);
            return;
        }
        currZAtokenOss = accessKeySecret ;
        redisTemp.boundValueOps(REDIS_ZHONGAN_OSS_TOKEN).set(accessKeySecret, differ, TimeUnit.SECONDS);
        redisTemp.boundValueOps(accessKeySecret).set(JSON.toJSONString(outDto), differ, TimeUnit.SECONDS);
        ClientBuilderConfiguration configuration = new ClientBuilderConfiguration();
        configuration.setSupportCname(true);
        ossClient = new OSSClientBuilder().build(zhonganOSSPropertiesConfig.getEndpoint(),
                credentials.getAccessKeyId(), credentials.getAccessKeySecret(), credentials.getSecurityToken(),configuration);
    }
}
